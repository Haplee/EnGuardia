package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val rawText: String,
    val skeletonText: String,
    val score: Int,
    val riskLevelName: String,
    val headlineEs: String,
    val explanationEs: String,
    val recommendationEs: String,
    val categoriesSummary: String,
    val anomalyCount: Int,
    val createdAtMillis: Long
)
