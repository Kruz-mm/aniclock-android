package dev.kruz.aniclock.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Four rounded tiles — a home-screen widget pictogram. */
@Composable
fun WidgetGlyph(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension
        val pad = unit * 0.06f
        val gap = unit * 0.14f
        val cell = (unit - 2 * pad - gap) / 2f
        val radius = CornerRadius(cell * 0.32f)
        val stroke = Stroke(width = unit * 0.095f)

        drawRoundRect(color, Offset(pad, pad), Size(cell, cell), radius)
        drawRoundRect(color, Offset(pad + cell + gap, pad), Size(cell, cell), radius, style = stroke)
        drawRoundRect(color, Offset(pad, pad + cell + gap), Size(cell, cell), radius, style = stroke)
        drawRoundRect(color, Offset(pad + cell + gap, pad + cell + gap), Size(cell, cell), radius)
    }
}

/** Crisp check mark used on selected style tiles and chips. */
@Composable
fun CheckGlyph(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.17f
        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.54f)
            lineTo(w * 0.41f, h * 0.78f)
            lineTo(w * 0.86f, h * 0.24f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/** Minimal radio indicator (outer ring + inner dot) for the time-zone sheet. */
@Composable
fun RadioMark(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    activeColor: Color = LocalContentColor.current,
    idleColor: Color = activeColor,
) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val center = Offset(w / 2f, w / 2f)
        val ringRadius = w * 0.42f
        val ringStroke = w * 0.09f
        if (selected) {
            drawCircle(activeColor, radius = ringRadius, center = center, style = Stroke(ringStroke))
            drawCircle(activeColor, radius = w * 0.22f, center = center)
        } else {
            drawCircle(idleColor, radius = ringRadius, center = center, style = Stroke(ringStroke))
        }
    }
}
