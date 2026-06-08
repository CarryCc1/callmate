package com.callmate.prototype.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.callmate.prototype.model.ReminderChannel
import com.callmate.prototype.model.ReminderDecision

class ReminderExecutor(private val context: Context) {
    fun execute(decision: ReminderDecision) {
        if (decision.suppressed || decision.channels.contains(ReminderChannel.RecordOnly)) return
        ensureChannel()
        if (decision.channels.contains(ReminderChannel.Vibration)) vibrate(decision)
        if (decision.channels.contains(ReminderChannel.Notification)) notify(decision)
        if (decision.channels.contains(ReminderChannel.FloatingWindow)) {
            FloatingReminder.show(context, decision.reason)
        }
    }

    private fun vibrate(decision: ReminderDecision) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        } ?: return
        val duration = if (decision.priority.name == "P0") 900L else 250L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(duration)
        }
    }

    private fun notify(decision: ReminderDecision) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("CallMate 提醒你回到通话")
            .setContentText(decision.reason.take(80))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(decision.eventId.hashCode(), notification)
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(CHANNEL_ID, "CallMate reminders", NotificationManager.IMPORTANCE_HIGH)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "callmate_reminders"
    }
}
