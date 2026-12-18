package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomMapEntity
import com.example.data.MapPolicy
import com.example.data.MatchEntity
import com.example.ui.components.MapArtwork
import com.example.ui.components.StatusPill
import com.example.ui.components.accentColorForMap
import com.example.ui.state.MainUiState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

@Composable
fun MapPickerScreen(
    uiState: MainUiState,
    onSpinRandomMap: () -> Unit,
    onSelectManualMap: (String) -> Unit,
    onAddCustomMap: (String, String, Long) -> String?,
    onToggleMapEnabled: (CustomMapEntity) -> Unit,
    onDeleteCustomMap: (CustomMapEntity) -> Unit,
    onAssignMapToMatch: (MatchEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var showAssignDialog by remember { mutableStateOf(false) }

    val pickedMapEntity = uiState.customMaps.firstOrNull {
        it.name.equals(uiState.pickedMapName, ignoreCase = true)
    }
    val pickedAccent = accentColorForMap(uiState.pickedMapName, pickedMapEntity?.accentHex ?: 0xFFFF5722)

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        item {
            // Alpine Removed Policy Banner
            Surface(
                color = CrimsonContainer.copy(alpha = 0.72f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().testTag("alpine_removed_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = null,
                        tint = CrimsonAlert,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.alpine_removed_notice).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = CrimsonAlert
                        )
                        Text(
                            text = "Roll any random map from the active pool or add your own custom map below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        item {
            // Spotlight Selected Map Roulette Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(226.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 1.5.dp,
                        color = if (uiState.isSpinningMap) AmberGold else pickedAccent.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                AnimatedContent(
                    targetState = uiState.pickedMapName,
                    transitionSpec = {
                        (fadeIn(tween(120)) + scaleIn(initialScale = 1.04f, animationSpec = tween(160)))
                            .togetherWith(fadeOut(tween(90)))
                    },
                    label = "map_roulette"
                ) { mapName ->
                    val entity = uiState.customMaps.firstOrNull { it.name.equals(mapName, ignoreCase = true) }
                    MapArtwork(
                        mapName = mapName,
                        customHex = entity?.accentHex ?: 0xFFFF5722,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color(0xFF0A0E16).copy(alpha = 0.65f),
                                    Color(0xFF0A0E16).copy(alpha = 0.94f)
                                )
                            )
                        )
                )

                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatusPill(
                            label = if (uiState.isSpinningMap) "ROLLING..." else "SELECTED MAP",
                            background = Color.Black.copy(alpha = 0.6f),
                            foreground = if (uiState.isSpinningMap) AmberGold else pickedAccent,
                            showDot = true
                        )
                        StatusPill(
                            label = "${uiState.enabledMaps.size} IN POOL",
                            background = Color.Black.copy(alpha = 0.6f),
                            foreground = TextPrimary
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = uiState.pickedMapName.uppercase(),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pickedMapEntity?.description ?: "Ready to assign to any Sunday match",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onSpinRandomMap,
                                enabled = !uiState.isSpinningMap,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FireOrange,
                                    contentColor = VoidObsidian
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1.2f).testTag("spin_random_map_btn")
                            ) {
                                Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (uiState.isSpinningMap) "Spinning..." else "Random Map",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            OutlinedButton(
                                onClick = { showAssignDialog = true },
                                enabled = uiState.matches.isNotEmpty() && !uiState.isSpinningMap,
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("assign_map_btn")
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Assign Match", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        if (uiState.mapHistory.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("RECENT RANDOM PICKS", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.mapHistory) { hist ->
                            val c = accentColorForMap(hist)
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, c.copy(alpha = 0.45f)),
                                modifier = Modifier.clickable { onSelectManualMap(hist) }
                            ) {
                                Text(
                                    text = hist,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("RANDOM POOL & CUSTOM MAPS", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                TextButton(
                    onClick = { showAddCustomDialog = true },
                    modifier = Modifier.testTag("add_custom_map_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Custom", color = AmberGold, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        items(uiState.customMaps, key = { it.id }) { mapEntity ->
            val accent = accentColorForMap(mapEntity.name, mapEntity.accentHex)
            val isSelected = uiState.pickedMapName.equals(mapEntity.name, ignoreCase = true)
            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (isSelected) accent else BorderHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectManualMap(mapEntity.name) }
                    .testTag("map_pool_item_${mapEntity.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(10.dp)
                ) {
                    MapArtwork(
                        mapName = mapEntity.name,
                        customHex = mapEntity.accentHex,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = mapEntity.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!mapEntity.isBuiltIn) {
                                StatusPill(
                                    label = "CUSTOM",
                                    background = accent.copy(alpha = 0.16f),
                                    foreground = accent
                                )
                            }
                        }
                        Text(
                            text = mapEntity.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Checkbox(
                        checked = mapEntity.isEnabled,
                        onCheckedChange = { onToggleMapEnabled(mapEntity) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = EmeraldLive,
                            uncheckedColor = TextMuted,
                            checkmarkColor = VoidObsidian
                        )
                    )
                    if (!mapEntity.isBuiltIn) {
                        IconButton(onClick = { onDeleteCustomMap(mapEntity) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete custom map", tint = CrimsonAlert, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddCustomDialog) {
        AddCustomMapDialog(
            onDismiss = { showAddCustomDialog = false },
            onAdd = { name, desc, color ->
                val error = onAddCustomMap(name, desc, color)
                if (error == null) showAddCustomDialog = false
                error
            }
        )
    }

    if (showAssignDialog) {
        AssignMapToMatchDialog(
            mapName = uiState.pickedMapName,
            matches = uiState.matches,
            onDismiss = { showAssignDialog = false },
            onAssign = { match ->
                onAssignMapToMatch(match, uiState.pickedMapName)
                showAssignDialog = false
            }
        )
    }
}

@Composable
private fun AddCustomMapDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Long) -> String?
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val palette = listOf(0xFFFF5722, 0xFF00E5FF, 0xFFFFB300, 0xFF10B981, 0xFFA855F7, 0xFFF43F5E)
    var selectedHex by remember { mutableLongStateOf(palette.first()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text("ADD CUSTOM MAP", style = MaterialTheme.typography.headlineSmall, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Add any custom map name to replace Alpine in your random pool.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMsg = if (MapPolicy.isForbiddenMap(it)) {
                            "Alpine map is removed from this tournament pool!"
                        } else null
                    },
                    label = { Text("Map Name") },
                    placeholder = { Text("e.g. Bermuda Remastered") },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it, color = CrimsonAlert) } },
                    singleLine = true,
                    colors = arenaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_custom_map_name")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Note / Vibe") },
                    placeholder = { Text("e.g. Fast rotations, custom drop") },
                    singleLine = true,
                    colors = arenaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Accent Color", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    palette.forEach { hex ->
                        val c = Color(hex)
                        val selected = selectedHex == hex
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(if (selected) 2.5.dp else 0.dp, TextPrimary, CircleShape)
                                .clickable { selectedHex = hex }
                        ) {
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = VoidObsidian, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = onAdd(name, description, selectedHex)
                    errorMsg = err
                },
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                modifier = Modifier.testTag("confirm_add_custom_map_btn")
            ) {
                Text("Add Map")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun AssignMapToMatchDialog(
    mapName: String,
    matches: List<MatchEntity>,
    onDismiss: () -> Unit,
    onAssign: (MatchEntity) -> Unit
) {
    val sortedMatches = remember(matches) {
        matches.sortedWith(
            compareByDescending<MatchEntity> { it.isRandomSlot }
                .thenBy { it.matchNumber }
                .thenBy { it.roomNumber }
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = {
            Text("ASSIGN \"$mapName\"", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(sortedMatches, key = { it.id }) { match ->
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (match.isRandomSlot) NeonCyan.copy(alpha = 0.6f) else BorderHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAssign(match) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "M${match.matchNumber} • Room ${match.roomNumber}${if (match.isRandomSlot) " (Random Slot)" else ""}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (match.isRandomSlot) NeonCyan else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
                                    Text(
                                        text = "${match.scheduledTime.removePrefix("Sunday, ")} • ${match.mapName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(Icons.Filled.Map, contentDescription = null, tint = FireOrange, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
        }
    )
}
