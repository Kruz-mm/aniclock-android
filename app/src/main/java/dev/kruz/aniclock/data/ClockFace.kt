package dev.kruz.aniclock.data

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.util.Locale

/**
 * The digits currently shown on the clock. A `null` tens digit means the leading zero is hidden,
 * matching the original aniclock layout. Set [ClockSettings.leadingZeroHour] to keep it.
 */
data class ClockFace(
    val hourTens: String?,
    val hourOnes: String,
    val minuteTens: String,
    val minuteOnes: String,
) {
    /** Text version of the digits, e.g. `14:05` or `9:05` (used for accessibility). */
    val timeText: String
        get() = buildString {
            if (hourTens != null) append(hourTens)
            append(hourOnes)
            append(':')
            append(minuteTens)
            append(minuteOnes)
        }
}

/** Resolves the [ZoneId] the widget should use for the given device time zone. */
fun ClockSettings.zoneId(systemZone: ZoneId = ZoneId.systemDefault()): ZoneId =
    zoneOverrideHours?.let { ZoneOffset.ofHours(it) } ?: systemZone

/** Builds the display digits for [instant] using this settings object. */
fun ClockSettings.clockFace(
    instant: Instant,
    systemZone: ZoneId = ZoneId.systemDefault(),
): ClockFace {
    val dateTime: ZonedDateTime = instant.atZone(zoneId(systemZone))
    val hour24 = dateTime.hour
    val hour = if (use24Hour) {
        hour24
    } else {
        (hour24 % 12).let { if (it == 0) 12 else it }
    }

    val tens = hour / 10
    val ones = hour % 10

    return ClockFace(
        hourTens = if (tens == 0 && !leadingZeroHour) null else tens.toString(),
        hourOnes = ones.toString(),
        minuteTens = (dateTime.minute / 10).toString(),
        minuteOnes = (dateTime.minute % 10).toString(),
    )
}

/** Formats a zone offset as `UTC+03:00` / `UTC−03:00`. */
fun formatUtcOffset(offset: ZoneOffset): String {
    val totalMinutes = offset.totalSeconds / 60
    val sign = if (totalMinutes < 0) "−" else "+"
    val absolute = kotlin.math.abs(totalMinutes)
    return String.format(Locale.ROOT, "UTC%s%02d:%02d", sign, absolute / 60, absolute % 60)
}

/** Short label such as `UTC+03:00` for the offset active in [zone] at [instant]. */
fun zoneOffsetLabel(
    zone: ZoneId,
    instant: Instant,
): String {
    val offset = zone.rules.getOffset(instant)
    return formatUtcOffset(offset)
}
