package dev.mochy.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class LyricsWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == MediaListenerService.ACTION_UPDATE) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(android.content.ComponentName(context, LyricsWidgetProvider::class.java))
            onUpdate(context, manager, ids)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val prefs = context.getSharedPreferences(MediaListenerService.PREFS, Context.MODE_PRIVATE)
        val views = RemoteViews(context.packageName, R.layout.lyrics_widget).apply {
            setTextViewText(R.id.song_title, prefs.getString("title", "Mochy Widgets"))
            setTextViewText(R.id.lyric_line, prefs.getString("lyric", "Waiting for a song…"))
        }
        ids.forEach { manager.updateAppWidget(it, views) }
    }
}
