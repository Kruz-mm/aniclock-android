package dev.kruz.aniclock.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import dev.kruz.aniclock.MainActivity
import dev.kruz.aniclock.R
import dev.kruz.aniclock.data.ClockBackground
import dev.kruz.aniclock.data.ClockSettings
import dev.kruz.aniclock.data.ClockStyle
import dev.kruz.aniclock.data.FrostBlur
import dev.kruz.aniclock.data.SettingsRepository
import dev.kruz.aniclock.data.clockFace
import dev.kruz.aniclock.data.zoneId
import java.time.Instant
import java.time.ZoneId

/** Builds, paints and schedules the Aniclock home-screen widget. */
object WidgetUpdater {

    const val ACTION_TICK = "dev.kruz.aniclock.action.TICK"
    private const val ALARM_REQUEST_CODE = 0x41C1
    private const val CLICK_REQUEST_CODE = 0x41C2

    private class WidgetArt(
        val digits: IntArray,
        val colon: Int,
    )

    private val artByStyle: Map<ClockStyle, WidgetArt> = mapOf(
        ClockStyle.MINI to WidgetArt(
            digits = intArrayOf(
                R.drawable.ic_mini_0, R.drawable.ic_mini_1, R.drawable.ic_mini_2,
                R.drawable.ic_mini_3, R.drawable.ic_mini_4, R.drawable.ic_mini_5,
                R.drawable.ic_mini_6, R.drawable.ic_mini_7, R.drawable.ic_mini_8,
                R.drawable.ic_mini_9,
            ),
            colon = R.drawable.ic_mini_colon,
        ),
        ClockStyle.MIDI to WidgetArt(
            digits = intArrayOf(
                R.drawable.ic_midi_0, R.drawable.ic_midi_1, R.drawable.ic_midi_2,
                R.drawable.ic_midi_3, R.drawable.ic_midi_4, R.drawable.ic_midi_5,
                R.drawable.ic_midi_6, R.drawable.ic_midi_7, R.drawable.ic_midi_8,
                R.drawable.ic_midi_9,
            ),
            colon = R.drawable.ic_midi_colon,
        ),
        ClockStyle.CHIBI to WidgetArt(
            digits = intArrayOf(
                R.drawable.ic_chibi_0, R.drawable.ic_chibi_1, R.drawable.ic_chibi_2,
                R.drawable.ic_chibi_3, R.drawable.ic_chibi_4, R.drawable.ic_chibi_5,
                R.drawable.ic_chibi_6, R.drawable.ic_chibi_7, R.drawable.ic_chibi_8,
                R.drawable.ic_chibi_9,
            ),
            colon = R.drawable.ic_mini_colon,
        ),
    )

    /** All Aniclock widget instances currently placed on the home screen. */
    fun widgetIds(context: Context): IntArray {
        val manager = AppWidgetManager.getInstance(context)
        return manager.getAppWidgetIds(ComponentName(context, AniclockWidgetProvider::class.java))
    }

    fun hasWidgets(context: Context): Boolean = widgetIds(context).isNotEmpty()

    /** Repaints every placed widget and re-arms the next tick. */
    fun applySettings(context: Context) {
        updateAll(context)
        scheduleNext(context)
    }

    /** Repaints every placed widget using the latest stored settings. */
    fun updateAll(context: Context, now: Instant = Instant.now()) {
        val ids = widgetIds(context)
        if (ids.isEmpty()) return
        val settings = SettingsRepository(context).load()
        val manager = AppWidgetManager.getInstance(context)
        ids.forEach { id ->
            manager.updateAppWidget(id, buildRemoteViews(context, id, settings, now))
        }
    }

    /** Repaints a single widget, e.g. after the user resized it on the home screen. */
    fun updateWidget(context: Context, widgetId: Int, now: Instant = Instant.now()) {
        val settings = SettingsRepository(context).load()
        val manager = AppWidgetManager.getInstance(context)
        manager.updateAppWidget(widgetId, buildRemoteViews(context, widgetId, settings, now))
    }

    private fun buildRemoteViews(
        context: Context,
        widgetId: Int,
        settings: ClockSettings,
        now: Instant,
    ): RemoteViews {
        val manager = AppWidgetManager.getInstance(context)
        val options = manager.getAppWidgetOptions(widgetId)
        val cellWidth = options.getInt(
            AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,
            WidgetMetrics.DEFAULT_MIN_WIDTH_DP.toInt(),
        ).toFloat()
        val cellHeight = options.getInt(
            AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,
            WidgetMetrics.DEFAULT_MIN_HEIGHT_DP.toInt(),
        ).toFloat()

        val availableWidth = cellWidth - 2 * WidgetMetrics.CARD_PADDING_H_DP - 2 * WidgetMetrics.BORDER_DP
        val availableHeight = cellHeight - 2 * WidgetMetrics.CARD_PADDING_V_DP - 2 * WidgetMetrics.BORDER_DP
        val digitHeight = WidgetMetrics.digitHeightDp(availableWidth, availableHeight)
        val digitWidth = digitHeight * WidgetMetrics.DIGIT_ASPECT
        val colonWidth = digitHeight * WidgetMetrics.COLON_ASPECT

        val face = settings.clockFace(now)
        val art = artByStyle.getValue(settings.style)
        val views = RemoteViews(context.packageName, R.layout.widget_aniclock)

        // Every digit and the colon get an explicit size; the widget scales with its cell.
        listOf(R.id.w_h0, R.id.w_h1, R.id.w_m0, R.id.w_m1).forEach { id ->
            views.setViewLayoutWidth(id, digitWidth, TypedValue.COMPLEX_UNIT_DIP)
            views.setViewLayoutHeight(id, digitHeight, TypedValue.COMPLEX_UNIT_DIP)
        }
        views.setViewLayoutWidth(R.id.w_c1, colonWidth, TypedValue.COMPLEX_UNIT_DIP)
        views.setViewLayoutHeight(R.id.w_c1, digitHeight, TypedValue.COMPLEX_UNIT_DIP)

        bindDigit(views, R.id.w_h0, art, face.hourTens, visible = face.hourTens != null)
        bindDigit(views, R.id.w_h1, art, face.hourOnes, visible = true)
        views.setImageViewResource(R.id.w_c1, art.colon)
        bindDigit(views, R.id.w_m0, art, face.minuteTens, visible = true)
        bindDigit(views, R.id.w_m1, art, face.minuteOnes, visible = true)

        if (settings.background == ClockBackground.FROSTED_GLASS) {
            // A plain matte veil; RemoteViews cannot blur live wallpaper, so opacity carries the
            // Blur setting instead (more blur -> denser, milkier frost). The veil sits behind the
            // content in a wrap_content FrameLayout, so it needs the exact content size.
            val visibleDigits = if (face.hourTens != null) 4 else 3
            val paneWidth = digitWidth * visibleDigits + colonWidth + 2 * WidgetMetrics.CARD_PADDING_H_DP
            val paneHeight = digitHeight + 2 * WidgetMetrics.CARD_PADDING_V_DP
            views.setViewLayoutWidth(R.id.w_bg, paneWidth, TypedValue.COMPLEX_UNIT_DIP)
            views.setViewLayoutHeight(R.id.w_bg, paneHeight, TypedValue.COMPLEX_UNIT_DIP)
            views.setViewVisibility(R.id.w_bg, View.VISIBLE)
            views.setInt(R.id.w_bg, "setBackgroundResource", R.drawable.widget_bg_frosted)
            views.setFloat(R.id.w_bg, "setAlpha", FrostBlur.veilAlpha(settings.frostBlur))
        } else {
            views.setViewVisibility(R.id.w_bg, View.GONE)
        }
        views.setContentDescription(
            R.id.w_root,
            context.getString(R.string.widget_content_description, face.timeText),
        )
        views.setOnClickPendingIntent(R.id.w_root, openAppPendingIntent(context))

        return views
    }

    private fun bindDigit(
        views: RemoteViews,
        viewId: Int,
        art: WidgetArt,
        digit: String?,
        visible: Boolean,
    ) {
        if (!visible || digit == null) {
            views.setViewVisibility(viewId, View.GONE)
            return
        }
        views.setViewVisibility(viewId, View.VISIBLE)
        views.setImageViewResource(viewId, art.digits[digit[0] - '0'])
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            CLICK_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun alarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WidgetAlarmReceiver::class.java).setAction(ACTION_TICK)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /**
     * Arms the alarm for the next local minute. Exact alarms may be deferred while the device
     * sleeps; once it wakes, the pending alarm fires and the widget catches up.
     */
    fun scheduleNext(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = alarmPendingIntent(context)

        if (!hasWidgets(context)) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val settings = SettingsRepository(context).load()
        val triggerAt = nextTriggerAt(
            settings = settings,
            now = Instant.now(),
            systemZone = ZoneId.systemDefault(),
        )

        if (alarmManager.canScheduleExactAlarms()) {
            // Once a minute is infrequent enough to stay reliable in Doze mode.
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun cancelSchedule(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(alarmPendingIntent(context))
    }
}

/** Small delay after a minute boundary so the rendered digits are the new ones. */
internal const val TICK_GRACE_MS = 80L

/** Next alarm timestamp in epoch milliseconds. Pure so the scheduling rules can be unit-tested. */
internal fun nextTriggerAt(
    settings: ClockSettings,
    now: Instant,
    systemZone: ZoneId,
): Long {
    val zoned = now.atZone(settings.zoneId(systemZone))
    val nextMinute = zoned.withSecond(0).withNano(0).plusMinutes(1)
    return nextMinute.toInstant().toEpochMilli() + TICK_GRACE_MS
}
