package dev.kruz.aniclock

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import dev.kruz.aniclock.data.ClockBackground
import dev.kruz.aniclock.data.ClockStyle
import dev.kruz.aniclock.data.FrostBlur
import dev.kruz.aniclock.data.SettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Launches the real MainActivity and checks that UI changes reach SharedPreferences. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class MainActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    /** Matches the Compose Slider by its SetProgress semantics action. */
    private fun hasSetProgressAction(): SemanticsMatcher =
        SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)

    @Test
    fun app_launches_with_transparent_background_by_default() {
        composeRule.onNodeWithText("Add widget").assertExists()
        composeRule.onNodeWithText("Digit style").assertExists()
        composeRule.onNode(hasSetProgressAction()).assertDoesNotExist()

        val settings = SettingsRepository(composeRule.activity).load()
        assertEquals(ClockStyle.MIDI, settings.style)
        assertEquals(ClockBackground.NONE, settings.background)
        assertEquals(FrostBlur.DEFAULT, settings.frostBlur)
        assertTrue(settings.use24Hour)
    }

    @Test
    fun style_and_background_changes_are_persisted() {
        val repository = SettingsRepository(composeRule.activity)

        composeRule.onNodeWithContentDescription("Mini style").performClick()
        composeRule.waitForIdle()
        assertEquals(ClockStyle.MINI, repository.load().style)

        composeRule.onNode(hasContentDescription("Frosted Glass", substring = true)).performClick()
        composeRule.waitForIdle()
        assertEquals(ClockBackground.FROSTED_GLASS, repository.load().background)

        composeRule.onNode(hasContentDescription("Transparent", substring = true)).performClick()
        composeRule.waitForIdle()
        assertEquals(ClockBackground.NONE, repository.load().background)
    }

    @Test
    fun blur_slider_appears_for_frosted_glass_and_is_persisted() {
        val repository = SettingsRepository(composeRule.activity)

        composeRule.onNode(hasContentDescription("Frosted Glass", substring = true)).performClick()
        composeRule.waitForIdle()
        assertEquals(FrostBlur.DEFAULT, repository.load().frostBlur)

        composeRule.onNode(hasSetProgressAction()).performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
            setProgress(20f)
        }
        composeRule.waitForIdle()
        assertEquals(20, repository.load().frostBlur)

        composeRule.onNode(hasSetProgressAction()).performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
            setProgress(0f)
        }
        composeRule.waitForIdle()
        assertEquals(0, repository.load().frostBlur)
    }
}
