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
import kotlin.random.Random

class FlashOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false

    private val flashColors = listOf(
        Color.WHITE,
        Color.YELLOW,
        Color.CYAN,
        Color.GREEN,
        Color.MAGENTA,
        Color.RED
    )

    private val flashRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return

            val view = overlayView
            if (view != null) {
                view.setBackgroundColor(flashColors[Random.nextInt(flashColors.size)])
                view.visibility = View.VISIBLE

                handler.postDelayed({
                    if (isRunning) {
                        overlayView?.visibility = View.GONE
                    }
                }, 140L)
            }

            val nextDelay = Random.nextLong(700L, 2500L)
            handler.postDelayed(this, nextDelay)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createOverlayView()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            isRunning = true
            handler.post(flashRunnable)
        }
        return START_STICKY
    }

    private fun createOverlayView() {
        if (overlayView != null) return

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

        val view = View(this).apply {
            visibility = View.GONE
            setBackgroundColor(Color.WHITE)
        }

        windowManager?.addView(view, params)
        overlayView = view
    }

    override fun onDestroy() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
        overlayView?.let { view ->
            try {
                windowManager?.removeView(view)
            } catch (_: Exception) {
            }
        }
        overlayView = null
        super.onDestroy()
    }
}
