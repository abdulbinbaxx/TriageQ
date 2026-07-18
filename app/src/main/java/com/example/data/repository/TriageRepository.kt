package com.example.data.repository

import com.example.data.dao.TriageDao
import com.example.data.model.ChatMessage
import com.example.data.model.TriageSession
import kotlinx.coroutines.flow.Flow

class TriageRepository(private val triageDao: TriageDao) {

    val allSessions: Flow<List<TriageSession>> = triageDao.getAllSessionsFlow()
    val queuedSessions: Flow<List<TriageSession>> = triageDao.getQueuedSessionsFlow()
    val sessionLog: Flow<List<TriageSession>> = triageDao.getSessionLogFlow()

    fun getChatMessagesFlow(sessionId: Int): Flow<List<ChatMessage>> {
        return triageDao.getChatMessagesFlow(sessionId)
    }

    fun getSessionByIdFlow(id: Int): Flow<TriageSession?> {
        return triageDao.getSessionByIdFlow(id)
    }

    suspend fun getSessionById(id: Int): TriageSession? {
        return triageDao.getSessionById(id)
    }

    suspend fun getActiveSessionForStudent(studentId: String): TriageSession? {
        return triageDao.getActiveSessionForStudent(studentId)
    }

    suspend fun insertSession(session: TriageSession): Long {
        return triageDao.insertSession(session)
    }

    suspend fun updateSession(session: TriageSession) {
        triageDao.updateSession(session)
    }

    suspend fun insertChatMessage(message: ChatMessage) {
        triageDao.insertChatMessage(message)
    }
}
