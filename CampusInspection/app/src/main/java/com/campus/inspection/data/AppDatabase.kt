package com.campus.inspection.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface InspectionDao {
    @Query("SELECT * FROM inspection_records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<InspectionRecord>>

    @Query("SELECT * FROM inspection_records WHERE id = :id")
    suspend fun findById(id: Long): InspectionRecord?

    @Insert
    suspend fun insert(record: InspectionRecord): Long

    @Delete
    suspend fun delete(record: InspectionRecord)
}

@Dao
interface TrackDao {
    @Query("SELECT * FROM track_records ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<TrackRecord>>

    @Query("SELECT * FROM track_records WHERE id = :id")
    suspend fun findById(id: Long): TrackRecord?

    @Insert
    suspend fun insert(record: TrackRecord): Long

    @Delete
    suspend fun delete(record: TrackRecord)
}

@Database(
    entities = [InspectionRecord::class, TrackRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun inspectionDao(): InspectionDao
    abstract fun trackDao(): TrackDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campus_inspection.db"
                ).build().also { instance = it }
            }
    }
}
