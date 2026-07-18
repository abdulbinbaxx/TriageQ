package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "triage_sessions")
data class TriageSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val studentName: String,
    val studentEmail: String,
    val symptoms: String,
    val urgency: String, // "ROUTINE", "MODERATE", "URGENT"
    val queueNumber: String, // e.g. "A-101", "A-102"
    val status: String, // "CHAT_IN_PROGRESS", "QUEUED", "COMPLETED", "CANCELLED"
    val waitTimeMinutes: Int,
    val aiSummary: String,
    val staffNotes: String,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)
