package com.example.applockguard

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * Finché l'app è Device Admin, Android impedisce automaticamente
 * la disinstallazione da Impostazioni. Per disinstallare, l'utente
 * dovrebbe prima disattivare l'admin da:
 * Impostazioni > Sicurezza > App di amministrazione del dispositivo.
 *
 * Questo receiver intercetta proprio quel tentativo di disattivazione
 * e, se il blocco è ancora attivo, mostra un messaggio dissuasivo.
 * Nota: Android non permette a un'app di IMPEDIRE del tutto la
 * disattivazione manuale dell'admin (è una scelta di sicurezza del
 * sistema operativo, per evitare app-tiranno irremovibili). Qui la
 * strategia realistica è: rendere il percorso scomodo e avvisare
 * chiaramente l'utente che disattivandolo "rompe la promessa" fatta
 * a se stesso, non nasconderglielo.
 */
class BlockDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return if (LockManager.isLockActive(context)) {
            "Blocco attivo fino a scadenza. Disattivando l'amministratore stai " +
            "rompendo l'impegno preso con te stesso."
        } else {
            "Disattivazione amministratore"
        }
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        if (LockManager.isLockActive(context)) {
            Toast.makeText(
                context,
                "Amministratore disattivato: ora l'app può essere disinstallata.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
