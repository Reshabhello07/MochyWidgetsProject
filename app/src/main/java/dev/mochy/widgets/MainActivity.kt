package dev.mochy.widgets

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }
        content.addView(TextView(this).apply {
            text = "Mochy Widgets\n\nAdd the Lyrics widget to your home screen. Allow notification access so the app can read the song title and playback position. Lyrics are looked up for the playing track."
            textSize = 18f
        })
        content.addView(Button(this).apply {
            text = "Allow playback access"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        })
        setContentView(content)
    }
}
