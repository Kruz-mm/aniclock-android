package dev.kruz.aniclock.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Re-arms the widget after reboots, app updates and manual time/time-zone changes. */
class SystemEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED,
            -> {
                WidgetUpdater.updateAll(context)
                WidgetUpdater.scheduleNext(context)
            }
        }
    }
}
