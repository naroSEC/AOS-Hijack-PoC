package com.taskhijack.poc

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

/**
 * 대상 앱의 포그라운드 진입을 패키지명으로 확인하고 점검용 배너를 표시한다.
 * 화면 내용이나 입력값은 조회하지 않는다.
 */
class OverlayAccessibilityService : AccessibilityService() {

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!OVERLAY_ENABLED || event == null ||
            (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
                event.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED)
        ) return

        val foregroundPackage = event.packageName?.toString().orEmpty()
        if (foregroundPackage == TARGET_PACKAGE) {
            showOverlay()
        } else if (foregroundPackage.isNotEmpty() && foregroundPackage != packageName) {
            hideOverlay()
        }
    }

    override fun onInterrupt() = hideOverlay()

    override fun onDestroy() {
        hideOverlay()
        super.onDestroy()
    }

    private fun showOverlay() {
        if (overlayView != null || !Settings.canDrawOverlays(this)) return

        val view = LayoutInflater.from(this).inflate(R.layout.overlay_poc, null)
        view.background = HazardBorderDrawable(this)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            (320 * resources.displayMetrics.density).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        try {
            windowManager.addView(view, params)
            overlayView = view
        } catch (_: WindowManager.BadTokenException) {
            // 권한 상태가 변경되었거나 대상 앱이 오버레이를 차단한 경우 표시하지 않는다.
        } catch (_: SecurityException) {
            // 오버레이 권한이 직전에 취소된 경우 표시하지 않는다.
        }
    }

    private fun hideOverlay() {
        val view = overlayView ?: return
        try {
            windowManager.removeView(view)
        } catch (_: IllegalArgumentException) {
            // 이미 시스템에서 제거된 경우.
        } finally {
            overlayView = null
        }
    }

    companion object {
        const val OVERLAY_ENABLED = true

        // 점검 대상 앱의 실제 패키지명으로 변경한다.
        private const val TARGET_PACKAGE = "com.amore.aritaumgalaxy"
    }
}
