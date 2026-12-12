package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SeedEntity
import com.example.domain.model.SeedCategory
import com.example.ui.components.BioTechCard
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SampleModeNoticeBanner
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeedCatalogScreen(
    state: SeedLabUiState,
    strings: SeedLabStrings,
    onSelectCategory: (SeedCategory) -> Unit,
    onPlantSeed: (seedId: Int) -> Unit,
    onCreateCustomSeed: (
        titleEn: String,
        titleAr: String,
        category: SeedCategory,
        description: String,
        prompt: String
    ) -> Unit,
    onOpenIncubator: () -> Unit
) {
    var showCreateSheet by remember { mutableStateOf(false) }
    val isArabic = state.isArabic

    val filteredSeeds = remember(state.seeds, state.selectedCategory) {
        if (state.selectedCategory == SeedCategory.ALL) {
            state.seeds
        } else {
            state.seeds.filter { it.category == state.selectedCategory.key }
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
                    .height(152.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_farm_hero),
                    contentDescription = strings.catalogTitle,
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
                        text = strings.catalogTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = EmeraldNeon
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.catalogSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.92f)
                    )
                }
            }
        }

        item {
            SampleModeNoticeBanner(strings = strings)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenIncubator,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("catalog_incubator_summary"),
                    color = ObsidianElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Spa,
                                contentDescription = strings.activeSlotsLabel,
                                tint = CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.activeSlotsLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "${state.activeTasks.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldNeon
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showCreateSheet = true },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("create_custom_seed_button"),
                    border = BorderStroke(1.dp, EmeraldNeon),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = strings.createCustomSeedBtn,
                        tint = EmeraldNeon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.createCustomSeedBtn,
                        color = EmeraldNeon,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SeedCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = {
                            Text(if (isArabic) cat.labelAr else cat.labelEn)
                        },
                        modifier = Modifier.testTag("cat_chip_${cat.key}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDeep,
                            selectedLabelColor = EmeraldNeon,
                            containerColor = ObsidianElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        items(filteredSeeds, key = { it.id }) { seed ->
            SeedCatalogCard(
                seed = seed,
                isArabic = isArabic,
                strings = strings,
                onPlant = { onPlantSeed(seed.id) }
            )
        }
    }

    if (showCreateSheet) {
        var titleEn by remember { mutableStateOf("") }
        var titleAr by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var prompt by remember { mutableStateOf("") }
        var selectedCat by remember { mutableStateOf(SeedCategory.RESEARCH) }

        ModalBottomSheet(
            onDismissRequest = { showCreateSheet = false },
            containerColor = ObsidianElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.customSeedTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldNeon
                )

                OutlinedTextField(
                    value = titleEn,
                    onValueChange = { titleEn = it },
                    label = { Text(strings.seedNameEnLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldNeon,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = titleAr,
                    onValueChange = { titleAr = it },
                    label = { Text(strings.seedNameArLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldNeon,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Text(
                    text = strings.seedCategoryLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = CosmicGold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        SeedCategory.RESEARCH,
                        SeedCategory.CODING,
                        SeedCategory.WRITING,
                        SeedCategory.STRATEGY
                    ).forEach { cat ->
                        FilterChip(
                            selected = selectedCat == cat,
                            onClick = { selectedCat = cat },
                            label = { Text(if (isArabic) cat.labelAr else cat.labelEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldDeep,
                                selectedLabelColor = EmeraldNeon,
                                containerColor = ObsidianVoid,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.seedDescEnLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text(strings.seedPromptLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Button(
                    onClick = {
                        onCreateCustomSeed(titleEn, titleAr, selectedCat, description, prompt)
                        showCreateSheet = false
                    },
                    enabled = titleEn.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_custom_seed_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldNeon,
                        contentColor = ObsidianVoid
                    )
                ) {
                    Text(strings.saveSeedBtn, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun SeedCatalogCard(
    seed: SeedEntity,
    isArabic: Boolean,
    strings: SeedLabStrings,
    onPlant: () -> Unit
) {
    BioTechCard(
        borderColor = if (seed.isCustom) CosmicGold.copy(alpha = 0.6f) else ObsidianBorder,
        glowAccent = if (seed.isCustom) CosmicGold else EmeraldNeon
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) seed.titleAr else seed.titleEn,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            CategoryBadge(seed.category)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isArabic) seed.descriptionAr else seed.descriptionEn,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            color = ObsidianVoid,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            Text(
                text = seed.systemPrompt,
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onPlant,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("plant_seed_${seed.id}"),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldNeon,
                contentColor = ObsidianVoid
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Eco,
                contentDescription = strings.plantSeedBtn,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.plantSeedBtn, fontWeight = FontWeight.Bold)
        }
    }
}
