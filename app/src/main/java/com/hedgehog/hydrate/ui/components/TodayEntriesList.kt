package com.hedgehog.hydrate.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hedgehog.hydrate.data.model.WaterEntry
import com.hedgehog.hydrate.ui.theme.DustyRose
import com.hedgehog.hydrate.ui.theme.MossGreen
import com.hedgehog.hydrate.ui.theme.SoftCream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")

@Composable
fun TodayEntriesList(
    entries: List<WaterEntry>,
    onEditEntry: (entryId: String, oz: Int) -> Unit,
    onDeleteEntry: (entryId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingEntry by remember { mutableStateOf<WaterEntry?>(null) }
    var deletingEntry by remember { mutableStateOf<WaterEntry?>(null) }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SoftCream),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Today",
                style = MaterialTheme.typography.titleMedium,
                color = MossGreen,
            )

            if (entries.isEmpty()) {
                Text(
                    text = "No drinks logged yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MossGreen.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp),
                )
            } else {
                entries.forEach { entry ->
                    TodayEntryRow(
                        entry = entry,
                        onEdit = { editingEntry = entry },
                        onDelete = { deletingEntry = entry },
                    )
                }
            }
        }
    }

    editingEntry?.let { entry ->
        EditEntryDialog(
            entry = entry,
            onDismiss = { editingEntry = null },
            onConfirm = { oz ->
                onEditEntry(entry.id, oz)
                editingEntry = null
            },
        )
    }

    deletingEntry?.let { entry ->
        DeleteEntryDialog(
            entry = entry,
            onDismiss = { deletingEntry = null },
            onConfirm = {
                onDeleteEntry(entry.id)
                deletingEntry = null
            },
        )
    }
}

@Composable
private fun TodayEntryRow(
    entry: WaterEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val timeLabel = runCatching {
        Instant.parse(entry.timestamp)
            .atZone(ZoneId.systemDefault())
            .format(timeFormatter)
    }.getOrDefault(entry.timestamp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = timeLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MossGreen,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "${entry.oz} oz",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MossGreen,
        )
        IconButton(
            onClick = onEdit,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                Icons.Default.Edit,
                contentDescription = "Edit drink",
                tint = MossGreen,
                modifier = Modifier.size(18.dp),
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Delete drink",
                tint = DustyRose,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun EditEntryDialog(
    entry: WaterEntry,
    onDismiss: () -> Unit,
    onConfirm: (oz: Int) -> Unit,
) {
    var ozText by remember(entry.id) { mutableStateOf(entry.oz.toString()) }
    val parsedOz = ozText.toIntOrNull()
    val canSave = parsedOz != null && parsedOz > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit drink") },
        text = {
            OutlinedTextField(
                value = ozText,
                onValueChange = { ozText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Ounces") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { parsedOz?.let(onConfirm) },
                enabled = canSave,
            ) {
                Text("Save", color = MossGreen)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun DeleteEntryDialog(
    entry: WaterEntry,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete drink?") },
        text = { Text("Remove the ${entry.oz} oz entry?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = DustyRose)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
