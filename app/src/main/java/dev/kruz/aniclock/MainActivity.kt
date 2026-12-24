package dev.kruz.aniclock

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.kruz.aniclock.data.ClockSettings
import dev.kruz.aniclock.data.SettingsRepository
import dev.kruz.aniclock.ui.AniclockScreen
import dev.kruz.aniclock.ui.theme.AniclockTheme
import dev.kruz.aniclock.widget.AniclockWidgetProvider
import dev.kruz.aniclock.widget.WidgetUpdater
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.Instant
import java.time.ZoneId

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            AniclockTheme {
                AniclockApp()
            }
        }
    }
}

@Composable
private fun AniclockApp() {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(context) }

    var settings by remember { mutableStateOf(repository.load()) }
    var now by remember { mutableStateOf(Instant.now()) }
    var systemZone by remember { mutableStateOf(ZoneId.systemDefault()) }
    var widgetCount by remember { mutableIntStateOf(WidgetUpdater.widgetIds(context).size) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                now = Instant.now()
                systemZone = ZoneId.systemDefault()
                widgetCount = WidgetUpdater.widgetIds(context).size
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Tick the in-app preview once a minute, aligned to the minute boundary.
    LaunchedEffect(Unit) {
        while (isActive) {
            val period = 60_000L
            val nowMs = System.currentTimeMillis()
            delay(period - (nowMs % period) + 24L)
            now = Instant.now()
        }
    }

    val applySettings: (ClockSettings) -> Unit = { updated ->
        if (updated != settings) {
            settings = updated
            repository.save(updated)
            WidgetUpdater.applySettings(context)
        }
    }

    AniclockScreen(
        settings = settings,
        now = now,
        systemZone = systemZone,
        widgetCount = widgetCount,
        onSettingsChange = applySettings,
        onRequestAddWidget = {
            val manager = AppWidgetManager.getInstance(context)
            if (manager.isRequestPinAppWidgetSupported) {
                manager.requestPinAppWidget(
                    ComponentName(context, AniclockWidgetProvider::class.java),
                    null,
                    null,
                )
            } else {
                false
            }
        },
    )
}
