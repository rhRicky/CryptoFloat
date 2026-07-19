package com.cryptof.ricky.service

import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.view.*
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.view.Gravity
import android.widget.ScrollView
import androidx.core.app.NotificationCompat
import com.cryptof.ricky.security.CryptoEngine

class FloatingBallService : Service() {

    companion object {
        private const val TAG = "FloatingBall"
        private const val BALL_SIZE_DP = 56
        private const val CHANNEL_ID = "floating_ball_channel"
        private const val NOTIFICATION_ID = 2
        var isRunning = false
            private set
    }

    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null
    private var params: WindowManager.LayoutParams? = null
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        createFloatingBall()
        Log.d(TAG, "FloatingBall started")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        try {
            floatingView?.let { windowManager.removeView(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Error removing floating view", e)
        }
        Log.d(TAG, "FloatingBall stopped")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "CryptoFloat Floating Ball",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Floating ball service notification"
                setShowBadge(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle("CryptoFloat")
        .setContentText("单击悬浮球打开加密面板")
        .setSmallIcon(android.R.drawable.ic_lock_lock)
        .setOngoing(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    private fun createLockBitmap(size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6366F1")
            style = Paint.Style.FILL
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, bgPaint)

        val cx = size / 2f
        val bodyTop = size * 0.48f
        val bodyH = size * 0.28f
        val bodyW = size * 0.36f
        val bodyR = size * 0.04f

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val bodyLeft = cx - bodyW / 2
        val bodyRight = cx + bodyW / 2
        val bodyBottom = bodyTop + bodyH
        canvas.drawRoundRect(bodyLeft, bodyTop, bodyRight, bodyBottom, bodyR, bodyR, bodyPaint)

        val shacklePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = size * 0.055f
            strokeCap = Paint.Cap.ROUND
        }
        val shackleR = size * 0.15f
        val shackleRect = android.graphics.RectF(
            cx - shackleR, bodyTop - shackleR * 1.2f,
            cx + shackleR, bodyTop + shackleR * 0.4f
        )
        canvas.drawArc(shackleRect, 180f, 180f, false, shacklePaint)

        val khPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6366F1")
            style = Paint.Style.FILL
        }
        val khCx = cx
        val khCy = bodyTop + bodyH * 0.38f
        val khR = size * 0.04f
        canvas.drawCircle(khCx, khCy, khR, khPaint)

        val khStem = android.graphics.Path().apply {
            moveTo(khCx - khR * 0.6f, khCy + khR)
            lineTo(khCx + khR * 0.6f, khCy + khR)
            lineTo(khCx + khR * 0.3f, khCy + khR * 2.8f)
            lineTo(khCx - khR * 0.3f, khCy + khR * 2.8f)
            close()
        }
        canvas.drawPath(khStem, khPaint)

        return bitmap
    }

    private fun createFloatingBall() {
        val density = resources.displayMetrics.density
        val ballSizePx = (BALL_SIZE_DP * density).toInt()

        val ivBall = ImageView(this).apply {
            setImageBitmap(createLockBitmap(ballSizePx))
            elevation = 8 * density
            alpha = 0.75f
        }

        val p = WindowManager.LayoutParams(
            ballSizePx, ballSizePx,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 10
            y = 400
        }
        params = p

        ivBall.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = p.x
                    initialY = p.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isDragging = false
                    ivBall.alpha = 0.5f
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - initialTouchX
                    val dy = event.rawY - initialTouchY
                    if (Math.abs(dx) > 5 || Math.abs(dy) > 5) {
                        isDragging = true
                    }
                    p.x = initialX + dx.toInt()
                    p.y = initialY + dy.toInt()
                    try { windowManager.updateViewLayout(ivBall, p) } catch (_: Exception) {}
                    true
                }
                MotionEvent.ACTION_UP -> {
                    ivBall.alpha = 0.75f
                    if (!isDragging) {
                        showEncryptDialog()
                    } else {
                        snapToEdge(ivBall, p)
                    }
                    true
                }
                else -> false
            }
        }

        floatingView = ivBall
        windowManager.addView(ivBall, p)
    }

    private fun showEncryptDialog() {
        val density = resources.displayMetrics.density

        val dp16 = (16 * density).toInt()
        val dp20 = (20 * density).toInt()
        val dp12 = (12 * density).toInt()

        val isDark = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES
        val bgColor = if (isDark) Color.parseColor("#1F2937") else Color.WHITE
        val textColor = if (isDark) Color.WHITE else Color.BLACK
        val hintColor = if (isDark) Color.parseColor("#9CA3AF") else Color.GRAY
        val inputBg = if (isDark) Color.parseColor("#374151") else Color.parseColor("#F3F4F6")

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp20, dp16, dp20, dp16)
            setBackgroundColor(bgColor)
        }

        val title = TextView(this).apply {
            text = "CryptoFloat"
            setTextColor(Color.parseColor("#6366F1"))
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp12)
        }

        val etInput = EditText(this).apply {
            hint = "输入要加密/解密的文本..."
            minLines = 3
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp12, dp12, dp12, dp12)
            setTextSize(14f)
            setTextColor(textColor)
            setHintTextColor(hintColor)
            setBackgroundColor(inputBg)
        }

        val etPassword = EditText(this).apply {
            hint = "密码 (默认: default)"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            setPadding(dp12, dp12, dp12, dp12)
            setTextSize(14f)
            setTextColor(textColor)
            setHintTextColor(hintColor)
            setBackgroundColor(inputBg)
        }

        val tvResult = TextView(this).apply {
            text = "结果将显示在这里（点击可复制）"
            setTextColor(hintColor)
            textSize = 13f
            setPadding(dp12, dp12, dp12, dp12)
            setOnClickListener {
                val text = this.text.toString()
                if (text.isNotBlank() && !text.startsWith("结果")) {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("result", text))
                    Toast.makeText(this@FloatingBallService, "已复制到剪贴板", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp12, 0, 0)
        }

        fun makeBtn(label: String, color: Int, action: () -> Unit): TextView {
            return TextView(this).apply {
                text = label
                setTextColor(Color.WHITE)
                textSize = 15f
                val padH = (20 * density).toInt()
                val padV = (10 * density).toInt()
                setPadding(padH, padV, padH, padV)
                background = GradientDrawable().apply {
                    setColor(color)
                    cornerRadius = 10 * density
                }
                setOnClickListener { action() }
            }
        }

        btnRow.addView(makeBtn("加密", Color.parseColor("#6366F1")) {
            val text = etInput.text.toString()
            val password = etPassword.text.toString().ifBlank { "default" }
            if (text.isBlank()) {
                Toast.makeText(this, "请输入文本", Toast.LENGTH_SHORT).show()
                return@makeBtn
            }
            try {
                val result = CryptoEngine.encrypt(text, password)
                tvResult.text = result
                tvResult.setTextColor(Color.parseColor("#6366F1"))
            } catch (e: Exception) {
                tvResult.text = "加密失败: ${e.message}"
                tvResult.setTextColor(Color.RED)
            }
        })

        btnRow.addView(makeBtn("解密", Color.parseColor("#10B981")) {
            val text = etInput.text.toString()
            val password = etPassword.text.toString().ifBlank { "default" }
            if (text.isBlank()) {
                Toast.makeText(this, "请输入文本", Toast.LENGTH_SHORT).show()
                return@makeBtn
            }
            try {
                val result = CryptoEngine.decrypt(text, password)
                tvResult.text = result
                tvResult.setTextColor(Color.parseColor("#10B981"))
            } catch (e: Exception) {
                tvResult.text = "解密失败: ${e.message}"
                tvResult.setTextColor(Color.RED)
            }
        })

        btnRow.addView(makeBtn("复制", Color.parseColor("#8B5CF6")) {
            val text = tvResult.text.toString()
            if (text.isNotBlank() && !text.startsWith("结果")) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("result", text))
                Toast.makeText(this, "已复制", Toast.LENGTH_SHORT).show()
            }
        })

        container.addView(title)
        container.addView(etInput)
        container.addView(etPassword)
        container.addView(tvResult)
        container.addView(btnRow)

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(bgColor)
            addView(container)
        }

        try {
            val dialogTheme = if (isDark) android.R.style.Theme_Material_Dialog else android.R.style.Theme_Material_Light_Dialog
            val dialog = AlertDialog.Builder(this, dialogTheme)
                .setView(scrollView)
                .setPositiveButton("关闭", null)
                .create()

            dialog.window?.setType(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
            )
            dialog.show()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show dialog", e)
            Toast.makeText(this, "无法显示面板: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun snapToEdge(ballView: View, p: WindowManager.LayoutParams) {
        val screenWidth = resources.displayMetrics.widthPixels
        val halfScreen = screenWidth / 2
        val density = resources.displayMetrics.density
        val ballSizePx = (BALL_SIZE_DP * density).toInt()
        val targetX = if (p.x + ballSizePx / 2 < halfScreen) 10 else screenWidth - ballSizePx - 10

        val animator = android.animation.ValueAnimator.ofFloat(p.x.toFloat(), targetX.toFloat())
        animator.duration = 200
        animator.addUpdateListener { anim ->
            p.x = (anim.animatedValue as Float).toInt()
            try { windowManager.updateViewLayout(ballView, p) } catch (_: Exception) {}
        }
        animator.start()
    }
}
