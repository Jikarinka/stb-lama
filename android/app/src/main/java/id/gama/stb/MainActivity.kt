package id.gama.stb

import android.app.Activity
import android.content.Intent
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.Space
import android.widget.TextView
import java.net.Inet4Address
import java.net.NetworkInterface

/** Layar HP = remote + status. Layar HDMI = UI STB (TvPresentation). */
class MainActivity : Activity() {

    private lateinit var dm: DisplayManager
    private var tv: TvPresentation? = null
    private lateinit var status: TextView

    private val listener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refreshTv()
        override fun onDisplayRemoved(displayId: Int) = refreshTv()
        override fun onDisplayChanged(displayId: Int) {}
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        startForegroundService(Intent(this, StbService::class.java))
        dm = getSystemService(DisplayManager::class.java)

        val pad = (24 * resources.displayMetrics.density).toInt()
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(pad, pad, pad, pad)
        }
        status = TextView(this).apply { textSize = 16f }
        col.addView(status)
        col.addView(TextView(this).apply {
            textSize = 14f
            text = "Remote web (dari HP lain):\nhttp://${localIp()}:8080/?pin=${KeyBus.pin}"
        })

        val pad3 = GridLayout(this).apply { columnCount = 3 }
        fun b(t: String, k: String) = Button(this).apply { text = t; setOnClickListener { KeyBus.send(k) } }
        fun gap() = Space(this)
        listOf(gap(), b("▲", "up"), gap(), b("◀", "left"), b("OK", "ok"), b("▶", "right"),
            gap(), b("▼", "down"), gap(), b("Back", "back"), gap(), b("Home", "home")).forEach { pad3.addView(it) }
        col.addView(pad3)

        col.addView(Button(this).apply {
            text = "Aktifkan Accessibility (agar Back menutup app lain)"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        setContentView(col)
    }

    override fun onResume() {
        super.onResume()
        dm.registerDisplayListener(listener, null)
        refreshTv()
    }

    override fun onDestroy() {
        dm.unregisterDisplayListener(listener)
        tv?.dismiss(); KeyBus.tv = null
        super.onDestroy()
    }

    private fun refreshTv() {
        val d = dm.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION).firstOrNull()
        if (d == null) {
            tv?.dismiss(); tv = null; KeyBus.tv = null
            status.text = "Layar HDMI tidak terdeteksi. Colok kabel USB-C/MHL ke HDMI."
        } else if (tv?.display?.displayId != d.displayId) {
            tv?.dismiss()
            tv = TvPresentation(this, d).also { it.show() }
            KeyBus.tv = tv
            status.text = "TV terhubung: ${d.name}"
        }
    }

    private fun localIp(): String = try {
        NetworkInterface.getNetworkInterfaces().toList().flatMap { it.inetAddresses.toList() }
            .firstOrNull { it is Inet4Address && it.isSiteLocalAddress }?.hostAddress ?: "?"
    } catch (e: Exception) { "?" }
}
