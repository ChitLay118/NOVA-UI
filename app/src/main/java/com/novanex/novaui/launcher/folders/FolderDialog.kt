package com.novanex.novaui.launcher.folders

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.novanex.novaui.core.design.AppIconTile
import com.novanex.novaui.core.design.CircularGlassIconButton
import com.novanex.novaui.core.design.GlassSurface
import com.novanex.novaui.core.theme.LocalNovaGlass
import com.novanex.novaui.domain.models.HomeFolder
import com.novanex.novaui.domain.models.InstalledApp
import com.novanex.novaui.services.AppDiscoveryService

@Composable
fun FolderOverlayDialog(
    folder: HomeFolder,
    allApps: List<InstalledApp>,
    appDiscovery: AppDiscoveryService,
    onDismiss: () -> Unit,
    onLaunchApp: (String, String) -> Unit,
    onRename: (String) -> Unit,
    onDeleteFolder: () -> Unit,
    onAddApp: (InstalledApp) -> Unit,
    onRemoveApp: (String) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val g = LocalNovaGlass.current
    var showRename by remember { mutableStateOf(false) }
    var showAddApps by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(onClick = onDismiss)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassSurface(
            strong = true,
            cornerRadius = 30.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = g.primaryText,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CircularGlassIconButton(Icons.Rounded.Add, "Add app to folder", { showAddApps = true })
                        CircularGlassIconButton(Icons.Rounded.Edit, "Rename folder", { showRename = true })
                        CircularGlassIconButton(Icons.Rounded.DeleteOutline, "Delete folder", onDeleteFolder)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (folder.items.isEmpty()) {
                    Text(
                        text = "Folder is empty. Tap + to add installed apps.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = g.secondaryText,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(260.dp)
                    ) {
                        items(folder.items, key = { it.packageName }) { item ->
                            Box {
                                AppIconTile(
                                    packageName = item.packageName,
                                    activityName = item.activityName,
                                    label = item.label,
                                    appDiscovery = appDiscovery,
                                    iconSize = 54.dp,
                                    showLabel = true,
                                    onClick = { onLaunchApp(item.packageName, item.activityName) },
                                    onLongClick = { onRemoveApp(item.packageName) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Close")
                    }
                }
            }
        }
    }

    if (showRename) {
        var name by remember(folder.name) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text("Rename Folder") },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
            },
            confirmButton = {
                Button(onClick = { onRename(name.trim()); showRename = false }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRename = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddApps) {
        val available = allApps.filter { app -> !app.isHidden && folder.items.none { it.packageName == app.packageName } }
        AlertDialog(
            onDismissRequest = { showAddApps = false },
            title = { Text("Add Apps to ${folder.name}") },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(available, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onAddApp(app) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.displayLabel, color = g.primaryText, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = g.accent)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddApps = false }) { Text("Done") }
            }
        )
    }
}
