package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameMode
import com.example.data.MapPolicy
import com.example.data.MatchEntity
import com.example.data.RoomStatus
import com.example.data.TournamentEntity
import com.example.data.TournamentStatus
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.MapArtwork
import com.example.ui.components.MapChipBadge
import com.example.ui.components.RoomStatusPill
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.TournamentStatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldContainer
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeContainer
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardHigh
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

@Composable
fun TournamentsScreen(
    uiState: MainUiState,
    onCreateTournament: (String, GameMode, String, String, Int, Int, String, Int) -> Unit,
    onUpdateTournamentStatus: (TournamentEntity, TournamentStatus) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAddMatch: (Long, String, String, Int, String?) -> Unit,
    onAddSundaySchedule: (TournamentEntity) -> Unit,
    onAddDailySchedule: (TournamentEntity) -> Unit,
    onDeleteMatch: (MatchEntity) -> Unit,
    onOpenRoomsTab: () -> Unit,
    onOpenMapsTab: () -> Unit,
    onSelectTournament: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf<TournamentStatus?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var openedTournamentId by remember { mutableStateOf<Long?>(null) }

    val openedTournament = uiState.tournaments.firstOrNull { it.id == openedTournamentId }
    if (openedTournament != null) {
        BackHandler { openedTournamentId = null }
        TournamentDetailPane(
            tournament = openedTournament,
            matches = uiState.matches.filter { it.tournamentId == openedTournament.id },
            teamsCount = uiState.teams.count { it.tournamentId == openedTournament.id },
            onBack = { openedTournamentId = null },
            onUpdateStatus = { onUpdateTournamentStatus(openedTournament, it) },
            onDeleteTournament = {
                onDeleteTournament(openedTournament)
                openedTournamentId = null
            },
            onAddMatch = { title, time, slots, customSixth ->
                onAddMatch(openedTournament.id, title, time, slots, customSixth)
            },
            onAddSundaySchedule = { onAddSundaySchedule(openedTournament) },
            onAddDailySchedule = { onAddDailySchedule(openedTournament) },
            onDeleteMatch = onDeleteMatch,
            onJumpToRooms = {
                onSelectTournament(openedTournament.id)
                openedTournamentId = null
                onOpenRoomsTab()
            },
            onJumpToMaps = {
                onSelectTournament(openedTournament.id)
                openedTournamentId = null
                onOpenMapsTab()
            },
            modifier = modifier
        )
        return
    }

    val filtered = remember(uiState.tournaments, statusFilter) {
        if (statusFilter == null) uiState.tournaments
        else uiState.tournaments.filter { TournamentStatus.fromName(it.status) == statusFilter }
    }

    Box(modifier = modifier.fillMaxSize().background(ArenaBackground)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                ArenaHeroBanner(
                    tournamentCount = uiState.tournaments.size,
                    roomsReady = uiState.broadcastedCount,
                    onQuickRoomClick = onOpenRoomsTab,
                    onQuickMapClick = onOpenMapsTab,
                    onPhotoUpdated = { ok ->
                        onShowMessage(
                            if (ok) "FOX-ESPORTS profile photo updated!"
                            else "Could not save profile photo"
                        )
                    }
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatTile(
                        value = uiState.tournaments.size.toString(),
                        label = "Tournaments",
                        accent = FireOrange,
                        icon = Icons.Filled.EmojiEvents,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = uiState.matches.size.toString(),
                        label = "Total Rooms",
                        accent = NeonCyan,
                        icon = Icons.Filled.MeetingRoom,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = uiState.broadcastedCount.toString(),
                        label = "Broadcasted",
                        accent = EmeraldLive,
                        icon = Icons.Filled.Campaign,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Sunday (8 Matches) & Every Day (5 Matches) Schedule Switcher Card
            item {
                var showSunday by remember { mutableStateOf(true) }
                val activeSlots = if (showSunday) {
                    com.example.data.SundaySchedule.slots
                } else {
                    com.example.data.DailySchedule.slots
                }
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, (if (showSunday) AmberGold else NeonCyan).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sunday_daily_schedule_card")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (showSunday) "SUNDAY • 8 MATCHES" else "EVERY DAY • 5 MATCHES",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (showSunday) AmberGold else NeonCyan
                            )
                            StatusPill(
                                label = "6 ROOMS / MATCH",
                                background = AmberGoldContainer,
                                foreground = AmberGold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = showSunday,
                                onClick = { showSunday = true },
                                label = { Text("Sunday (8)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberGold,
                                    selectedLabelColor = VoidObsidian,
                                    containerColor = SurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("schedule_chip_sunday")
                            )
                            FilterChip(
                                selected = !showSunday,
                                onClick = { showSunday = false },
                                label = { Text("Every Day (5)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = VoidObsidian,
                                    containerColor = SurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("schedule_chip_daily")
                            )
                        }
                        Text(
                            text = "Fixed: Bermuda • NeXTerra • Purgatory • Solara • Kalahari  +  Room 6 Random",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(activeSlots) { slot ->
                                Surface(
                                    color = SurfaceElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BorderHairline),
                                    modifier = Modifier.clickable(onClick = onOpenRoomsTab)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = "M${slot.matchNumber}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = FireOrange
                                        )
                                        Text(
                                            text = slot.shortTime,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Room broadcast reminder banner when any match is missing room credentials
            if (uiState.roomsNeedingIdCount > 0) {
                item {
                    Surface(
                        color = FireOrangeContainer.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenRoomsTab)
                            .testTag("needs_room_id_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(FireOrange.copy(alpha = 0.2f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Campaign,
                                        contentDescription = null,
                                        tint = FireOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${uiState.roomsNeedingIdCount} Match Room Needs ID & Password",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Tap to enter & broadcast before match starts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Rooms",
                                tint = FireOrange
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "YOUR TOURNAMENTS",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    StatusPill(
                        label = "NO ALPINE",
                        background = EmeraldContainer,
                        foreground = EmeraldLive
                    )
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
                            label = { Text("All (${uiState.tournaments.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FireOrange,
                                selectedLabelColor = VoidObsidian,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("filter_tournaments_all")
                        )
                    }
                    items(TournamentStatus.entries) { status ->
                        FilterChip(
                            selected = statusFilter == status,
                            onClick = { statusFilter = if (statusFilter == status) null else status },
                            label = { Text(status.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FireOrange,
                                selectedLabelColor = VoidObsidian,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("filter_tournaments_${status.name.lowercase()}")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyArenaState(
                        icon = Icons.Filled.SportsEsports,
                        title = "No Tournaments Here",
                        subtitle = "Create a Free Fire India scrim or cup to manage squads, random maps (no Alpine), and live room broadcasts.",
                        modifier = Modifier.fillMaxWidth(),
                        action = {
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                                modifier = Modifier.testTag("empty_create_tournament_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Create Tournament", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { tournament ->
                    val matches = uiState.matches.filter { it.tournamentId == tournament.id }
                    val teamsCount = uiState.teams.count { it.tournamentId == tournament.id }
                    TournamentCard(
                        tournament = tournament,
                        matches = matches,
                        teamsCount = teamsCount,
                        onClick = {
                            onSelectTournament(tournament.id)
                            openedTournamentId = tournament.id
                        }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = FireOrange,
            contentColor = VoidObsidian,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("create_tournament_fab")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.cd_add_tournament)
            )
        }
    }

    if (showCreateDialog) {
        CreateTournamentDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, mode, org, prize, slots, killPts, rules, matchCount ->
                onCreateTournament(name, mode, org, prize, slots, killPts, rules, matchCount)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun ArenaHeroBanner(
    tournamentCount: Int,
    roomsReady: Int,
    onQuickRoomClick: () -> Unit,
    onQuickMapClick: () -> Unit,
    onPhotoUpdated: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(206.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceElevated)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_arena_hero),
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color(0xFF0A0E16).copy(alpha = 0.78f),
                            Color(0xFF0A0E16).copy(alpha = 0.96f)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    com.example.ui.components.FoxProfileAvatarPicker(
                        size = 56.dp,
                        onPhotoUpdated = onPhotoUpdated
                    )
                    Column {
                        Text(
                            text = "FOX-ESPORTS",
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp),
                            color = TextPrimary
                        )
                        Text(
                            text = "Tap photo to set your logo",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberGold
                        )
                    }
                }
                StatusPill(
                    label = "FFI HUB",
                    background = FireOrange.copy(alpha = 0.22f),
                    foreground = FireOrange,
                    showDot = true
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "$tournamentCount cup${if (tournamentCount == 1) "" else "s"} • $roomsReady broadcast${if (roomsReady == 1) "" else "s"} • ₹30 entry • ₹80/₹60/₹50 prizes",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onQuickRoomClick,
                        colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("hero_rooms_button")
                    ) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Broadcast Room", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onQuickMapClick,
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("hero_random_map_button")
                    ) {
                        Text("Random Map", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun TournamentCard(
    tournament: TournamentEntity,
    matches: List<MatchEntity>,
    teamsCount: Int,
    onClick: () -> Unit
) {
    val status = TournamentStatus.fromName(tournament.status)
    val mode = GameMode.fromName(tournament.gameMode)
    val nextMatch = matches.firstOrNull {
        RoomStatus.fromName(it.roomStatus) != RoomStatus.COMPLETED
    } ?: matches.lastOrNull()

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (status == TournamentStatus.LIVE) EmeraldLive.copy(alpha = 0.4f) else BorderHairline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("tournament_card_${tournament.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TournamentStatusPill(status)
                        StatusPill(
                            label = mode.label.uppercase(),
                            background = SurfaceCardHigh,
                            foreground = TextSecondary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tournament.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "by ${tournament.organizerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                Surface(
                    color = AmberGoldContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.35f))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "PRIZE",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold
                        )
                        Text(
                            text = tournament.prizePool,
                            style = MaterialTheme.typography.titleLarge,
                            color = AmberGold
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoIconText(Icons.Filled.Groups, "$teamsCount / ${tournament.totalSlots} Squads")
                InfoIconText(Icons.Filled.PlayArrow, "${matches.size} Matches")
                InfoIconText(Icons.Filled.Shield, "${tournament.killPoints} pt/kill")
            }

            if (nextMatch != null) {
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            MapChipBadge(nextMatch.mapName, isCustom = nextMatch.isCustomMap)
                            Text(
                                text = nextMatch.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        RoomStatusPill(RoomStatus.fromName(nextMatch.roomStatus))
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoIconText(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun TournamentDetailPane(
    tournament: TournamentEntity,
    matches: List<MatchEntity>,
    teamsCount: Int,
    onBack: () -> Unit,
    onUpdateStatus: (TournamentStatus) -> Unit,
    onDeleteTournament: () -> Unit,
    onAddMatch: (String, String, Int, String?) -> Unit,
    onAddSundaySchedule: () -> Unit,
    onAddDailySchedule: () -> Unit,
    onDeleteMatch: (MatchEntity) -> Unit,
    onJumpToRooms: () -> Unit,
    onJumpToMaps: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddMatchDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val groupedByMatch = remember(matches) {
        matches.groupBy { it.matchNumber }.toSortedMap()
    }

    Column(modifier = modifier.fillMaxSize().background(ArenaBackground)) {
        // Top header bar with Back button
        Surface(color = SurfaceElevated, border = BorderStroke(0.dp, Color.Transparent)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tournament.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${groupedByMatch.size} Match Slots • ${matches.size} Total Rooms • $teamsCount Squads",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.testTag("delete_tournament_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.cd_delete_tournament),
                        tint = CrimsonAlert
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TournamentStatus.entries.forEach { st ->
                        val active = TournamentStatus.fromName(tournament.status) == st
                        FilterChip(
                            selected = active,
                            onClick = { onUpdateStatus(st) },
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
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onJumpToRooms,
                        colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                        modifier = Modifier.weight(1f).testTag("detail_manage_rooms_btn")
                    ) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Broadcast Rooms")
                    }
                    OutlinedButton(
                        onClick = onJumpToMaps,
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        modifier = Modifier.weight(1f).testTag("detail_random_map_btn")
                    ) {
                        Text("Random Maps")
                    }
                }
            }

            if (tournament.rulesNote.isNotBlank()) {
                item {
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("TOURNAMENT RULES", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                            Spacer(Modifier.height(4.dp))
                            Text(tournament.rulesNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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
                    Text(
                        "SCHEDULE (${groupedByMatch.size} MATCHES)",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    TextButton(
                        onClick = { showAddMatchDialog = true },
                        modifier = Modifier.testTag("detail_add_match_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = FireOrange, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("+6 Rooms", color = FireOrange, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (groupedByMatch.isEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onAddSundaySchedule,
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Load Sunday 8-Match Schedule (9AM–11PM)")
                        }
                        OutlinedButton(
                            onClick = onAddDailySchedule,
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Load Daily 5-Match Schedule (8AM–9:30PM)")
                        }
                    }
                }
            }

            items(groupedByMatch.entries.toList(), key = { it.key }) { (mNum, roomList) ->
                val sortedRooms = roomList.sortedBy { it.roomNumber }
                val first = sortedRooms.first()
                val readyCount = sortedRooms.count { it.roomId.isNotBlank() && it.roomPassword.isNotBlank() }

                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onJumpToRooms)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "MATCH #$mNum • ${sortedRooms.size} ROOMS",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = AmberGold, modifier = Modifier.size(13.dp))
                                    Text(first.scheduledTime, style = MaterialTheme.typography.bodySmall, color = AmberGold)
                                }
                            }
                            StatusPill(
                                label = "$readyCount/${sortedRooms.size} READY",
                                background = if (readyCount == sortedRooms.size) EmeraldContainer else FireOrangeContainer,
                                foreground = if (readyCount == sortedRooms.size) EmeraldLive else FireOrange
                            )
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(sortedRooms, key = { it.id }) { room ->
                                MapChipBadge(
                                    mapName = "R${room.roomNumber} ${room.mapName}",
                                    isCustom = room.isCustomMap
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddMatchDialog) {
        AddMatchDialog(
            nextNumber = (groupedByMatch.keys.maxOrNull() ?: 0) + 1,
            onDismiss = { showAddMatchDialog = false },
            onAdd = { title, time, slots, customSixth ->
                onAddMatch(title, time, slots, customSixth)
                showAddMatchDialog = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = SurfaceElevated,
            title = { Text("Delete Tournament?", color = TextPrimary) },
            text = { Text("This deletes \"${tournament.name}\", all its matches, room IDs, and points.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteTournament()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = TextPrimary)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun CreateTournamentDialog(
    onDismiss: () -> Unit,
    onCreate: (String, GameMode, String, String, Int, Int, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var organizer by remember { mutableStateOf("") }
    var prize by remember { mutableStateOf("₹80/₹60/₹50") }
    var mode by remember { mutableStateOf(GameMode.SQUAD) }
    var slotsText by remember { mutableStateOf("12") }
    var killPtsText by remember { mutableStateOf("1") }
    var matchCount by remember { mutableIntStateOf(8) }
    var rules by remember { mutableStateOf("Entry ₹30 (UPI) • Per Match: 1st ₹80, 2nd ₹60, 3rd ₹50 • Top pts in 6 rooms wins • No Alpine") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = {
            Text("NEW TOURNAMENT", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Tournament Name") },
                        placeholder = { Text("FFI Sunday Cup #4") },
                        singleLine = true,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("input_tournament_name")
                    )
                }
                item {
                    OutlinedTextField(
                        value = organizer,
                        onValueChange = { organizer = it },
                        label = { Text("Organizer Name") },
                        placeholder = { Text("Your guild / channel") },
                        singleLine = true,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Text("Mode", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GameMode.entries) { gMode ->
                            FilterChip(
                                selected = mode == gMode,
                                onClick = {
                                    mode = gMode
                                    slotsText = gMode.defaultSlots.toString()
                                },
                                label = { Text(gMode.label) },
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = prize,
                            onValueChange = { prize = it },
                            label = { Text("Prize Pool") },
                            singleLine = true,
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = slotsText,
                            onValueChange = { slotsText = it.filter(Char::isDigit) },
                            label = { Text("Slots") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = killPtsText,
                            onValueChange = { killPtsText = it.filter(Char::isDigit).take(1) },
                            label = { Text("Kill Pts") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.weight(0.7f)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Schedule Preset (×6 rooms)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(1 to "1", 5 to "5 Daily", 8 to "8 Sun").forEach { (count, label) ->
                                    FilterChip(
                                        selected = matchCount == count,
                                        onClick = { matchCount = count },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AmberGold,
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
                    OutlinedTextField(
                        value = rules,
                        onValueChange = { rules = it },
                        label = { Text("Rules & Instructions") },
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
                    onCreate(
                        name,
                        mode,
                        organizer,
                        prize,
                        slotsText.toIntOrNull() ?: mode.defaultSlots,
                        killPtsText.toIntOrNull() ?: 1,
                        rules,
                        matchCount
                    )
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                modifier = Modifier.testTag("confirm_create_tournament_btn")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun AddMatchDialog(
    nextNumber: Int,
    onDismiss: () -> Unit,
    onAdd: (String, String, Int, String?) -> Unit
) {
    val suggestedTime = com.example.data.SundaySchedule.slots.getOrNull(nextNumber - 1)?.timeLabel
        ?: "Sunday, 9:00 PM IST"
    var title by remember { mutableStateOf("Match $nextNumber") }
    var time by remember { mutableStateOf(suggestedTime) }
    var customSixthMap by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = {
            Text("ADD MATCH #$nextNumber (6 ROOMS)", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Creates 6 rooms automatically:\nR1 Bermuda • R2 NeXTerra • R3 Purgatory • R4 Solara • R5 Kalahari • R6 Random",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberGold
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Match Title") },
                    singleLine = true,
                    colors = arenaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Scheduled Time") },
                    singleLine = true,
                    colors = arenaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = customSixthMap,
                    onValueChange = {
                        customSixthMap = it
                        errorMsg = if (MapPolicy.isForbiddenMap(it)) {
                            "Alpine is removed from this tournament pool."
                        } else null
                    },
                    label = { Text("Optional Room 6 Map (blank = Random)") },
                    placeholder = { Text("Leave blank to roll later") },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it, color = CrimsonAlert) } },
                    singleLine = true,
                    colors = arenaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = customSixthMap.trim()
                    if (trimmed.isNotEmpty() && MapPolicy.isForbiddenMap(trimmed)) {
                        errorMsg = "Alpine is removed from this tournament pool."
                        return@Button
                    }
                    onAdd(title, time, 48, trimmed.ifBlank { null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian)
            ) { Text("Create 6 Rooms") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun arenaTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FireOrange,
    unfocusedBorderColor = BorderHairline,
    focusedLabelColor = FireOrange,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = FireOrange,
    focusedContainerColor = SurfaceCard,
    unfocusedContainerColor = SurfaceCard
)
