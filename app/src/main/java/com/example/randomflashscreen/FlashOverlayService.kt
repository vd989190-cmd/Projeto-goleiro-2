package com.example.randomflashscreen

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import kotlin.random.Random

class FlashOverlayService : Service() {

    companion object {
        const val ACTION_START = "com.example.randomflashscreen.action.START"
        const val ACTION_STOP = "com.example.randomflashscreen.action.STOP"
        const val EXTRA_FLASH_DURATION_MS = "extra_flash_duration_ms"
        const val EXTRA_INTERVAL_MS = "extra_interval_ms"
        const val DEFAULT_FLASH_DURATION_MS = 250L
        const val DEFAULT_INTERVAL_MS = 1000L
    }

    private var windowManager: WindowManager? = null
    private var rootContainer: FrameLayout? = null
    private val cellViews = ArrayList<View>(6)
    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false

    private var flashDurationMs: Long = DEFAULT_FLASH_DURATION_MS
    private var intervalMs: Long = DEFAULT_INTERVAL_MS

    private val flashRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return

            hideAllCells()

            if (cellViews.isNotEmpty()) {
                val randomIndex = Random.nextInt(cellViews.size)
                val selectedCell = cellViews[randomIndex]
                selectedCell.setBackgroundColor(Color.GREEN)
                selectedCell.visibility = View.VISIBLE

                handler.postDelayed({
                    if (isRunning) {
                        selectedCell.visibility = View.GONE
                    }
                }, flashDurationMs.coerceAtLeast(50L))
            }

            handler.postDelayed(this, intervalMs.coerceAtLeast(100L))
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createGridOverlay()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopFlashing()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                flashDurationMs = intent?.getLongExtra(
                    EXTRA_FLASH_DURATION_MS,
                    flashDurationMs
                ) ?: flashDurationMs
                intervalMs = intent?.getLongExtra(
                    EXTRA_INTERVAL_MS,
                    intervalMs
                ) ?: intervalMs

                if (!isRunning) {
                    isRunning = true
                    handler.removeCallbacks(flashRunnable)
                    handler.post(flashRunnable)
                }
            }
        }
        return START_STICKY
    }

    private fun hideAllCells() {
        for (cell in cellViews) {
            cell.visibility = View.GONE
        }
    }

    private fun createGridOverlay() {
        if (rootContainer != null) return

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val container = FrameLayout(this)
        cellViews.clear()

        // Grade 2 linhas x 3 colunas = 6 quadrados
        for (i in 0 until 6) {
            val cell = View(this).apply {
                visibility = View.GONE
                setBackgroundColor(Color.GREEN)
            }
            cellViews.add(cell)
            container.addView(cell)
        }

        container.post {
            layoutCells(container)
        }

        container.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            layoutCells(v as FrameLayout)
        }

        windowManager?.addView(container, params)
        rootContainer = container
    }

    private fun layoutCells(container: FrameLayout) {
        val totalWidth = container.width
        val totalHeight = container.height
        if (totalWidth <= 0 || totalHeight <= 0 || cellViews.size < 6) return

        val cols = 3
        val rows = 2
        val cellWidth = totalWidth / cols
        val cellHeight = totalHeight / rows

        for (index in 0 until 6) {
            val row = index / cols
            val col = index % cols

            val left = col * cellWidth
            val top = row * cellHeight
            val right = if (col == cols - 1) totalWidth else (col + 1) * cellWidth
            val bottom = if (row == rows - 1) totalHeight else (row + 1) * cellHeight

            val cell = cellViews[index]
            val lp = FrameLayout.LayoutParams(right - left, bottom - top).apply {
                leftMargin = left
                topMargin = top
            }
            cell.layoutParams = lp
        }
    }

    private fun stopFlashing() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
        hideAllCells()
    }

    override fun onDestroy() {
        stopFlashing()
        rootContainer?.let { view ->
            try {
                windowManager?.removeView(view)
            } catch (_: Exception) {
            }
        }
        rootContainer = null
        cellViews.clear()
        super.onDestroy()
    }
}
