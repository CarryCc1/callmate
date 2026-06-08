package com.callmate.prototype.reminder

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

object FloatingReminder {
    fun show(context: Context, message: String) {
        if (!Settings.canDrawOverlays(context)) return
        val windowManager = context.getSystemService(WindowManager::class.java) ?: return
        val view = TextView(context).apply {
            text = "需要注意：${message.take(60)}"
            textSize = 16f
            setPadding(28, 20, 28, 20)
            setBackgroundColor(0xEE0F766E.toInt())
            setTextColor(0xFFFFFFFF.toInt())
        }
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 120
        }
        windowManager.addView(view, params)
        view.postDelayed({
            runCatching { windowManager.removeView(view) }
        }, 8_000L)
    }
}
