package com.example.splitlauncher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class SplitService : AccessibilityService() {

    override fun onServiceConnected() { instance = this }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    /** Buka app atas, aktifkan split screen, lalu buka app bawah. */
    fun launchSplit(pkgTop: String, pkgBottom: String) {
        val h = Handler(Looper.getMainLooper())
        open(pkgTop, false)
        h.postDelayed({ performGlobalAction(GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN) }, 1500)
        h.postDelayed({ open(pkgBottom, true) }, 3000)
    }

    private fun open(pkg: String, adjacent: Boolean) {
        val i = packageManager.getLaunchIntentForPackage(pkg) ?: return
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (adjacent) i.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
        startActivity(i)
    }

    companion object {
        var instance: SplitService? = null
    }
}
