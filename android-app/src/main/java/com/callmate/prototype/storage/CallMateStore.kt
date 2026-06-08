package com.callmate.prototype.storage

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.callmate.prototype.model.ConversationEvent
import com.callmate.prototype.model.EventPriority
import com.callmate.prototype.model.KeyMoment
import com.callmate.prototype.model.ListeningSession
import com.callmate.prototype.model.PostCallSummary
import com.callmate.prototype.model.ReminderDecision
import com.callmate.prototype.model.TodoItem
import com.callmate.prototype.model.TranscriptSegment
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CallMateStore(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {
    private val json = Json { encodeDefaults = true }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE sessions (
                id TEXT PRIMARY KEY,
                started_at INTEGER NOT NULL,
                ended_at INTEGER,
                state TEXT NOT NULL,
                degraded_reason TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE transcript_segments (
                id TEXT PRIMARY KEY,
                session_id TEXT NOT NULL,
                start_ms INTEGER NOT NULL,
                end_ms INTEGER NOT NULL,
                text TEXT NOT NULL,
                confidence REAL,
                payload_json TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE events (
                id TEXT PRIMARY KEY,
                session_id TEXT NOT NULL,
                type TEXT NOT NULL,
                priority TEXT NOT NULL,
                timestamp_ms INTEGER NOT NULL,
                summary TEXT NOT NULL,
                evidence TEXT NOT NULL,
                payload_json TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE reminders (
                event_id TEXT PRIMARY KEY,
                priority TEXT NOT NULL,
                suppressed INTEGER NOT NULL,
                reason TEXT NOT NULL,
                payload_json TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE summaries (
                session_id TEXT PRIMARY KEY,
                generated_at INTEGER NOT NULL,
                summary_text TEXT NOT NULL,
                payload_json TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE todos (
                id TEXT PRIMARY KEY,
                session_id TEXT NOT NULL,
                action_text TEXT NOT NULL,
                deadline_text TEXT,
                done INTEGER NOT NULL,
                payload_json TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE key_moments (
                id TEXT PRIMARY KEY,
                session_id TEXT NOT NULL,
                timestamp_ms INTEGER NOT NULL,
                event_type TEXT NOT NULL,
                summary TEXT NOT NULL,
                payload_json TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        error("No database migration path from $oldVersion to $newVersion")
    }

    fun upsertSession(session: ListeningSession) {
        writableDatabase.insertWithOnConflict("sessions", null, ContentValues().apply {
            put("id", session.id)
            put("started_at", session.startedAtEpochMs)
            put("ended_at", session.endedAtEpochMs)
            put("state", session.state.name)
            put("degraded_reason", session.degradedReason)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun saveTranscript(segment: TranscriptSegment) {
        writableDatabase.insertWithOnConflict("transcript_segments", null, ContentValues().apply {
            put("id", segment.id)
            put("session_id", segment.sessionId)
            put("start_ms", segment.startMs)
            put("end_ms", segment.endMs)
            put("text", segment.text)
            put("confidence", segment.confidence)
            put("payload_json", json.encodeToString(segment))
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun saveEvent(event: ConversationEvent) {
        writableDatabase.insertWithOnConflict("events", null, ContentValues().apply {
            put("id", event.id)
            put("session_id", event.sessionId)
            put("type", event.type.name)
            put("priority", event.priority.name)
            put("timestamp_ms", event.timestampMs)
            put("summary", event.summary)
            put("evidence", event.evidence)
            put("payload_json", json.encodeToString(event))
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun saveReminder(decision: ReminderDecision) {
        writableDatabase.insertWithOnConflict("reminders", null, ContentValues().apply {
            put("event_id", decision.eventId)
            put("priority", decision.priority.name)
            put("suppressed", if (decision.suppressed) 1 else 0)
            put("reason", decision.reason)
            put("payload_json", json.encodeToString(decision))
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun saveSummary(summary: PostCallSummary) {
        writableDatabase.beginTransaction()
        try {
            writableDatabase.insertWithOnConflict("summaries", null, ContentValues().apply {
                put("session_id", summary.sessionId)
                put("generated_at", summary.generatedAtEpochMs)
                put("summary_text", summary.summaryText)
                put("payload_json", json.encodeToString(summary))
            }, SQLiteDatabase.CONFLICT_REPLACE)
            summary.todos.forEach(::saveTodo)
            summary.keyMoments.forEach(::saveKeyMoment)
            writableDatabase.setTransactionSuccessful()
        } finally {
            writableDatabase.endTransaction()
        }
    }

    fun saveTodo(todo: TodoItem) {
        writableDatabase.insertWithOnConflict("todos", null, ContentValues().apply {
            put("id", todo.id)
            put("session_id", todo.sessionId)
            put("action_text", todo.actionText)
            put("deadline_text", todo.deadlineText)
            put("done", if (todo.done) 1 else 0)
            put("payload_json", json.encodeToString(todo))
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun saveKeyMoment(moment: KeyMoment) {
        writableDatabase.insertWithOnConflict("key_moments", null, ContentValues().apply {
            put("id", moment.id)
            put("session_id", moment.sessionId)
            put("timestamp_ms", moment.timestampMs)
            put("event_type", moment.eventType.name)
            put("summary", moment.summary)
            put("payload_json", json.encodeToString(moment))
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteSession(sessionId: String) {
        writableDatabase.beginTransaction()
        try {
            listOf(
                "transcript_segments",
                "events",
                "summaries",
                "todos",
                "key_moments"
            ).forEach { table ->
                writableDatabase.delete(table, "session_id = ?", arrayOf(sessionId))
            }
            writableDatabase.execSQL(
                "DELETE FROM reminders WHERE event_id NOT IN (SELECT id FROM events)"
            )
            writableDatabase.delete("sessions", "id = ?", arrayOf(sessionId))
            writableDatabase.setTransactionSuccessful()
        } finally {
            writableDatabase.endTransaction()
        }
    }

    fun transcriptSegments(sessionId: String): List<TranscriptSegment> = readableDatabase.rawQuery(
        "SELECT payload_json FROM transcript_segments WHERE session_id = ? ORDER BY start_ms ASC",
        arrayOf(sessionId)
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(json.decodeFromString<TranscriptSegment>(cursor.getString(0)))
            }
        }
    }

    fun events(sessionId: String): List<ConversationEvent> = readableDatabase.rawQuery(
        "SELECT payload_json FROM events WHERE session_id = ? ORDER BY timestamp_ms ASC",
        arrayOf(sessionId)
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(json.decodeFromString<ConversationEvent>(cursor.getString(0)))
            }
        }
    }

    fun latestSessionId(): String? = readableDatabase.rawQuery(
        "SELECT id FROM sessions ORDER BY started_at DESC LIMIT 1",
        emptyArray()
    ).use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }

    fun recordText(sessionId: String): String {
        val transcript = transcriptSegments(sessionId).joinToString("\n") { it.text }
        val summary = readableDatabase.rawQuery(
            "SELECT summary_text FROM summaries WHERE session_id = ?",
            arrayOf(sessionId)
        ).use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else "摘要尚未生成。"
        }
        val todos = readableDatabase.rawQuery(
            "SELECT action_text, deadline_text, done FROM todos WHERE session_id = ?",
            arrayOf(sessionId)
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    val deadline = cursor.getString(1)?.let { " 截止：$it" }.orEmpty()
                    add("- ${cursor.getString(0)}$deadline")
                }
            }
        }
        val moments = events(sessionId).joinToString("\n") {
            "- ${it.type.name}/${it.priority.name}: ${it.summary} (${it.timestampMs}ms)"
        }
        return """
            摘要
            $summary

            待办
            ${todos.ifEmpty { listOf("无待办。") }.joinToString("\n")}

            关键时间点
            ${if (moments.isBlank()) "无关键时间点。" else moments}

            转写
            ${if (transcript.isBlank()) "无转写内容。" else transcript}
        """.trimIndent()
    }

    companion object {
        private const val DB_NAME = "callmate_local.db"
        private const val DB_VERSION = 1
    }
}
