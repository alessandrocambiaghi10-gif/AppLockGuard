package com.example.applockguard

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.format.DateUtils
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName
    private lateinit var listView: ListView
    private lateinit var hoursInput: EditText
    private lateinit var statusText: TextView
    private lateinit var startButton: Button 
    private val installedApps = mutableListOf<ApplicationInfo>()
    private val selectedPackages = mutableSetOf<String>()

    private val handler = Handler(Looper.getMainLooper())
    private val statusUpdater = object : Runnable {
        override fun run() {
            updateStatus()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        devicePolicyManager = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, BlockDeviceAdminReceiver::class.java)

        listView = findViewById(R.id.list_apps)
        hoursInput = findViewById(R.id.input_hours)
        statusText = findViewById(R.id.text_status)
        startButton = findViewById(R.id.button_start_lock)

        findViewById<Button>(R.id.button_grant_accessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.button_grant_admin).setOnClickListener {
            requestDeviceAdmin()
        }

        startButton.setOnClickListener { onStartLockClicked() }

        loadInstalledApps()
        updateStatus()
        findViewById<TextView>(R.id.nav_reversible).setOnClickListener {
                        Toast.makeText(this, "Schermata in costruzione", Toast.LENGTH_SHORT).show()
        }
                findViewById<TextView>(R.id.nav_schedule).setOnClickListener {
                                Toast.makeText(this, "Schermata in costruzione", Toast.LENGTH_SHORT).show()
                }
                        findViewById<TextView>(R.id.nav_settings).setOnClickListener {
                                        Toast.makeText(this, "Schermata in costruzione", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(statusUpdater)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(statusUpdater)
    }

    private fun requestDeviceAdmin() {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Necessario per impedire la disinstallazione durante un blocco attivo."
            )
        }
        startActivity(intent)
    }

    private fun loadInstalledApps() {
        val pm = packageManager
        val apps = pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .filter { it.packageName != packageName }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }

        installedApps.clear()
        installedApps.addAll(apps)

        val labels = apps.map { pm.getApplicationLabel(it).toString() }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_multiple_choice, labels)
        listView.adapter = adapter
        listView.choiceMode = ListView.CHOICE_MODE_MULTIPLE

        listView.setOnItemClickListener { _, _, position, _ ->
            val pkg = installedApps[position].packageName
            if (selectedPackages.contains(pkg)) selectedPackages.remove(pkg)
            else selectedPackages.add(pkg)
        }
    }

    private fun onStartLockClicked() {
        if (LockManager.isLockActive(this)) {
            Toast.makeText(this, "Un blocco è già attivo. Attendi la scadenza.", Toast.LENGTH_LONG).show()
            return
        }
        if (selectedPackages.isEmpty()) {
            Toast.makeText(this, "Seleziona almeno un'app da bloccare.", Toast.LENGTH_SHORT).show()
            return
        }
        val hours = hoursInput.text.toString().toDoubleOrNull()
        if (hours == null || hours <= 0) {
            Toast.makeText(this, "Inserisci una durata valida in ore.", Toast.LENGTH_SHORT).show()
            return
        }
        if (!devicePolicyManager.isAdminActive(adminComponent)) {
            Toast.makeText(this, "Attiva prima i permessi di amministratore.", Toast.LENGTH_LONG).show()
            return
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Conferma blocco")
            .setMessage(
                "Stai per bloccare ${selectedPackages.size} app per " +
                "${hours} ore. Il blocco NON potrà essere annullato prima " +
                "della scadenza. Continuare?"
            )
            .setPositiveButton("Avvia blocco") { _: DialogInterface, _: Int ->
                val endTime = System.currentTimeMillis() + (hours * 3600_000).toLong()
                LockManager.startLock(this, selectedPackages.toSet(), endTime)
                updateStatus()
                Toast.makeText(this, "Blocco avviato.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annulla", null as DialogInterface.OnClickListener?)
            .show()
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(
                            ContextCompat.getColor(this, R.color.colorDangerDark)
            )
    }

    private fun updateStatus() {
        val active = LockManager.isLockActive(this)
        startButton.isEnabled = !active
        listView.isEnabled = !active
        hoursInput.isEnabled = !active

        statusText.text = if (active) {
            val remaining = LockManager.getLockEndTime(this) - System.currentTimeMillis()
            "Blocco ATTIVO. Tempo rimanente: " + DateUtils.formatElapsedTime(remaining / 1000)
        } else {
            "Nessun blocco attivo."
        }
    }
}
