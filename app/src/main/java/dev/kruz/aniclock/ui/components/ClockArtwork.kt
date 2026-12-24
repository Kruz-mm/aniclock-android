package dev.kruz.aniclock.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import dev.kruz.aniclock.R
import dev.kruz.aniclock.data.ClockFace
import dev.kruz.aniclock.data.ClockStyle

/** Maps the three art sets to their low-resolution drawables (crisp nearest-neighbour previews). */
object ClockArtwork {

    @DrawableRes
    fun digit(style: ClockStyle, digit: Char): Int {
        require(digit in '0'..'9') { "Not a digit: $digit" }
        return when (style) {
            ClockStyle.MINI -> intArrayOf(
                R.drawable.preview_mini_0, R.drawable.preview_mini_1, R.drawable.preview_mini_2,
                R.drawable.preview_mini_3, R.drawable.preview_mini_4, R.drawable.preview_mini_5,
                R.drawable.preview_mini_6, R.drawable.preview_mini_7, R.drawable.preview_mini_8,
                R.drawable.preview_mini_9,
            )[digit - '0']

            ClockStyle.MIDI -> intArrayOf(
                R.drawable.preview_midi_0, R.drawable.preview_midi_1, R.drawable.preview_midi_2,
                R.drawable.preview_midi_3, R.drawable.preview_midi_4, R.drawable.preview_midi_5,
                R.drawable.preview_midi_6, R.drawable.preview_midi_7, R.drawable.preview_midi_8,
                R.drawable.preview_midi_9,
            )[digit - '0']

            ClockStyle.CHIBI -> intArrayOf(
                R.drawable.preview_chibi_0, R.drawable.preview_chibi_1, R.drawable.preview_chibi_2,
                R.drawable.preview_chibi_3, R.drawable.preview_chibi_4, R.drawable.preview_chibi_5,
                R.drawable.preview_chibi_6, R.drawable.preview_chibi_7, R.drawable.preview_chibi_8,
                R.drawable.preview_chibi_9,
            )[digit - '0']
        }
    }

    @DrawableRes
    fun colon(style: ClockStyle): Int = when (style) {
        ClockStyle.MINI, ClockStyle.CHIBI -> R.drawable.preview_mini_colon
        ClockStyle.MIDI -> R.drawable.preview_midi_colon
    }

    /** Width of the whole clock in digit heights, using the real artwork proportions. */
    fun artworkWidthUnits(style: ClockStyle): Float {
        val digit = digitAspect(style)
        val colon = colonAspect(style)
        return 4f * digit + colon
    }

    fun digitAspect(style: ClockStyle): Float =
        if (style == ClockStyle.MIDI) 68f / 150f else 45f / 100f

    fun colonAspect(style: ClockStyle): Float =
        if (style == ClockStyle.MIDI) 33f / 150f else 23f / 100f
}

@Composable
private fun Art(
    @DrawableRes res: Int,
    aspectRatio: Float,
    height: Dp,
) {
    Image(
        bitmap = ImageBitmap.imageResource(res),
        contentDescription = null,
        modifier = Modifier
            .height(height)
            .aspectRatio(aspectRatio),
        contentScale = ContentScale.FillBounds,
        filterQuality = FilterQuality.None,
    )
}

/**
 * Renders a [ClockFace] with real pixel art, with no gap between digits and separators — exactly
 * like the original aniclock layout.
 */
@Composable
fun ClockDigits(
    face: ClockFace,
    style: ClockStyle,
    digitHeight: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val digitAspect = ClockArtwork.digitAspect(style)
    val colonAspect = ClockArtwork.colonAspect(style)

    Row(
        modifier = if (contentDescription != null) {
            modifier.clearAndSetSemantics { this.contentDescription = contentDescription }
        } else {
            modifier
        },
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (face.hourTens != null) {
            Art(ClockArtwork.digit(style, face.hourTens[0]), digitAspect, digitHeight)
        }
        Art(ClockArtwork.digit(style, face.hourOnes[0]), digitAspect, digitHeight)
        Art(ClockArtwork.colon(style), colonAspect, digitHeight)
        Art(ClockArtwork.digit(style, face.minuteTens[0]), digitAspect, digitHeight)
        Art(ClockArtwork.digit(style, face.minuteOnes[0]), digitAspect, digitHeight)
    }
}

/** Small two-digit sample used on the style tiles, e.g. "12". */
@Composable
fun ClockSample(
    style: ClockStyle,
    digitHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val digitAspect = ClockArtwork.digitAspect(style)
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Art(ClockArtwork.digit(style, '1'), digitAspect, digitHeight)
        Art(ClockArtwork.digit(style, '2'), digitAspect, digitHeight)
    }
}
