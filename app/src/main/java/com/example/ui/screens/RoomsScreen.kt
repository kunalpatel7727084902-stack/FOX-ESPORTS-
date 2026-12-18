package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BroadcastLogEntity
import com.example.data.MatchEntity
import com.example.data.RoomStatus
import com.example.data.TournamentEntity
import com.example.data.TournamentRepository
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.MapChipBadge
import com.example.ui.components.RoomStatusPill
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.components.formatTimestamp
import com.example.ui.components.shareTextMessage
import com.example.ui.state.MainUiState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanContainer
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

@Composable
fun RoomsScreen(
    uiState: MainUiState,
    onSaveRoomDetails: (MatchEntity, String, String, RoomStatus, String, String, Int, String, String) -> Unit,
    onMarkRoomStatus: (MatchEntity, RoomStatus) -> Unit,
    onRecordBroadcast: (MatchEntity, String) -> Unit,
    onRollMapForRoom: (MatchEntity) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeTournament = uiState.activeTournament
    val tournamentRooms = remember(uiState.matches, activeTournament?.id) {
        if (activeTournament == null) uiState.matches
        else uiState.matches.filter { it.tournamentId == activeTournament.id }
    }
    val matchNumbers = remember(tournamentRooms) {
        tournamentRooms.map { it.matchNumber }.distinct().sorted()
    }
    var selectedMatchNumber by remember(matchNumbers) {
        mutableStateOf(matchNumbers.firstOrNull())
    }
    var statusFilter by remember { mutableStateOf<RoomStatus?>(null) }
    var editingMatch by remember { mutableStateOf<MatchEntity?>(null) }
    var broadcastingMatch by remember { mutableStateOf<MatchEntity?>(null) }
    var showLogs by remember { mutableStateOf(false) }

    val filteredMatches = remember(tournamentRooms, selectedMatchNumber, statusFilter) {
        tournamentRooms.filter { room ->
            val matchOk = selectedMatchNumber == null || room.matchNumber == selectedMatchNumber
            val statusOk = statusFilter == null || RoomStatus.fromName(room.roomStatus) == statusFilter
            matchOk && statusOk
        }.sortedWith(compareBy<MatchEntity> { it.matchNumber }.thenBy { it.roomNumber })
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                // Header card
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(FireOrangeContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = null,
                                    tint = FireOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ROOM BROADCAST HUB",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "6 Rooms/Match • Bermuda, NeXTerra, Purgatory, Solara, Kalahari + Random",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(
                                label = "${tournamentRooms.count { it.roomId.isBlank() }} PENDING ID",
                                background = FireOrangeContainer,
                                foreground = FireOrange
                            )
                            StatusPill(
                                label = "${tournamentRooms.count { val s = RoomStatus.fromName(it.roomStatus); s == RoomStatus.BROADCASTED || s == RoomStatus.LIVE }} SENT / LIVE",
                                background = EmeraldContainer,
                                foreground = EmeraldLive,
                                showDot = true
                            )
                        }
                    }
                }
            }

            // Sunday Match Time Selector Strip (M1 9AM .. M8 11PM)
            if (matchNumbers.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "SUNDAY MATCH TIME (6 ROOMS EACH)",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberGold
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(matchNumbers) { mNum ->
                                val sampleRoom = tournamentRooms.firstOrNull { it.matchNumber == mNum }
                                val shortTime = sampleRoom?.scheduledTime
                                    ?.removePrefix("Sunday, ")
                                    ?.removeSuffix(" IST")
                                    ?: "M$mNum"
                                val selected = selectedMatchNumber == mNum
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedMatchNumber = mNum },
                                    label = { Text("M$mNum • $shortTime") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmberGold,
                                        selectedLabelColor = VoidObsidian,
                                        containerColor = SurfaceCard,
                                        labelColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("room_match_slot_$mNum")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedMatchNumber == null,
                                    onClick = { selectedMatchNumber = null },
                                    label = { Text("All (${tournamentRooms.size})") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonCyan,
                                        selectedLabelColor = VoidObsidian,
                                        containerColor = SurfaceCard,
                                        labelColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { statusFilter = null },
                            label = { Text("All Status") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FireOrange,
                                selectedLabelColor = VoidObsidian,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("room_filter_all")
                        )
                    }
                    items(RoomStatus.entries) { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = if (statusFilter == st) null else st },
                            label = { Text(st.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FireOrange,
                                selectedLabelColor = VoidObsidian,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("room_filter_${st.name.lowercase()}")
                        )
                    }
                }
            }

            if (filteredMatches.isEmpty()) {
                item {
                    EmptyArenaState(
                        icon = Icons.Filled.MeetingRoom,
                        title = "No Rooms Match Filter",
                        subtitle = "Choose another Sunday match slot or clear the status filter.",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                items(filteredMatches, key = { it.id }) { match ->
                    val tourney = uiState.tournaments.firstOrNull { it.id == match.tournamentId }
                    RoomCredentialCard(
                        match = match,
                        tournament = tourney,
                        onCopyId = {
                            copyToClipboard(context, "Room ID", match.roomId)
                            onShowMessage(context.getString(R.string.room_id_copied))
                        },
                        onCopyPassword = {
                            copyToClipboard(context, "Room Password", match.roomPassword)
                            onShowMessage(context.getString(R.string.password_copied))
                        },
                        onEdit = { editingMatch = match },
                        onBroadcast = { broadcastingMatch = match },
                        onRollMap = { onRollMapForRoom(match) },
                        onMarkLive = {
                            val next = if (RoomStatus.fromName(match.roomStatus) == RoomStatus.LIVE) {
                                RoomStatus.COMPLETED
                            } else {
                                RoomStatus.LIVE
                            }
                            onMarkRoomStatus(match, next)
                        }
                    )
                }
            }

            if (uiState.broadcastLogs.isNotEmpty()) {
                item {
                    BroadcastHistorySection(
                        logs = uiState.broadcastLogs,
                        expanded = showLogs,
                        onToggle = { showLogs = !showLogs }
                    )
                }
            }
        }
    }

    editingMatch?.let { match ->
        EditRoomDialog(
            match = match,
            onDismiss = { editingMatch = null },
            onSave = { roomId, pass, status, server, perspective, slots, note, time ->
                onSaveRoomDetails(match, roomId, pass, status, server, perspective, slots, note, time)
                editingMatch = null
            }
        )
    }

    broadcastingMatch?.let { match ->
        val tourney = uiState.tournaments.firstOrNull { it.id == match.tournamentId }
        BroadcastComposerDialog(
            match = match,
            tournament = tourney,
            onDismiss = { broadcastingMatch = null },
            onCopyOnly = { message ->
                copyToClipboard(context, "Room Broadcast", message)
                onRecordBroadcast(match, message)
                broadcastingMatch = null
                onShowMessage(context.getString(R.string.broadcast_copied))
            },
            onShareNow = { message ->
                onRecordBroadcast(match, message)
                broadcastingMatch = null
                shareTextMessage(
                    context = context,
                    chooserTitle = context.getString(R.string.share_room_chooser),
                    message = message
                )
            }
        )
    }
}

@Composable
private fun RoomCredentialCard(
    match: MatchEntity,
    tournament: TournamentEntity?,
    onCopyId: () -> Unit,
    onCopyPassword: () -> Unit,
    onEdit: () -> Unit,
    onBroadcast: () -> Unit,
    onRollMap: () -> Unit,
    onMarkLive: () -> Unit
) {
    val status = RoomStatus.fromName(match.roomStatus)
    var revealPassword by remember(match.id) { mutableStateOf(false) }
    val hasCredentials = match.roomId.isNotBlank() && match.roomPassword.isNotBlank()

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                status == RoomStatus.LIVE -> EmeraldLive.copy(alpha = 0.55f)
                status == RoomStatus.BROADCASTED -> NeonCyan.copy(alpha = 0.45f)
                match.isRandomSlot -> AmberGold.copy(alpha = 0.5f)
                status == RoomStatus.DRAFT -> CrimsonAlert.copy(alpha = 0.4f)
                else -> BorderHairline
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("room_card_${match.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "MATCH #${match.matchNumber} • ROOM ${match.roomNumber}/6",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (match.isRandomSlot) AmberGold else FireOrange
                        )
                        if (match.isRandomSlot) {
                            StatusPill(
                                label = "RANDOM SLOT",
                                background = NeonCyanContainer,
                                foreground = NeonCyan
                            )
                        }
                    }
                    Text(
                        text = match.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MapChipBadge(match.mapName, isCustom = match.isCustomMap)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
                            Text(
                                text = match.scheduledTime.removePrefix("Sunday, "),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                RoomStatusPill(status)
            }

            if (match.isRandomSlot) {
                OutlinedButton(
                    onClick = onRollMap,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("roll_room6_map_${match.id}")
                ) {
                    Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (match.mapName.equals("Random", ignoreCase = true)) {
                            "Roll Random Map for Room 6 (No Alpine)"
                        } else {
                            "Reroll Room 6 Map (Current: ${match.mapName})"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Room ID & Password credential box
            Surface(
                color = SurfaceElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    // Room ID column
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ROOM ID",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = match.roomId.ifBlank { "NOT SET" },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (match.roomId.isNotBlank()) NeonCyan else CrimsonAlert,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (match.roomId.isNotBlank()) {
                                IconButton(
                                    onClick = onCopyId,
                                    modifier = Modifier.testTag("copy_room_id_${match.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_copy_room_id),
                                        tint = NeonCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(48.dp)
                            .background(BorderHairline)
                    )

                    // Password column
                    Column(modifier = Modifier.weight(1.1f)) {
                        Text(
                            text = "PASSWORD",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = when {
                                    match.roomPassword.isBlank() -> "NOT SET"
                                    revealPassword -> match.roomPassword
                                    else -> "•".repeat(match.roomPassword.length.coerceAtLeast(4))
                                },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (match.roomPassword.isNotBlank()) AmberGold else CrimsonAlert,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (match.roomPassword.isNotBlank()) {
                                IconButton(
                                    onClick = { revealPassword = !revealPassword },
                                    modifier = Modifier.testTag("toggle_pass_${match.id}")
                                ) {
                                    Icon(
                                        imageVector = if (revealPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = stringResource(R.string.cd_toggle_password),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onCopyPassword,
                                    modifier = Modifier.testTag("copy_pass_${match.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_copy_password),
                                        tint = AmberGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (match.lastBroadcastAt != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Last broadcasted ${formatTimestamp(match.lastBroadcastAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldLive
                    )
                }
            }

            if (match.organizerNote.isNotBlank()) {
                Text(
                    text = match.organizerNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Action Buttons row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    border = BorderStroke(1.dp, BorderHairline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("edit_room_btn_${match.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (hasCredentials) "Edit" else "Set ID", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = if (hasCredentials) onBroadcast else onEdit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasCredentials) FireOrange else AmberGold,
                        contentColor = VoidObsidian
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.3f).testTag("broadcast_room_btn_${match.id}")
                ) {
                    Icon(
                        imageVector = if (hasCredentials) Icons.Filled.Campaign else Icons.Filled.Key,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(if (hasCredentials) "Broadcast" else "Add Pass", style = MaterialTheme.typography.labelLarge)
                }
                if (hasCredentials && status != RoomStatus.COMPLETED) {
                    OutlinedButton(
                        onClick = onMarkLive,
                        border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldLive),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("toggle_live_btn_${match.id}")
                    ) {
                        Text(
                            if (status == RoomStatus.LIVE) "End" else "Go Live",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditRoomDialog(
    match: MatchEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, RoomStatus, String, String, Int, String, String) -> Unit
) {
    var roomId by remember { mutableStateOf(match.roomId) }
    var roomPassword by remember { mutableStateOf(match.roomPassword) }
    var status by remember { mutableStateOf(RoomStatus.fromName(match.roomStatus)) }
    var server by remember { mutableStateOf(match.serverRegion) }
    var perspective by remember { mutableStateOf(match.perspective) }
    var slots by remember { mutableStateOf(match.slotLimit.toString()) }
    var scheduledTime by remember { mutableStateOf(match.scheduledTime) }
    var note by remember { mutableStateOf(match.organizerNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = {
            Column {
                Text("EDIT CUSTOM ROOM", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text("M${match.matchNumber}: ${match.title} • ${match.mapName}", style = MaterialTheme.typography.bodySmall, color = FireOrange)
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    OutlinedTextField(
                        value = roomId,
                        onValueChange = { roomId = it.trim() },
                        label = { Text("Custom Room ID") },
                        placeholder = { Text("e.g. 609412885") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = { roomId = TournamentRepository.generateSampleRoomId() }
                            ) {
                                Icon(
                                    Icons.Filled.Casino,
                                    contentDescription = "Generate sample room ID",
                                    tint = NeonCyan
                                )
                            }
                        },
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("input_room_id")
                    )
                }
                item {
                    OutlinedTextField(
                        value = roomPassword,
                        onValueChange = { roomPassword = it.trim() },
                        label = { Text("Room Password") },
                        placeholder = { Text("e.g. FFI420") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = { roomPassword = TournamentRepository.generateRoomPassword(match.mapName) }
                            ) {
                                Icon(
                                    Icons.Filled.Key,
                                    contentDescription = stringResource(R.string.cd_generate_password),
                                    tint = AmberGold
                                )
                            }
                        },
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("input_room_password")
                    )
                }
                item {
                    OutlinedTextField(
                        value = scheduledTime,
                        onValueChange = { scheduledTime = it },
                        label = { Text("Start Time / Countdown") },
                        singleLine = true,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = server,
                            onValueChange = { server = it },
                            label = { Text("Server") },
                            singleLine = true,
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = slots,
                            onValueChange = { slots = it.filter(Char::isDigit) },
                            label = { Text("Max Players") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }
                item {
                    Text("Perspective", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("TPP", "FPP").forEach { mode ->
                            FilterChip(
                                selected = perspective == mode,
                                onClick = { perspective = mode },
                                label = { Text(mode) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = VoidObsidian,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }
                item {
                    Text("Room Status", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RoomStatus.entries) { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(st.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FireOrange,
                                    selectedLabelColor = VoidObsidian,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Organizer Broadcast Note") },
                        minLines = 2,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        roomId,
                        roomPassword,
                        status,
                        server,
                        perspective,
                        slots.toIntOrNull() ?: 48,
                        note,
                        scheduledTime
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                modifier = Modifier.testTag("save_room_details_btn")
            ) {
                Text("Save Room")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun BroadcastComposerDialog(
    match: MatchEntity,
    tournament: TournamentEntity?,
    onDismiss: () -> Unit,
    onCopyOnly: (String) -> Unit,
    onShareNow: (String) -> Unit
) {
    var extraNote by remember { mutableStateOf(match.organizerNote) }
    val preview = remember(match, tournament, extraNote) {
        TournamentRepository.buildRoomBroadcastMessage(tournament, match, extraNote)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Campaign, contentDescription = null, tint = FireOrange)
                Text("BROADCAST ROOM", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    OutlinedTextField(
                        value = extraNote,
                        onValueChange = { extraNote = it },
                        label = { Text("Custom Announcement Note") },
                        singleLine = false,
                        maxLines = 3,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Text("MESSAGE PREVIEW", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = VoidObsidian,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = preview,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onCopyOnly(preview) },
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    modifier = Modifier.testTag("broadcast_copy_btn")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Copy")
                }
                Button(
                    onClick = { onShareNow(preview) },
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                    modifier = Modifier.testTag("broadcast_share_btn")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Send")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
        }
    )
}

@Composable
private fun BroadcastHistorySection(
    logs: List<BroadcastLogEntity>,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                    Text("BROADCAST LOG (${logs.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Toggle history",
                    tint = TextSecondary
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                ) {
                    logs.forEach { log ->
                        Surface(
                            color = SurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NeonCyanContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${log.matchTitle} • ${log.mapName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatTimestamp(log.broadcastedAt),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                Text(
                                    text = log.messagePreview,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
