package com.yuzubaby.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yuzubaby.app.data.db.dao.BabyCareRecordDao
import com.yuzubaby.app.data.db.entity.BabyCareRecordEntity

@Database(
    entities = [BabyCareRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun babyCareRecordDao(): BabyCareRecordDao
}
