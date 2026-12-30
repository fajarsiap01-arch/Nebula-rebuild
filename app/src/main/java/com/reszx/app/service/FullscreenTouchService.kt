package com.reszx.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.reszx.app.R
import com.reszx.app.core.DragEngine
import com.reszx.app.shizuku.ShizukuBridge

class FullscreenTouchService : Service() {
    private lateinit var wm: WindowManager
    private var overlay: View? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(4, buildNotif())
        attachOverlay()
    }

    private fun buildNotif(): Notification {
        val ch = NotificationChannel("reszx_fs", getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        return NotificationCompat.Builder(this, "reszx_fs")
            .setContentTitle("Reszx Fullscreen Touch")
            .setContentText("Observer fullscreen aktif")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()
    }

    private fun attachOverlay() {
        if (overlay != null) return
        val v = object : View(this) {
            override fun onTouchEvent(event: MotionEvent): Boolean {
                if (DragEngine.enabled && ShizukuBridge.hasPermission()) {
                    DragEngine.onTouchEvent(event)
                }
                return false
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0; y = 0
            alpha = 0.01f
        }
        wm.addView(v, params); overlay = v
    }

    private fun detachOverlay() {
        overlay?.let { runCatching { wm.removeView(it) } }
        overlay = null
    }

    override fun onDestroy() { detachOverlay(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}