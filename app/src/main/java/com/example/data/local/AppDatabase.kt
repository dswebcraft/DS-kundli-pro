package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.Gender
import com.example.data.model.RelationshipTag
import com.example.data.model.SavedProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "saved_profiles")
data class SavedProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val gender: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val stateName: String = "Uttar Pradesh",
    val placeName: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffset: Double,
    val ayanamshaId: String,
    val createdAt: Long,
    val syncedToCloud: Boolean = false,
    val relationshipTag: String = "self",
    val notes: String = "",
    val feeStatus: String = "Pending",
    val feeAmount: String = "",
    val followUpDate: String = ""
) {
    fun toDomain() = SavedProfile(
        id = id,
        name = name,
        gender = Gender.entries.firstOrNull { it.id == gender } ?: Gender.MALE,
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute,
        stateName = stateName,
        placeName = placeName,
        latitude = latitude,
        longitude = longitude,
        timezoneOffset = timezoneOffset,
        ayanamshaId = ayanamshaId,
        createdAt = createdAt,
        syncedToCloud = syncedToCloud,
        relationshipTag = RelationshipTag.entries.firstOrNull { it.id == relationshipTag } ?: RelationshipTag.SELF,
        notes = notes,
        feeStatus = feeStatus,
        feeAmount = feeAmount,
        followUpDate = followUpDate
    )

    companion object {
        fun fromDomain(p: SavedProfile) = SavedProfileEntity(
            id = p.id,
            name = p.name,
            gender = p.gender.id,
            year = p.year,
            month = p.month,
            day = p.day,
            hour = p.hour,
            minute = p.minute,
            stateName = p.stateName,
            placeName = p.placeName,
            latitude = p.latitude,
            longitude = p.longitude,
            timezoneOffset = p.timezoneOffset,
            ayanamshaId = p.ayanamshaId,
            createdAt = p.createdAt,
            syncedToCloud = p.syncedToCloud,
            relationshipTag = p.relationshipTag.id,
            notes = p.notes,
            feeStatus = p.feeStatus,
            feeAmount = p.feeAmount,
            followUpDate = p.followUpDate
        )
    }
}

@Dao
interface SavedProfileDao {
    @Query("SELECT * FROM saved_profiles ORDER BY createdAt DESC")
    fun getAllProfiles(): Flow<List<SavedProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SavedProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<SavedProfileEntity>)

    @Query("DELETE FROM saved_profiles WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE saved_profiles SET syncedToCloud = :synced WHERE id = :id")
    suspend fun markSynced(id: String, synced: Boolean)

    @Query("UPDATE saved_profiles SET notes = :notes WHERE id = :id")
    suspend fun updateNotes(id: String, notes: String)

    @Query("UPDATE saved_profiles SET notes = :notes, feeStatus = :feeStatus, feeAmount = :feeAmount, followUpDate = :followUpDate WHERE id = :id")
    suspend fun updateClientLog(id: String, notes: String, feeStatus: String, feeAmount: String, followUpDate: String)
}

@Database(entities = [SavedProfileEntity::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedProfileDao(): SavedProfileDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_profiles ADD COLUMN stateName TEXT NOT NULL DEFAULT 'Uttar Pradesh'")
                db.execSQL("ALTER TABLE saved_profiles ADD COLUMN relationshipTag TEXT NOT NULL DEFAULT 'self'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_profiles ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_profiles ADD COLUMN feeStatus TEXT NOT NULL DEFAULT 'Pending'")
                db.execSQL("ALTER TABLE saved_profiles ADD COLUMN feeAmount TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE saved_profiles ADD COLUMN followUpDate TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ds_kundli_pro.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class ProfileRepository(private val dao: SavedProfileDao) {
    val profiles: Flow<List<SavedProfile>> = dao.getAllProfiles().map { list -> list.map { it.toDomain() } }

    suspend fun save(profile: SavedProfile) {
        dao.insertProfile(SavedProfileEntity.fromDomain(profile))
    }

    suspend fun saveAll(list: List<SavedProfile>) {
        dao.insertAll(list.map { SavedProfileEntity.fromDomain(it) })
    }

    suspend fun delete(id: String) {
        dao.deleteById(id)
    }

    suspend fun markSynced(id: String, synced: Boolean) {
        dao.markSynced(id, synced)
    }

    suspend fun updateNotes(id: String, notes: String) {
        dao.updateNotes(id, notes)
    }

    suspend fun updateClientLog(id: String, notes: String, feeStatus: String, feeAmount: String, followUpDate: String) {
        dao.updateClientLog(id, notes, feeStatus, feeAmount, followUpDate)
    }
}
