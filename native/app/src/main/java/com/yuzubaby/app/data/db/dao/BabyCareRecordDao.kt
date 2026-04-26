package com.yuzubaby.app.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BabyCareRecordDao {

    @Query("""
        SELECT * FROM baby_care_records
        WHERE startTime >= :startOfDay AND startTime < :endOfDay
        ORDER BY startTime DESC
    """)
    fun getRecordsByDayFlow(startOfDay: Long, endOfDay: Long): Flow<List<BabyCareRecordEntity>>

    @Query("""
        SELECT * FROM baby_care_records
        WHERE startTime >= :startOfDay AND startTime < :endOfDay
        ORDER BY startTime DESC
    """)
    suspend fun getRecordsByDay(startOfDay: Long, endOfDay: Long): List<BabyCareRecordEntity>

    @Query("""
        SELECT * FROM baby_care_records
        WHERE startTime >= :startOfMonth AND startTime < :endOfMonth
        ORDER BY startTime DESC
    """)
    suspend fun getRecordsByMonth(startOfMonth: Long, endOfMonth: Long): List<BabyCareRecordEntity>

    @Query("""
        SELECT * FROM baby_care_records
        WHERE startTime >= :startTime AND startTime < :endTime
        ORDER BY startTime ASC
    """)
    suspend fun getRecordsByTimeRange(startTime: Long, endTime: Long): List<BabyCareRecordEntity>
    @Query("SELECT * FROM baby_care_records WHERE id = :id")
    suspend fun getById(id: String): BabyCareRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: BabyCareRecordEntity)

    @Update
    suspend fun update(record: BabyCareRecordEntity)

    @Delete
    suspend fun delete(record: BabyCareRecordEntity)

    @Query("DELETE FROM baby_care_records")
    suspend fun deleteAll()

    @Query("SELECT * FROM baby_care_records ORDER BY startTime ASC")
    suspend fun getAllRecords(): List<BabyCareRecordEntity>
}
