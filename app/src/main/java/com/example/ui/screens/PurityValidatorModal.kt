package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SampleModeNoticeBanner
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicGoldDeep
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.NeuralViolet
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SeedLabStrings
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ValidatorModalState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurityValidatorModal(
    modalState: ValidatorModalState,
    isArabic: Boolean,
    strings: SeedLabStrings,
    onDismiss: () -> Unit,
    onHarvestToVault: (taskId: Int) -> Unit
) {
    val result = modalState.result

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.validatorTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = EmeraldNeon
                    )
                    Text(
                        text = strings.validatorSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Surface(
                    color = CosmicGoldDeep,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CosmicGold)
                ) {
                    Text(
                        text = "${result.overallPurity}/100",
                        style = MaterialTheme.typography.titleMedium,
                        color = CosmicGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            SampleModeNoticeBanner(strings = strings)

            Surface(
                color = if (result.detectedPiiCount > 0) CosmicGoldDeep.copy(alpha = 0.7f) else EmeraldDeep.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (result.detectedPiiCount > 0) CosmicGold else EmeraldNeon
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = strings.piiScrubbingLabel,
                        tint = if (result.detectedPiiCount > 0) CosmicGold else EmeraldNeon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (result.detectedPiiCount > 0) {
                            strings.piiDetectedFmt.format(result.detectedPiiCount)
                        } else {
                            strings.noPiiDetected
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }
            }

            PurityMetricBar(strings.clarityLabel, result.clarityScore, EmeraldNeon)
            PurityMetricBar(strings.structureLabel, result.structureScore, CyberCyan)
            PurityMetricBar(strings.completenessLabel, result.completenessScore, NeuralViolet)
            PurityMetricBar(strings.piiScrubbingLabel, result.piiScrubbedScore, CosmicGold)

            Text(
                text = if (isArabic) result.summaryAr else result.summaryEn,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Text(
                text = strings.scrubbedPreviewLabel,
                style = MaterialTheme.typography.labelLarge,
                color = CyberCyan
            )
            Surface(
                color = ObsidianVoid,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Text(
                    text = result.scrubbedOutput,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Text(strings.closeBtn, color = TextPrimary)
                }
                Button(
                    onClick = { onHarvestToVault(modalState.task.id) },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("harvest_to_vault_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CosmicGold,
                        contentColor = ObsidianVoid
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = strings.harvestToVaultBtn,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.harvestToVaultBtn, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun PurityMetricBar(label: String, score: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text("$score%", style = MaterialTheme.typography.labelMedium, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = ObsidianVoid
        )
    }
}
