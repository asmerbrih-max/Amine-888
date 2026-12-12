package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HarvestedAssetEntity
import com.example.domain.model.ExportFormat
import com.example.ui.components.BioTechCard
import com.example.ui.components.CategoryBadge
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SeedLabStrings
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SeedLabUiState

@Composable
fun HarvestVaultScreen(
    state: SeedLabUiState,
    strings: SeedLabStrings,
    onSearchChange: (String) -> Unit,
    onReplantAsset: (assetId: Int) -> Unit,
    onCopiedFeedback: (String) -> Unit
) {
    val isArabic = state.isArabic
    val filteredAssets = remember(state.harvestedAssets, state.vaultSearchQuery) {
        val q = state.vaultSearchQuery.trim().lowercase()
        if (q.isEmpty()) {
            state.harvestedAssets
        } else {
            state.harvestedAssets.filter { asset ->
                asset.titleEn.lowercase().contains(q) ||
                    asset.titleAr.lowercase().contains(q) ||
                    asset.tags.lowercase().contains(q) ||
                    asset.markdownContent.lowercase().contains(q)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_oracle_vault),
                    contentDescription = strings.vaultTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.9f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = strings.vaultTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CosmicGold
                    )
                    Text(
                        text = strings.vaultSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.92f)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.vaultSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(strings.searchVaultHint) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = strings.searchVaultHint,
                        tint = EmeraldNeon
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vault_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldNeon,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
        }

        if (filteredAssets.isEmpty()) {
            item {
                BioTechCard(borderColor = CosmicGold.copy(alpha = 0.4f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storage,
                            contentDescription = strings.vaultEmptyTitle,
                            tint = CosmicGold,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = strings.vaultEmptyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = strings.vaultEmptyTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredAssets, key = { it.id }) { asset ->
                VaultAssetCard(
                    asset = asset,
                    isArabic = isArabic,
                    strings = strings,
                    onReplant = { onReplantAsset(asset.id) },
                    onCopiedFeedback = onCopiedFeedback
                )
            }
        }
    }
}

@Composable
private fun VaultAssetCard(
    asset: HarvestedAssetEntity,
    isArabic: Boolean,
    strings: SeedLabStrings,
    onReplant: () -> Unit,
    onCopiedFeedback: (String) -> Unit
) {
    var selectedFormat by rememberSaveable(asset.id) { mutableStateOf(ExportFormat.MARKDOWN) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    val displayedContent = when (selectedFormat) {
        ExportFormat.MARKDOWN -> asset.markdownContent
        ExportFormat.JSON -> asset.jsonContent
        ExportFormat.TEXT -> asset.plainTextContent
    }

    BioTechCard(
        borderColor = EmeraldNeon.copy(alpha = 0.45f),
        glowAccent = EmeraldNeon
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) asset.titleAr else asset.titleEn,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            CategoryBadge(asset.category)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${strings.overallPurityLabel}: ${asset.purityScore}/100",
                style = MaterialTheme.typography.labelSmall,
                color = CosmicGold
            )
            Text(
                text = asset.tags,
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExportFormat.entries.forEach { fmt ->
                FilterChip(
                    selected = selectedFormat == fmt,
                    onClick = { selectedFormat = fmt },
                    label = { Text(fmt.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldDeep,
                        selectedLabelColor = EmeraldNeon,
                        containerColor = ObsidianElevated,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            color = ObsidianVoid,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            Text(
                text = displayedContent,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(displayedContent))
                    onCopiedFeedback(strings.copiedToast)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("copy_asset_${asset.id}"),
                border = BorderStroke(1.dp, CyberCyan)
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = strings.copyBtn,
                    tint = CyberCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.copyBtn, color = CyberCyan)
            }

            OutlinedButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, asset.titleEn)
                        putExtra(Intent.EXTRA_TEXT, displayedContent)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, strings.exportBtn))
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("export_asset_${asset.id}"),
                border = BorderStroke(1.dp, CosmicGold)
            ) {
                Icon(
                    imageVector = Icons.Filled.IosShare,
                    contentDescription = strings.exportBtn,
                    tint = CosmicGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.exportBtn, color = CosmicGold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onReplant,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("replant_asset_${asset.id}"),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldNeon,
                contentColor = ObsidianVoid
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Eco,
                contentDescription = strings.replantBtn,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.replantBtn, fontWeight = FontWeight.Bold)
        }
    }
}
