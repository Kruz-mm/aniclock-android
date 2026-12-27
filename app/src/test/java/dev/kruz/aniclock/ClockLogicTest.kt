package dev.kruz.aniclock

import dev.kruz.aniclock.data.ClockSettings
import dev.kruz.aniclock.data.FrostBlur
import dev.kruz.aniclock.data.clockFace
import dev.kruz.aniclock.data.formatUtcOffset
import dev.kruz.aniclock.data.zoneId
import dev.kruz.aniclock.widget.WidgetMetrics
import dev.kruz.aniclock.widget.nextTriggerAt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

class ClockLogicTest {

    private val utc = ZoneOffset.UTC

    @Test
    fun `24 hour clock hides the leading zero before ten`() {
        val face = ClockSettings(use24Hour = true)
            .clockFace(Instant.parse("2026-12-24T09:05:09Z"), utc)

        assertNull(face.hourTens)
        assertEquals("9", face.hourOnes)
        assertEquals("05", "${face.minuteTens}${face.minuteOnes}")
        assertEquals("9:05", face.timeText)
    }

    @Test
    fun `24 hour clock keeps both digits for two digit hours`() {
        val face = ClockSettings(use24Hour = true)
            .clockFace(Instant.parse("2026-12-24T23:59:59Z"), utc)

        assertEquals("2", face.hourTens)
        assertEquals("3", face.hourOnes)
        assertEquals("59", "${face.minuteTens}${face.minuteOnes}")
        assertEquals("23:59", face.timeText)
    }

    @Test
    fun `12 hour clock maps midnight to twelve and hides leading zero otherwise`() {
        val settings = ClockSettings(use24Hour = false)
        assertEquals("12:30", settings.clockFace(Instant.parse("2026-12-24T00:30:15Z"), utc).timeText)
        assertEquals("12:30", settings.clockFace(Instant.parse("2026-12-24T12:30:15Z"), utc).timeText)
        assertEquals("11:30", settings.clockFace(Instant.parse("2026-12-24T23:30:15Z"), utc).timeText)
        assertEquals("9:07", settings.clockFace(Instant.parse("2026-12-24T09:07:00Z"), utc).timeText)
        assertEquals("1:00", settings.clockFace(Instant.parse("2026-12-24T01:00:00Z"), utc).timeText)
    }

    @Test
    fun `leading zero setting pads single digit hours`() {
        val oneAm = Instant.parse("2026-12-24T01:05:00Z")
        val withoutPad = ClockSettings(use24Hour = true).clockFace(oneAm, utc)
        assertNull(withoutPad.hourTens)
        assertEquals("1:05", withoutPad.timeText)

        val padded24 = ClockSettings(use24Hour = true, leadingZeroHour = true).clockFace(oneAm, utc)
        assertEquals("0", padded24.hourTens)
        assertEquals("01:05", padded24.timeText)

        val padded12 = ClockSettings(use24Hour = false, leadingZeroHour = true).clockFace(oneAm, utc)
        assertEquals("01:05", padded12.timeText)

        val midnight = Instant.parse("2026-12-24T00:05:00Z")
        assertEquals(
            "00:05",
            ClockSettings(use24Hour = true, leadingZeroHour = true).clockFace(midnight, utc).timeText,
        )
        assertEquals(
            "12:05",
            ClockSettings(use24Hour = false, leadingZeroHour = true).clockFace(midnight, utc).timeText,
        )
    }

    @Test
    fun `fixed offset overrides the device zone`() {
        val instant = Instant.parse("2026-12-24T22:15:00Z")
        val settings = ClockSettings(use24Hour = true, zoneOverrideHours = 3)
        assertEquals(ZoneOffset.ofHours(3), settings.zoneId(ZoneId.of("America/New_York")))
        assertEquals("1:15", settings.clockFace(instant, ZoneId.of("America/New_York")).timeText)
    }

    @Test
    fun `system zone is used when no override is set`() {
        val instant = Instant.parse("2026-12-24T22:15:00Z")
        val settings = ClockSettings(use24Hour = true)
        val zone = ZoneId.of("Europe/Moscow")
        assertEquals(zone, settings.zoneId(zone))
        assertEquals("1:15", settings.clockFace(instant, zone).timeText)
        assertEquals("17:15", settings.clockFace(instant, ZoneId.of("America/New_York")).timeText)
    }

    @Test
    fun `utc offsets are formatted with a real minus sign`() {
        assertEquals("UTC+03:00", formatUtcOffset(ZoneOffset.ofHours(3)))
        assertEquals("UTC−05:00", formatUtcOffset(ZoneOffset.ofHours(-5)))
        assertEquals("UTC+00:00", formatUtcOffset(ZoneOffset.UTC))
    }

    @Test
    fun `widget fits four cells`() {
        val availableWidth = 250f - 2 * WidgetMetrics.CARD_PADDING_H_DP - 2 * WidgetMetrics.BORDER_DP
        val availableHeight = 110f - 2 * WidgetMetrics.CARD_PADDING_V_DP - 2 * WidgetMetrics.BORDER_DP
        val height = WidgetMetrics.digitHeightDp(availableWidth, availableHeight)

        assertTrue(WidgetMetrics.contentWidthDp(height) <= availableWidth)
        assertTrue(height <= availableHeight)
        assertTrue(availableHeight - height < 2.5f)
    }

    @Test
    fun `widget becomes width limited in a narrow cell`() {
        val availableWidth = 100f
        val availableHeight = 90f
        val height = WidgetMetrics.digitHeightDp(availableWidth, availableHeight)

        assertTrue(WidgetMetrics.contentWidthDp(height) <= availableWidth)
        assertTrue(WidgetMetrics.contentWidthDp(height) > availableWidth * 0.95f)
        assertTrue(height < availableHeight)
    }

    @Test
    fun `widget grows when the cell grows and never returns zero size`() {
        val small = WidgetMetrics.digitHeightDp(120f, 50f)
        val large = WidgetMetrics.digitHeightDp(600f, 300f)
        assertTrue(large > small * 4)
        assertEquals(1f, WidgetMetrics.digitHeightDp(0f, 100f))
        assertEquals(1f, WidgetMetrics.digitHeightDp(100f, -4f))
    }

    @Test
    fun `frost blur maps monotonically to the matte veil opacity`() {
        assertEquals(0.24f, FrostBlur.veilAlpha(0), 0.0001f)
        assertEquals(0.528f, FrostBlur.veilAlpha(12), 0.001f)
        assertEquals(0.84f, FrostBlur.veilAlpha(25), 0.0001f)
        assertTrue(FrostBlur.veilAlpha(5) < FrostBlur.veilAlpha(15))
        assertEquals(FrostBlur.veilAlpha(0), FrostBlur.veilAlpha(-10), 0.0001f)
        assertEquals(FrostBlur.veilAlpha(25), FrostBlur.veilAlpha(99), 0.0001f)
    }

    @Test
    fun `schedule lands just after the next minute boundary`() {
        val now = Instant.parse("2026-12-24T10:15:30Z")
        val next = nextTriggerAt(
            settings = ClockSettings(),
            now = now,
            systemZone = utc,
        )
        assertEquals(Instant.parse("2026-12-24T10:16:00.080Z").toEpochMilli(), next)
    }

    @Test
    fun `schedule rolls over the hour`() {
        val now = Instant.parse("2026-12-24T10:59:59.900Z")
        val next = nextTriggerAt(
            settings = ClockSettings(),
            now = now,
            systemZone = utc,
        )
        assertEquals(Instant.parse("2026-12-24T11:00:00.080Z").toEpochMilli(), next)
    }
}
