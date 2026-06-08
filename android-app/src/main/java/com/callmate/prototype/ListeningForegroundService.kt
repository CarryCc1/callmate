package com.callmate.prototype

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioRecord
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.callmate.prototype.audio.AudioChunker
import com.callmate.prototype.config.AppConfig
import com.callmate.prototype.model.ListeningSession
import com.callmate.prototype.model.SessionState
import com.callmate.prototype.network.AiAdapterClient
import com.callmate.prototype.network.AiAdapterException
import com.callmate.prototype.reminder.ReminderEngine
import com.callmate.prototype.reminder.ReminderExecutor
import com.callmate.prototype.storage.CallMateStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class ListeningForegroundService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var store: CallMateStore
    private lateinit var config: AppConfig
    private var sessionId: String? = null
    private var captureJob: Job? = null
    private var recorder: AudioRecord? = null

    override fun onCreate() {
        super.onCreate()
        store = CallMateStore(this)
        config = AppConfig(this)
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopCurrentSession()
            return START_NOT_STICKY
        }

        val id = intent?.getStringExtra(EXTRA_SESSION_ID) ?: UUID.randomUUID().toString()
        sessionId = id
        startForeground(NOTIFICATION_ID, notification("CallMate 正在旁听", "请保持微信通话免提外放"))
        markState(SessionState.Active)
        startCaptureLoop(id)
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopCurrentSession()
        scope.cancel()
        super.onDestroy()
    }

    private fun startCaptureLoop(id: String) {
        if (captureJob?.isActive == true) return
        val settings = config.settings()
        val client = AiAdapterClient(settings.backendBaseUrl)
        val reminderEngine = ReminderEngine(
            cooldownMs = settings.reminderCooldownMs,
            soundEnabled = settings.soundReminderEnabled,
            strongReminderEnabled = settings.strongReminderEnabled
        )
        val reminderExecutor = ReminderExecutor(this)
        val chunker = AudioChunker()
        captureJob = scope.launch {
            runCatching {
                recorder = chunker.createRecorder()
                recorder?.startRecording()
                while (isActive) {
                    val chunk = recorder?.let { chunker.readChunk(it) } ?: continue
                    val segment = try {
                        client.transcribe(id, chunk)
                    } catch (e: AiAdapterException) {
                        markState(SessionState.Degraded, e.message)
                        null
                    }
                    if (segment != null && segment.text.isNotBlank()) {
                        store.saveTranscript(segment)
                        val events = try {
                            client.detectEvents(segment)
                        } catch (e: AiAdapterException) {
                            markState(SessionState.Degraded, e.message)
                            emptyList()
                        }
                        events.forEach { event ->
                            store.saveEvent(event)
                            val decision = reminderEngine.decide(event)
                            store.saveReminder(decision)
                            reminderExecutor.execute(decision)
                        }
                    }
                }
            }.onFailure { error ->
                markState(SessionState.Degraded, error.message)
            }
        }
    }

    private fun stopCurrentSession() {
        val id = sessionId
        captureJob?.cancel()
        captureJob = null
        runCatching {
            recorder?.stop()
            recorder?.release()
        }
        recorder = null
        if (id == null) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }
        markState(SessionState.Stopping)
        scope.launch {
            postProcess(id)
            markState(SessionState.Stopped, ended = true)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private suspend fun postProcess(id: String) {
        val transcript = store.transcriptSegments(id)
        if (transcript.isEmpty()) return
        val settings = config.settings()
        val client = AiAdapterClient(settings.backendBaseUrl)
        runCatching {
            val summary = client.summarize(id, transcript, store.events(id))
            store.saveSummary(summary)
        }.onFailure { error ->
            markState(SessionState.Degraded, error.message)
        }
    }

    private fun markState(state: SessionState, reason: String? = null, ended: Boolean = false) {
        val id = sessionId ?: return
        store.upsertSession(
            ListeningSession(
                id = id,
                startedAtEpochMs = System.currentTimeMillis(),
                endedAtEpochMs = if (ended) System.currentTimeMillis() else null,
                state = state,
                degradedReason = reason
            )
        )
    }

    private fun notification(title: String, text: String) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_btn_speak_now)
        .setContentTitle(title)
        .setContentText(text)
        .setOngoing(true)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .build()

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "CallMate listening", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    companion object {
        const val EXTRA_SESSION_ID = "session_id"
        const val ACTION_STOP = "com.callmate.prototype.STOP_LISTENING"
        private const val CHANNEL_ID = "callmate_listening"
        private const val NOTIFICATION_ID = 1001
    }
}
