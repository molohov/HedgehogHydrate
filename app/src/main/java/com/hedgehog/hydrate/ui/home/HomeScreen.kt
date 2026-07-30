package com.hedgehog.hydrate.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hedgehog.hydrate.ui.components.EncouragementBubble
import com.hedgehog.hydrate.ui.components.HedgehogMascot
import com.hedgehog.hydrate.ui.components.ParchmentBackground
import com.hedgehog.hydrate.ui.components.PresetStickerButton
import com.hedgehog.hydrate.ui.components.SevenDayChart
import com.hedgehog.hydrate.ui.components.TodayEntriesList
import com.hedgehog.hydrate.ui.components.WaterProgressRing
import com.hedgehog.hydrate.ui.theme.DustyRose
import com.hedgehog.hydrate.ui.theme.LeafGreen
import com.hedgehog.hydrate.ui.theme.MossGreen
import com.hedgehog.hydrate.ui.theme.SoftCream
import com.hedgehog.hydrate.ui.theme.WarmPeach

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let(viewModel::setCustomMascot)
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    ParchmentBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Hedgehog Hydrate",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MossGreen,
                        )
                    },
                    actions = {
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MossGreen)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SoftCream.copy(alpha = 0.85f)),
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HedgehogMascot(
                        mood = uiState.mascotMood,
                        customImagePath = uiState.customMascotPath,
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                    )
                    WaterProgressRing(
                        percent = uiState.progressPercent,
                        todayOz = uiState.todayOz,
                        goalOz = uiState.goalOz,
                    )
                }

                uiState.encouragement?.message?.let { message ->
                    Spacer(modifier = Modifier.height(12.dp))
                    EncouragementBubble(message = message)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (uiState.remainingOz > 0) {
                        "${uiState.remainingOz} oz to go today"
                    } else {
                        "Daily goal complete!"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MossGreen,
                )

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Log a drink",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Start),
                )
                Spacer(modifier = Modifier.height(8.dp))

                val tints = listOf(WarmPeach, LeafGreen, DustyRose, WarmPeach.copy(alpha = 0.8f))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    uiState.presets.forEachIndexed { index, preset ->
                        PresetStickerButton(
                            label = preset.label,
                            oz = preset.oz,
                            tint = tints[index % tints.size],
                            onClick = { viewModel.logDrink(preset.oz) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                TodayEntriesList(
                    entries = uiState.todayEntries,
                    onEditEntry = viewModel::updateEntry,
                    onDeleteEntry = viewModel::deleteEntry,
                )
                Spacer(modifier = Modifier.height(24.dp))
                SevenDayChart(totals = uiState.sevenDayTotals)
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
