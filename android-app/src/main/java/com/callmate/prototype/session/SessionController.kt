package com.callmate.prototype.session

import android.content.Context
import android.content.Intent
import com.callmate.prototype.ListeningForegroundService
import com.callmate.prototype.model.ListeningSession
import com.callmate.prototype.model.SessionState
import com.callmate.prototype.permissions.PermissionPreflight
import com.callmate.prototype.storage.CallMateStore
import java.util.UUID

class SessionController(
    private val context: Context,
    private val store: CallMateStore = CallMateStore(context),
    private val permissionPreflight: PermissionPreflight = PermissionPreflight(context),
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    fun startListening(): StartListeningResult {
        val preflight = permissionPreflight.evaluate()
        if (!preflight.ready) {
            return StartListeningResult.Blocked(preflight.missingLabels)
        }

        val session = ListeningSession(
            id = UUID.randomUUID().toString(),
            startedAtEpochMs = clockMs(),
            state = SessionState.Starting
        )
        store.upsertSession(session)
        val intent = Intent(context, ListeningForegroundService::class.java)
            .putExtra(ListeningForegroundService.EXTRA_SESSION_ID, session.id)
        context.startForegroundService(intent)
        return StartListeningResult.Started(session)
    }

    fun stopListening() {
        val intent = Intent(context, ListeningForegroundService::class.java)
            .setAction(ListeningForegroundService.ACTION_STOP)
        context.startService(intent)
    }
}

sealed class StartListeningResult {
    data class Started(val session: ListeningSession) : StartListeningResult()
    data class Blocked(val missingPermissions: List<String>) : StartListeningResult()
}
