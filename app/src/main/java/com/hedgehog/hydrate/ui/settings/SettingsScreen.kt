package com.hedgehog.hydrate.ui.settings

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hedgehog.hydrate.domain.MascotMood
import com.hedgehog.hydrate.ui.components.HedgehogMascot
import com.hedgehog.hydrate.ui.components.ParchmentBackground
import com.hedgehog.hydrate.ui.theme.DustyRose
import com.hedgehog.hydrate.ui.theme.MossGreen
import com.hedgehog.hydrate.ui.theme.SoftCream
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var goalText by remember(uiState.dailyGoalOz) { mutableStateOf(uiState.dailyGoalOz.toString()) }
    var presetLabel by remember { mutableStateOf("") }
    var presetOz by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let(viewModel::setCustomMascot)
    }

    ParchmentBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Settings", color = MossGreen) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MossGreen)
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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftCream),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            "Hedgehog picture",
                            style = MaterialTheme.typography.titleMedium,
                            color = MossGreen,
                            modifier = Modifier.align(Alignment.Start),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Import a photo from your gallery to replace the mascot on the home screen.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.align(Alignment.Start),
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val previewBitmap = remember(uiState.customMascotPath) {
                            uiState.customMascotPath
                                ?.takeIf { File(it).exists() }
                                ?.let { path -> runCatching { BitmapFactory.decodeFile(path) }.getOrNull() }
                        }
                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap.asImageBitmap(),
                                contentDescription = "Custom hedgehog preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape),
                            )
                        } else {
                            HedgehogMascot(
                                mood = MascotMood.Idle,
                                modifier = Modifier.size(96.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Button(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MossGreen),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Choose photo")
                            }
                            if (uiState.customMascotPath != null) {
                                OutlinedButton(
                                    onClick = viewModel::clearCustomMascot,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Reset")
                                }
                            }
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftCream),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Daily goal (oz)", style = MaterialTheme.typography.titleMedium, color = MossGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = goalText,
                            onValueChange = { goalText = it.filter { ch -> ch.isDigit() } },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.updateGoal(goalText) },
                            colors = ButtonDefaults.buttonColors(containerColor = MossGreen),
                        ) {
                            Text("Save goal")
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftCream),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Custom presets", style = MaterialTheme.typography.titleMedium, color = MossGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = presetLabel,
                            onValueChange = { presetLabel = it },
                            label = { Text("Label") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = presetOz,
                            onValueChange = { presetOz = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Ounces") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                viewModel.addPreset(presetLabel, presetOz)
                                presetLabel = ""
                                presetOz = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MossGreen),
                        ) {
                            Text("Add preset")
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        uiState.presets.filterNot { it.builtin }.forEach { preset ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("${preset.label} (${preset.oz} oz)")
                                IconButton(onClick = { viewModel.removePreset(preset.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = DustyRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
