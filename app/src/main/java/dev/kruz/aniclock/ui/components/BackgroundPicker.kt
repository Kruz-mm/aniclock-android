package dev.kruz.aniclock.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kruz.aniclock.R
import dev.kruz.aniclock.data.ClockBackground
import dev.kruz.aniclock.ui.theme.AccentWash
import dev.kruz.aniclock.ui.theme.Hairline
import dev.kruz.aniclock.ui.theme.OnSky
import dev.kruz.aniclock.ui.theme.Periwinkle
import dev.kruz.aniclock.ui.theme.PeriwinkleMuted
import dev.kruz.aniclock.ui.theme.SkyAccent
import dev.kruz.aniclock.ui.theme.SurfaceTile

/** Background choices shown as compact swatches over a warm-to-violet stand-in wallpaper. */
@Composable
fun BackgroundPicker(
    selected: ClockBackground,
    onSelect: (ClockBackground) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ClockBackground.entries.forEach { background ->
            BackgroundTile(
                background = background,
                selected = background == selected,
                onClick = { onSelect(background) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BackgroundTile(
    background: ClockBackground,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    val borderColor by animateColorAsState(
        targetValue = if (selected) SkyAccent else Hairline,
        animationSpec = tween(160),
        label = "backgroundTileBorder",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) AccentWash else SurfaceTile,
        animationSpec = tween(160),
        label = "backgroundTileContainer",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 1.5.dp else 1.dp,
        animationSpec = tween(160),
        label = "backgroundTileBorderWidth",
    )

    val label = stringResource(labelRes(background))
    val description = stringResource(descriptionRes(background))

    Box(
        modifier = modifier
            .height(124.dp)
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape)
            .selectable(selected = selected, onClick = onClick)
            .semantics { contentDescription = "$label. $description" },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BackgroundSwatch(
                background = background,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            )
            Spacer(Modifier.height(9.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = if (selected) Periwinkle else PeriwinkleMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(SkyAccent),
                contentAlignment = Alignment.Center,
            ) {
                CheckGlyph(size = 10.dp, color = OnSky)
            }
        }
    }
}

@Composable
private fun BackgroundSwatch(
    background: ClockBackground,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF3B27C),
                        Color(0xFFD67CA6),
                        Color(0xFF8A70DE),
                        Color(0xFF5C6FD6),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        when (background) {
            ClockBackground.NONE -> Unit
            ClockBackground.FROSTED_GLASS -> FrostedSample()
        }
    }
}

@Composable
private fun FrostedSample() {
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = Modifier
            .width(92.dp)
            .height(32.dp)
            .clip(shape)
            // One plain translucent veil: the swatch colors show through and are muted evenly.
            .background(Color.White.copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.75f), shape),
    )
}

@StringRes
private fun labelRes(background: ClockBackground): Int = when (background) {
    ClockBackground.NONE -> R.string.background_none
    ClockBackground.FROSTED_GLASS -> R.string.background_frosted
}

@StringRes
private fun descriptionRes(background: ClockBackground): Int = when (background) {
    ClockBackground.NONE -> R.string.background_none_desc
    ClockBackground.FROSTED_GLASS -> R.string.background_frosted_desc
}
