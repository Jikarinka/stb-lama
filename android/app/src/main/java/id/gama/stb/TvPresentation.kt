package id.gama.stb

import android.app.ActivityOptions
import android.app.Presentation
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Display
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextClock
import android.widget.TextView

/** UI ala Google TV yang tampil di layar HDMI. */
class TvPresentation(private val host: Context, display: Display) : Presentation(host, display) {

    private lateinit var root: FrameLayout
    private var web: WebView? = null
    private val tiles = mutableListOf<View>()

    // Edit daftar ini untuk menambah shortcut web.
    private val webTiles = listOf(
        "YouTube" to "https://www.youtube.com/tv",
        "Twitch" to "https://www.twitch.tv",
        "Google" to "https://www.google.com"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        root = FrameLayout(context).apply { setBackgroundColor(BG) }
        setContentView(root)
        showHome()
    }

    fun showHome() {
        closeWeb()
        root.removeAllViews()
        tiles.clear()

        val col = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(64), dp(40), dp(64), dp(40))
        }
        val head = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        head.addView(TextView(context).apply {
            text = "Beranda"; textSize = 30f; setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD)
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        head.addView(TextClock(context).apply {
            format12Hour = "HH:mm"; format24Hour = "HH:mm"; textSize = 30f; setTextColor(Color.WHITE)
        })
        col.addView(head)

        val grid = GridLayout(context).apply { columnCount = 6; setPadding(0, dp(24), 0, 0) }

        for ((name, url) in webTiles) {
            addTile(grid, name, null) { openWeb(url) }
        }
        val pm = host.packageManager
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(main, 0)
            .filter { it.activityInfo.packageName != host.packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
            .forEach { ri ->
                addTile(grid, ri.loadLabel(pm).toString(), ri.loadIcon(pm)) {
                    launch(ri.activityInfo.packageName)
                }
            }

        col.addView(ScrollView(context).apply { addView(grid) })
        root.addView(col)
        root.post { tiles.firstOrNull()?.requestFocus() }
    }

    private fun addTile(grid: GridLayout, label: String, icon: Drawable?, onOpen: () -> Unit) {
        val bg = GradientDrawable().apply { cornerRadius = dp(16).toFloat(); setColor(TILE) }
        val v = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isFocusable = true
            background = bg
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setOnClickListener { onOpen() }
            setOnFocusChangeListener { view, focused ->
                bg.setColor(if (focused) TILE_FOCUS else TILE)
                view.animate().scaleX(if (focused) 1.1f else 1f).scaleY(if (focused) 1.1f else 1f).setDuration(120).start()
            }
        }
        if (icon != null) {
            v.addView(ImageView(context).apply { setImageDrawable(icon) },
                LinearLayout.LayoutParams(dp(64), dp(64)))
        } else {
            v.addView(TextView(context).apply {
                text = label.take(1); textSize = 36f; setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD); gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(dp(64), dp(64)))
        }
        v.addView(TextView(context).apply {
            text = label; textSize = 14f; setTextColor(Color.WHITE)
            maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END; gravity = Gravity.CENTER
        })
        val lp = GridLayout.LayoutParams().apply { width = dp(150); height = dp(130); setMargins(dp(8), dp(8), dp(8), dp(8)) }
        grid.addView(v, lp)
        tiles.add(v)
    }

    private fun launch(pkg: String) {
        val i = host.packageManager.getLaunchIntentForPackage(pkg) ?: return
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            // Coba buka di layar TV; banyak HP menolak, jadi ada fallback.
            val opts = ActivityOptions.makeBasic().setLaunchDisplayId(display.displayId)
            host.startActivity(i, opts.toBundle())
        } catch (e: Exception) {
            host.startActivity(i)
        }
    }

    private fun openWeb(url: String) {
        closeWeb()
        val w = WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            // UA smart TV agar YouTube memberi antarmuka TV. Bisa berubah sewaktu-waktu.
            settings.userAgentString = "Mozilla/5.0 (SMART-TV; Linux; Tizen 6.0) AppleWebKit/537.36 (KHTML, like Gecko) 76.0.3809.146/6.0 TV Safari/537.36"
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            isFocusable = true
            loadUrl(url)
        }
        web = w
        root.addView(w, FrameLayout.LayoutParams(-1, -1))
        w.requestFocus()
    }

    private fun closeWeb() {
        web?.let { root.removeView(it); it.destroy() }
        web = null
    }

    /** true jika ada yang ditutup. */
    fun back(): Boolean {
        if (web != null) { closeWeb(); tiles.firstOrNull()?.requestFocus(); return true }
        return false
    }

    fun dpad(key: String) {
        val w = web
        if (w != null) {
            val code = when (key) {
                "up" -> KeyEvent.KEYCODE_DPAD_UP; "down" -> KeyEvent.KEYCODE_DPAD_DOWN
                "left" -> KeyEvent.KEYCODE_DPAD_LEFT; "right" -> KeyEvent.KEYCODE_DPAD_RIGHT
                "ok" -> KeyEvent.KEYCODE_DPAD_CENTER; else -> return
            }
            w.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
            w.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
            return
        }
        val focused = window?.currentFocus
        if (focused == null) { tiles.firstOrNull()?.requestFocus(); return }
        if (key == "ok") { focused.performClick(); return }
        val dir = when (key) {
            "up" -> View.FOCUS_UP; "down" -> View.FOCUS_DOWN
            "left" -> View.FOCUS_LEFT; "right" -> View.FOCUS_RIGHT; else -> return
        }
        focused.focusSearch(dir)?.requestFocus()
    }

    private fun dp(v: Int) = (v * context.resources.displayMetrics.density).toInt()

    companion object {
        private val BG = Color.parseColor("#0B0F14")
        private val TILE = Color.parseColor("#1A222C")
        private val TILE_FOCUS = Color.parseColor("#2F6BFF")
    }
}
