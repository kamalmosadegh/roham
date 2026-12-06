package io.github.nanomuse.ui.simple

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.openminis.app.R
import com.openminis.app.ui.settings.SettingsRow
import com.openminis.app.ui.settings.SettingsScaffold
import io.github.nanomuse.hands.Hands

/**
 * Roham's short settings: the four things a person with no agent knowledge
 * needs (language, hands, model, about), and one row to the full settings.
 * The full settings are never removed, they sit one tap away under
 * Advanced settings.
 */
@Composable
fun SimpleSettingsScreen(
    onBack: () -> Unit,
    onAppearanceClick: () -> Unit,
    onModelsClick: () -> Unit,
    onHandsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onAdvancedClick: () -> Unit,
) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) tick++ }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    val handsOn = remember(tick) { Hands.enabled(context) }
    val language = remember(tick) { savedLanguage(context) }

    SettingsScaffold(title = stringResource(R.string.nm_simple_settings_title), onBack = onBack) {
        SettingsRow(
            title = stringResource(R.string.nm_simple_language),
            subtitle = language,
            icon = Icons.Outlined.Language,
            onClick = onAppearanceClick,
        )
        SettingsRow(
            title = stringResource(R.string.nm_hands_title),
            subtitle = stringResource(if (handsOn) R.string.nm_simple_hands_on else R.string.nm_simple_hands_off),
            icon = Icons.Outlined.TouchApp,
            onClick = onHandsClick,
        )
        SettingsRow(
            title = stringResource(R.string.nm_models_title),
            icon = Icons.Outlined.AutoAwesome,
            onClick = onModelsClick,
        )
        SettingsRow(
            title = stringResource(R.string.nm_simple_about),
            icon = Icons.Outlined.Info,
            onClick = onAboutClick,
        )
        SettingsRow(
            title = stringResource(R.string.nm_simple_advanced),
            subtitle = stringResource(R.string.nm_simple_advanced_sub),
            icon = Icons.Outlined.Tune,
            onClick = onAdvancedClick,
        )
    }
}

/** The saved language as its self-name, or null when the device language applies. */
private fun savedLanguage(context: Context): String? {
    val code = context.getSharedPreferences("appearance_prefs", Context.MODE_PRIVATE)
        .getString("app_language", "") ?: ""
    return when (code) {
        "fa" -> "فارسی"
        "en" -> "English"
        else -> null
    }
}
