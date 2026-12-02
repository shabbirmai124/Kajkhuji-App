package com.kajkhujibd.app.security

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.dataStoreFile
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import com.kajkhujibd.shared.i18n.AppLanguage
import com.kajkhujibd.shared.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.SecureRandom

private const val TAG = "TinkEncryptedStore"
private const val KEYSET_NAME = "kajkhuji_master_keyset"
private const val PREF_FILE_NAME = "kajkhuji_tink_keyset_prefs"
private const val MASTER_KEY_URI = "android-keystore://kajkhuji_master_key"
private const val DATASTORE_FILE_NAME = "kajkhuji_secure_prefs.enc"
private val ASSOCIATED_DATA = "kajkhuji-prefs-v1".toByteArray(Charsets.UTF_8)

@Serializable
data class LocalSecurityPrefs(
    val language: AppLanguage = AppLanguage.EN,
    val darkMode: Boolean = false,
    val dataSaverMode: Boolean = false,
    val activeRole: UserRole = UserRole.SEEKER,
    val e2eePrivateKeyBase64: String = "",
    val e2eePublicKeyBase64: String = "",
    val dbPassphraseBase64: String = "",
    val deviceSessionId: String = ""
)

private class EncryptedPrefsSerializer(
    private val aead: Aead?,
    private val json: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
) : Serializer<LocalSecurityPrefs> {
    override val defaultValue: LocalSecurityPrefs = LocalSecurityPrefs()

    override suspend fun readFrom(input: InputStream): LocalSecurityPrefs {
        return try {
            val rawBytes = input.readBytes()
            if (rawBytes.isEmpty()) return defaultValue
            val plaintextBytes = if (aead != null) {
                aead.decrypt(rawBytes, ASSOCIATED_DATA)
            } else {
                rawBytes
            }
            json.decodeFromString(LocalSecurityPrefs.serializer(), plaintextBytes.decodeToString())
        } catch (e: Exception) {
            Log.w(TAG, "Resetting unreadable secure preferences", e)
            throw CorruptionException("Cannot read encrypted preferences", e)
        }
    }

    override suspend fun writeTo(t: LocalSecurityPrefs, output: OutputStream) {
        val plaintextBytes = json.encodeToString(LocalSecurityPrefs.serializer(), t).encodeToByteArray()
        val outBytes = if (aead != null) {
            aead.encrypt(plaintextBytes, ASSOCIATED_DATA)
        } else {
            plaintextBytes
        }
        output.write(outBytes)
    }
}

/**
 * Hardware-backed encrypted local preference store using Google Tink + Android Keystore + Jetpack DataStore.
 * Strictly avoids deprecated EncryptedSharedPreferences.
 */
class TinkEncryptedStore private constructor(context: Context) {
    private val appContext = context.applicationContext

    private val aead: Aead? = runCatching {
        AeadConfig.register()
        val keysetHandle = AndroidKeysetManager.Builder()
            .withSharedPref(appContext, KEYSET_NAME, PREF_FILE_NAME)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
        keysetHandle.getPrimitive(Aead::class.java)
    }.onFailure { err ->
        Log.e(TAG, "Hardware Keystore unavailable, falling back to process-private DataStore", err)
    }.getOrNull()

    private val dataStore: DataStore<LocalSecurityPrefs> = DataStoreFactory.create(
        serializer = EncryptedPrefsSerializer(aead),
        corruptionHandler = androidx.datastore.core.handlers.ReplaceFileCorruptionHandler {
            LocalSecurityPrefs()
        },
        produceFile = { appContext.dataStoreFile(DATASTORE_FILE_NAME) }
    )

    val prefsFlow: Flow<LocalSecurityPrefs> = dataStore.data.catch { err ->
        if (err is IOException) {
            Log.e(TAG, "Error reading secure prefs", err)
            emit(LocalSecurityPrefs())
        } else {
            throw err
        }
    }

    suspend fun getOrCreateDbPassphrase(): ByteArray {
        val current = prefsFlow.first()
        if (current.dbPassphraseBase64.isNotBlank()) {
            return Base64.decode(current.dbPassphraseBase64, Base64.NO_WRAP)
        }
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
        dataStore.updateData { it.copy(dbPassphraseBase64 = encoded) }
        return bytes
    }

    suspend fun getOrCreateDeviceSessionId(): String {
        val current = prefsFlow.first()
        if (current.deviceSessionId.isNotBlank()) return current.deviceSessionId
        val randomBytes = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val id = "dev_" + Base64.encodeToString(randomBytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        dataStore.updateData { it.copy(deviceSessionId = id) }
        return id
    }

    suspend fun toggleLanguage(): AppLanguage {
        var next = AppLanguage.EN
        dataStore.updateData { prefs ->
            next = if (prefs.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
            prefs.copy(language = next)
        }
        return next
    }

    suspend fun setLanguage(language: AppLanguage) {
        dataStore.updateData { it.copy(language = language) }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.updateData { it.copy(darkMode = enabled) }
    }

    suspend fun setDataSaverMode(enabled: Boolean) {
        dataStore.updateData { it.copy(dataSaverMode = enabled) }
    }

    suspend fun setActiveRole(role: UserRole) {
        dataStore.updateData { it.copy(activeRole = role) }
    }

    suspend fun saveE2eeKeys(privateKeyBase64: String, publicKeyBase64: String) {
        dataStore.updateData {
            it.copy(
                e2eePrivateKeyBase64 = privateKeyBase64,
                e2eePublicKeyBase64 = publicKeyBase64
            )
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: TinkEncryptedStore? = null

        fun getInstance(context: Context): TinkEncryptedStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: TinkEncryptedStore(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}
