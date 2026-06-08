package com.callmate.prototype

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.callmate.prototype.storage.CallMateStore

class PostCallRecordActivity : AppCompatActivity() {
    private lateinit var store: CallMateStore
    private lateinit var sessionId: String
    private lateinit var contentView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = CallMateStore(this)
        sessionId = intent.getStringExtra("session_id").orEmpty()
        contentView = TextView(this).apply { textSize = 15f }
        val deleteButton = Button(this).apply {
            text = "删除这条本地记录"
            setOnClickListener {
                store.deleteSession(sessionId)
                contentView.text = "本地记录已删除。"
            }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 40)
            addView(contentView)
            addView(deleteButton)
        }
        setContentView(ScrollView(this).apply { addView(layout) })
        render()
    }

    private fun render() {
        contentView.text = if (sessionId.isBlank()) {
            "未找到记录。"
        } else {
            store.recordText(sessionId)
        }
    }
}
