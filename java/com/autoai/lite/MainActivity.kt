package com.autoai.lite

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val overlayRequestCode = 1001
    private val projectionRequestCode = 1002
    private val voiceRequestCode = 1003
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 80, 48, 48)
        }

        statusText = TextView(this).apply {
            text = "Auto AI Lite Ready"
            textSize = 20f
        }

        val overlayBtn = Button(this).apply {
            text = "1. Enable Overlay"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivityForResult(intent, overlayRequestCode)
                } else {
                    statusText.text = "Overlay Enabled"
                }
            }
        }

        val projectionBtn = Button(this).apply {
            text = "2. Start Screen Projection"
            setOnClickListener {
                val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                startActivityForResult(manager.createScreenCaptureIntent(), projectionRequestCode)
            }
        }

        val voiceBtn = Button(this).apply {
            text = "3. Voice Scan Command"
            setOnClickListener {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Say scan market...")
                }
                try {
                    startActivityForResult(intent, voiceRequestCode)
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Voice input unavailable", Toast.LENGTH_SHORT).show()
                }
            }
        }

        layout.addView(statusText)
        layout.addView(overlayBtn)
        layout.addView(projectionBtn)
        layout.addView(voiceBtn)
        setContentView(layout)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            overlayRequestCode -> {
                statusText.text = if (Settings.canDrawOverlays(this)) "Overlay Enabled" else "Overlay Denied"
            }
            projectionRequestCode -> {
                if (resultCode == RESULT_OK && data != null) {
                    val serviceIntent = Intent(this, ScreenService::class.java).apply {
                        putExtra("resultCode", resultCode)
                        putExtra("data", data)
                    }
                    startForegroundService(serviceIntent)
                    statusText.text = "Screen Projection Active"
                }
            }
            voiceRequestCode -> {
                if (resultCode == RESULT_OK && data != null) {
                    val matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    val spoken = matches?.firstOrNull() ?: ""
                    statusText.text = "Command: $spoken"
                }
            }
        }
    }
}
