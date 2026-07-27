package com.example.applockguard

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * L'Accessibility Service, una volta attivato manualmente dall'utente,
 * viene riavviato automaticamente dal sistema dopo il riavvio del
 * telefono, quindi qui non serve fare nulla di manuale: questo receiver
 * è un placeholder nel caso in futuro tu voglia aggiungere logica extra
 * (es. notifica "blocco ancora attivo" dopo un riavvio).
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (LockManager.isLockActive(context)) {
                // Nessuna azione necessaria: il servizio di accessibilità
                // resta attivo di suo se l'utente l'ha concesso.
            }
        }
    }
}
