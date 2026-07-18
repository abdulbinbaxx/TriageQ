package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ChatMessage
import com.example.data.model.TriageSession
import kotlinx.coroutines.flow.Flow

@Dao
interface TriageDao {
    @Query("SELECT * FROM triage_sessions ORDER BY createdAt DESC")
    fun getAllSessionsFlow(): Flow<List<TriageSession>>

    @Query("SELECT * FROM triage_sessions WHERE status = 'QUEUED' ORDER BY " +
           "CASE urgency WHEN 'URGENT' THEN 1 WHEN 'MODERATE' THEN 2 ELSE 3 END, createdAt ASC")
    fun getQueuedSessionsFlow(): Flow<List<TriageSession>>

    @Query("SELECT * FROM triage_sessions WHERE status IN ('COMPLETED', 'CANCELLED') ORDER BY completedAt DESC")
    fun getSessionLogFlow(): Flow<List<TriageSession>>

    @Query("SELECT * FROM triage_sessions WHERE id = :id")
    suspend fun getSessionById(id: Int): TriageSession?

    @Query("SELECT * FROM triage_sessions WHERE id = :id")
    fun getSessionByIdFlow(id: Int): Flow<TriageSession?>

    @Query("SELECT * FROM triage_sessions WHERE studentId = :studentId AND status != 'COMPLETED' AND status != 'CANCELLED' LIMIT 1")
    suspend fun getActiveSessionForStudent(studentId: String): TriageSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: TriageSession): Long

    @Update
    suspend fun updateSession(session: TriageSession)

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getChatMessagesFlow(sessionId: Int): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)
}
