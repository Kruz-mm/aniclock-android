package dev.kruz.aniclock

import android.appwidget.AppWidgetManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import dev.kruz.aniclock.data.ClockBackground
import dev.kruz.aniclock.data.ClockSettings
import dev.kruz.aniclock.data.ClockStyle
import dev.kruz.aniclock.data.FrostBlur
import dev.kruz.aniclock.data.SettingsRepository
import dev.kruz.aniclock.widget.AniclockWidgetProvider
import dev.kruz.aniclock.widget.WidgetUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import kotlin.math.roundToInt

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class WidgetRenderingTest {

    private val fixedNow: Instant = Instant.parse("2026-12-24T21:34:56Z")

    private fun renderWidget(
        name: String,
        settings: ClockSettings,
        now: Instant = fixedNow,
        cellWidthDp: Int = 250,
        cellHeightDp: Int = 110,
    ): View {
        val context = RuntimeEnvironment.getApplication()
        SettingsRepository(context).save(settings)

        val manager = AppWidgetManager.getInstance(context)
        val shadowManager = Shadows.shadowOf(manager)
        val widgetId = shadowManager.createWidget(
            AniclockWidgetProvider::class.java,
            R.layout.widget_aniclock,
        )
        assertTrue(WidgetUpdater.widgetIds(context).contains(widgetId))

        manager.updateAppWidgetOptions(
            widgetId,
            Bundle().apply {
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, cellWidthDp)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, cellHeightDp)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, cellWidthDp)
                putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, cellHeightDp)
            },
        )
        WidgetUpdater.updateAll(context, now = now)

        val view = shadowManager.getViewFor(widgetId)
        assertNotNull("Widget view was not inflated", view)

        val density = context.resources.displayMetrics.density
        val width = (cellWidthDp * density).roundToInt()
        val height = (cellHeightDp * density).roundToInt()
        view.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
        )
        view.layout(0, 0, width, height)

        // Draw a warm-to-violet fake wallpaper first so transparency is visible in the capture.
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val wallpaper = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                width.toFloat(),
                height.toFloat(),
                Color.rgb(238, 170, 122),
                Color.rgb(92, 98, 190),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), wallpaper)
        view.draw(canvas)

        val outDir = File("build/outputs/roborazzi").apply { mkdirs() }
        FileOutputStream(File(outDir, "widget_$name.png")).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        return view
    }

    @Test
    fun leading_zero_keeps_hour_tens_visible_in_widget() {
        val view = renderWidget(
            name = "leading_zero",
            now = Instant.parse("2026-12-24T01:05:00Z"),
            settings = ClockSettings(
                style = ClockStyle.MIDI,
                use24Hour = true,
                leadingZeroHour = true,
                background = ClockBackground.NONE,
                zoneOverrideHours = 0,
            ),
        )

        assertEquals("Aniclock, 01:05", view.contentDescription)
        assertEquals(View.VISIBLE, view.findViewById<View>(R.id.w_h0).visibility)
        assertEquals(View.VISIBLE, view.findViewById<View>(R.id.w_h1).visibility)
        assertEquals(View.VISIBLE, view.findViewById<View>(R.id.w_m0).visibility)
        assertEquals(View.VISIBLE, view.findViewById<View>(R.id.w_m1).visibility)
    }

    @Test
    fun transparent_widget_renders_digits_without_background() {
        val view = renderWidget(
            name = "transparent",
            settings = ClockSettings(
                style = ClockStyle.MIDI,
                background = ClockBackground.NONE,
                zoneOverrideHours = 0,
            ),
        )

        val density = RuntimeEnvironment.getApplication().resources.displayMetrics.density
        assertEquals("Aniclock, 21:34", view.contentDescription)

        val frostedPane = view.findViewById<View>(R.id.w_bg)
        assertEquals("No frosted pane may be visible on a transparent widget", View.GONE, frostedPane.visibility)

        val hourTens = view.findViewById<ImageView>(R.id.w_h0)
        val hourOnes = view.findViewById<ImageView>(R.id.w_h1)
        val minuteOnes = view.findViewById<ImageView>(R.id.w_m1)
        assertEquals(View.VISIBLE, hourTens.visibility)
        assertEquals(View.VISIBLE, hourOnes.visibility)
        assertEquals(View.VISIBLE, minuteOnes.visibility)

        // 250×110 dp cell: (110 - 20) dp height is the limit; four digits + colon need 2.03×height.
        val expectedDigitHeight = 90f * 0.98f
        assertEquals(expectedDigitHeight * density, hourOnes.height.toFloat(), 2f)
        assertEquals(expectedDigitHeight * 0.45f * density, hourOnes.width.toFloat(), 2f)
        assertEquals(expectedDigitHeight * 0.23f * density, view.findViewById<View>(R.id.w_c1).width.toFloat(), 2f)
    }

    @Test
    fun frosted_glass_widget_has_rounded_background_and_hides_leading_zero() {
        val view = renderWidget(
            name = "frosted",
            now = Instant.parse("2026-12-24T09:07:00Z"),
            settings = ClockSettings(
                style = ClockStyle.CHIBI,
                use24Hour = true,
                background = ClockBackground.FROSTED_GLASS,
                frostBlur = 18,
                zoneOverrideHours = 0,
            ),
        )

        assertEquals("Aniclock, 9:07", view.contentDescription)
        val frostedPane = view.findViewById<View>(R.id.w_bg)
        assertEquals(View.VISIBLE, frostedPane.visibility)
        assertTrue("Frosted pane must be laid out with a real size", frostedPane.width > 0 && frostedPane.height > 0)
        assertEquals("Blur 18 should map to a denser veil", FrostBlur.veilAlpha(18), frostedPane.alpha, 0.001f)
        assertEquals(View.GONE, view.findViewById<View>(R.id.w_h0).visibility)
        assertEquals(View.VISIBLE, view.findViewById<View>(R.id.w_h1).visibility)
    }

    @Test
    @Config(qualifiers = "+night")
    fun frosted_glass_widget_uses_night_drawable() {
        val view = renderWidget(
            name = "frosted_night",
            settings = ClockSettings(
                style = ClockStyle.MIDI,
                background = ClockBackground.FROSTED_GLASS,
                frostBlur = 12,
                zoneOverrideHours = 0,
            ),
        )
        assertEquals("Aniclock, 21:34", view.contentDescription)
        val frostedPane = view.findViewById<View>(R.id.w_bg)
        assertEquals(View.VISIBLE, frostedPane.visibility)
        assertEquals(FrostBlur.veilAlpha(12), frostedPane.alpha, 0.001f)
    }

    @Test
    @Config(qualifiers = "+night")
    fun frosted_glass_widget_at_zero_blur_is_almost_clear() {
        val view = renderWidget(
            name = "frosted_clear",
            settings = ClockSettings(
                style = ClockStyle.MINI,
                background = ClockBackground.FROSTED_GLASS,
                frostBlur = 0,
                zoneOverrideHours = 0,
            ),
        )
        val frostedPane = view.findViewById<View>(R.id.w_bg)
        assertEquals(View.VISIBLE, frostedPane.visibility)
        assertEquals(FrostBlur.veilAlpha(0), frostedPane.alpha, 0.001f)
    }

    @Test
    @Config(qualifiers = "+night")
    fun frosted_glass_widget_at_max_blur_is_dense() {
        val view = renderWidget(
            name = "frosted_dense",
            settings = ClockSettings(
                style = ClockStyle.MINI,
                background = ClockBackground.FROSTED_GLASS,
                frostBlur = 25,
                zoneOverrideHours = 0,
            ),
        )
        val frostedPane = view.findViewById<View>(R.id.w_bg)
        assertEquals(View.VISIBLE, frostedPane.visibility)
        assertEquals(FrostBlur.veilAlpha(25), frostedPane.alpha, 0.001f)
    }

    @Test
    fun small_cell_still_fits_all_digits() {
        val view = renderWidget(
            name = "narrow",
            settings = ClockSettings(
                style = ClockStyle.MINI,
                background = ClockBackground.NONE,
                zoneOverrideHours = 0,
            ),
            cellWidthDp = 180,
            cellHeightDp = 80,
        )
        val digits = listOf(R.id.w_h0, R.id.w_h1, R.id.w_m0, R.id.w_m1)
            .map { view.findViewById<ImageView>(it) }
            .filter { it.visibility == View.VISIBLE }
        val colon = view.findViewById<ImageView>(R.id.w_c1)
        val left = minOf(digits.minOf { it.left }, colon.left)
        val right = maxOf(digits.maxOf { it.right }, colon.right)
        assertTrue("Clock should fit inside the cell: ${right - left}px of ${view.width}px", right - left <= view.width)
        // Child coordinates are relative to the card; add the card offset to measure in root space.
        val card = view.findViewById<View>(R.id.w_card)
        val centerDelta = card.left + (left + right) / 2f - view.width / 2f
        assertTrue("Clock should be horizontally centered (delta $centerDelta px)", kotlin.math.abs(centerDelta) < 8f)
    }

    @Test
    fun schedule_arms_an_alarm_for_the_next_minute_and_can_be_cancelled() {
        val context = RuntimeEnvironment.getApplication()
        SettingsRepository(context).save(ClockSettings(zoneOverrideHours = 0))
        val manager = AppWidgetManager.getInstance(context)
        Shadows.shadowOf(manager).createWidget(
            AniclockWidgetProvider::class.java,
            R.layout.widget_aniclock,
        )

        val alarmManager = context.getSystemService(android.app.AlarmManager::class.java)
        val shadowAlarm = Shadows.shadowOf(alarmManager)

        WidgetUpdater.cancelSchedule(context)
        assertNull(shadowAlarm.peekNextScheduledAlarm())

        val before = System.currentTimeMillis()
        WidgetUpdater.scheduleNext(context)
        val alarm = shadowAlarm.peekNextScheduledAlarm()
        assertNotNull("An alarm should be armed while a widget exists", alarm)
        val delay = alarm!!.triggerAtTime - before
        assertTrue(
            "Next tick should be within the next minute, was ${delay}ms away",
            delay in 50..65_000,
        )

        WidgetUpdater.cancelSchedule(context)
        assertNull(shadowAlarm.peekNextScheduledAlarm())
    }
}
