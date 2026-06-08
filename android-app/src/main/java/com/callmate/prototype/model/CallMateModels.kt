package com.callmate.prototype.model

import kotlinx.serialization.Serializable

@Serializable
enum class SessionState {
    Idle,
    Starting,
    Active,
    Degraded,
    Stopping,
    Stopped
}

@Serializable
data class ListeningSession(
    val id: String,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long? = null,
    val state: SessionState = SessionState.Idle,
    val degradedReason: String? = null
)

@Serializable
data class TranscriptSegment(
    val id: String,
    val sessionId: String,
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val confidence: Double? = null,
    val isFinal: Boolean = true
)

@Serializable
enum class ConversationEventType {
    QUESTION,
    TASK_REQUEST,
    CONFIRMATION_NEEDED,
    EMOTION_ESCALATION,
    ENDING_SIGNAL,
    IMPORTANT_FACT
}

@Serializable
enum class EventPriority {
    P0,
    P1,
    P2
}

@Serializable
data class ConversationEvent(
    val id: String,
    val sessionId: String,
    val type: ConversationEventType,
    val priority: EventPriority,
    val summary: String,
    val evidence: String,
    val timestampMs: Long,
    val deadlineText: String? = null
)

@Serializable
enum class ReminderChannel {
    FloatingWindow,
    Vibration,
    Notification,
    Sound,
    RecordOnly
}

@Serializable
data class ReminderDecision(
    val eventId: String,
    val priority: EventPriority,
    val channels: List<ReminderChannel>,
    val reason: String,
    val suppressed: Boolean = false
)

@Serializable
data class TodoItem(
    val id: String,
    val sessionId: String,
    val actionText: String,
    val deadlineText: String? = null,
    val sourceEventId: String? = null,
    val done: Boolean = false
)

@Serializable
data class KeyMoment(
    val id: String,
    val sessionId: String,
    val eventType: ConversationEventType,
    val summary: String,
    val evidence: String,
    val timestampMs: Long
)

@Serializable
data class PostCallSummary(
    val sessionId: String,
    val summaryText: String,
    val todos: List<TodoItem>,
    val keyMoments: List<KeyMoment>,
    val generatedAtEpochMs: Long
)

@Serializable
data class AppSettings(
    val backendBaseUrl: String,
    val cloudAsrEnabled: Boolean,
    val aiAnalysisEnabled: Boolean,
    val soundReminderEnabled: Boolean,
    val strongReminderEnabled: Boolean,
    val reminderCooldownMs: Long
)
