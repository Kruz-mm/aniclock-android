package dev.kruz.aniclock.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Fired by AlarmManager: repaint the clock, then arm the next tick. */
class WidgetAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != WidgetUpdater.ACTION_TICK) return
        WidgetUpdater.updateAll(context)
        WidgetUpdater.scheduleNext(context)
    }
}
