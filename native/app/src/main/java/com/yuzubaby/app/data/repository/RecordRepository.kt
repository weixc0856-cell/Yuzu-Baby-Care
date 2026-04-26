package com.yuzubaby.app.data.repository

import com.yuzubaby.app.data.db.dao.BabyCareRecordDao
import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordRepository @Inject constructor(
    private val dao: BabyCareRecordDao
) {
    fun getRecordsByDayFlow(startOfDay: Long, endOfDay: Long): Flow<List<BabyCareRecordEntity>> =
        dao.getRecordsByDayFlow(startOfDay, endOfDay)

    suspend fun getRecordsByDay(startOfDay: Long, endOfDay: Long): List<BabyCareRecordEntity> =
        dao.getRecordsByDay(startOfDay, endOfDay)

    suspend fun getRecordsByMonth(startOfMonth: Long, endOfMonth: Long): List<BabyCareRecordEntity> =
        dao.getRecordsByMonth(startOfMonth, endOfMonth)

    suspend fun getRecordsByTimeRange(startTime: Long, endTime: Long): List<BabyCareRecordEntity> =
        dao.getRecordsByTimeRange(startTime, endTime)

    suspend fun getById(id: String): BabyCareRecordEntity? =
        dao.getById(id)

    suspend fun insert(record: BabyCareRecordEntity) =
        dao.insert(record)

    suspend fun update(record: BabyCareRecordEntity) =
        dao.update(record)

    suspend fun delete(record: BabyCareRecordEntity) =
        dao.delete(record)

    suspend fun deleteAll() =
        dao.deleteAll()

    suspend fun getAllRecords(): List<BabyCareRecordEntity> =
        dao.getAllRecords()
}
