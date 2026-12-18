package id.gama.stb

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

/** Menjaga server remote tetap hidup walau app lain sedang dibuka di TV. */
class StbService : Service() {
    private var server: RemoteServer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("stb", "STB", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "stb")
            .setContentTitle("STB aktif")
            .setContentText("Remote web berjalan di port 8080")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, n)
        }
        if (server == null) server = RemoteServer().also { it.start() }
        return START_STICKY
    }

    override fun onDestroy() { server?.stop(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
