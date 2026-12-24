package dev.kruz.aniclock.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.kruz.aniclock.data.ClockBackground
import dev.kruz.aniclock.data.ClockFace
import dev.kruz.aniclock.data.ClockSettings
import dev.kruz.aniclock.data.FrostBlur
import dev.kruz.aniclock.ui.theme.AniclockTheme
import dev.kruz.aniclock.ui.theme.InkElevated
import dev.kruz.aniclock.ui.theme.Periwinkle
import dev.kruz.aniclock.ui.theme.PreviewFrostedBorder
import dev.kruz.aniclock.ui.theme.PreviewFrostedFill
import dev.kruz.aniclock.ui.theme.SkyAccent

private val StageHeight = 224.dp

/** Geometry of the stage behind a Frosted Glass card; used to blur the real backdrop in-app. */
data class FrostBackdrop(
    val width: Dp,
    val height: Dp = StageHeight,
)

/**
 * The widget as it appears on a home screen: pixel digits on transparency or under a plain frosted
 * veil. In the app the card blurs the real stage behind it with the selected radius; the
 * home-screen widget mirrors the same uniform veil using `widget_bg_frosted.xml`.
 */
@Composable
fun WidgetPreviewCard(
    settings: ClockSettings,
    face: ClockFace,
    digitHeight: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    frostBackdrop: FrostBackdrop? = null,
) {
    when (settings.background) {
        ClockBackground.NONE -> {
            Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
                ClockDigits(
                    face = face,
                    style = settings.style,
                    digitHeight = digitHeight,
                    contentDescription = contentDescription,
                )
            }
        }

        ClockBackground.FROSTED_GLASS -> {
            val shape = RoundedCornerShape(24.dp)
            val blur = settings.frostBlur.coerceIn(FrostBlur.MIN, FrostBlur.MAX)
            val veil = PreviewFrostedFill.copy(alpha = FrostBlur.veilAlpha(blur))

            Box(
                modifier = modifier
                    .clip(shape)
                    .border(1.dp, PreviewFrostedBorder, shape),
            ) {
                if (frostBackdrop != null) {
                    Box(modifier = Modifier.matchParentSize()) {
                        StageBackdrop(
                            modifier = Modifier
                                .requiredSize(frostBackdrop.width, frostBackdrop.height)
                                .align(Alignment.Center)
                                .graphicsLayer {
                                    if (blur > 0) {
                                        val radius = blur.dp.toPx()
                                        renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
                                    }
                                },
                        )
                    }
                }

                // Plain matte veil: one uniform semi-transparent fill, nothing drawn on top of it.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(veil),
                )

                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ClockDigits(
                        face = face,
                        style = settings.style,
                        digitHeight = digitHeight,
                        contentDescription = contentDescription,
                    )
                }
            }
        }
    }
}

/**
 * Night-sky stage behind the preview card: gradient ground, faint blue glow, a handful of pixel
 * "stars" and a dither constellation. The frosted card blurs a copy of it.
 */
@Composable
private fun StageBackdrop(modifier: Modifier = Modifier) {
    val stars = listOf(
        Triple(0.075f, 0.17f, 3),
        Triple(0.16f, 0.72f, 2),
        Triple(0.235f, 0.30f, 2),
        Triple(0.845f, 0.18f, 2),
        Triple(0.90f, 0.64f, 3),
        Triple(0.78f, 0.80f, 2),
        Triple(0.63f, 0.13f, 2),
        Triple(0.37f, 0.86f, 2),
        Triple(0.12f, 0.45f, 2),
        Triple(0.93f, 0.36f, 2),
    )

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF142546), Color(0xFF0B1429)),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
            ),
        )

        val glowCenter = Offset(size.width * 0.5f, size.height * 0.52f)
        val glowRadius = size.width * 0.58f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SkyAccent.copy(alpha = 0.24f), SkyAccent.copy(alpha = 0.06f), Color.Transparent),
                center = glowCenter,
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = glowCenter,
        )

        stars.forEachIndexed { index, (x, y, units) ->
            val side = units.dp.toPx()
            drawRect(
                color = Periwinkle.copy(alpha = if (index % 3 == 0) 0.38f else 0.2f),
                topLeft = Offset(size.width * x, size.height * y),
                size = Size(side, side),
            )
        }

        // A small dither "constellation" in the top-right corner ties the stage to the pixel art.
        val unit = 4.dp.toPx()
        val startX = size.width - 9 * unit - 18.dp.toPx()
        val startY = 16.dp.toPx()
        val pattern = listOf(
            "00110",
            "01110",
            "11100",
            "01100",
            "00100",
        )
        pattern.forEachIndexed { row, line ->
            line.forEachIndexed { column, bit ->
                if (bit == '1') {
                    drawRect(
                        color = SkyAccent.copy(alpha = 0.22f - (row + column) * 0.012f),
                        topLeft = Offset(startX + column * unit * 1.15f, startY + row * unit * 1.15f),
                        size = Size(unit, unit),
                    )
                }
            }
        }
    }
}

/** Stage behind the preview card; it is the wallpaper the frosted glass blurs. */
@Composable
fun HeroStage(
    settings: ClockSettings,
    face: ClockFace,
    modifier: Modifier = Modifier,
    digitHeight: Dp = 88.dp,
    contentDescription: String? = null,
) {
    val shape = RoundedCornerShape(30.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(StageHeight)
            .clip(shape)
            .background(InkElevated),
    ) {
        // Keep the card comfortably inside the stage on narrow phones as well.
        val units = ClockArtwork.artworkWidthUnits(settings.style)
        val fittedDigitHeight = ((maxWidth - 36.dp) / units).coerceAtMost(digitHeight)

        StageBackdrop(modifier = Modifier.matchParentSize())

        WidgetPreviewCard(
            settings = settings,
            face = face,
            digitHeight = fittedDigitHeight,
            contentDescription = contentDescription,
            frostBackdrop = FrostBackdrop(width = maxWidth, height = StageHeight),
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070C18)
@Composable
private fun HeroStagePreview() {
    AniclockTheme {
        HeroStage(
            settings = ClockSettings(background = ClockBackground.FROSTED_GLASS),
            face = ClockFace("1", "2", "3", "4"),
            modifier = Modifier.padding(20.dp),
        )
    }
}
