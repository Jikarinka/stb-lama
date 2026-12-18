package id.gama.stb

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class RemoteAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() { KeyBus.a11y = this }
    override fun onUnbind(intent: Intent?): Boolean { KeyBus.a11y = null; return super.onUnbind(intent) }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
