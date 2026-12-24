package dev.kruz.aniclock.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

/** Home-screen widget provider. All painting lives in [WidgetUpdater]. */
class AniclockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { id -> WidgetUpdater.updateWidget(context, id) }
        WidgetUpdater.scheduleNext(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle,
    ) {
        WidgetUpdater.updateWidget(context, appWidgetId)
        WidgetUpdater.scheduleNext(context)
    }

    override fun onEnabled(context: Context) {
        WidgetUpdater.updateAll(context)
        WidgetUpdater.scheduleNext(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        if (WidgetUpdater.hasWidgets(context)) {
            WidgetUpdater.scheduleNext(context)
        } else {
            WidgetUpdater.cancelSchedule(context)
        }
    }

    override fun onDisabled(context: Context) {
        WidgetUpdater.cancelSchedule(context)
    }
}
