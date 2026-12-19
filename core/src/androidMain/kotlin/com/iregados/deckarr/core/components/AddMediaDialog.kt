package com.iregados.deckarr.core.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun AddMediaDialog(
    showDialog: Boolean,
    title: String,
    qualityProfiles: List<Pair<Long, String>>,
    rootFolders: List<String>,
    initialProfileId: Long?,
    initialFolderPath: String?,
    onConfirm: (qualityProfileId: Long, rootFolderPath: String, shouldMonitor: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!showDialog) return

    var selectedProfileId by remember(initialProfileId, qualityProfiles) {
        mutableStateOf(
            initialProfileId?.takeIf { id -> qualityProfiles.any { it.first == id } }
                ?: qualityProfiles.firstOrNull()?.first
        )
    }
    var selectedFolderPath by remember(initialFolderPath, rootFolders) {
        mutableStateOf(
            initialFolderPath?.takeIf { it in rootFolders }
                ?: rootFolders.firstOrNull()
        )
    }
    var expandedSelectRootFolder by remember { mutableStateOf(false) }
    var expandedSelectQualityProfile by remember { mutableStateOf(false) }
    var shouldMonitor by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                        ) {
                            shouldMonitor = !shouldMonitor
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Monitor",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Switch(
                        checked = shouldMonitor,
                        onCheckedChange = { shouldMonitor = it },
                        interactionSource = interactionSource,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Select Quality Profile",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = qualityProfiles.isNotEmpty()) {
                                expandedSelectQualityProfile = true
                            },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            modifier = Modifier.padding(start = 16.dp),
                            text = qualityProfiles
                                .firstOrNull { it.first == selectedProfileId }
                                ?.second
                                ?: "None available",
                        )
                    }
                    DropdownMenu(
                        expanded = expandedSelectQualityProfile,
                        onDismissRequest = { expandedSelectQualityProfile = false },
                    ) {
                        qualityProfiles.forEach { [id, name] ->
                            DropdownMenuItem(
                                onClick = {
                                    selectedProfileId = id
                                    expandedSelectQualityProfile = false
                                },
                                text = { Text(name) },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Select Root Folder",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = rootFolders.isNotEmpty()) {
                                expandedSelectRootFolder = true
                            },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            modifier = Modifier.padding(start = 16.dp),
                            text = selectedFolderPath ?: "None available",
                        )
                    }
                    DropdownMenu(
                        expanded = expandedSelectRootFolder,
                        onDismissRequest = { expandedSelectRootFolder = false },
                    ) {
                        rootFolders.forEach { path ->
                            DropdownMenuItem(
                                onClick = {
                                    selectedFolderPath = path
                                    expandedSelectRootFolder = false
                                },
                                text = { Text(path) },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            DeckarrButton(
                enabled = selectedProfileId != null && selectedFolderPath != null,
                onClick = {
                    val profileId = selectedProfileId ?: return@DeckarrButton
                    val folderPath = selectedFolderPath ?: return@DeckarrButton
                    onConfirm(profileId, folderPath, shouldMonitor)
                },
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            DeckarrButton(
                style = DeckarrButtonStyle.Text,
                onClick = onDismiss,
            ) {
                Text("Cancel")
            }
        },
    )
}
