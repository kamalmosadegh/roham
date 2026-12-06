package io.github.nanomuse.simple

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList

/**
 * Roham simple mode: the app a person with no agent knowledge can use.
 *
 * Simple mode is on by default. It changes two things: a first install gets a
 * one-page Persian-first welcome before the regular setup, and Settings shows a
 * short list (language, hands, model, about) with everything else one tap away
 * under Advanced settings. Nothing is removed: the full settings stay reachable.
 */
object SimpleMode {
    private const val PREFS = "nanomuse"
    private const val KEY_ENABLED = "simple.enabled"
    private const val KEY_SETUP_SEEN = "simple.setup_seen"
    private const val APPEARANCE_PREFS = "appearance_prefs"
    private const val KEY_LANGUAGE = "app_language"

    /** Simple mode is the default; the short settings list is what a user sees first. */
    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    /** Whether the one-page Persian-first welcome has been shown. */
    fun setupSeen(context: Context): Boolean = prefs(context).getBoolean(KEY_SETUP_SEEN, false)

    fun markSetupSeen(context: Context) {
        prefs(context).edit().putBoolean(KEY_SETUP_SEEN, true).apply()
    }

    /** Save a chosen language and apply it now (Android 13 and newer apply it live). */
    fun applyLanguage(context: Context, code: String) {
        context.getSharedPreferences(APPEARANCE_PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_LANGUAGE, code).apply()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val manager = context.getSystemService(LocaleManager::class.java) ?: return
            manager.applicationLocales = LocaleList.forLanguageTags(code)
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
