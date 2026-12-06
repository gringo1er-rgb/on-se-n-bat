package fr.delaguila.onseenbat

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/** Activité invisible : le clic widget passe par elle pour avoir le droit
 *  de démarrer le service de premier plan (Android 12+). */
class WidgetClickActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val widgetId = intent.getIntExtra(OnSEnBatWidgetProvider.EXTRA_WIDGET_ID, 0)
        val play = intent.getBooleanExtra(
            OnSEnBatWidgetProvider.EXTRA_STATE, !PlayerService.isPlaying
        )

        val svc = Intent(this, PlayerService::class.java)
        try {
            if (play) {
                svc.action = PlayerService.ACTION_PLAY
                startForegroundService(svc)
            } else {
                svc.action = PlayerService.ACTION_STOP
                startService(svc)
            }
        } catch (e: Exception) { /* service indisponible: on s'en bat */ }

        // Met à jour l'icone du widget (oeuf -> carre stop et inverse)
        sendBroadcast(Intent(this, OnSEnBatWidgetProvider::class.java).apply {
            action = OnSEnBatWidgetProvider.ACTION_RENDER
            putExtra(OnSEnBatWidgetProvider.EXTRA_WIDGET_ID, widgetId)
            putExtra(OnSEnBatWidgetProvider.EXTRA_STATE, play)
        })

        finish()
    }
}
