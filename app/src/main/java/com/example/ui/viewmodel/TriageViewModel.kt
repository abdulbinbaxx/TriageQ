package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiService
import com.example.data.database.AppDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.TriageSession
import com.example.data.repository.TriageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed class Screen {
    object Splash : Screen()
    object Auth : Screen()
    object StudentChat : Screen()
    object StudentUrgency : Screen()
    object StudentLiveQueue : Screen()
    object StaffDashboard : Screen()
    object StaffSessionLog : Screen()
}

class TriageViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "TriageViewModel"
    private val repository: TriageRepository

    // Screen navigation
    var currentScreen by mutableStateOf<Screen>(Screen.Splash)
        private set

    // Auth state
    var currentUserType by mutableStateOf<String?>("STUDENT") // "STUDENT" or "STAFF"
    var loggedInEmail by mutableStateOf("")
    var loggedInName by mutableStateOf("")
    var loggedInStudentId by mutableStateOf("")

    // Active session for the logged-in student
    private val _activeSession = MutableStateFlow<TriageSession?>(null)
    val activeSession: StateFlow<TriageSession?> = _activeSession.asStateFlow()

    // Chat transcript for active student session
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Staff session management
    val queuedSessions: StateFlow<List<TriageSession>>
    val sessionLog: StateFlow<List<TriageSession>>

    // Selected session for staff expanded patient detail panel
    var selectedSessionForDetail by mutableStateOf<TriageSession?>(null)

    // Staff Log filter chip
    var sessionLogFilter by mutableStateOf("Today")

    // UI flags
    var isAILoading by mutableStateOf(false)
        private set

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TriageRepository(database.triageDao())

        queuedSessions = repository.queuedSessions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        sessionLog = repository.sessionLog.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed data if empty
        viewModelScope.launch {
            seedInitialDataIfEmpty()
        }
    }

    fun navigateTo(screen: Screen) {
        currentScreen = screen
    }

    /**
     * Seeds the Room database with highly realistic patient logs matching prompt details if empty.
     */
    private suspend fun seedInitialDataIfEmpty() {
        val currentQueue = repository.queuedSessions.first()
        val currentLogs = repository.sessionLog.first()

        if (currentQueue.isEmpty() && currentLogs.isEmpty()) {
            Log.d(TAG, "Database is empty. Seeding realistic clinical data...")

            // Seed active queued patients
            val activeSessions = listOf(
                TriageSession(
                    studentId = "882910",
                    studentName = "Jordan Alexander",
                    studentEmail = "jordan.a@university.edu",
                    symptoms = "Persistent sharp pain in the lower right abdomen for about 4 hours. Pain getting worse when coughing.",
                    urgency = "URGENT",
                    queueNumber = "A-102",
                    status = "QUEUED",
                    waitTimeMinutes = 15,
                    aiSummary = "High priority due to sharp localized abdominal pain. Potential appendicitis indicator. Check vitals immediately.",
                    staffNotes = "Awaiting formal nurse check-in. Student pain level reported as 7/10 with associated nausea.",
                    createdAt = System.currentTimeMillis() - 240000 // 4m ago
                ),
                TriageSession(
                    studentId = "884102",
                    studentName = "Casey L.",
                    studentEmail = "casey.l@university.edu",
                    symptoms = "Severe migraine with light sensitivity. Visual aura starting 1 hour ago. Pain level is 8/10.",
                    urgency = "MODERATE",
                    queueNumber = "B-205",
                    status = "QUEUED",
                    waitTimeMinutes = 25,
                    aiSummary = "Acute migraine flare-up with photophobia. Requires quiet, dimmed observation space. No speech slurring.",
                    staffNotes = "",
                    createdAt = System.currentTimeMillis() - 765000 // 12m ago
                ),
                TriageSession(
                    studentId = "881395",
                    studentName = "Alex M.",
                    studentEmail = "alex.m@university.edu",
                    symptoms = "Minor laceration on right index finger from food science culinary lab class. Controlled bleeding.",
                    urgency = "ROUTINE",
                    queueNumber = "C-312",
                    status = "QUEUED",
                    waitTimeMinutes = 35,
                    aiSummary = "Superficial laceration requiring standard irrigation and dressing. Tetanus immunization status needs check.",
                    staffNotes = "",
                    createdAt = System.currentTimeMillis() - 1680000 // 28m ago
                )
            )

            for (session in activeSessions) {
                val sessionId = repository.insertSession(session).toInt()
                // Seed chat histories
                val chats = when (session.studentName) {
                    "Jordan Alexander" -> listOf(
                        ChatMessage(sessionId = sessionId, sender = "AI", message = "Hello! I'm the TriageQ assistant. To help the clinical team prepare for you, could you describe your main symptom today?"),
                        ChatMessage(sessionId = sessionId, sender = "USER", message = "I have a persistent sharp pain in my lower right abdomen. It started 4 hours ago."),
                        ChatMessage(sessionId = sessionId, sender = "AI", message = "I understand. On a scale of 1 to 10, how intense is that pain right now? Also, are you experiencing any nausea or fever?"),
                        ChatMessage(sessionId = sessionId, sender = "USER", message = "It's around a 7/10. I feel nauseous but I don't think I have a fever.")
                    )
                    "Casey L." -> listOf(
                        ChatMessage(sessionId = sessionId, sender = "AI", message = "Hello! To help us prepare, what symptom are you experiencing?"),
                        ChatMessage(sessionId = sessionId, sender = "USER", message = "A severe headache with light sensitivity. It feels like a bad migraine."),
                        ChatMessage(sessionId = sessionId, sender = "AI", message = "Do you have any vision changes, aura, or nausea alongside this?"),
                        ChatMessage(sessionId = sessionId, sender = "USER", message = "Yes, light sensitivity is terrible, and I have a blurry aura.")
                    )
                    else -> listOf(
                        ChatMessage(sessionId = sessionId, sender = "AI", message = "Hello! Please describe your symptoms."),
                        ChatMessage(sessionId = sessionId, sender = "USER", message = "I cut my finger in culinary class. It was bleeding but I have pressure on it.")
                    )
                }
                for (chat in chats) {
                    repository.insertChatMessage(chat)
                }
            }

            // Seed completed session logs (reverse chronological)
            val completedSessions = listOf(
                TriageSession(
                    studentId = "889312",
                    studentName = "Alex Rivera",
                    studentEmail = "alex.r@university.edu",
                    symptoms = "Sudden difficulty swallowing, hives, and lip swelling after consuming peanut butter.",
                    urgency = "URGENT",
                    queueNumber = "A-101",
                    status = "COMPLETED",
                    waitTimeMinutes = 2,
                    aiSummary = "Anaphylaxis concern. Immediate administration of Epinephrine recommended.",
                    staffNotes = "EpiPen administered. Student monitored for 4 hours. Symptoms completely resolved. Released with follow-up instructions.",
                    createdAt = System.currentTimeMillis() - 7200000, // 2h ago
                    completedAt = System.currentTimeMillis() - 3600000 // 1h ago
                ),
                TriageSession(
                    studentId = "887102",
                    studentName = "Jordan Smyth",
                    studentEmail = "jordan.s@university.edu",
                    symptoms = "Mild ankle twist while playing basketball. Swelling and minor bruising, can bear weight.",
                    urgency = "MODERATE",
                    queueNumber = "B-204",
                    status = "COMPLETED",
                    waitTimeMinutes = 18,
                    aiSummary = "Minor ankle sprain. Standard RICE protocol recommended. X-ray not strictly indicated.",
                    staffNotes = "Examined by Dr. Patel. Ankle wrap applied. Crutches provided for campus mobility support.",
                    createdAt = System.currentTimeMillis() - 14400000,
                    completedAt = System.currentTimeMillis() - 10800000
                ),
                TriageSession(
                    studentId = "883401",
                    studentName = "Elena Gil",
                    studentEmail = "elena.g@university.edu",
                    symptoms = "Sore throat and dry cough for 3 days. No fever, some congestion.",
                    urgency = "ROUTINE",
                    queueNumber = "C-311",
                    status = "COMPLETED",
                    waitTimeMinutes = 12,
                    aiSummary = "Upper respiratory infection symptoms. Routine screening indicated.",
                    staffNotes = "Strept throat test negative. Provided hydration guidelines and OTC cough lozenges.",
                    createdAt = System.currentTimeMillis() - 21600000,
                    completedAt = System.currentTimeMillis() - 18000000
                )
            )

            for (session in completedSessions) {
                repository.insertSession(session)
            }
        }
    }

    /**
     * Authenticates a user as student or staff.
     */
    fun performLogin(email: String, name: String, idNumber: String) {
        loggedInEmail = email.trim()
        loggedInName = name.trim().ifEmpty { email.split("@").firstOrNull()?.replaceFirstChar { it.uppercase() } ?: "Student" }
        loggedInStudentId = idNumber.trim()

        if (currentUserType == "STAFF") {
            navigateTo(Screen.StaffDashboard)
        } else {
            // Check for existing active session
            viewModelScope.launch {
                val active = repository.getActiveSessionForStudent(loggedInStudentId)
                if (active != null) {
                    _activeSession.value = active
                    observeActiveSessionChat(active.id)
                    if (active.status == "QUEUED") {
                        navigateTo(Screen.StudentLiveQueue)
                    } else {
                        navigateTo(Screen.StudentChat)
                    }
                } else {
                    // Create a fresh session
                    val freshSession = TriageSession(
                        studentId = loggedInStudentId,
                        studentName = loggedInName,
                        studentEmail = loggedInEmail,
                        symptoms = "",
                        urgency = "ROUTINE",
                        queueNumber = "TBD",
                        status = "CHAT_IN_PROGRESS",
                        waitTimeMinutes = 0,
                        aiSummary = "",
                        staffNotes = ""
                    )
                    val newId = repository.insertSession(freshSession).toInt()
                    val sessionWithId = freshSession.copy(id = newId)
                    _activeSession.value = sessionWithId
                    observeActiveSessionChat(newId)

                    // Add welcome message
                    val welcomeMsg = ChatMessage(
                        sessionId = newId,
                        sender = "AI",
                        message = "Hello $loggedInName! I'm the TriageQ assistant. To help the clinical team prepare for you, could you describe your main symptom today?"
                    )
                    repository.insertChatMessage(welcomeMsg)

                    navigateTo(Screen.StudentChat)
                }
            }
        }
    }

    private fun observeActiveSessionChat(sessionId: Int) {
        viewModelScope.launch {
            repository.getChatMessagesFlow(sessionId).collect { messages ->
                _chatMessages.value = messages
            }
        }
    }

    /**
     * Submits a user chat message and requests clinical triage feedback from Gemini.
     */
    fun sendStudentMessage(text: String) {
        val session = _activeSession.value ?: return
        if (text.trim().isEmpty()) return

        viewModelScope.launch {
            // 1. Save user message
            val userMsg = ChatMessage(sessionId = session.id, sender = "USER", message = text)
            repository.insertChatMessage(userMsg)

            // 2. Fetch all messages in active chat to construct conversational context
            val currentMessages = repository.getChatMessagesFlow(session.id).first()
            val history = currentMessages.map { it.sender to it.message }

            isAILoading = true

            // 3. Ask Gemini for next question/response
            val responseText = GeminiService.getNextResponse(history)

            // 4. Save AI response
            val aiMsg = ChatMessage(sessionId = session.id, sender = "AI", message = responseText)
            repository.insertChatMessage(aiMsg)

            isAILoading = false
        }
    }

    /**
     * Finalizes the AI Intake Chat and categorizes symptoms via Gemini.
     */
    fun completeSymptomIntake() {
        val session = _activeSession.value ?: return
        val currentMessages = _chatMessages.value
        if (currentMessages.isEmpty()) return

        isAILoading = true

        viewModelScope.launch {
            val history = currentMessages.map { it.sender to it.message }

            // 1. Analyze symptoms using AI
            val analysis = GeminiService.analyzeSymptomUrgency(history)

            // 2. Map symptoms text
            val userSymptoms = currentMessages
                .filter { it.sender == "USER" }
                .joinToString(" ") { it.message }
                .take(300)

            // 3. Assign random queue number (soft embossed display)
            val letter = when (analysis.urgency) {
                "URGENT" -> "A"
                "MODERATE" -> "B"
                else -> "C"
            }
            val num = (100..999).random()
            val queueNum = "$letter-$num"

            // Wait time guidelines
            val waitTime = when (analysis.urgency) {
                "URGENT" -> 15
                "MODERATE" -> 30
                else -> 45
            }

            // 4. Update session
            val updated = session.copy(
                symptoms = userSymptoms,
                urgency = analysis.urgency,
                queueNumber = queueNum,
                status = "QUEUED",
                waitTimeMinutes = waitTime,
                aiSummary = analysis.summary
            )

            repository.updateSession(updated)
            _activeSession.value = updated

            isAILoading = false
            navigateTo(Screen.StudentUrgency)
        }
    }

    /**
     * Cancels an active check-in session for student.
     */
    fun cancelStudentCheckIn() {
        val session = _activeSession.value ?: return
        viewModelScope.launch {
            val updated = session.copy(
                status = "CANCELLED",
                completedAt = System.currentTimeMillis()
            )
            repository.updateSession(updated)
            _activeSession.value = null
            _chatMessages.value = emptyList()
            navigateTo(Screen.Auth)
        }
    }

    /**
     * Clinic Staff actions
     */
    fun callNextPatient() {
        viewModelScope.launch {
            val queued = repository.queuedSessions.first()
            if (queued.isNotEmpty()) {
                // Call the highest priority patient (first one in the sorted list)
                val nextPatient = queued.first()
                selectedSessionForDetail = nextPatient
            }
        }
    }

    fun markPatientComplete(session: TriageSession, notes: String) {
        viewModelScope.launch {
            val updated = session.copy(
                status = "COMPLETED",
                staffNotes = notes,
                completedAt = System.currentTimeMillis()
            )
            repository.updateSession(updated)
            if (selectedSessionForDetail?.id == session.id) {
                selectedSessionForDetail = null
            }
        }
    }

    fun cancelPatientVisit(session: TriageSession) {
        viewModelScope.launch {
            val updated = session.copy(
                status = "CANCELLED",
                completedAt = System.currentTimeMillis()
            )
            repository.updateSession(updated)
            if (selectedSessionForDetail?.id == session.id) {
                selectedSessionForDetail = null
            }
        }
    }

    fun updateStaffNotes(session: TriageSession, notes: String) {
        viewModelScope.launch {
            val updated = session.copy(staffNotes = notes)
            repository.updateSession(updated)
            selectedSessionForDetail = updated
        }
    }

    fun performLogout() {
        loggedInEmail = ""
        loggedInName = ""
        loggedInStudentId = ""
        _activeSession.value = null
        _chatMessages.value = emptyList()
        selectedSessionForDetail = null
        navigateTo(Screen.Auth)
    }
}
