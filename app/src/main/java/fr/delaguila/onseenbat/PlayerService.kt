package fr.delaguila.onseenbat

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.IBinder

class PlayerService : Service() {

    private var mp: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAndShutdown()
            return START_NOT_STICKY
        }
        // startForeground IMMEDIATEMENT : sinon crash si deja en lecture
        createChannel()
        startForeground(NOTIF_ID, buildNotification())
        if (!isPlaying) {
            try {
                val afd = assets.openFd("chant.mp3")
                mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    afd.use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                    isLooping = true
                    prepare()
                    start()
                }
                isPlaying = true
            } catch (e: Exception) {
                stopAndShutdown()
                return START_NOT_STICKY
            }
        }
        return START_STICKY
    }

    private fun stopAndShutdown() {
        try { mp?.stop(); mp?.release() } catch (_: Exception) {}
        mp = null
        isPlaying = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createChannel() {
        val ch = NotificationChannel(
            CHANNEL_ID, "Hymne officiel", NotificationManager.IMPORTANCE_LOW
        )
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(ch)
    }

    private fun buildNotification(): Notification =
        Notification.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("On s'en bat, en boucle.")
            .setSmallIcon(R.drawable.ic_stat_egg)
            .setOngoing(true)
            .build()

    override fun onDestroy() {
        super.onDestroy()
        stopAndShutdown()
    }

    companion object {
        const val ACTION_STOP = "fr.delaguila.onseenbat.action.STOP"
        const val ACTION_PLAY = "fr.delaguila.onseenbat.action.PLAY"
        private const val CHANNEL_ID = "onseenbat_play"
        private const val NOTIF_ID = 42
        @Volatile
        var isPlaying = false
    }
}
