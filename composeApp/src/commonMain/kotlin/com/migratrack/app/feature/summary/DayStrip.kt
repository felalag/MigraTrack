package com.migratrack.app.feature.summary

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.migratrack.app.generated.resources.Res
import com.migratrack.app.generated.resources.strip_legend_migraine
import com.migratrack.app.generated.resources.strip_legend_not_tracked
import com.migratrack.app.generated.resources.strip_legend_pain_free
import com.migratrack.app.ui.components.MtText
import com.migratrack.app.ui.stringResource
import com.migratrack.app.ui.theme.MtColors
import com.migratrack.app.ui.theme.MtSpacing
import com.migratrack.app.ui.theme.MtTheme
import com.migratrack.domain.analytics.SummaryDay

enum class StripDay(val color: Color) {
    Attack(MtColors.Pink),
    PainFree(MtColors.Green),
    NotTracked(MtColors.TextSecondary),
}

fun SummaryDay.toStripDay(): StripDay = when {
    isMigraineDay -> StripDay.Attack
    isTracked -> StripDay.PainFree
    else -> StripDay.NotTracked
}

/** The hole of a migraine mark and the dot of a not-tracked mark have this share of the short side as diameter. */
private const val MARK_CORE = 0.4f

/**
 * Draws the mark of [day] in the full size of the node. The shape tells the state, so a person does not need the color.
 * A migraine day is a ring, a pain-free day is solid, and a day that is not tracked is a small dot.
 * A node that is not square gets a pill; the hole of the ring stays a circle in its center.
 */
fun Modifier.dayMark(day: StripDay): Modifier = drawBehind {
    val short = size.minDimension
    val pill = CornerRadius(short / 2)
    val core = Rect(center, short * MARK_CORE / 2)
    when (day) {
        StripDay.Attack -> drawPath(
            Path().apply {
                fillType = PathFillType.EvenOdd
                addRoundRect(RoundRect(size.toRect(), pill))
                addOval(core)
            },
            day.color,
        )
        StripDay.PainFree -> drawRoundRect(day.color, cornerRadius = pill)
        StripDay.NotTracked -> drawOval(day.color, core.topLeft, core.size)
    }
}

private const val COLUMNS = 10

/** One dot per day in rows of 10, oldest first. The last day is today and has an outline. */
@Composable
fun DayStrip(days: List<StripDay>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        days.chunked(COLUMNS).forEachIndexed { row, week ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                week.forEachIndexed { column, day ->
                    val isToday = row * COLUMNS + column == days.lastIndex
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .then(if (isToday) Modifier.border(1.5.dp, MtColors.TextPrimary, CircleShape).padding(3.dp) else Modifier),
                    ) {
                        Box(Modifier.fillMaxSize().dayMark(day))
                    }
                }
                // Keeps the dots of a short last row as wide as the others.
                repeat(COLUMNS - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun DayStripLegend(modifier: Modifier = Modifier) {
    FlowRow(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        LegendItem(stringResource(Res.string.strip_legend_migraine), StripDay.Attack)
        LegendItem(stringResource(Res.string.strip_legend_pain_free), StripDay.PainFree)
        LegendItem(stringResource(Res.string.strip_legend_not_tracked), StripDay.NotTracked)
    }
}

/** The mark of [day] at the size of a legend. It grows with the text size, so the small dot stays visible. */
@Composable
fun LegendMark(day: StripDay) {
    Box(Modifier.size(with(LocalDensity.current) { 10.sp.toDp() }).dayMark(day))
}

@Composable
private fun LegendItem(text: String, day: StripDay) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        LegendMark(day)
        Spacer(Modifier.width(6.dp))
        MtText(text, MtTheme.type.subhead, color = MtColors.Caption, maxLines = 1)
    }
}
