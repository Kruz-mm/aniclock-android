package dev.kruz.aniclock.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.kruz.aniclock.R
import dev.kruz.aniclock.data.ClockStyle
import dev.kruz.aniclock.ui.theme.AccentWash
import dev.kruz.aniclock.ui.theme.Hairline
import dev.kruz.aniclock.ui.theme.OnSky
import dev.kruz.aniclock.ui.theme.Periwinkle
import dev.kruz.aniclock.ui.theme.PeriwinkleMuted
import dev.kruz.aniclock.ui.theme.SkyAccent
import dev.kruz.aniclock.ui.theme.SurfaceTile

/** Three visual sets, shown as selectable tiles with real artwork. */
@Composable
fun StylePicker(
    selected: ClockStyle,
    onSelect: (ClockStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ClockStyle.entries.forEach { style ->
            StyleTile(
                style = style,
                selected = style == selected,
                onClick = { onSelect(style) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StyleTile(
    style: ClockStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    val borderColor by animateColorAsState(
        targetValue = if (selected) SkyAccent else Hairline,
        animationSpec = tween(160),
        label = "styleTileBorder",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) AccentWash else SurfaceTile,
        animationSpec = tween(160),
        label = "styleTileContainer",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 1.5.dp else 1.dp,
        animationSpec = tween(160),
        label = "styleTileBorderWidth",
    )

    val label = stringResource(
        when (style) {
            ClockStyle.MINI -> R.string.style_mini
            ClockStyle.MIDI -> R.string.style_midi
            ClockStyle.CHIBI -> R.string.style_chibi
        },
    )
    val a11yLabel = stringResource(R.string.style_a11y, label)

    Box(
        modifier = modifier
            .height(142.dp)
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape)
            .selectable(selected = selected, onClick = onClick)
            .semantics { contentDescription = a11yLabel },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                ClockSample(style = style, digitHeight = 56.dp)
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) Periwinkle else PeriwinkleMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(SkyAccent),
                contentAlignment = Alignment.Center,
            ) {
                CheckGlyph(size = 11.dp, color = OnSky)
            }
        }
    }
}
