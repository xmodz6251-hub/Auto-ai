package com.autoai.lite

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class AutoAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Overlay / screen event hook ready for market scan integration
    }

    override fun onInterrupt() {
        // Service interrupted
    }
}
