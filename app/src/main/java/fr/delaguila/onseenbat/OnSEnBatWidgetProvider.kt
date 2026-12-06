package fr.delaguila.onseenbat

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews

class OnSEnBatWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context, mgr: AppWidgetManager, ids: IntArray
    ) {
        ids.forEach { render(context, mgr, it, PlayerService.isPlaying) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_RENDER) {
            val id = intent.getIntExtra(EXTRA_WIDGET_ID, 0)
            val play = intent.getBooleanExtra(EXTRA_STATE, false)
            render(context, AppWidgetManager.getInstance(context), id, play)
        }
    }

    private fun render(context: Context, mgr: AppWidgetManager, id: Int, play: Boolean) {
        val views = RemoteViews(context.packageName, R.layout.widget_onseenbat)
        // Le clic ouvre l'activite invisible qui lance le service (Android 12+)
        val click = Intent(context, WidgetClickActivity::class.java).apply {
            putExtra(EXTRA_WIDGET_ID, id)
            putExtra(EXTRA_STATE, !play)
            data = Uri.parse("widget://onseenbat/$id")
        }
        val pi = PendingIntent.getActivity(
            context, id, click,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_button, pi)
        views.setImageViewResource(
            R.id.widget_button,
            if (play) R.drawable.widget_button_stop else R.drawable.widget_button_play
        )
        mgr.updateAppWidget(id, views)
    }

    companion object {
        const val ACTION_RENDER = "fr.delaguila.onseenbat.action.RENDER_WIDGET"
        const val EXTRA_WIDGET_ID = "widget_id"
        const val EXTRA_STATE = "widget_state"
    }
}
