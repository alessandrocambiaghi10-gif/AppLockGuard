package com.example.applockguard

import android.content.Context
import android.content.SharedPreferences

/**
 * Unica fonte di verità sullo stato del blocco.
 *
 * IMPORTANTE (irreversibilità):
 * Non esiste, in tutto il progetto, alcuna funzione che permetta di
 * cancellare o accorciare un blocco già avviato. L'unica cosa che il
 * codice fa è confrontare l'ora attuale con lockEndTimeMillis.
 * Se vuoi essere sicuro al 100% di non poter "barare" modificando il
 * codice in un momento di debolezza, l'ideale è compilare l'APK UNA
 * VOLTA e non toccare più il progetto mentre un blocco è attivo.
 */
object LockManager {

    private const val PREFS_NAME = "app_lock_guard_prefs"
    private const val KEY_BLOCKED_PACKAGES = "blocked_packages"
    private const val KEY_LOCK_END_TIME = "lock_end_time_millis"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Avvia un blocco. Una volta chiamata, non c'è modo di annullarla prima di endTimeMillis. */
    fun startLock(context: Context, packages: Set<String>, endTimeMillis: Long) {
        prefs(context).edit()
            .putStringSet(KEY_BLOCKED_PACKAGES, packages)
            .putLong(KEY_LOCK_END_TIME, endTimeMillis)
            .apply()
    }

    fun getBlockedPackages(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_BLOCKED_PACKAGES, emptySet()) ?: emptySet()

    fun getLockEndTime(context: Context): Long =
        prefs(context).getLong(KEY_LOCK_END_TIME, 0L)

    /** true se siamo ancora dentro il periodo di blocco */
    fun isLockActive(context: Context): Boolean {
        val end = getLockEndTime(context)
        return end > System.currentTimeMillis()
    }

    /** true se un dato pacchetto è attualmente bloccato */
    fun isPackageBlocked(context: Context, packageName: String): Boolean {
        if (!isLockActive(context)) return false
        return getBlockedPackages(context).contains(packageName)
    }
}
