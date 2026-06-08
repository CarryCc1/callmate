package com.callmate.prototype.reminder

import com.callmate.prototype.model.ConversationEvent
import com.callmate.prototype.model.ConversationEventType
import com.callmate.prototype.model.EventPriority
import com.callmate.prototype.model.ReminderChannel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderEngineTest {
    private var now = 1_000L

    @Test
    fun p0EventUsesStrongChannels() {
        val engine = ReminderEngine(
            cooldownMs = 30_000L,
            soundEnabled = true,
            strongReminderEnabled = true,
            clockMs = { now }
        )

        val decision = engine.decide(event(EventPriority.P0))

        assertTrue(decision.channels.contains(ReminderChannel.Vibration))
        assertTrue(decision.channels.contains(ReminderChannel.FloatingWindow))
        assertTrue(decision.channels.contains(ReminderChannel.Notification))
        assertTrue(decision.channels.contains(ReminderChannel.Sound))
        assertFalse(decision.suppressed)
    }

    @Test
    fun duplicateEventIsSuppressedDuringCooldown() {
        val engine = ReminderEngine(
            cooldownMs = 30_000L,
            soundEnabled = true,
            strongReminderEnabled = true,
            clockMs = { now }
        )

        engine.decide(event(EventPriority.P0))
        now += 2_000L
        val second = engine.decide(event(EventPriority.P0))

        assertTrue(second.suppressed)
        assertEquals(listOf(ReminderChannel.RecordOnly), second.channels)
    }

    @Test
    fun p2EventIsRecordOnly() {
        val engine = ReminderEngine(
            cooldownMs = 30_000L,
            soundEnabled = true,
            strongReminderEnabled = true,
            clockMs = { now }
        )

        val decision = engine.decide(event(EventPriority.P2))

        assertEquals(listOf(ReminderChannel.RecordOnly), decision.channels)
    }

    private fun event(priority: EventPriority) = ConversationEvent(
        id = "event_1",
        sessionId = "session_1",
        type = ConversationEventType.QUESTION,
        priority = priority,
        summary = "对方正在提问",
        evidence = "你能不能确认一下？",
        timestampMs = now
    )
}
