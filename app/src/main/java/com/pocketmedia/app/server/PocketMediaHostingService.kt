package com.pocketmedia.app.server

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.pocketmedia.app.ComposeMainActivity
import com.pocketmedia.app.R
import com.pocketmedia.app.database.dao.ServerDao
import com.pocketmedia.app.database.entity.ServerEntity
import com.pocketmedia.app.publichost.CloudflaredNativeController
import com.pocketmedia.app.server.mediaserver.MediaServerEngine
import com.pocketmedia.app.server.reverseproxy.ReverseProxyEngine
import com.pocketmedia.app.server.websiteserver.WebsiteServerEngine
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class PocketMediaHostingService : Service() {

    @Inject lateinit var mediaServerEngine: MediaServerEngine
    @Inject lateinit var websiteServerEngine: WebsiteServerEngine
    @Inject lateinit var reverseProxyEngine: ReverseProxyEngine
    @Inject lateinit var quickTunnelController: CloudflaredNativeController
    @Inject lateinit var serverDao: ServerDao

    private val scope = CoroutineScope(Dispatchers.IO)

    companion object {
        const val CHANNEL_ID = "pocketmedia_hosting_channel"
        const val NOTIF_ID = 8787
        const val ACTION_START_ALL = "ACTION_START_ALL"
        const val ACTION_STOP_ALL = "ACTION_STOP_ALL"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_ALL -> startHosting()
            ACTION_STOP_ALL -> stopHosting()
            else -> startHosting()
        }
        return START_STICKY
    }

    private fun startHosting() {
        val notification = createNotification("PocketMedia Server Active", "Hosting local media & website on port 8787")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, notification)
        }

        val hostedSitesDir = File(filesDir, "hosted_websites/default")
        if (!hostedSitesDir.exists()) hostedSitesDir.mkdirs()

        mediaServerEngine.startServer(8080, applicationContext) { null }
        websiteServerEngine.startServer(8081, hostedSitesDir)
        reverseProxyEngine.startProxy(8787, 8080, 8081)

        scope.launch {
            val now = System.currentTimeMillis()
            serverDao.insertOrUpdate(ServerEntity(serverName = "Media Server", serverType = "MEDIA", port = 8080, runningState = "RUNNING", updatedAt = now))
            serverDao.insertOrUpdate(ServerEntity(serverName = "Website Server", serverType = "WEBSITE", port = 8081, runningState = "RUNNING", updatedAt = now))
            serverDao.insertOrUpdate(ServerEntity(serverName = "Reverse Proxy", serverType = "PROXY", port = 8787, runningState = "RUNNING", updatedAt = now))
        }
    }

    private fun stopHosting() {
        mediaServerEngine.stopServer()
        websiteServerEngine.stopServer()
        reverseProxyEngine.stopProxy()
        quickTunnelController.stopQuickTunnel()

        scope.launch {
            val now = System.currentTimeMillis()
            serverDao.updateRunningState("MEDIA", "STOPPED", now)
            serverDao.updateRunningState("WEBSITE", "STOPPED", now)
            serverDao.updateRunningState("PROXY", "STOPPED", now)
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotification(title: String, content: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, ComposeMainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PocketMedia Hosting Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
