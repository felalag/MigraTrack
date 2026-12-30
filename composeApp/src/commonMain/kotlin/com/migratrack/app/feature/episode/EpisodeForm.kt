package com.migratrack.app.feature.episode

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.migratrack.app.generated.resources.Res
import com.migratrack.app.generated.resources.common_add_trigger
import com.migratrack.app.generated.resources.common_clear
import com.migratrack.app.generated.resources.common_possible_triggers
import com.migratrack.app.generated.resources.episode_acute_therapy
import com.migratrack.app.generated.resources.episode_add_medication_row
import com.migratrack.app.generated.resources.episode_aura_symptoms
import com.migratrack.app.generated.resources.episode_cranial_epicenter
import com.migratrack.app.generated.resources.episode_end
import com.migratrack.app.generated.resources.episode_end_not_recorded
import com.migratrack.app.generated.resources.episode_end_ongoing
import com.migratrack.app.generated.resources.episode_pain_intensity_index
import com.migratrack.app.generated.resources.episode_start
import com.migratrack.app.generated.resources.episode_start_now
import com.migratrack.app.ui.Dates
import com.migratrack.app.ui.accent
import com.migratrack.app.ui.classText
import com.migratrack.app.ui.components.AddRow
import com.migratrack.app.ui.components.Card
import com.migratrack.app.ui.components.MedicationCard
import com.migratrack.app.ui.components.MtText
import com.migratrack.app.ui.components.PainScale
import com.migratrack.app.ui.components.Panes
import com.migratrack.app.ui.components.PrimaryButton
import com.migratrack.app.ui.components.RegionOption
import com.migratrack.app.ui.components.SelectableCapsule
import com.migratrack.app.ui.components.TextAction
import com.migratrack.app.ui.components.pressable
import com.migratrack.app.ui.icon
import com.migratrack.app.ui.icons.Icon
import com.migratrack.app.ui.icons.Symbols
import com.migratrack.app.ui.nameText
import com.migratrack.app.ui.resolve
import com.migratrack.app.ui.stringResource
import com.migratrack.app.ui.theme.MtColors
import com.migratrack.app.ui.theme.MtSpacing
import com.migratrack.app.ui.theme.MtTheme
import com.migratrack.app.ui.theme.isLargeText
import com.migratrack.app.ui.title
import com.migratrack.app.ui.uppercaseInAppLanguage
import com.migratrack.domain.model.CranialRegion
import com.migratrack.domain.model.Symptom
import com.migratrack.domain.model.Trigger
import com.migratrack.domain.usecase.EpisodeDraft
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * The cards of the Log Episode and Edit Episode screens, then the screen's [actions].
 * In a wide page the pain cards and the details stand side by side, and the actions end the details.
 */
@Composable
fun ColumnScope.EpisodeFormFields(
    draft: EpisodeDraft,
    baselineTriggers: List<Trigger>,
    viewModel: EpisodeFormViewModel,
    today: LocalDate,
    now: Instant,
    timeZone: TimeZone,
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    Panes(
        start = { PainFields(draft, viewModel) },
        end = {
            DetailFields(draft, baselineTriggers, viewModel, today, now, timeZone)
            actions()
        },
    )
}

/**
 * For the bottom bar of the page: only the pain intensity is required, so the user can save from the first card.
 * The empty start pane puts the button under the details in a wide page.
 */
@Composable
fun ColumnScope.SaveEpisodeButton(text: String, enabled: Boolean, onSave: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    Panes(
        start = {},
        end = {
            PrimaryButton(
                text = text,
                icon = Symbols.Save,
                enabled = enabled,
                height = 56.dp,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    onSave()
                },
            )
        },
    )
}

@Composable
private fun PainFields(draft: EpisodeDraft, viewModel: EpisodeFormViewModel) {
    Card(bordered = true, contentPadding = PaddingValues(MtSpacing.screen)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Symbols.E911Emergency, tint = MtColors.BrandLabel, size = 20.dp)
            Spacer(Modifier.width(MtSpacing.sm))
            MtText(stringResource(Res.string.episode_pain_intensity_index).uppercaseInAppLanguage(), MtTheme.type.subhead.copy(fontWeight = FontWeight.SemiBold), color = MtColors.Caption)
        }
        Spacer(Modifier.height(MtSpacing.md))
        PainScale(draft.intensity, viewModel::setIntensity)
    }

    FormSection(stringResource(Res.string.episode_cranial_epicenter), Symbols.CenterFocusStrong, MtColors.Amber, canClear = draft.region != null, onClear = viewModel::clearRegion) {
        CranialRegion.entries.chunked(if (isLargeText) 1 else 2).forEach { pair ->
            // Large text wraps a title to two lines; both tiles of a pair keep the same height.
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                pair.forEach { region ->
                    RegionOption(stringResource(region.title), draft.region == region, { viewModel.selectRegion(region) }, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
    }

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.DetailFields(
    draft: EpisodeDraft,
    baselineTriggers: List<Trigger>,
    viewModel: EpisodeFormViewModel,
    today: LocalDate,
    now: Instant,
    timeZone: TimeZone,
) {
    FormSection(stringResource(Res.string.episode_aura_symptoms), Symbols.Sensors, MtColors.Cyan, canClear = draft.symptoms.isNotEmpty(), onClear = viewModel::clearSymptoms) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm), verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
            Symptom.entries.forEach { symptom ->
                SelectableCapsule(stringResource(symptom.title), symptom.icon, symptom in draft.symptoms, { viewModel.toggleSymptom(symptom) })
            }
        }
    }

    // Violet is the specification's accent for trigger categorization; a chosen capsule takes its category color.
    FormSection(stringResource(Res.string.common_possible_triggers), Symbols.Bolt, MtColors.Purple, canClear = draft.triggers.isNotEmpty(), onClear = viewModel::clearTriggers) {
        val noted = draft.triggers.map { it.id }.toSet()
        val shown = baselineTriggers + draft.triggers.filterNot { trigger -> baselineTriggers.any { it.id == trigger.id } }
        if (shown.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm), verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                shown.forEach { trigger ->
                    SelectableCapsule(trigger.nameText.resolve(), trigger.icon, trigger.id in noted, { viewModel.toggleTrigger(trigger) }, accent = trigger.category.accent)
                }
            }
        }
        AddRow(stringResource(Res.string.common_add_trigger), MtColors.Purple, onClick = viewModel::addTrigger)
    }

    FormSection(stringResource(Res.string.episode_acute_therapy), Symbols.Pill, MtColors.Green, canClear = draft.medications.isNotEmpty(), onClear = viewModel::clearMedications) {
        draft.medications.forEachIndexed { index, (medication, takenAt) ->
            MedicationCard(
                name = medication.nameText.resolve(),
                detail = medication.classText.resolve(),
                time = takenAt?.let { Dates.dayAndTime(it.toLocalDateTime(timeZone), today) } ?: stringResource(Res.string.episode_start),
                onPickTime = { viewModel.pickTakenAt(index) },
                onRemove = { viewModel.removeMedication(index) },
            )
        }
        AddRow(stringResource(Res.string.episode_add_medication_row), MtColors.Green, onClick = viewModel::addMedication)
    }

    val start = draft.startedAt?.let { Dates.dayAndTime(it.toLocalDateTime(timeZone), today) } ?: stringResource(Res.string.episode_start_now)
    TimeRow(stringResource(Res.string.episode_start), start, onClick = viewModel::pickStart)
    val end = draft.endedAt?.let { Dates.dayAndTime(it.toLocalDateTime(timeZone), today) }
        ?: stringResource(if (draft.isOngoing(now)) Res.string.episode_end_ongoing else Res.string.episode_end_not_recorded)
    TimeRow(stringResource(Res.string.episode_end), end, onClick = viewModel::pickEnd)
}

@Composable
private fun FormSection(
    title: String,
    icon: ImageVector,
    accent: Color,
    canClear: Boolean,
    onClear: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(contentPadding = PaddingValues(MtSpacing.screen)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, tint = accent, size = 20.dp)
            Spacer(Modifier.width(MtSpacing.sm))
            MtText(title, MtTheme.type.bodyStrong.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f).semantics { heading() })
            if (!isLargeText) {
                // The hidden button keeps its space, so the title does not wrap differently after the first choice.
                val shown = if (canClear) Modifier else Modifier.alpha(0f).clearAndSetSemantics {}
                TextAction(stringResource(Res.string.common_clear), accent, onClear, shown, enabled = canClear)
            }
        }
        Spacer(Modifier.height(MtSpacing.sm))
        Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.sm), content = content)
        // Large text needs the full width for the title. At the end of the card, the button does not move the choices.
        if (isLargeText && canClear) {
            TextAction(stringResource(Res.string.common_clear), accent, onClear, Modifier.align(Alignment.End))
        }
    }
}

/**
 * When the episode started or ended. The screens have no such field; the calendar implies it,
 * because it logs on past days and edits old episodes. Violet is the design system's accent for circadian data.
 */
@Composable
private fun TimeRow(title: String, value: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.pressable(pressedScale = 0.98f, onClick = onClick),
        contentPadding = PaddingValues(horizontal = MtSpacing.screen, vertical = MtSpacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Symbols.Schedule, tint = MtColors.Purple, size = 20.dp)
            Spacer(Modifier.width(MtSpacing.sm))
            val name = @Composable { modifier: Modifier -> MtText(title, MtTheme.type.bodyStrong.copy(fontWeight = FontWeight.Bold), modifier = modifier) }
            val time = @Composable { MtText(value, MtTheme.type.subhead, color = MtColors.TextSecondary, maxLines = if (isLargeText) 2 else 1) }
            if (isLargeText) {
                Column(Modifier.weight(1f)) {
                    name(Modifier)
                    time()
                }
            } else {
                name(Modifier.weight(1f))
                time()
            }
            Icon(Symbols.ChevronRight, tint = MtColors.TextSecondary.copy(alpha = 0.6f), size = 22.dp)
        }
    }
}
