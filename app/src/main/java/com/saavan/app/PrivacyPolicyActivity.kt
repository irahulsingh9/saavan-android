package com.saavan.app

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class PrivacyPolicyActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply { text = "Privacy Policy"; textSize = 24f; setPadding(0, 0, 0, 16) }
        root.addView(title)

        val content = TextView(this).apply {
            text = "Saavan Music Privacy Policy\n\n" +
                "1. Data Collection: Saavan collects only your phone number for authentication. No personal data is shared with third parties.\n\n" +
                "2. Music Data: Your music files stay on your server. The app only streams them.\n\n" +
                "3. Listening History: Play counts are stored locally on your server for your statistics.\n\n" +
                "4. No Tracking: Saavan does not use analytics, ads, or tracking SDKs.\n\n" +
                "5. No Third-Party Login: Authentication uses phone OTP only. No Google, Facebook, or other third-party login.\n\n" +
                "6. Open Source: Saavan is MIT licensed. You can inspect the code.\n\n" +
                "7. Data Deletion: You can delete your account at any time from Profile → Delete Account.\n\n" +
                "Last updated: December 2026"
            textSize = 14f
        }
        val scroll = ScrollView(this)
        scroll.addView(content)
        root.addView(scroll)

        val backBtn = Button(this).apply { text = "Back"; setOnClickListener { finish() } }
        root.addView(backBtn)

        setContentView(root)
    }
}
