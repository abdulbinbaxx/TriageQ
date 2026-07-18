package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Determines the next chatbot response given the conversation history.
     */
    suspend fun getNextResponse(
        chatHistory: List<Pair<String, String>> // list of (sender, message)
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is missing or placeholder. Using fallback engine.")
            return@withContext getFallbackResponse(chatHistory)
        }

        try {
            val jsonRequest = JSONObject()
            val contentsArray = JSONArray()

            // Map chat history to Gemini's content format
            chatHistory.forEach { (sender, message) ->
                val role = if (sender == "USER") "user" else "model"
                val contentObj = JSONObject()
                contentObj.put("role", role)
                val partsArray = JSONArray()
                val partObj = JSONObject()
                partObj.put("text", message)
                partsArray.put(partObj)
                contentObj.put("parts", partsArray)
                contentsArray.put(contentObj)
            }

            jsonRequest.put("contents", contentsArray)

            // Setup clinical triage system instructions
            val systemInstruction = JSONObject()
            val sysPartsArray = JSONArray()
            val sysPartObj = JSONObject()
            sysPartObj.put("text", """
                You are TriageQ, a highly professional, compassionate clinical triage AI assistant for a university campus clinic.
                Your job is to ask targeted questions to understand the student's symptoms and general health.
                - Keep your responses short, professional, and clear (max 2-3 sentences).
                - Ask only one question at a time to keep the student engaged.
                - Be warm, reassuring, and clinical.
                - Do NOT offer definitive diagnoses; speak in terms of urgency assessments.
                - If the student describes a life-threatening symptom (like sudden chest pain, severe breathing difficulty, massive bleeding, sudden weakness/numbness), direct them immediately to call emergency or visit the ER.
            """.trimIndent())
            sysPartsArray.put(sysPartObj)
            systemInstruction.put("parts", sysPartsArray)
            jsonRequest.put("systemInstruction", systemInstruction)

            // Generation config
            val genConfig = JSONObject()
            genConfig.put("temperature", 0.5)
            jsonRequest.put("generationConfig", genConfig)

            val requestBody = jsonRequest.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "API call failed: Code ${response.code}, Body: $errBody")
                    return@withContext getFallbackResponse(chatHistory)
                }

                val responseBodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(responseBodyStr)
                val candidates = responseJson.getJSONArray("candidates")
                if (candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.getJSONObject("content")
                    val parts = contentObj.getJSONArray("parts")
                    if (parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).getString("text")
                    }
                }
                "I understand your symptoms. Could you tell me if you have any other associated symptoms or a history of this condition?"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calling Gemini API: ${e.message}", e)
            getFallbackResponse(chatHistory)
        }
    }

    /**
     * Determines Urgency and generates a Triage Summary once the intake is ready or completed.
     */
    suspend fun analyzeSymptomUrgency(
        chatHistory: List<Pair<String, String>>
    ): TriageAnalysis = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext performFallbackAnalysis(chatHistory)
        }

        try {
            val transcript = chatHistory.joinToString("\n") { (sender, msg) -> "$sender: $msg" }
            val prompt = """
                Analyze the following patient clinical intake transcript and categorize the urgency into one of: ROUTINE, MODERATE, URGENT.
                Also provide a concise, one-line clinical summary of their symptoms (max 15-20 words).
                
                Respond ONLY with a valid JSON object in the exact format:
                {
                  "urgency": "ROUTINE" or "MODERATE" or "URGENT",
                  "summary": "One-line clinical summary of the symptoms and triage priority."
                }
                
                Transcript:
                $transcript
            """.trimIndent()

            val jsonRequest = JSONObject()
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            jsonRequest.put("contents", contentsArray)

            val genConfig = JSONObject()
            genConfig.put("responseMimeType", "application/json")
            jsonRequest.put("generationConfig", genConfig)

            val requestBody = jsonRequest.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyStr = response.body?.string() ?: ""
                    val responseJson = JSONObject(bodyStr)
                    val candidates = responseJson.getJSONArray("candidates")
                    if (candidates.length() > 0) {
                        val text = candidates.getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                        
                        val resultJson = JSONObject(text)
                        val urgency = resultJson.getString("urgency").uppercase().trim()
                        val summary = resultJson.getString("summary").trim()
                        
                        val finalUrgency = if (urgency == "URGENT" || urgency == "MODERATE" || urgency == "ROUTINE") {
                            urgency
                        } else {
                            "MODERATE"
                        }
                        return@withContext TriageAnalysis(finalUrgency, summary)
                    }
                }
            }
            performFallbackAnalysis(chatHistory)
        } catch (e: Exception) {
            Log.e(TAG, "Error in symptom analysis: ${e.message}", e)
            performFallbackAnalysis(chatHistory)
        }
    }

    /**
     * Highly responsive fallback chat assistant based on university symptoms.
     */
    private fun getFallbackResponse(chatHistory: List<Pair<String, String>>): String {
        val userMessages = chatHistory.filter { it.first == "USER" }.map { it.second.lowercase() }
        if (userMessages.isEmpty()) {
            return "Hello! I'm the TriageQ assistant. To help the clinical team prepare for you, could you describe your main symptom today?"
        }

        val lastMessage = userMessages.last()

        return when {
            lastMessage.contains("chest pain") || lastMessage.contains("breathing") || lastMessage.contains("shortness of breath") || lastMessage.contains("choking") -> {
                "Chest tightness or difficulty breathing can be a medical emergency. Please call campus security/EMS immediately or report straight to the ER. If this is manageable, tell me how long it's been happening."
            }
            lastMessage.contains("pain") && (lastMessage.contains("abdomen") || lastMessage.contains("stomach") || lastMessage.contains("belly")) -> {
                "Abdominal pain can indicate appendicitis or other acute concerns. On a scale of 1 to 10, how intense is that pain right now? Also, are you experiencing any nausea or fever?"
            }
            lastMessage.contains("headache") || lastMessage.contains("migraine") -> {
                "I understand how debilitating migraines are. Are you experiencing light sensitivity, nausea, or any vision changes right now?"
            }
            lastMessage.contains("fever") || lastMessage.contains("cough") || lastMessage.contains("throat") || lastMessage.contains("cold") || lastMessage.contains("flu") -> {
                "Fever and respiratory symptoms are common on campus. Have you tested positive for COVID-19 or influenza recently, and are you able to keep fluids down?"
            }
            lastMessage.contains("cut") || lastMessage.contains("bleed") || lastMessage.contains("wound") || lastMessage.contains("injury") -> {
                "Wound management is vital to prevent infection. Is the bleeding controlled, and did the injury occur during an activity or class?"
            }
            else -> {
                "Thank you for sharing that. Could you describe how long you have been feeling this way, and if you have any other associated symptoms?"
            }
        }
    }

    /**
     * Performs fallback symptom analysis based on keyword scanning.
     */
    private fun performFallbackAnalysis(chatHistory: List<Pair<String, String>>): TriageAnalysis {
        val combinedText = chatHistory.filter { it.first == "USER" }.joinToString(" ") { it.second.lowercase() }

        return when {
            // High Urgency Indicators
            combinedText.contains("chest pain") || 
            combinedText.contains("breathing") || 
            combinedText.contains("shortness of breath") || 
            combinedText.contains("heart") || 
            combinedText.contains("unconscious") || 
            combinedText.contains("head injury") ||
            (combinedText.contains("pain") && (combinedText.contains("10") || combinedText.contains("9") || combinedText.contains("8")) && (combinedText.contains("abdomen") || combinedText.contains("stomach"))) -> {
                TriageAnalysis(
                    "URGENT",
                    "Severe symptoms reported, including severe abdominal/chest discomfort or respiratory distress. High clinical priority."
                )
            }
            // Moderate Urgency Indicators
            combinedText.contains("migraine") || 
            combinedText.contains("fever") || 
            combinedText.contains("vomiting") || 
            combinedText.contains("cut") || 
            combinedText.contains("bleed") || 
            combinedText.contains("pain") || 
            combinedText.contains("injury") || 
            combinedText.contains("sprain") -> {
                TriageAnalysis(
                    "MODERATE",
                    "Moderate symptoms reported, including headache, laceration, or active pain. Recommended standard screening."
                )
            }
            // Routine / Low Urgency fallback
            else -> {
                TriageAnalysis(
                    "ROUTINE",
                    "Routine cold, flu, mild sore throat, or standard check-up requested. Normal queue placement."
                )
            }
        }
    }

    data class TriageAnalysis(
        val urgency: String,
        val summary: String
    )
}
