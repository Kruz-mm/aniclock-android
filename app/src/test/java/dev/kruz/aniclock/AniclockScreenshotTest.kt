package dev.kruz.aniclock

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.kruz.aniclock.data.ClockBackground
import dev.kruz.aniclock.data.ClockSettings
import dev.kruz.aniclock.data.ClockStyle
import dev.kruz.aniclock.ui.AniclockScreen
import dev.kruz.aniclock.ui.theme.AniclockTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class AniclockScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val fixedNow: Instant = Instant.parse("2026-12-24T21:34:56Z")

    private fun setScreen(
        settings: ClockSettings = ClockSettings(),
        widgetCount: Int = 0,
        now: Instant = fixedNow,
    ) {
        composeRule.setContent {
            AniclockTheme {
                CompositionLocalProvider(
                    LocalUriHandler provides object : UriHandler {
                        override fun openUri(uri: String) = Unit
                    },
                ) {
                    AniclockScreen(
                        settings = settings,
                        now = now,
                        systemZone = ZoneOffset.UTC,
                        widgetCount = widgetCount,
                        onSettingsChange = {},
                        onRequestAddWidget = { true },
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun captureRoot(name: String) {
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    @Test
    fun default_english() {
        setScreen()
        captureRoot("en_default")
    }

    @Test
    @Config(qualifiers = "+ru-rRU")
    fun default_russian() {
        setScreen()
        captureRoot("ru_default")
    }

    @Test
    @Config(qualifiers = "+ru-rRU")
    fun chibi_added_12h() {
        setScreen(
            settings = ClockSettings(
                style = ClockStyle.CHIBI,
                use24Hour = false,
                background = ClockBackground.NONE,
            ),
            widgetCount = 1,
        )
        captureRoot("ru_chibi_12h")
    }

    @Test
    @Config(qualifiers = "+ru-rRU")
    fun mini_fixed_offset_frosted() {
        setScreen(
            settings = ClockSettings(
                style = ClockStyle.MINI,
                background = ClockBackground.FROSTED_GLASS,
                zoneOverrideHours = -5,
            ),
            widgetCount = 1,
        )
        captureRoot("ru_mini_frosted")
    }

    @Test
    fun frosted_background_english() {
        setScreen(settings = ClockSettings(background = ClockBackground.FROSTED_GLASS))
        captureRoot("en_frosted")
    }

    @Test
    fun frosted_clear_english() {
        setScreen(
            settings = ClockSettings(
                background = ClockBackground.FROSTED_GLASS,
                frostBlur = 0,
            ),
        )
        captureRoot("en_frosted_clear")
    }

    @Test
    fun frosted_dense_english() {
        setScreen(
            settings = ClockSettings(
                background = ClockBackground.FROSTED_GLASS,
                frostBlur = 25,
            ),
        )
        captureRoot("en_frosted_dense")
    }

    @Test
    fun leading_zero_english() {
        setScreen(
            settings = ClockSettings(
                use24Hour = true,
                leadingZeroHour = true,
            ),
            now = Instant.parse("2026-12-24T01:05:00Z"),
        )
        captureRoot("en_leading_zero")
    }

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun timezone_sheet_english() {
        setScreen()
        composeRule.onNode(hasScrollAction()).performScrollToIndex(4)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Change").performClick()
        composeRule.waitForIdle()
        captureScreenRoboImage("build/outputs/roborazzi/en_timezone_sheet.png")
    }

    @Test
    @Config(qualifiers = "+ru-rRU")
    fun scrolled_to_bottom_russian() {
        setScreen()
        composeRule.onNode(hasScrollAction()).performScrollToIndex(4)
        composeRule.waitForIdle()
        captureRoot("ru_bottom")
    }

    @Test
    @Config(qualifiers = "+ru-rRU")
    fun frosted_background_russian() {
        setScreen(settings = ClockSettings(background = ClockBackground.FROSTED_GLASS))
        captureRoot("ru_frosted")
    }

    @Test
    @Config(qualifiers = "+ru-rRU-w360dp-h740dp")
    fun small_phone_russian() {
        setScreen()
        captureRoot("ru_small_phone")
    }

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    @Config(qualifiers = "+ru-rRU")
    fun timezone_sheet_russian() {
        setScreen()
        composeRule.onNode(hasScrollAction()).performScrollToIndex(4)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Изменить").performClick()
        composeRule.waitForIdle()
        captureScreenRoboImage("build/outputs/roborazzi/ru_timezone_sheet.png")
    }
}
