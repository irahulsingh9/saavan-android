package com.saavan.app

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject

class VirtualAssistantActivity : Activity() {

    private lateinit var chatContainer: LinearLayout
    private lateinit var inputField: EditText
    private lateinit var sendButton: Button
    private lateinit var scrollView: ScrollView
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply {
            text = "Saavan Virtual Assistant"
            textSize = 20f
            setPadding(0, 0, 0, 16)
        }
        root.addView(title)

        scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        chatContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(chatContainer)
        root.addView(scrollView)

        // Initial greeting
        addBotMessage("Hi! I'm Saavan's virtual assistant. Pick a topic below or send a message and I'll help right away.")

        // Topic pills
        val topicsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 8, 0, 8)
        }
        val topics = listOf("Account", "Payments", "Subscription", "Promo code", "Refund", "Plans", "Help", "Other")
        for (topic in topics) {
            val pill = Button(this).apply {
                text = topic
                textSize = 11f
                setPadding(12, 4, 12, 4)
                setOnClickListener { sendMessage(topic) }
            }
            topicsRow.addView(pill)
        }
        root.addView(topicsRow)

        // Input row
        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 8, 0, 0)
        }
        inputField = EditText(this).apply {
            hint = "Message..."
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        sendButton = Button(this).apply {
            text = "Send"
            setOnClickListener { sendMessage(inputField.text.toString()) }
        }
        inputRow.addView(inputField)
        inputRow.addView(sendButton)
        root.addView(inputRow)

        // Back button
        val backBtn = Button(this).apply {
            text = "Back"
            setOnClickListener { finish() }
        }
        root.addView(backBtn)

        setContentView(root)
    }

    private fun sendMessage(text: String) {
        if (text.isBlank()) return
        addUserMessage(text)
        inputField.setText("")

        Thread {
            try {
                val body = JSONObject().put("message", text)
                val json = session.post("/api/assistant/chat", body)
                val reply = json.optString("reply", "Sorry, I couldn't process that.")
                runOnUiThread { addBotMessage(reply) }
            } catch (e: Exception) {
                runOnUiThread { addBotMessage("Sorry, I'm having trouble connecting. Please try again.") }
            }
        }.start()
    }

    private fun addUserMessage(msg: String) {
        val tv = TextView(this).apply {
            text = "You: $msg"
            textSize = 14f
            setPadding(8, 8, 8, 8)
            setBackgroundColor(0xFF2A2A4A.toInt())
        }
        chatContainer.addView(tv)
        scrollToBottom()
    }

    private fun addBotMessage(msg: String) {
        val tv = TextView(this).apply {
            text = "Saavan: $msg"
            textSize = 14f
            setPadding(8, 8, 8, 8)
            setBackgroundColor(0xFF1A1A3A.toInt())
        }
        chatContainer.addView(tv)
        scrollToBottom()
    }

    private fun scrollToBottom() {
        scrollView.post { scrollView.fullScroll(ScrollView.FOCUS_DOWN) }
    }
}
