package com.example.applockguard

import android.content.Intent
import android.os.Bundle
import android.text.format.DateUtils
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Schermata "muro": non contiene ALCUN pulsante per sbloccare in anticipo.
 * L'unica azione possibile è tornare alla home.
 */
class LockOverlayActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock_overlay)

        val endTime = LockManager.getLockEndTime(this)
        val remaining = endTime - System.currentTimeMillis()

        findViewById<TextView>(R.id.text_lock_message).text =
            if (remaining > 0)
                "App bloccata.\nTempo rimanente: " +
                DateUtils.formatElapsedTime(remaining / 1000)
            else
                "App bloccata."

        findViewById<Button>(R.id.button_go_home).setOnClickListener {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(homeIntent)
            finish()
        }
    }

    // Impedisce di tornare indietro con il tasto "back" nell'app bloccata
    override fun onBackPressed() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }
}
