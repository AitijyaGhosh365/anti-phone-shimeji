package com.example.myapplication.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.IBinder
import android.os.PowerManager
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.example.myapplication.overlay.CatOverlayView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class OverlayService : Service() {

    companion object {
        /** Seconds between spawning a new cat. Adjustable from the UI. */
        @Volatile var tInterval: Long = 5L

        @Volatile var liveCatCount: Int = 0
            private set
        @Volatile var isRunning: Boolean = false
            private set
        @Volatile var activeOverlay: CatOverlayView? = null
            private set
    }

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: CatOverlayView
    private lateinit var layoutParams: WindowManager.LayoutParams
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val maxCount = 30
    private var currentCount = 1
    private var screenOffTime: Long? = null
    private var countJob: Job? = null

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> onScreenOff()
                Intent.ACTION_SCREEN_ON -> onScreenOn()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val count = intent?.getIntExtra("circle_count", 1) ?: 1
        currentCount = count.coerceIn(1, 20)
        if (::overlayView.isInitialized) overlayView.setCatCount(currentCount)
        liveCatCount = currentCount
        return START_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        startForegroundWithNotification()

        registerReceiver(screenReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        })

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        overlayView = CatOverlayView(this, currentCount)
        activeOverlay = overlayView

        // Set up wake-on-tap callback
        overlayView.onScreenTapped = { onWakeTap() }

        layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        windowManager.addView(overlayView, layoutParams)

        // Animation loop — 60fps
        scope.launch {
            while (isActive) { overlayView.update(); delay(16L) }
        }

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (pm.isInteractive) startIncreasing() else screenOffTime = System.currentTimeMillis()
    }

    private fun onScreenOff() {
        screenOffTime = System.currentTimeMillis()
        countJob?.cancel()
        countJob = null
    }

    private var wakeTimeoutJob: Job? = null

    private fun onScreenOn() {
        val offTime = screenOffTime
        if (offTime == null) {
            // No prior screen-off — just resume normally (e.g., first start)
            startIncreasing()
            return
        }

        val secondsOff = (System.currentTimeMillis() - offTime) / 1000L
        val intervalsOff = secondsOff / tInterval
        currentCount = (currentCount - intervalsOff.toInt()).coerceAtLeast(1)
        overlayView.setCatCount(currentCount)
        liveCatCount = currentCount
        screenOffTime = null

        // Put all cats to sleep and wait for a tap to wake them
        overlayView.sleepAllCats()
        setOverlayTouchable(true)

        // Fallback: auto-wake after 3 seconds if touch doesn't fire
        wakeTimeoutJob?.cancel()
        wakeTimeoutJob = scope.launch {
            delay(3000L)
            onWakeTap()
        }
    }

    /** Called when the user taps the screen while cats are sleeping */
    private fun onWakeTap() {
        wakeTimeoutJob?.cancel()
        wakeTimeoutJob = null
        if (!overlayView.isAwaitingWake()) return // already awake
        overlayView.wakeAllCats()
        setOverlayTouchable(false)
        startIncreasing()
    }

    private fun setOverlayTouchable(touchable: Boolean) {
        if (!::layoutParams.isInitialized) return
        if (touchable) {
            layoutParams.flags = layoutParams.flags and
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
        } else {
            layoutParams.flags = layoutParams.flags or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        }
        windowManager.updateViewLayout(overlayView, layoutParams)
    }

    private fun startIncreasing() {
        countJob?.cancel()
        countJob = scope.launch {
            while (isActive) {
                delay(tInterval * 1000L)
                currentCount = (currentCount + 1).coerceAtMost(maxCount)
                overlayView.setCatCount(currentCount)
                liveCatCount = currentCount
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        liveCatCount = 0
        activeOverlay = null
        scope.cancel()
        unregisterReceiver(screenReceiver)
        if (::overlayView.isInitialized) windowManager.removeView(overlayView)
    }

    private fun startForegroundWithNotification() {
        val channelId = "overlay_channel"
        val channel = NotificationChannel(channelId, "Shimeji Overlay", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        startForeground(
            1,
            NotificationCompat.Builder(this, channelId)
                .setContentTitle("Shimeji is watching")
                .setContentText("Screen time overlay is active")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build()
        )
    }
}
