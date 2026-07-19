package com.cryptof.ricky

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.ScrollView
import android.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.cryptof.ricky.security.CryptoEngine
import com.cryptof.ricky.service.FloatingBallService
import com.cryptof.ricky.service.ForegroundService

class MainActivity : AppCompatActivity() {

    private lateinit var statusContainer: LinearLayout
    private lateinit var btnFloatingBall: android.widget.Button

    companion object {
        const val PREFS_NAME = "crypto_float"
        const val KEY_SELECTED_TEXT = "selected_text"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusContainer = findViewById(R.id.statusContainer)
        btnFloatingBall = findViewById(R.id.btnFloatingBall)

        btnFloatingBall.setOnClickListener { toggleFloatingBall() }

        findViewById<android.widget.Button>(R.id.btnNotification).setOnClickListener { requestNotificationPermission() }
        findViewById<android.widget.Button>(R.id.btnOverlay).setOnClickListener { requestOverlayPermission() }

        ForegroundService.start(this)
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        statusContainer.removeAllViews()

        addStatus("前台服务", true)
        addStatus("通知权限", checkNotificationPermission())
        addStatus("悬浮窗权限", Settings.canDrawOverlays(this))

        val ballRunning = FloatingBallService.isRunning
        btnFloatingBall.text = if (ballRunning) "停止悬浮球" else "启动悬浮球"
        btnFloatingBall.setBackgroundColor(
            ContextCompat.getColor(this, if (ballRunning) R.color.red_500 else R.color.green_500)
        )
    }

    private fun addStatus(label: String, enabled: Boolean) {
        val dp8 = (8 * resources.displayMetrics.density).toInt()
        val dp24 = (24 * resources.displayMetrics.density).toInt()
        val dp12 = (12 * resources.displayMetrics.density).toInt()

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp12, dp12, dp12, dp12)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp8 }
        }

        val dot = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp24, dp24).apply { marginEnd = dp12 }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(ContextCompat.getColor(context, if (enabled) R.color.status_on else R.color.status_off))
            }
        }

        val statusText = TextView(this).apply {
            this.text = "$label：${if (enabled) "已就绪" else "未开启"}"
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 15f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val actionText = TextView(this).apply {
            text = if (enabled) "✓" else "去设置"
            setTextColor(ContextCompat.getColor(context, if (enabled) R.color.status_on else R.color.purple_500))
            textSize = 14f
            setPadding(dp12, 0, 0, 0)
        }

        row.addView(dot)
        row.addView(statusText)
        row.addView(actionText)
        statusContainer.addView(row)
    }

    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED
        } else true
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
        } else {
            Toast.makeText(this, "此版本无需通知权限", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestOverlayPermission() {
        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
    }

    private fun toggleFloatingBall() {
        if (FloatingBallService.isRunning) {
            stopService(Intent(this, FloatingBallService::class.java))
        } else {
            if (!Settings.canDrawOverlays(this)) {
                requestOverlayPermission()
                return
            }
            val intent = Intent(this, FloatingBallService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        }
        refreshStatus()
    }
}
