package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.HarvestedAssetEntity
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicGoldDeep
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanDeep
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.NeuralViolet
import com.example.ui.theme.NeuralVioletDeep
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SeedLabStrings
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BioTechCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ObsidianBorder,
    glowAccent: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val brush = if (glowAccent != null) {
        Brush.verticalGradient(
            colors = listOf(glowAccent.copy(alpha = 0.12f), ObsidianCard)
        )
    } else {
        Brush.verticalGradient(colors = listOf(ObsidianCard, ObsidianCard))
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush)
                .padding(14.dp),
            content = content
        )
    }
}

@Composable
fun CategoryBadge(category: String) {
    val (bg, fg) = when (category.uppercase()) {
        "RESEARCH" -> CyberCyanDeep to CyberCyan
        "CODING" -> EmeraldDeep to EmeraldNeon
        "WRITING" -> NeuralVioletDeep to NeuralViolet
        "STRATEGY" -> CosmicGoldDeep to CosmicGold
        else -> EmeraldDeep to EmeraldNeon
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.6f))
    ) {
        Text(
            text = category.uppercase(),
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SampleModeNoticeBanner(
    strings: SeedLabStrings,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CosmicGoldDeep.copy(alpha = 0.72f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CosmicGold.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(CosmicGold.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = strings.sampleNoticeTitle,
                    tint = CosmicGold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = strings.sampleNoticeTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = CosmicGold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.sampleNoticeBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun HarvestedCelebrationDialog(
    asset: HarvestedAssetEntity,
    isArabic: Boolean,
    strings: SeedLabStrings,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        titleContentColor = EmeraldNeon,
        textContentColor = TextPrimary,
        icon = {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = strings.harvestedCelebrationTitle,
                tint = EmeraldNeon,
                modifier = Modifier.size(38.dp)
            )
        },
        title = {
            Text(
                text = strings.harvestedCelebrationTitle,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.harvestedCelebrationBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Surface(
                    color = ObsidianElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isArabic) asset.titleAr else asset.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryBadge(asset.category)
                            Text(
                                text = "${strings.overallPurityLabel}: ${asset.purityScore}/100",
                                style = MaterialTheme.typography.labelMedium,
                                color = CosmicGold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldNeon,
                    contentColor = ObsidianVoid
                )
            ) {
                Text(strings.closeBtn, fontWeight = FontWeight.Bold)
            }
        }
    )
}
