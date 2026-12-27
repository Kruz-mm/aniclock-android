package dev.kruz.aniclock.data

import android.content.Context
import androidx.core.content.edit

/** Small SharedPreferences-backed store shared by the app and the widget process. */
class SettingsRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): ClockSettings {
        val defaults = ClockSettings()
        val background = ClockBackground.fromKey(prefs.getString(KEY_BACKGROUND, null))
            ?: if (prefs.getBoolean(KEY_LEGACY_SHOW_BACKGROUND, false)) {
                ClockBackground.FROSTED_GLASS
            } else {
                defaults.background
            }
        return ClockSettings(
            style = ClockStyle.fromKey(prefs.getString(KEY_STYLE, null)),
            use24Hour = prefs.getBoolean(KEY_USE_24_HOUR, defaults.use24Hour),
            leadingZeroHour = prefs.getBoolean(KEY_LEADING_ZERO_HOUR, defaults.leadingZeroHour),
            background = background,
            frostBlur = prefs.getInt(KEY_FROST_BLUR, defaults.frostBlur)
                .coerceIn(FrostBlur.MIN, FrostBlur.MAX),
            zoneOverrideHours = prefs.getInt(KEY_ZONE_HOURS, NO_ZONE_OVERRIDE)
                .takeUnless { it == NO_ZONE_OVERRIDE }
                ?.takeIf { it in ClockSettings.ZONE_OFFSETS },
        )
    }

    fun save(settings: ClockSettings) {
        prefs.edit {
            putString(KEY_STYLE, settings.style.key)
            putBoolean(KEY_USE_24_HOUR, settings.use24Hour)
            putBoolean(KEY_LEADING_ZERO_HOUR, settings.leadingZeroHour)
            putString(KEY_BACKGROUND, settings.background.key)
            remove(KEY_LEGACY_SHOW_BACKGROUND)
            putInt(KEY_FROST_BLUR, settings.frostBlur.coerceIn(FrostBlur.MIN, FrostBlur.MAX))
            putInt(KEY_ZONE_HOURS, settings.zoneOverrideHours ?: NO_ZONE_OVERRIDE)
        }
    }

    companion object {
        const val PREFS_NAME = "aniclock_settings"
        private const val KEY_STYLE = "style"
        private const val KEY_USE_24_HOUR = "use_24_hour"
        private const val KEY_LEADING_ZERO_HOUR = "leading_zero_hour"
        private const val KEY_BACKGROUND = "background"
        private const val KEY_LEGACY_SHOW_BACKGROUND = "show_background"
        private const val KEY_FROST_BLUR = "frost_blur"
        private const val KEY_ZONE_HOURS = "zone_override_hours"
        private const val NO_ZONE_OVERRIDE = 99
    }
}
