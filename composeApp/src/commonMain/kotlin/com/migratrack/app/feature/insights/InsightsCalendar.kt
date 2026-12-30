package com.migratrack.app.feature.insights

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import com.migratrack.app.generated.resources.Res
import com.migratrack.app.generated.resources.calendar_choose_month_a11y
import com.migratrack.app.generated.resources.calendar_day_a11y
import com.migratrack.app.generated.resources.calendar_day_episode_count
import com.migratrack.app.generated.resources.calendar_day_episodes
import com.migratrack.app.generated.resources.calendar_day_header
import com.migratrack.app.generated.resources.calendar_day_no_episodes
import com.migratrack.app.generated.resources.calendar_day_not_available
import com.migratrack.app.generated.resources.calendar_day_not_tracked
import com.migratrack.app.generated.resources.calendar_day_today_a11y
import com.migratrack.app.generated.resources.calendar_edit_episode_details
import com.migratrack.app.generated.resources.calendar_medication
import com.migratrack.app.generated.resources.calendar_next_month
import com.migratrack.app.generated.resources.calendar_out_of_ten
import com.migratrack.app.generated.resources.calendar_peak_intensity
import com.migratrack.app.generated.resources.calendar_previous_month
import com.migratrack.app.generated.resources.common_date_at_time
import com.migratrack.app.generated.resources.common_delete_episode
import com.migratrack.app.generated.resources.common_log_migraine_episode
import com.migratrack.app.generated.resources.common_none
import com.migratrack.app.ui.Dates
import com.migratrack.app.ui.ListSeparator
import com.migratrack.app.ui.Numbers
import com.migratrack.app.ui.components.Card
import com.migratrack.app.ui.components.DestructiveButton
import com.migratrack.app.ui.components.MtText
import com.migratrack.app.ui.components.PrimaryButton
import com.migratrack.app.ui.components.pressFeedback
import com.migratrack.app.ui.components.touchArea
import com.migratrack.app.ui.icons.Icon
import com.migratrack.app.ui.icons.Symbols
import com.migratrack.app.ui.pluralStringResource
import com.migratrack.app.ui.resolve
import com.migratrack.app.ui.stringResource
import com.migratrack.app.ui.text
import com.migratrack.app.ui.theme.MtColors
import com.migratrack.app.ui.theme.MtRadius
import com.migratrack.app.ui.theme.MtSpacing
import com.migratrack.app.ui.theme.MtTheme
import com.migratrack.app.ui.uppercaseInAppLanguage
import com.migratrack.domain.analytics.CalendarDay
import com.migratrack.domain.analytics.DayEpisodes
import com.migratrack.domain.analytics.MonthCalendar
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minus
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.yearMonth

private val CellGap = 6.dp

/** A day takes the taps on half of the gap to each neighbour, so its touch area is [MtSpacing.minTouch] high. */
private val CellHeight = MtSpacing.minTouch - CellGap

/**
 * The month calendar under the Insights chart. The grid follows a horizontal swipe to the next or the previous month,
 * as in the system calendars; a tap on the title opens month and year wheels.
 */
@Composable
fun CalendarCard(
    month: YearMonth,
    lastMonth: YearMonth,
    calendarOf: (YearMonth) -> MonthCalendar,
    selected: LocalDate?,
    day: DayEpisodes?,
    timeZone: TimeZone,
    onShowMonth: (YearMonth) -> Unit,
    onPickMonth: () -> Unit,
    onSelect: (LocalDate) -> Unit,
    onEdit: (DayEpisodes) -> Unit,
    onDelete: (DayEpisodes) -> Unit,
    onLog: (LocalDate) -> Unit,
) {
    // The pages count back from the last month, so a new last month needs a new pager.
    val pager = key(lastMonth) { rememberPagerState(initialPage = month.page(lastMonth)) { MONTH_PAGES } }
    val shown by rememberUpdatedState(month)
    val showMonth by rememberUpdatedState(onShowMonth)
    LaunchedEffect(pager, month) {
        if (pager.settledPage != month.page(lastMonth)) pager.scrollToPage(month.page(lastMonth))
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.drop(1).collect { page ->
            val settled = monthAt(page, lastMonth)
            if (settled != shown) showMonth(settled)
        }
    }
    Card(bordered = true, contentPadding = PaddingValues(MtSpacing.md)) {
        CalendarHeader(monthAt(pager.currentPage, lastMonth), onPickMonth)
        Spacer(Modifier.height(MtSpacing.md))
        MonthPager(pager, lastMonth, calendarOf, selected, onSelect)
        DayPreviewSlot(day) { shownDay ->
            DayPreview(shownDay, timeZone, onEdit, onDelete, onLog)
        }
    }
}

/** A century back from the last month. */
private const val MONTH_PAGES = 1200

private fun monthAt(page: Int, lastMonth: YearMonth): YearMonth = lastMonth.minus(MONTH_PAGES - 1 - page, DateTimeUnit.MONTH)

private fun YearMonth.page(lastMonth: YearMonth): Int = (MONTH_PAGES - 1 - monthsUntil(lastMonth)).coerceIn(0, MONTH_PAGES - 1)

@Composable
private fun MonthPager(
    pager: PagerState,
    lastMonth: YearMonth,
    calendarOf: (YearMonth) -> MonthCalendar,
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
) {
    val previousMonth = stringResource(Res.string.calendar_previous_month)
    val nextMonth = stringResource(Res.string.calendar_next_month)
    val scope = rememberCoroutineScope()
    val edge = remember { EdgeStretch() }
    fun turn(pages: Int): Boolean {
        scope.launch { pager.animateScrollToPage(pager.currentPage + pages) }
        return true
    }
    Column(
        Modifier.semantics {
            customActions = buildList {
                if (pager.canScrollBackward) add(CustomAccessibilityAction(previousMonth) { turn(-1) })
                if (pager.canScrollForward) add(CustomAccessibilityAction(nextMonth) { turn(1) })
            }
        },
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CellGap)) {
            remember(calendarOf, lastMonth) { calendarOf(lastMonth).weekdays }.forEach { weekday ->
                MtText(
                    Dates.narrowWeekday(weekday),
                    MtTheme.type.caption,
                    color = MtColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(vertical = MtSpacing.xs),
                )
            }
        }
        HorizontalPager(
            state = pager,
            // The pager clips its pages, so it leaves room for the ring of a picked day and for the touch areas of the cells.
            modifier = Modifier
                .outset(MtSpacing.md)
                .nestedScroll(edge)
                .graphicsLayer { translationX = edge.offset },
            key = { it },
        ) { page ->
            val month = monthAt(page, lastMonth)
            val calendar = remember(calendarOf, month) { calendarOf(month) }
            Box(Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs)) {
                DayGrid(calendar, selected?.takeIf { it.yearMonth == month }, onSelect)
            }
        }
    }
}

private fun Modifier.outset(horizontal: Dp): Modifier = layout { measurable, constraints ->
    val extra = horizontal.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = 2 * extra))
    layout(placeable.width - 2 * extra, placeable.height) { placeable.place(-extra, 0) }
}

/** Lets the grid give a little past the last month. It also keeps that drag from the tab pager around the calendar. */
private class EdgeStretch : NestedScrollConnection {
    var offset by mutableFloatStateOf(0f)
        private set

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (offset == 0f || sign(available.x) == sign(offset)) return Offset.Zero
        val back = if (abs(available.x) < abs(offset)) available.x else -offset
        offset += back
        return Offset(back, 0f)
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source == NestedScrollSource.UserInput) offset += available.x / (3f + abs(offset) / 20f)
        return Offset(available.x, 0f)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (offset == 0f) return Velocity.Zero
        animate(offset, 0f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) { value, _ -> offset = value }
        return Velocity(available.x, 0f)
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = Velocity(available.x, 0f)
}

/** Opens and closes the preview smoothly. The last day stays while the slot closes. */
@Composable
private fun DayPreviewSlot(day: DayEpisodes?, content: @Composable (DayEpisodes) -> Unit) {
    var last by remember { mutableStateOf(day) }
    if (day != null) last = day
    AnimatedVisibility(
        visible = day != null,
        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
    ) {
        Box(Modifier.padding(top = MtSpacing.md)) { last?.let { content(it) } }
    }
}

@Composable
private fun CalendarHeader(shown: YearMonth, onPickMonth: () -> Unit) {
    val month = Dates.monthYear(shown)
    val description = stringResource(Res.string.calendar_choose_month_a11y, month)
    val title = MtTheme.type.title2.copy(fontWeight = FontWeight.Bold)
    val press = remember { MutableInteractionSource() }
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
        Row(
            Modifier
                .touchArea(press, vertical = (MtSpacing.minTouch - TitleLine) / 2, onClick = onPickMonth)
                .heightIn(min = TitleLine)
                .semantics(mergeDescendants = true) {
                    contentDescription = description
                    role = Role.Button
                }
                .pressFeedback(press),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Symbols.CalendarMonth, tint = MtColors.PinkSoft, size = 20.dp)
            Spacer(Modifier.width(MtSpacing.sm))
            MtText(
                month,
                title,
                maxLines = 1,
                // With an ellipsis, Compose on iOS reports no overflow, and the auto size then keeps the largest font.
                overflow = TextOverflow.Clip,
                autoSize = TextAutoSize.StepBased(minFontSize = MinTitleSize, maxFontSize = title.fontSize),
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(Symbols.ExpandMore, tint = MtColors.TextSecondary, size = 18.dp)
        }
        Box(Modifier.fillMaxWidth().height(0.5.dp).background(Color.White.copy(alpha = 0.05f)))
    }
}

private val MinTitleSize = 15.sp

/** The line height of the month title at the default text size. Smaller text does not shrink the touch area. */
private val TitleLine = 24.dp

@Composable
private fun DayGrid(calendar: MonthCalendar, selected: LocalDate?, onSelect: (LocalDate) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(CellGap)) {
        val weeks = calendar.days.chunked(7)
        weeks.forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(CellGap)) {
                week.forEach { day -> DayCell(day, day.date == selected, onSelect, Modifier.weight(1f)) }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        // Every month takes six rows, so the page under the calendar keeps its place.
        repeat(6 - weeks.size) { Spacer(Modifier.height(CellHeight)) }
    }
}

/** A day of the grid, drawn as the screens draw attack days, the picked day, and the rest. */
@Composable
private fun DayCell(day: CalendarDay, selected: Boolean, onSelect: (LocalDate) -> Unit, modifier: Modifier) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(MtRadius.sm)
    val attack = day.inMonth && day.isMigraineDay
    val selectable = day.inMonth && !day.isFuture
    val fill = when {
        selected && attack -> MtColors.Pink
        selected -> MtColors.ControlHigh
        attack -> MtColors.Pink.copy(alpha = 0.15f)
        day.isToday -> MtColors.Control
        else -> Color.Transparent
    }
    val textColor = when {
        !day.inMonth -> MtColors.TextTertiary
        day.isFuture -> MtColors.TextSecondary
        selected -> MtColors.TextPrimary
        attack -> MtColors.PinkSoft
        !day.isTracked -> MtColors.TextSecondary
        else -> MtColors.TextPrimary
    }
    val ring = if (attack) MtColors.Pink else Color.White.copy(alpha = 0.8f)
    val spoken = day.spoken()
    val press = remember { MutableInteractionSource() }
    Box(
        modifier
            .then(
                if (selectable) {
                    Modifier.touchArea(press, horizontal = CellGap / 2, vertical = CellGap / 2) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onSelect(day.date)
                    }
                } else {
                    Modifier
                },
            )
            .height(CellHeight)
            .then(
                if (selectable) {
                    Modifier
                        .semantics(mergeDescendants = true) {
                            contentDescription = spoken
                            this.selected = selected
                        }
                        .pressFeedback(press, pressedScale = 0.95f)
                } else {
                    Modifier.semantics { contentDescription = spoken }
                },
            )
            .then(if (selected) Modifier.ring(ring) else Modifier)
            .clip(shape)
            .background(fill)
            .then(if (attack && !selected) Modifier.border(1.dp, MtColors.Pink.copy(alpha = 0.4f), shape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        MtText(
            Numbers.integer(day.date.day),
            MtTheme.type.subhead.copy(fontWeight = if (attack || selected) FontWeight.Bold else FontWeight.SemiBold),
            color = textColor,
        )
        if (attack) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(6.dp)
                    .background(if (selected) Color.White else MtColors.Pink, CircleShape),
            )
        }
    }
}

/** A 2 pt ring 2 pt outside the cell, as CSS ring-offset draws it. */
private fun Modifier.ring(color: Color): Modifier = drawBehind {
    val stroke = 2.dp.toPx()
    val inset = 2.dp.toPx() + stroke / 2
    drawRoundRect(
        color = color,
        topLeft = Offset(-inset, -inset),
        size = Size(size.width + 2 * inset, size.height + 2 * inset),
        cornerRadius = CornerRadius(MtRadius.sm.toPx() + inset),
        style = Stroke(stroke),
    )
}

@Composable
private fun CalendarDay.spoken(): String {
    val name = Dates.weekdayMonthDay(date)
    val detail = when {
        !inMonth || isFuture -> stringResource(Res.string.calendar_day_not_available)
        !isTracked -> stringResource(Res.string.calendar_day_not_tracked)
        attacks == 0 -> stringResource(Res.string.calendar_day_no_episodes)
        else -> pluralStringResource(Res.plurals.calendar_day_episodes, attacks, Numbers.integer(attacks), Numbers.integer(peak?.value ?: 0))
    }
    return stringResource(if (isToday) Res.string.calendar_day_today_a11y else Res.string.calendar_day_a11y, name, detail)
}

/** The picked day: its episodes with Edit and Delete, or Log for a day without one. */
@Composable
private fun DayPreview(
    day: DayEpisodes,
    timeZone: TimeZone,
    onEdit: (DayEpisodes) -> Unit,
    onDelete: (DayEpisodes) -> Unit,
    onLog: (LocalDate) -> Unit,
) {
    if (day.episodes.isEmpty()) {
        PrimaryButton(
            stringResource(Res.string.common_log_migraine_episode),
            onClick = { onLog(day.date) },
            icon = Symbols.Add,
            height = 56.dp,
            modifier = Modifier.padding(top = MtSpacing.sm),
        )
        return
    }
    val shape = RoundedCornerShape(MtRadius.md)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MtColors.CardRaised)
            .border(1.dp, Color.White.copy(alpha = 0.1f), shape)
            .padding(MtSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val detail = day.episodes.singleOrNull()
            ?.let { episode ->
                val start = episode.startedAt.toLocalDateTime(timeZone)
                if (start.date == day.date) Dates.time(start) else stringResource(Res.string.common_date_at_time, Dates.monthDay(start.date), Dates.time(start))
            }
            ?: pluralStringResource(Res.plurals.calendar_day_episode_count, day.episodes.size, Numbers.integer(day.episodes.size))
        MtText(stringResource(Res.string.calendar_day_header, Dates.weekdayMonthDay(day.date), detail).uppercaseInAppLanguage(), MtTheme.type.caption, color = MtColors.BrandLabel)
        PreviewTile(Symbols.Bolt, stringResource(Res.string.calendar_peak_intensity)) {
            Row(verticalAlignment = Alignment.Bottom) {
                MtText(day.peak?.value?.let(Numbers::integer) ?: "–", MtTheme.type.bodyStrong.copy(fontWeight = FontWeight.Bold), color = MtColors.PinkSoft)
                Spacer(Modifier.width(MtSpacing.xs))
                MtText(stringResource(Res.string.calendar_out_of_ten), MtTheme.type.subhead.copy(fontWeight = FontWeight.Normal), color = MtColors.TextSecondary)
            }
        }
        PreviewTile(Symbols.Medication, stringResource(Res.string.calendar_medication)) {
            MtText(day.medications.map { it.text.resolve() }.joinToString(ListSeparator).ifEmpty { stringResource(Res.string.common_none) }, MtTheme.type.bodyStrong, color = MtColors.TextPrimary)
        }
        PrimaryButton(stringResource(Res.string.calendar_edit_episode_details), onClick = { onEdit(day) }, icon = Symbols.Edit, height = 56.dp)
        DestructiveButton(stringResource(Res.string.common_delete_episode), onClick = { onDelete(day) })
    }
}

@Composable
private fun PreviewTile(icon: ImageVector, label: String, value: @Composable () -> Unit) {
    val shape = RoundedCornerShape(MtRadius.sm)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MtColors.Card)
            .border(1.dp, Color.White.copy(alpha = 0.05f), shape)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, tint = MtColors.PinkSoft, size = 18.dp)
        Spacer(Modifier.width(MtSpacing.sm))
        Column {
            MtText(label, MtTheme.type.subhead.copy(fontWeight = FontWeight.Normal), color = MtColors.TextSecondary)
            value()
        }
    }
}
