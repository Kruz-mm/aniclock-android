package dev.kruz.aniclock.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kruz.aniclock.R
import dev.kruz.aniclock.data.ClockBackground
import dev.kruz.aniclock.data.ClockSettings
import dev.kruz.aniclock.data.FrostBlur
import dev.kruz.aniclock.data.clockFace
import dev.kruz.aniclock.data.formatUtcOffset
import dev.kruz.aniclock.data.zoneOffsetLabel
import dev.kruz.aniclock.ui.components.BackgroundPicker
import dev.kruz.aniclock.ui.components.HeroStage
import dev.kruz.aniclock.ui.components.StylePicker
import dev.kruz.aniclock.ui.components.TimezoneSheet
import dev.kruz.aniclock.ui.components.WidgetGlyph
import dev.kruz.aniclock.ui.theme.Hairline
import dev.kruz.aniclock.ui.theme.HairlineStrong
import dev.kruz.aniclock.ui.theme.Ink
import dev.kruz.aniclock.ui.theme.InkElevated
import dev.kruz.aniclock.ui.theme.Mint
import dev.kruz.aniclock.ui.theme.OnSky
import dev.kruz.aniclock.ui.theme.Periwinkle
import dev.kruz.aniclock.ui.theme.PeriwinkleFaint
import dev.kruz.aniclock.ui.theme.PeriwinkleMuted
import dev.kruz.aniclock.ui.theme.SkyAccent
import dev.kruz.aniclock.ui.theme.SurfaceTileStrong
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.roundToInt

/**
 * The whole app UI. It is a pure function of [settings], the current [now], the device time zone
 * and the number of placed widgets, which keeps it previewable and screenshot-testable.
 */
@Composable
fun AniclockScreen(
    settings: ClockSettings,
    now: Instant,
    systemZone: ZoneId,
    widgetCount: Int,
    onSettingsChange: (ClockSettings) -> Unit,
    onRequestAddWidget: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    var showTimezoneSheet by rememberSaveable { mutableStateOf(false) }
    var showManualAddSheet by rememberSaveable { mutableStateOf(false) }

    val face = settings.clockFace(now, systemZone)
    val previewA11y = stringResource(R.string.widget_content_description, face.timeText)
    val density = LocalDensity.current
    var bottomBarHeight by remember { mutableStateOf(0.dp) }

    Box(modifier = modifier.fillMaxSize().background(Ink)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 0.dp,
                    bottom = bottomBarHeight + 16.dp,
                ),
            ) {
                item(key = "header") {
                    Header()
                }

                item(key = "hero") {
                    HeroStage(
                        settings = settings,
                        face = face,
                        digitHeight = 88.dp,
                        contentDescription = previewA11y,
                    )
                    Text(
                        text = stringResource(R.string.preview_caption),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PeriwinkleMuted,
                        modifier = Modifier.padding(start = 4.dp, top = 12.dp),
                    )
                }

                item(key = "style") {
                    SectionTitle(stringResource(R.string.section_style_digits))
                    StylePicker(
                        selected = settings.style,
                        onSelect = { style -> onSettingsChange(settings.copy(style = style)) },
                    )
                    Text(
                        text = stringResource(R.string.background_label),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                        ),
                        color = Periwinkle,
                        modifier = Modifier.padding(top = 10.dp, bottom = 10.dp),
                    )
                    BackgroundPicker(
                        selected = settings.background,
                        onSelect = { background ->
                            onSettingsChange(settings.copy(background = background))
                        },
                    )
                    if (settings.background == ClockBackground.FROSTED_GLASS) {
                        BlurSlider(
                            blur = settings.frostBlur,
                            onBlurChange = { blur ->
                                onSettingsChange(settings.copy(frostBlur = blur))
                            },
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    InfoNote(stringResource(R.string.widget_fit_note))
                }

                item(key = "time") {
                    SectionTitle(stringResource(R.string.section_time))
                    ToggleRow(
                        title = stringResource(R.string.toggle_24h_title),
                        subtitle = stringResource(R.string.toggle_24h_subtitle),
                        checked = settings.use24Hour,
                        onCheckedChange = { onSettingsChange(settings.copy(use24Hour = it)) },
                    )
                    SettingDivider()
                    ToggleRow(
                        title = stringResource(R.string.toggle_leading_zero_title),
                        subtitle = stringResource(R.string.toggle_leading_zero_subtitle),
                        checked = settings.leadingZeroHour,
                        onCheckedChange = { onSettingsChange(settings.copy(leadingZeroHour = it)) },
                    )
                    SettingDivider()
                    TimezoneRow(
                        settings = settings,
                        systemZone = systemZone,
                        now = now,
                        onClick = { showTimezoneSheet = true },
                    )
                }

                item(key = "credits") {
                    Spacer(Modifier.height(24.dp))
                    SettingDivider()
                    Credits()
                }
            }
        }

        BottomActionBar(
            widgetCount = widgetCount,
            onAddWidget = {
                val launchedPicker = onRequestAddWidget()
                if (!launchedPicker) showManualAddSheet = true
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { bottomBarHeight = with(density) { it.height.toDp() } },
        )
    }

    if (showTimezoneSheet) {
        TimezoneSheet(
            settings = settings,
            systemZone = systemZone,
            now = now,
            onSelectSystem = { onSettingsChange(settings.copy(zoneOverrideHours = null)) },
            onSelectOffset = { hours -> onSettingsChange(settings.copy(zoneOverrideHours = hours)) },
            onDone = { showTimezoneSheet = false },
            onDismissRequest = { showTimezoneSheet = false },
        )
    }

    if (showManualAddSheet) {
        ManualAddSheet(onDismiss = { showManualAddSheet = false })
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.app_mark),
            contentDescription = null,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp)),
        )
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = Periwinkle,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = PeriwinkleMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = Periwinkle,
        modifier = Modifier.padding(top = 26.dp, bottom = 12.dp),
    )
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(thickness = 1.dp, color = Hairline)
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, lineHeight = 22.sp),
                color = Periwinkle,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = PeriwinkleMuted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Ink,
                checkedTrackColor = SkyAccent,
                checkedBorderColor = SkyAccent,
                checkedIconColor = Ink,
                uncheckedThumbColor = PeriwinkleMuted,
                uncheckedTrackColor = SurfaceTileStrong,
                uncheckedBorderColor = HairlineStrong,
                uncheckedIconColor = PeriwinkleMuted,
            ),
        )
    }
}

@Composable
private fun BlurSlider(
    blur: Int,
    onBlurChange: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.frost_blur_label),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, lineHeight = 22.sp),
                color = Periwinkle,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = blur.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = SkyAccent,
            )
        }
        Slider(
            value = blur.toFloat(),
            onValueChange = { value ->
                onBlurChange(value.roundToInt().coerceIn(FrostBlur.MIN, FrostBlur.MAX))
            },
            valueRange = FrostBlur.MIN.toFloat()..FrostBlur.MAX.toFloat(),
            steps = FrostBlur.MAX - FrostBlur.MIN - 1,
            colors = SliderDefaults.colors(
                thumbColor = SkyAccent,
                activeTrackColor = SkyAccent,
                inactiveTrackColor = HairlineStrong,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            ),
        )
        Text(
            text = stringResource(R.string.frost_blur_hint),
            style = MaterialTheme.typography.bodySmall,
            color = PeriwinkleFaint,
        )
    }
}

@Composable
private fun InfoNote(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 2.dp, start = 2.dp, end = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(SkyAccent),
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = PeriwinkleFaint,
        )
    }
}

@Composable
private fun TimezoneRow(
    settings: ClockSettings,
    systemZone: ZoneId,
    now: Instant,
    onClick: () -> Unit,
) {
    val summary = settings.zoneOverrideHours?.let { hours ->
        stringResource(R.string.zone_row_fixed, formatUtcOffset(ZoneOffset.ofHours(hours)))
    } ?: stringResource(R.string.zone_row_system, zoneOffsetLabel(systemZone, now))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.zone_row_title),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, lineHeight = 22.sp),
                color = Periwinkle,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = PeriwinkleMuted,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.zone_change),
            style = MaterialTheme.typography.labelLarge,
            color = SkyAccent,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun Credits() {
    val uriHandler = LocalUriHandler.current
    Column(modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)) {
        Text(
            text = stringResource(R.string.credits_art),
            style = MaterialTheme.typography.labelSmall,
            color = PeriwinkleFaint,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.credits_original),
            style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.Underline),
            color = PeriwinkleMuted,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable(role = Role.Button) {
                    uriHandler.openUri("https://github.com/charlie0129/aniclock")
                }
                .padding(vertical = 4.dp),
        )
    }
}

@Composable
private fun BottomActionBar(
    widgetCount: Int,
    onAddWidget: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Soft fade so scrolling content dissolves into the action area instead of being cut off.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Ink))),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Ink)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
            ) {
                Row(
                    modifier = Modifier.padding(start = 2.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (widgetCount > 0) Mint else PeriwinkleFaint),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (widgetCount > 0) R.string.status_added else R.string.status_not_added,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (widgetCount > 0) Mint else PeriwinkleMuted,
                    )
                }
                Button(
                    onClick = onAddWidget,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkyAccent,
                        contentColor = OnSky,
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                ) {
                    WidgetGlyph(size = 20.dp, color = OnSky)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(
                            if (widgetCount > 0) R.string.action_add_another else R.string.action_add_widget,
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = OnSky,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualAddSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        ) {
            Text(
                text = stringResource(R.string.manual_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Periwinkle,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.manual_sheet_body),
                style = MaterialTheme.typography.bodyLarge,
                color = PeriwinkleMuted,
            )
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onDismiss,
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
                    text = stringResource(R.string.manual_sheet_confirm),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
