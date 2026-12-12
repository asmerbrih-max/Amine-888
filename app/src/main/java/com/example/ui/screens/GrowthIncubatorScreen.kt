package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ActiveTaskEntity
import com.example.domain.model.RefinementCatalyst
import com.example.domain.model.TaskStage
import com.example.ui.components.BioTechCard
import com.example.ui.components.CategoryBadge
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.NeuralViolet
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SeedLabStrings
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SeedLabUiState

@Composable
fun GrowthIncubatorScreen(
    state: SeedLabUiState,
    strings: SeedLabStrings,
    onFeedContext: (taskId: Int, context: String) -> Unit,
    onApplyCatalyst: (taskId: Int, catalyst: RefinementCatalyst) -> Unit,
    onRunPurityGate: (ActiveTaskEntity) -> Unit,
    onDiscardTask: (taskId: Int) -> Unit,
    onOpenCatalog: () -> Unit
) {
    val isArabic = state.isArabic

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = strings.incubatorTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = EmeraldNeon
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.incubatorSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        if (state.activeTasks.isEmpty()) {
            item {
                BioTechCard(borderColor = CyberCyan.copy(alpha = 0.45f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Spa,
                            contentDescription = strings.incubatorEmptyTitle,
                            tint = EmeraldNeon,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = strings.incubatorEmptyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = strings.incubatorEmptyTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onOpenCatalog,
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldNeon,
                                contentColor = ObsidianVoid
                            )
                        ) {
                            Text(strings.tabCatalog, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(state.activeTasks, key = { it.id }) { task ->
                val seedCategory = state.seeds.firstOrNull { it.id == task.seedId }?.category ?: "RESEARCH"
                IncubatorTaskCard(
                    task = task,
                    category = seedCategory,
                    isArabic = isArabic,
                    isBusy = state.busyTaskId == task.id,
                    strings = strings,
                    onFeedContext = { text -> onFeedContext(task.id, text) },
                    onApplyCatalyst = { cat -> onApplyCatalyst(task.id, cat) },
                    onRunPurityGate = { onRunPurityGate(task) },
                    onDiscard = { onDiscardTask(task.id) }
                )
            }
        }
    }
}

@Composable
private fun IncubatorTaskCard(
    task: ActiveTaskEntity,
    category: String,
    isArabic: Boolean,
    isBusy: Boolean,
    strings: SeedLabStrings,
    onFeedContext: (String) -> Unit,
    onApplyCatalyst: (RefinementCatalyst) -> Unit,
    onRunPurityGate: () -> Unit,
    onDiscard: () -> Unit
) {
    var contextDraft by rememberSaveable(task.id) { mutableStateOf("") }
    var showReasoning by rememberSaveable(task.id) { mutableStateOf(false) }

    val stage = TaskStage.fromKey(task.stage)
    val stageProgress = when (stage) {
        TaskStage.SEEDED -> 0.25f
        TaskStage.GROWING -> 0.55f
        TaskStage.VALIDATING -> 0.8f
        TaskStage.READY_TO_HARVEST -> 1.0f
    }
    val stageColor = when (stage) {
        TaskStage.READY_TO_HARVEST -> CosmicGold
        TaskStage.VALIDATING -> NeuralViolet
        TaskStage.GROWING -> EmeraldNeon
        TaskStage.SEEDED -> CyberCyan
    }

    BioTechCard(
        borderColor = stageColor.copy(alpha = 0.55f),
        glowAccent = stageColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) task.taskTitleAr else task.taskTitleEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryBadge(category)
                    Text(
                        text = when (stage) {
                            TaskStage.SEEDED -> strings.stageSeeded
                            TaskStage.GROWING -> strings.stageGrowing
                            TaskStage.VALIDATING -> strings.stageValidating
                            TaskStage.READY_TO_HARVEST -> strings.stageReady
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = stageColor
                    )
                }
            }
            IconButton(
                onClick = onDiscard,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("discard_task_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = strings.removeTaskBtn,
                    tint = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { stageProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = stageColor,
            trackColor = ObsidianElevated
        )

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = contextDraft,
            onValueChange = { contextDraft = it },
            label = { Text(strings.cloudWaterLabel) },
            placeholder = { Text(strings.cloudWaterHint) },
            minLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("context_input_${task.id}"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = ObsidianBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                if (contextDraft.isNotBlank()) {
                    onFeedContext(contextDraft)
                    contextDraft = ""
                }
            },
            enabled = !isBusy && contextDraft.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("feed_context_btn_${task.id}"),
            border = BorderStroke(1.dp, CyberCyan)
        ) {
            Icon(
                imageVector = Icons.Filled.WaterDrop,
                contentDescription = strings.feedContextBtn,
                tint = CyberCyan,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.feedContextBtn, color = CyberCyan)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = strings.catalystsTitle,
            style = MaterialTheme.typography.labelLarge,
            color = NeuralViolet
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RefinementCatalyst.entries.forEach { catalyst ->
                AssistChip(
                    onClick = { if (!isBusy) onApplyCatalyst(catalyst) },
                    label = { Text(if (isArabic) catalyst.labelAr else catalyst.labelEn) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.AutoFixHigh,
                            contentDescription = null,
                            tint = NeuralViolet,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("catalyst_${task.id}_${catalyst.key}"),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = ObsidianElevated,
                        labelColor = TextPrimary
                    ),
                    border = BorderStroke(1.dp, NeuralViolet.copy(alpha = 0.5f))
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = strings.currentOutputTitle,
            style = MaterialTheme.typography.labelLarge,
            color = EmeraldNeon
        )
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            color = ObsidianVoid,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            Text(
                text = task.currentOutput,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { showReasoning = !showReasoning }
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.reasoningLogTitle,
                style = MaterialTheme.typography.labelMedium,
                color = CyberCyan
            )
            Icon(
                imageVector = if (showReasoning) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = strings.reasoningLogTitle,
                tint = CyberCyan
            )
        }
        AnimatedVisibility(visible = showReasoning) {
            Surface(
                color = ObsidianElevated,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = task.reasoningSteps,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onRunPurityGate,
            enabled = !isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("run_purity_gate_${task.id}"),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (stage == TaskStage.READY_TO_HARVEST) CosmicGold else EmeraldNeon,
                contentColor = ObsidianVoid
            )
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = ObsidianVoid,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = strings.runPurityGateBtn,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.runPurityGateBtn, fontWeight = FontWeight.Bold)
        }
    }
}
