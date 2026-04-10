package com.example.youtubeshorts

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class YouTubeBlockerService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastExitTime = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

        val pkg = event?.packageName?.toString() ?: return

        // 🔥 Shorts blocking logic
        if (pkg == "com.google.android.youtube") {

            val now = System.currentTimeMillis()

            // Prevent immediate re-trigger after exit
            if (now - lastExitTime < 1500) {
                return
            }

            if (isShortsScreen()) {
                handler.postDelayed({
                    performGlobalAction(GLOBAL_ACTION_BACK)
                    lastExitTime = System.currentTimeMillis()
                }, 250)

                return
            }
        }

        // 🔥 Ignore noisy/system events
        if (pkg == "com.android.systemui" || pkg == packageName) {
            return
        }
    }

    private fun isShortsScreen(): Boolean {

        val root = rootInActiveWindow ?: return false

        val reelProgress = root.findAccessibilityNodeInfosByViewId(
            "com.google.android.youtube:id/reel_progress_bar"
        )

        val reelTime = root.findAccessibilityNodeInfosByViewId(
            "com.google.android.youtube:id/reel_time_bar"
        )

        return reelProgress.isNotEmpty() || reelTime.isNotEmpty()
    }

    override fun onInterrupt() {}
}