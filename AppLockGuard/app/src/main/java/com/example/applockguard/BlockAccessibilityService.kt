package com.example.applockguard

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class BlockAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return

        // Non bloccare mai la nostra stessa app o la schermata di blocco
        if (packageName == this.packageName) return

        if (LockManager.isPackageBlocked(this, packageName)) {
            val intent = Intent(this, LockOverlayActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("blocked_package", packageName)
            }
            startActivity(intent)
        }
    }

    override fun onInterrupt() {
        // Nessuna azione necessaria
    }
}
