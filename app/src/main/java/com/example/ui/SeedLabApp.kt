package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.HarvestedCelebrationDialog
import com.example.ui.screens.GrowthIncubatorScreen
import com.example.ui.screens.HarvestVaultScreen
import com.example.ui.screens.PurityValidatorModal
import com.example.ui.screens.SeedCatalogScreen
import com.example.ui.theme.AetherFarmTheme
import com.example.ui.theme.ArabicSeedLabStrings
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.EnglishSeedLabStrings
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SeedLabViewModel

private data class SeedLabDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun SeedLabApp(
    isWideScreen: Boolean,
    viewModel: SeedLabViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val validatorModal by viewModel.validatorModal.collectAsStateWithLifecycle()
    val celebrationAsset by viewModel.harvestedCelebration.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val isArabic = state.isArabic
    val strings = if (isArabic) ArabicSeedLabStrings else EnglishSeedLabStrings
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "catalog"

    val destinations = listOf(
        SeedLabDestination("catalog", strings.tabCatalog, Icons.Filled.Eco, Icons.Outlined.Eco),
        SeedLabDestination(
            "incubator",
            strings.tabIncubator,
            Icons.Filled.Spa,
            Icons.Outlined.Spa,
            badgeCount = state.activeTasks.size
        ),
        SeedLabDestination(
            "vault",
            strings.tabVault,
            Icons.Filled.Storage,
            Icons.Outlined.Storage,
            badgeCount = state.harvestedAssets.size
        )
    )

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        AetherFarmTheme(isArabic = isArabic) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid),
                containerColor = ObsidianVoid,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Surface(
                        color = ObsidianSurface,
                        tonalElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldNeon,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.sampleModeBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CosmicGold
                                )
                            }

                            OutlinedButton(
                                onClick = { viewModel.toggleLanguage() },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("language_toggle_button"),
                                border = BorderStroke(1.dp, ObsidianBorder),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = strings.langToggle,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.langToggle,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = ObsidianSurface,
                            tonalElevation = 4.dp
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    modifier = Modifier.testTag("nav_${dest.route}"),
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (dest.badgeCount > 0) {
                                                    Badge(
                                                        containerColor = CosmicGold,
                                                        contentColor = ObsidianVoid
                                                    ) {
                                                        Text("${dest.badgeCount}")
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EmeraldNeon,
                                        selectedTextColor = EmeraldNeon,
                                        indicatorColor = EmeraldDeep,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWideScreen) {
                        NavigationRail(containerColor = ObsidianSurface) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = EmeraldNeon,
                                        selectedTextColor = EmeraldNeon,
                                        indicatorColor = EmeraldDeep,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = "catalog",
                            modifier = Modifier.widthIn(max = 760.dp)
                        ) {
                            composable("catalog") {
                                SeedCatalogScreen(
                                    state = state,
                                    strings = strings,
                                    onSelectCategory = viewModel::selectCategory,
                                    onPlantSeed = { seedId ->
                                        viewModel.plantSeed(seedId) {
                                            navigateTo("incubator")
                                        }
                                    },
                                    onCreateCustomSeed = viewModel::createCustomSeed,
                                    onOpenIncubator = { navigateTo("incubator") }
                                )
                            }
                            composable("incubator") {
                                GrowthIncubatorScreen(
                                    state = state,
                                    strings = strings,
                                    onFeedContext = viewModel::feedContext,
                                    onApplyCatalyst = viewModel::applyCatalyst,
                                    onRunPurityGate = viewModel::openPurityValidator,
                                    onDiscardTask = viewModel::discardTask,
                                    onOpenCatalog = { navigateTo("catalog") }
                                )
                            }
                            composable("vault") {
                                HarvestVaultScreen(
                                    state = state,
                                    strings = strings,
                                    onSearchChange = viewModel::updateVaultSearch,
                                    onReplantAsset = { assetId ->
                                        viewModel.replantFromVault(assetId) {
                                            navigateTo("incubator")
                                        }
                                    },
                                    onCopiedFeedback = viewModel::notifyCopied
                                )
                            }
                        }
                    }
                }
            }

            validatorModal?.let { modal ->
                PurityValidatorModal(
                    modalState = modal,
                    isArabic = isArabic,
                    strings = strings,
                    onDismiss = viewModel::dismissValidatorModal,
                    onHarvestToVault = viewModel::harvestTask
                )
            }

            celebrationAsset?.let { asset ->
                HarvestedCelebrationDialog(
                    asset = asset,
                    isArabic = isArabic,
                    strings = strings,
                    onDismiss = {
                        viewModel.dismissCelebration()
                        navigateTo("vault")
                    }
                )
            }
        }
    }
}
