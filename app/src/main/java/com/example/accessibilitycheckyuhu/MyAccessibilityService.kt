package com.example.accessibilitycheckyuhu
import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.util.Log

class MyAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED ||
            event?.eventType == AccessibilityEvent.TYPE_VIEW_FOCUSED && event.packageName != "com.example.accessibilitycheckyuhu") {
            val text = event.text?.joinToString(" ")
            val intent = Intent("com.example.accessibilitycheckyuhu.ACCESSIBILITY_EVENT")
            intent.putExtra("captured_text", text)
            intent.putExtra("package_name", event.packageName?.toString())
            sendBroadcast(intent)


            Log.d("AccessibilityTest", "Captured text: $text")
        }
    }

    override fun onInterrupt() {}
}
