package com.yuzubaby.app.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "baby_care_records",
    indices = [
        Index("startTime"),
        Index("type")
    ]
)
data class BabyCareRecordEntity(
    @PrimaryKey val id: String,
    val type: String,
    val startTime: Long,
    val endTime: Long? = null,
    val note: String? = null,
    val amount: Double? = null,
    val diaperType: String? = null,
    val side: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
