package com.callmate.prototype

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.callmate.prototype.config.AppConfig
import com.callmate.prototype.permissions.PermissionPreflight
import com.callmate.prototype.session.SessionController
import com.callmate.prototype.session.StartListeningResult
import com.callmate.prototype.storage.CallMateStore

class MainActivity : AppCompatActivity() {
    private lateinit var statusView: TextView
    private lateinit var permissionView: TextView
    private lateinit var sessionController: SessionController
    private lateinit var config: AppConfig

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        renderPermissions()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        config = AppConfig(this)
        sessionController = SessionController(this)
        setContentView(buildContent())
        renderPermissions()
    }

    override fun onResume() {
        super.onResume()
        renderPermissions()
    }

    private fun buildContent(): View {
        statusView = TextView(this).apply {
            textSize = 18f
            text = "未开始旁听"
        }
        permissionView = TextView(this).apply {
            textSize = 15f
        }

        val onboarding = TextView(this).apply {
            textSize = 15f
            text = """
                CallMate 只在你主动开启后通过麦克风旁听环境音。请打开微信通话免提并保持手机附近声音清楚。

                通话记录、转写、摘要和待办默认保存在本机。音频或文本可能被临时发送至云端 ASR/AI 服务处理；CallMate 后端不保存通话内容。

                CallMate 不代替你说话、不克隆声音、不自动回复，也不直接捕获微信内部音频。
            """.trimIndent()
        }

        val requestPermissions = Button(this).apply {
            text = "检查并申请权限"
            setOnClickListener { requestPermissions() }
        }
        val backendInput = EditText(this).apply {
            hint = "后端地址，例如 http://192.168.1.8:8080"
            setText(config.settings().backendBaseUrl)
            setSingleLine(true)
        }
        val saveBackendButton = Button(this).apply {
            text = "保存后端地址"
            setOnClickListener {
                config.updateBackendBaseUrl(backendInput.text.toString())
                statusView.text = "后端地址已保存：${config.settings().backendBaseUrl}"
            }
        }
        val overlayButton = Button(this).apply {
            text = "打开悬浮窗权限"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        }
        val startButton = Button(this).apply {
            text = "开始旁听"
            setOnClickListener {
                when (val result = sessionController.startListening()) {
                    is StartListeningResult.Started -> statusView.text = "正在旁听：${result.session.id.take(8)}"
                    is StartListeningResult.Blocked -> statusView.text = "缺少权限：${result.missingPermissions.joinToString("、")}"
                }
            }
        }
        val stopButton = Button(this).apply {
            text = "停止旁听"
            setOnClickListener {
                sessionController.stopListening()
                statusView.text = "已停止，若有转写内容会生成本地记录"
            }
        }
        val recordsButton = Button(this).apply {
            text = "打开最近本地记录"
            setOnClickListener {
                val latest = CallMateStore(this@MainActivity).latestSessionId()
                if (latest == null) {
                    statusView.text = "暂无本地记录"
                } else {
                    startActivity(Intent(this@MainActivity, PostCallRecordActivity::class.java).putExtra("session_id", latest))
                }
            }
        }
        val soundSwitch = Switch(this).apply {
            text = "P0 强提醒包含声音"
            isChecked = config.settings().soundReminderEnabled
            setOnCheckedChangeListener { _, checked ->
                config.updateReminderSound(checked)
            }
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 40)
            addView(statusView)
            addView(onboarding)
            addView(permissionView)
            addView(backendInput)
            addView(saveBackendButton)
            addView(requestPermissions)
            addView(overlayButton)
            addView(soundSwitch)
            addView(startButton)
            addView(stopButton)
            addView(recordsButton)
        }

        return ScrollView(this).apply { addView(content) }
    }

    private fun requestPermissions() {
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    private fun renderPermissions() {
        val result = PermissionPreflight(this).evaluate()
        permissionView.text = if (result.ready) {
            "权限已就绪"
        } else {
            "未就绪：${result.missingLabels.joinToString("、")}"
        }
    }
}
