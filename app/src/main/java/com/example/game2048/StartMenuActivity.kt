package com.example.game2048

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.game2048.ui.applyGameInsets

class StartMenuActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_start_menu)
        findViewById<View>(R.id.startMenuRoot).applyGameInsets()

        findViewById<View>(R.id.startGame).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
        findViewById<View>(R.id.aboutGame).setOnClickListener {
            val article = Uri.parse(getString(R.string.about_game_url))
            try {
                startActivity(Intent(Intent.ACTION_VIEW, article))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
