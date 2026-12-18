package id.gama.stb

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper

/** Penghubung: remote (web / tombol di HP) -> UI di TV. */
object KeyBus {
    @Volatile var tv: TvPresentation? = null
    @Volatile var a11y: RemoteAccessibilityService? = null
    /** PIN sederhana agar remote web di LAN tidak bisa dipakai sembarang orang. */
    val pin: String = (1000..9999).random().toString()

    private val main = Handler(Looper.getMainLooper())

    fun send(key: String) {
        main.post {
            val p = tv
            when (key) {
                "back" -> if (p == null || !p.back()) a11y?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
                "home" -> p?.showHome()
                else -> p?.dpad(key)
            }
        }
    }
}
