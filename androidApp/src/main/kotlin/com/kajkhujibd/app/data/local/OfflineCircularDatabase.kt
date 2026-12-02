package com.kajkhujibd.app.data.local

import android.content.Context
import android.util.Log
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

private const val TAG = "OfflineCircularDb"

@Entity(tableName = "saved_circulars")
data class SavedCircularEntity(
    @PrimaryKey val jobId: String,
    val titleEn: String,
    val titleBn: String,
    val companyNameEn: String,
    val companyNameBn: String,
    val sourceType: String,
    val category: String,
    val division: String,
    val district: String,
    val thanaArea: String,
    val workplaceType: String,
    val employmentType: String,
    val salaryMinBdt: Int,
    val salaryMaxBdt: Int,
    val currency: String,
    val salaryPeriod: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val circularReferenceNo: String,
    val officialPortalUrl: String,
    val deadlineEpochMs: Long,
    val savedAtEpochMs: Long
)

@Dao
interface SavedCircularDao {
    @Query("SELECT * FROM saved_circulars ORDER BY savedAtEpochMs DESC")
    fun observeAll(): Flow<List<SavedCircularEntity>>

    @Query("SELECT jobId FROM saved_circulars")
    fun observeSavedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SavedCircularEntity)

    @Query("DELETE FROM saved_circulars WHERE jobId = :jobId")
    suspend fun deleteById(jobId: String)
}

@Database(entities = [SavedCircularEntity::class], version = 1, exportSchema = false)
abstract class OfflineCircularDatabase : RoomDatabase() {
    abstract fun savedCircularDao(): SavedCircularDao

    companion object {
        @Volatile
        private var INSTANCE: OfflineCircularDatabase? = null

        fun getInstance(context: Context, passphraseBytes: ByteArray): OfflineCircularDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext, passphraseBytes).also {
                    INSTANCE = it
                }
            }
        }

        private fun buildDatabase(context: Context, passphraseBytes: ByteArray): OfflineCircularDatabase {
            val builder = Room.databaseBuilder(
                context,
                OfflineCircularDatabase::class.java,
                "kajkhuji_offline_encrypted.db"
            ).fallbackToDestructiveMigration(dropAllTables = true)

            runCatching {
                System.loadLibrary("sqlcipher")
                builder.openHelperFactory(SupportOpenHelperFactory(passphraseBytes))
            }.onFailure { err ->
                Log.w(TAG, "SQLCipher native lib unavailable in current ABI; falling back to Room SQLite", err)
            }
            return builder.build()
        }
    }
}
