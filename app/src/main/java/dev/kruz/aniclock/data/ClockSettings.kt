package dev.kruz.aniclock.data

/**
 * Everything the clock widget needs to render.
 *
 * @param background transparent or a single uniform frosted matte layer.
 * @param frostBlur Frosted Glass blur strength, see [FrostBlur].
 * @param zoneOverrideHours fixed UTC offset in whole hours, or `null` to follow the device time zone
 * (which also follows daylight saving rules).
 */
data class ClockSettings(
    val style: ClockStyle = ClockStyle.MIDI,
    val use24Hour: Boolean = true,
    /** When true, single-digit hours are padded: 01:00 instead of 1:00. */
    val leadingZeroHour: Boolean = false,
    /** Transparent by default: the girls sit directly on the wallpaper. */
    val background: ClockBackground = ClockBackground.NONE,
    val frostBlur: Int = FrostBlur.DEFAULT,
    val zoneOverrideHours: Int? = null,
) {
    companion object {
        val ZONE_OFFSETS: List<Int> = (-12..14).toList()
    }
}
