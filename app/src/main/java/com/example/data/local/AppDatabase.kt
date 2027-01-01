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
import com.example.data.model.Gender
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
    val placeName: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffset: Double,
    val ayanamshaId: String,
    val createdAt: Long,
    val syncedToCloud: Boolean = false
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
        placeName = placeName,
        latitude = latitude,
        longitude = longitude,
        timezoneOffset = timezoneOffset,
        ayanamshaId = ayanamshaId,
        createdAt = createdAt,
        syncedToCloud = syncedToCloud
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
            placeName = p.placeName,
            latitude = p.latitude,
            longitude = p.longitude,
            timezoneOffset = p.timezoneOffset,
            ayanamshaId = p.ayanamshaId,
            createdAt = p.createdAt,
            syncedToCloud = p.syncedToCloud
        )
    }
}

@Dao
interface SavedProfileDao {
    @Query("SELECT * FROM saved_profiles ORDER BY createdAt DESC")
    fun getAllProfiles(): Flow<List<SavedProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SavedProfileEntity)

    @Query("DELETE FROM saved_profiles WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE saved_profiles SET syncedToCloud = :synced WHERE id = :id")
    suspend fun markSynced(id: String, synced: Boolean)
}

@Database(entities = [SavedProfileEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedProfileDao(): SavedProfileDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ds_kundli_pro.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class ProfileRepository(private val dao: SavedProfileDao) {
    val profiles: Flow<List<SavedProfile>> = dao.getAllProfiles().map { list -> list.map { it.toDomain() } }

    suspend fun save(profile: SavedProfile) {
        dao.insertProfile(SavedProfileEntity.fromDomain(profile))
    }

    suspend fun delete(id: String) {
        dao.deleteById(id)
    }

    suspend fun markSynced(id: String, synced: Boolean) {
        dao.markSynced(id, synced)
    }
}
