package com.callmate.prototype.reminder

import com.callmate.prototype.model.ConversationEvent
import com.callmate.prototype.model.EventPriority
import com.callmate.prototype.model.ReminderChannel
import com.callmate.prototype.model.ReminderDecision

class ReminderEngine(
    private val cooldownMs: Long,
    private val soundEnabled: Boolean,
    private val strongReminderEnabled: Boolean,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val recentReminders = mutableMapOf<String, Long>()

    fun decide(event: ConversationEvent): ReminderDecision {
        val key = "${event.type}:${event.evidence.trim().take(40)}"
        val now = clockMs()
        val last = recentReminders[key]
        val duplicate = last != null && now - last < cooldownMs
        if (duplicate) {
            return ReminderDecision(
                eventId = event.id,
                priority = event.priority,
                channels = listOf(ReminderChannel.RecordOnly),
                reason = "重复事件处于冷却期",
                suppressed = true
            )
        }

        val channels = when (event.priority) {
            EventPriority.P0 -> {
                val base = mutableListOf(
                    ReminderChannel.Vibration,
                    ReminderChannel.FloatingWindow,
                    ReminderChannel.Notification
                )
                if (soundEnabled && strongReminderEnabled) base.add(ReminderChannel.Sound)
                base
            }
            EventPriority.P1 -> listOf(ReminderChannel.Vibration, ReminderChannel.FloatingWindow)
            EventPriority.P2 -> listOf(ReminderChannel.RecordOnly)
        }

        if (event.priority != EventPriority.P2) {
            recentReminders[key] = now
        }

        return ReminderDecision(
            eventId = event.id,
            priority = event.priority,
            channels = channels,
            reason = event.summary
        )
    }
}
