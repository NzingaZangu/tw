package com.example.freezetouch

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView

class TouchRelayService : AccessibilityService() {
    private var overlay: ImageView? = null
    private var wm: WindowManager? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        handler.post(object : Runnable {
            override fun run() {
                updateOverlay()
                handler.postDelayed(this, 100)
            }
        })
    }

    private fun updateOverlay() {
        val frame = FrameStore.frozenFrame
        if (FrameStore.frozen && frame != null) {
            if (overlay == null) {
                overlay = ImageView(this).apply {
                    scaleType = ImageView.ScaleType.FIT_XY
                    setOnTouchListener { _, event ->
                        relay(event)
                        true
                    }
                }
                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply { gravity = Gravity.TOP or Gravity.START }
                wm?.addView(overlay, params)
            }
            if (overlay?.tag !== frame) {
                overlay?.setImageBitmap(frame)
                overlay?.tag = frame
            }
        } else if (overlay != null) {
            try { wm?.removeView(overlay) } catch (_: Exception) {}
            overlay = null
        }
    }

    private var downX = 0f
    private var downY = 0f
    private fun relay(e: MotionEvent) {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { downX = e.rawX; downY = e.rawY }
            MotionEvent.ACTION_UP -> {
                val path = Path().apply {
                    moveTo(downX, downY)
                    lineTo(e.rawX, e.rawY)
                }
                val duration = (e.eventTime - e.downTime).coerceAtLeast(80)
                val gesture = GestureDescription.Builder()
                    .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
                    .build()
                dispatchGesture(gesture, null, null)
            }
        }
    }

    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() {
        try { overlay?.let { wm?.removeView(it) } } catch (_: Exception) {}
        overlay = null
        super.onDestroy()
    }
}
