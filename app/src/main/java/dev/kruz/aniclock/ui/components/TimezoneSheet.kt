package dev.kruz.aniclock.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.kruz.aniclock.R
import dev.kruz.aniclock.data.ClockSettings
import dev.kruz.aniclock.data.clockFace
import dev.kruz.aniclock.data.formatUtcOffset
import dev.kruz.aniclock.data.zoneOffsetLabel
import dev.kruz.aniclock.ui.theme.AccentWash
import dev.kruz.aniclock.ui.theme.Hairline
import dev.kruz.aniclock.ui.theme.InkElevated
import dev.kruz.aniclock.ui.theme.OnSky
import dev.kruz.aniclock.ui.theme.Periwinkle
import dev.kruz.aniclock.ui.theme.PeriwinkleFaint
import dev.kruz.aniclock.ui.theme.PeriwinkleMuted
import dev.kruz.aniclock.ui.theme.SkyAccent
import dev.kruz.aniclock.ui.theme.SurfaceTile
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** Bottom sheet for choosing the device time zone or a fixed UTC offset. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimezoneSheet(
    settings: ClockSettings,
    systemZone: ZoneId,
    now: Instant,
    onSelectSystem: () -> Unit,
    onSelectOffset: (Int) -> Unit,
    onDone: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val previewTime = settings.clockFace(now, systemZone).timeText

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = InkElevated,
        contentColor = Periwinkle,
        tonalElevation = 0.dp,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        ) {
            Text(
                text = stringResource(R.string.zone_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Periwinkle,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.zone_sheet_subtitle, previewTime),
                style = MaterialTheme.typography.bodyMedium,
                color = PeriwinkleMuted,
            )
            Spacer(Modifier.height(20.dp))

            SystemZoneRow(
                selected = settings.zoneOverrideHours == null,
                offsetLabel = zoneOffsetLabel(systemZone, now),
                onClick = onSelectSystem,
            )

            Spacer(Modifier.height(22.dp))
            Text(
                text = stringResource(R.string.zone_fixed_label),
                style = MaterialTheme.typography.labelMedium,
                color = PeriwinkleMuted,
            )
            Spacer(Modifier.height(10.dp))

            ClockSettings.ZONE_OFFSETS.chunked(4).forEach { rowOffsets ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowOffsets.forEach { hours ->
                        OffsetChip(
                            hours = hours,
                            selected = settings.zoneOverrideHours == hours,
                            onClick = { onSelectOffset(hours) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(4 - rowOffsets.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SkyAccent,
                    contentColor = OnSky,
                ),
            ) {
                Text(
                    text = stringResource(R.string.zone_done),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun SystemZoneRow(
    selected: Boolean,
    offsetLabel: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val container by animateColorAsState(
        targetValue = if (selected) AccentWash else SurfaceTile,
        animationSpec = tween(160),
        label = "systemZoneContainer",
    )
    val border by animateColorAsState(
        targetValue = if (selected) SkyAccent else Hairline,
        animationSpec = tween(160),
        label = "systemZoneBorder",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape)
            .selectable(selected = selected, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioMark(
            selected = selected,
            activeColor = SkyAccent,
            idleColor = PeriwinkleFaint,
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.zone_system_title),
                style = MaterialTheme.typography.titleSmall,
                color = Periwinkle,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.zone_system_subtitle, offsetLabel),
                style = MaterialTheme.typography.bodyMedium,
                color = PeriwinkleMuted,
            )
        }
    }
}

@Composable
private fun OffsetChip(
    hours: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val container by animateColorAsState(
        targetValue = if (selected) SkyAccent else SurfaceTile,
        animationSpec = tween(140),
        label = "offsetChipContainer",
    )
    val border by animateColorAsState(
        targetValue = if (selected) SkyAccent else Hairline,
        animationSpec = tween(140),
        label = "offsetChipBorder",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) OnSky else PeriwinkleMuted,
        animationSpec = tween(140),
        label = "offsetChipContent",
    )
    val a11y = stringResource(
        R.string.zone_chip_a11y,
        formatUtcOffset(ZoneOffset.ofHours(hours)),
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape)
            .selectable(selected = selected, onClick = onClick)
            .semantics { contentDescription = a11y },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = shortOffsetLabel(hours),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
        )
    }
}

/** Compact chip label: `UTC+3`, `UTC−5`, `UTC+0`. */
internal fun shortOffsetLabel(hours: Int): String = when {
    hours > 0 -> "UTC+$hours"
    hours < 0 -> "UTC−${-hours}"
    else -> "UTC+0"
}
