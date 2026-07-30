package com.example.applockguard

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.format.DateUtils
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LockOverlayActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var updater: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock_overlay)

        val messageView = findViewById<TextView>(R.id.text_lock_message)

        updater = object : Runnable {
            override fun run() {
                val remaining = LockManager.getLockEndTime(this@LockOverlayActivity) - System.currentTimeMillis()
                if (remaining > 0) {
                    messageView.text = "Tempo rimanente: " + DateUtils.formatElapsedTime(remaining / 1000)
                    handler.postDelayed(this, 1000)
                } else {
                    messageView.text = "Blocco terminato"
                }
            }
        }

        findViewById<Button>(R.id.button_go_home).setOnClickListener {
            goHome()
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(updater)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updater)
    }

    private fun goHome() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    override fun onBackPressed() {
        goHome()
    }
}
