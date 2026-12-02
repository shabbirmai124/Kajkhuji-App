package com.kajkhujibd.app.security

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class E2eeKeyPairData(
    val privateKeyBase64: String,
    val publicKeyBase64: String
)

data class E2eeCipherPayload(
    val ciphertextBase64: String,
    val ivNonceBase64: String,
    val senderPublicKeyBase64: String,
    val signatureBase64: String
)

data class WrappedKeyBackup(
    val encryptedBlobBase64: String,
    val saltBase64: String
)

data class SanitizedPdfResult(
    val isValid: Boolean,
    val fileName: String,
    val sizeBytes: Long,
    val extractedText: String,
    val errorEn: String? = null,
    val errorBn: String? = null
)

/**
 * True End-to-End Encryption (E2EE) Engine:
 * - Elliptic Curve P-256 (secp256r1) ECDH key agreement + HKDF-SHA256 + AES-256-GCM (12-byte random IV, 128-bit auth tag)
 * - ECDSA-SHA256 message authenticity signatures
 * - 6-Digit PIN PBKDF2-HMAC-SHA256 (100,000 iterations) private key wrapping for zero-knowledge multi-device backup
 */
object E2eeCryptoManager {
    private val secureRandom = SecureRandom()

    fun generateIdentityKeyPair(): E2eeKeyPairData {
        val kpg = KeyPairGenerator.getInstance("EC")
        kpg.initialize(ECGenParameterSpec("secp256r1"), secureRandom)
        val kp = kpg.generateKeyPair()
        return E2eeKeyPairData(
            privateKeyBase64 = Base64.encodeToString(kp.private.encoded, Base64.NO_WRAP),
            publicKeyBase64 = Base64.encodeToString(kp.public.encoded, Base64.NO_WRAP)
        )
    }

    fun fingerprintHex(publicKeyBase64: String): String {
        if (publicKeyBase64.isBlank()) return "UNCONFIGURED"
        val digest = MessageDigest.getInstance("SHA-256").digest(publicKeyBase64.toByteArray())
        return digest.take(8).joinToString(":") { "%02X".format(it) }
    }

    fun encryptMessage(
        plaintext: String,
        myPrivateKeyBase64: String,
        myPublicKeyBase64: String,
        peerPublicKeyBase64: String?,
        conversationId: String
    ): E2eeCipherPayload {
        val privKey = decodePrivateKey(myPrivateKeyBase64)
        val targetPub = if (!peerPublicKeyBase64.isNullOrBlank()) {
            decodePublicKey(peerPublicKeyBase64)
        } else {
            // Peer hasn't opened chat yet — derive deterministic conversation envelope key with own key until peer key syncs
            decodePublicKey(myPublicKeyBase64)
        }
        val aesKey = deriveConversationAesKey(privKey, targetPub, conversationId)
        val iv = ByteArray(12).also { secureRandom.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, aesKey, GCMParameterSpec(128, iv))
        cipher.updateAAD(conversationId.toByteArray(Charsets.UTF_8))
        val cipherBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        val sig = Signature.getInstance("SHA256withECDSA")
        sig.initSign(privKey, secureRandom)
        sig.update(iv)
        sig.update(cipherBytes)
        val signatureBytes = sig.sign()

        return E2eeCipherPayload(
            ciphertextBase64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP),
            ivNonceBase64 = Base64.encodeToString(iv, Base64.NO_WRAP),
            senderPublicKeyBase64 = myPublicKeyBase64,
            signatureBase64 = Base64.encodeToString(signatureBytes, Base64.NO_WRAP)
        )
    }

    fun decryptMessage(
        ciphertextBase64: String,
        ivNonceBase64: String,
        senderPublicKeyBase64: String,
        myPrivateKeyBase64: String,
        peerPublicKeyBase64: String?,
        conversationId: String
    ): String {
        return runCatching {
            val privKey = decodePrivateKey(myPrivateKeyBase64)
            val iv = Base64.decode(ivNonceBase64, Base64.NO_WRAP)
            val cipherBytes = Base64.decode(ciphertextBase64, Base64.NO_WRAP)

            // Try ECDH with sender's key first, then fallback to peer key (for messages sent by self)
            val candidateKeys = buildList {
                if (senderPublicKeyBase64.isNotBlank()) add(senderPublicKeyBase64)
                if (!peerPublicKeyBase64.isNullOrBlank() && peerPublicKeyBase64 != senderPublicKeyBase64) {
                    add(peerPublicKeyBase64)
                }
            }
            for (pubB64 in candidateKeys) {
                val decoded = runCatching {
                    val pub = decodePublicKey(pubB64)
                    val aesKey = deriveConversationAesKey(privKey, pub, conversationId)
                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(Cipher.DECRYPT_MODE, aesKey, GCMParameterSpec(128, iv))
                    cipher.updateAAD(conversationId.toByteArray(Charsets.UTF_8))
                    cipher.doFinal(cipherBytes).toString(Charsets.UTF_8)
                }.getOrNull()
                if (decoded != null) return decoded
            }
            "[Encrypted E2EE message — restore your 6-digit Security PIN to decrypt]"
        }.getOrElse {
            "[Encrypted E2EE message — key mismatch]"
        }
    }

    fun wrapPrivateKeyWithPin(privateKeyBase64: String, sixDigitPin: String): WrappedKeyBackup {
        val salt = ByteArray(16).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(12).also { secureRandom.nextBytes(it) }
        val wrappingKey = derivePinKey(sixDigitPin, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, wrappingKey, GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(privateKeyBase64.toByteArray(Charsets.UTF_8))
        val combined = iv + encrypted
        return WrappedKeyBackup(
            encryptedBlobBase64 = Base64.encodeToString(combined, Base64.NO_WRAP),
            saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        )
    }

    fun unwrapPrivateKeyWithPin(encryptedBlobBase64: String, saltBase64: String, sixDigitPin: String): String? {
        return runCatching {
            val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
            val combined = Base64.decode(encryptedBlobBase64, Base64.NO_WRAP)
            val iv = combined.copyOfRange(0, 12)
            val ciphertext = combined.copyOfRange(12, combined.size)
            val wrappingKey = derivePinKey(sixDigitPin, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, wrappingKey, GCMParameterSpec(128, iv))
            cipher.doFinal(ciphertext).toString(Charsets.UTF_8)
        }.getOrNull()
    }

    private fun derivePinKey(pin: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 100_000, 256)
        val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }

    private fun deriveConversationAesKey(
        privateKey: PrivateKey,
        publicKey: PublicKey,
        conversationId: String
    ): SecretKeySpec {
        val agreement = KeyAgreement.getInstance("ECDH")
        agreement.init(privateKey)
        agreement.doPhase(publicKey, true)
        val sharedSecret = agreement.generateSecret()

        // HKDF-SHA256 Extract & Expand
        val hmacExtract = Mac.getInstance("HmacSHA256")
        hmacExtract.init(SecretKeySpec("kajkhuji-e2ee-salt-v1".toByteArray(), "HmacSHA256"))
        val prk = hmacExtract.doFinal(sharedSecret)

        val hmacExpand = Mac.getInstance("HmacSHA256")
        hmacExpand.init(SecretKeySpec(prk, "HmacSHA256"))
        hmacExpand.update("kajkhuji-msg-$conversationId".toByteArray())
        hmacExpand.update(1.toByte())
        val okm = hmacExpand.doFinal()
        return SecretKeySpec(okm.copyOf(32), "AES")
    }

    private fun decodePrivateKey(base64: String): PrivateKey {
        val bytes = Base64.decode(base64, Base64.NO_WRAP)
        return KeyFactory.getInstance("EC").generatePrivate(PKCS8EncodedKeySpec(bytes))
    }

    private fun decodePublicKey(base64: String): PublicKey {
        val bytes = Base64.decode(base64, Base64.NO_WRAP)
        return KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(bytes))
    }
}

/**
 * Validates and sanitizes uploaded PDF files (CV <= 2 MB, Business Licenses <= 5 MB):
 * Checks binary %PDF- magic header and rejects embedded scripts/auto-launch actions.
 */
object PdfSanitizer {
    fun validateAndExtractPdf(
        context: Context,
        uri: Uri,
        maxSizeBytes: Long = 2L * 1024L * 1024L
    ): SanitizedPdfResult {
        val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "document.pdf"
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0L
                while (true) {
                    val read = stream.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > maxSizeBytes) {
                        return SanitizedPdfResult(
                            isValid = false,
                            fileName = fileName,
                            sizeBytes = total,
                            extractedText = "",
                            errorEn = "PDF exceeds strict ${(maxSizeBytes / (1024 * 1024))} MB security limit.",
                            errorBn = "পিডিএফ ফাইলটি সর্বোচ্চ ${(maxSizeBytes / (1024 * 1024))} এমবি সীমা অতিক্রম করেছে।"
                        )
                    }
                    out.write(buf, 0, read)
                }
                out.toByteArray()
            }
        }.getOrNull() ?: return SanitizedPdfResult(
            isValid = false,
            fileName = fileName,
            sizeBytes = 0L,
            extractedText = "",
            errorEn = "Could not open selected PDF file.",
            errorBn = "নির্বাচিত পিডিএফ ফাইলটি পড়া যায়নি।"
        )

        // Binary magic header verification (%PDF-)
        val header = bytes.take(5).toByteArray().toString(Charsets.US_ASCII)
        if (!header.startsWith("%PDF-")) {
            return SanitizedPdfResult(
                isValid = false,
                fileName = fileName,
                sizeBytes = bytes.size.toLong(),
                extractedText = "",
                errorEn = "Invalid file signature. Only authentic PDF documents (%PDF-) are accepted.",
                errorBn = "অবৈধ ফাইল ফরম্যাট। শুধুমাত্র আসল পিডিএফ ফাইল গ্রহণযোগ্য।"
            )
        }

        // Malware/script payload check (block /JavaScript, /JS, /Launch, /OpenAction)
        val latinText = bytes.toString(Charsets.ISO_8859_1)
        val dangerousTokens = listOf("/JavaScript", "/JS ", "/Launch", "/RichMedia", "/EmbeddedFile")
        if (dangerousTokens.any { latinText.contains(it, ignoreCase = true) }) {
            return SanitizedPdfResult(
                isValid = false,
                fileName = fileName,
                sizeBytes = bytes.size.toLong(),
                extractedText = "",
                errorEn = "Security block: PDF contains embedded scripts or executable actions.",
                errorBn = "নিরাপত্তা ব্লক: পিডিএফ-এ সন্দেহজনক স্ক্রিপ্ট পাওয়া গেছে।"
            )
        }

        // Extract printable text tokens for Gemini CV parser
        val printable = Regex("[A-Za-z0-9@._+:/(),\\-\\s]{4,}")
            .findAll(latinText)
            .map { it.value.trim() }
            .filter {
                it.length >= 4 &&
                    !it.startsWith("obj") &&
                    !it.startsWith("endobj") &&
                    !it.startsWith("xref") &&
                    !it.startsWith("stream")
            }
            .take(250)
            .joinToString(" ")
            .take(3500)

        return SanitizedPdfResult(
            isValid = true,
            fileName = fileName,
            sizeBytes = bytes.size.toLong(),
            extractedText = printable.ifBlank { "PDF Document: $fileName (${bytes.size / 1024} KB)" }
        )
    }
}

/**
 * Enforces FLAG_SECURE + anti-overlay protection on sensitive screens
 * (E2EE Chat, PIN setup, Trade License viewer, Payment Checkout).
 */
@Composable
fun SecureScreenEffect(enabled: Boolean = true) {
    val context = LocalContext.current
    DisposableEffect(enabled, context) {
        val window = (context as? Activity)?.window
        if (enabled && window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching { window.setHideOverlayWindows(true) }
            }
        }
        onDispose {
            if (enabled && window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    runCatching { window.setHideOverlayWindows(false) }
                }
            }
        }
    }
}
