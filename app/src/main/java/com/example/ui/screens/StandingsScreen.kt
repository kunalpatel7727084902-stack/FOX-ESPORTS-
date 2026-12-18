package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MatchEntity
import com.example.data.TeamEntity
import com.example.data.TeamStanding
import com.example.data.TournamentEntity
import com.example.data.TournamentRepository
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.components.openUpiPayment
import com.example.ui.components.shareTextMessage
import com.example.ui.state.MainUiState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldContainer
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BronzeRank
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanContainer
import com.example.ui.theme.SilverRank
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

@Composable
fun StandingsScreen(
    uiState: MainUiState,
    onSelectTournament: (Long) -> Unit,
    onAddTeam: (Long, String, String, String, String, String, Boolean) -> Unit,
    onToggleEntryFeePaid: (TeamEntity) -> Unit,
    onTogglePayoutSent: (TeamEntity) -> Unit,
    onUpdateTeamPayoutHandle: (TeamEntity, String) -> Unit,
    onUpdatePaymentSettings: (Long, Int, Int, Int, Int, String, String) -> Unit,
    onDeleteTeam: (TeamEntity) -> Unit,
    onSaveMatchResults: (TournamentEntity, MatchEntity, List<Triple<Long, Int, Int>>) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeTournament = uiState.activeTournament
    val tMatches = remember(uiState.matches, activeTournament?.id) {
        activeTournament?.let { t -> uiState.matches.filter { it.tournamentId == t.id } }.orEmpty()
    }
    val matchNumbers = remember(tMatches) {
        tMatches.map { it.matchNumber }.distinct().sorted()
    }
    var selectedMatchFilter by remember(activeTournament?.id) {
        mutableStateOf<Int?>(null)
    }

    val tTeams = remember(uiState.teams, activeTournament?.id) {
        activeTournament?.let { t -> uiState.teams.filter { it.tournamentId == t.id } }.orEmpty()
    }
    val standings = remember(tTeams, uiState.results, activeTournament?.id, tMatches, selectedMatchFilter) {
        val tId = activeTournament?.id ?: return@remember emptyList()
        TournamentRepository.calculateStandings(
            teams = tTeams,
            results = uiState.results,
            tournamentId = tId,
            matches = tMatches,
            matchNumber = selectedMatchFilter
        )
    }

    var showAddTeamDialog by remember { mutableStateOf(false) }
    var showLogResultDialog by remember { mutableStateOf(false) }
    var showTeamsSheet by remember { mutableStateOf(false) }
    var showPaymentSettingsDialog by remember { mutableStateOf(false) }
    var editingPayoutTeam by remember { mutableStateOf<TeamEntity?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("WINNERS & PAYOUTS", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(
                        text = if (selectedMatchFilter == null) "Overall Standings • All Rooms"
                        else "Match #$selectedMatchFilter Winners (Top pts in 6 rooms)",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberGold
                    )
                }
                if (activeTournament != null && standings.isNotEmpty()) {
                    OutlinedButton(
                        onClick = {
                            val msg = TournamentRepository.buildStandingsMessage(
                                activeTournament,
                                standings,
                                matchNumber = selectedMatchFilter
                            )
                            shareTextMessage(
                                context = context,
                                chooserTitle = context.getString(R.string.share_standings_chooser),
                                message = msg
                            )
                        },
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("share_standings_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Share", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (uiState.tournaments.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.tournaments, key = { it.id }) { t ->
                        FilterChip(
                            selected = activeTournament?.id == t.id,
                            onClick = { onSelectTournament(t.id) },
                            label = { Text(t.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
        }

        if (activeTournament == null) {
            item {
                EmptyArenaState(
                    icon = Icons.Filled.Leaderboard,
                    title = "No Active Tournament",
                    subtitle = "Create a tournament first to track ₹30 entry fees, 6-room winners, and ₹80/₹60/₹50 UPI payouts.",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            // Entry Fee & UPI Payout Summary Card
            item {
                val paidCount = tTeams.count { it.entryFeePaid }
                val collectedAmount = paidCount * activeTournament.entryFee
                val pendingCount = (tTeams.size - paidCount).coerceAtLeast(0)

                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().testTag("upi_prize_summary_card")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(20.dp))
                                Text("ENTRY FEE & UPI PAYOUTS", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            }
                            IconButton(
                                onClick = { showPaymentSettingsDialog = true },
                                modifier = Modifier.testTag("edit_upi_settings_btn")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit UPI and prizes", tint = AmberGold, modifier = Modifier.size(18.dp))
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatusPill(
                                label = "ENTRY ₹${activeTournament.entryFee}",
                                background = FireOrangeContainer,
                                foreground = FireOrange
                            )
                            StatusPill(
                                label = "1ST ₹${activeTournament.firstPrize}",
                                background = AmberGoldContainer,
                                foreground = AmberGold
                            )
                            StatusPill(
                                label = "2ND ₹${activeTournament.secondPrize}",
                                background = SurfaceCard,
                                foreground = SilverRank
                            )
                            StatusPill(
                                label = "3RD ₹${activeTournament.thirdPrize}",
                                background = SurfaceCard,
                                foreground = BronzeRank
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "Collected: ₹$collectedAmount ($paidCount/${tTeams.size} paid)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldLive
                                )
                                Text(
                                    text = buildString {
                                        if (activeTournament.organizerUpiId.isNotBlank()) append("UPI: ${activeTournament.organizerUpiId}")
                                        else if (activeTournament.organizerPayNumber.isNotBlank()) append("No.: ${activeTournament.organizerPayNumber}")
                                        else append("Tap pencil icon to set your UPI ID / Number")
                                        if (pendingCount > 0) append(" • $pendingCount pending")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row {
                                if (activeTournament.organizerUpiId.isNotBlank() || activeTournament.organizerPayNumber.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            val value = activeTournament.organizerUpiId.ifBlank { activeTournament.organizerPayNumber }
                                            copyToClipboard(context, "Organizer UPI", value)
                                            onShowMessage("Copied UPI: $value")
                                        }
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy UPI ID", tint = NeonCyan, modifier = Modifier.size(18.dp))
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        val msg = TournamentRepository.buildEntryFeeRequestMessage(activeTournament)
                                        shareTextMessage(context, "Share ₹${activeTournament.entryFee} Entry Payment", msg)
                                    },
                                    modifier = Modifier.testTag("share_entry_upi_btn")
                                ) {
                                    Icon(Icons.Filled.Payments, contentDescription = "Share Entry Fee UPI", tint = FireOrange, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Per-Match 6-Room Winner Selector
            if (matchNumbers.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedMatchFilter == null,
                                onClick = { selectedMatchFilter = null },
                                label = { Text("All Matches") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = VoidObsidian,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                        items(matchNumbers) { mNum ->
                            val sample = tMatches.firstOrNull { it.matchNumber == mNum }
                            val shortTime = sample?.scheduledTime
                                ?.removePrefix("Sunday, ")
                                ?.removeSuffix(" IST")
                                ?: "M$mNum"
                            FilterChip(
                                selected = selectedMatchFilter == mNum,
                                onClick = { selectedMatchFilter = mNum },
                                label = { Text("M$mNum • $shortTime") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberGold,
                                    selectedLabelColor = VoidObsidian,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("standings_match_filter_$mNum")
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { showLogResultDialog = true },
                        enabled = tTeams.isNotEmpty() && tMatches.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.2f).testTag("log_result_btn")
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Log Room Pts", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { showAddTeamDialog = true },
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("add_team_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Squad", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (standings.isEmpty()) {
                item {
                    EmptyArenaState(
                        icon = Icons.Filled.Groups,
                        title = "No Squads Registered",
                        subtitle = "Register squads with their UPI ID or mobile number to collect ₹30 entry and pay ₹80/₹60/₹50 prizes.",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                // Top 3 Winners Podium Cards with ₹80 / ₹60 / ₹50 & UPI Payout action
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        standings.take(3).forEach { row ->
                            val prize = TournamentRepository.prizeForRank(activeTournament, row.rank)
                            WinnerPodiumCard(
                                row = row,
                                prizeInr = prize,
                                onPayClick = {
                                    val handle = row.team.payoutUpiOrNumber
                                    if (handle.isBlank()) {
                                        editingPayoutTeam = row.team
                                    } else {
                                        val opened = openUpiPayment(
                                            context = context,
                                            upiOrNumber = handle,
                                            payeeName = row.team.name,
                                            amountInr = prize,
                                            note = "FFI Winner #${row.rank} Prize"
                                        )
                                        if (!opened) {
                                            onShowMessage("Copied $handle — pay ₹$prize via UPI app")
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Full Leaderboard Table
                item {
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceElevated)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text("#", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(26.dp))
                                Text("SQUAD / ENTRY", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f))
                                Text("RM", style = MaterialTheme.typography.labelSmall, color = TextMuted, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                                Text("K", style = MaterialTheme.typography.labelSmall, color = TextMuted, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
                                Text("PTS", style = MaterialTheme.typography.labelSmall, color = AmberGold, textAlign = TextAlign.End, modifier = Modifier.width(38.dp))
                            }
                            standings.forEachIndexed { idx, row ->
                                if (idx > 0) HorizontalDivider(color = BorderHairline.copy(alpha = 0.55f))
                                val prize = TournamentRepository.prizeForRank(activeTournament, row.rank)
                                val rankColor = when (row.rank) {
                                    1 -> AmberGold
                                    2 -> SilverRank
                                    3 -> BronzeRank
                                    else -> TextSecondary
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { editingPayoutTeam = row.team }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "${row.rank}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = rankColor,
                                        modifier = Modifier.width(26.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = row.team.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (prize > 0) {
                                                Text(
                                                    text = "₹$prize",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = AmberGold
                                                )
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (row.team.entryFeePaid) "₹${activeTournament.entryFee} Paid" else "Fee Pending",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (row.team.entryFeePaid) EmeraldLive else CrimsonAlert
                                            )
                                            if (row.rank <= 3 && row.team.payoutSent) {
                                                Text("• Prize Sent", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${row.matchesPlayed}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(28.dp)
                                    )
                                    Text(
                                        text = "${row.totalKills}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        color = NeonCyan,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(28.dp)
                                    )
                                    Text(
                                        text = "${row.totalPoints}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (row.rank == 1) AmberGold else TextPrimary,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(38.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showTeamsSheet = true },
                        border = BorderStroke(1.dp, BorderHairline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                        modifier = Modifier.fillMaxWidth().testTag("manage_squads_upi_btn")
                    ) {
                        Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Manage Squads, ₹${activeTournament.entryFee} Entry & UPI (${tTeams.size})")
                    }
                }
            }
        }
    }

    if (showAddTeamDialog && activeTournament != null) {
        AddSquadDialog(
            entryFee = activeTournament.entryFee,
            onDismiss = { showAddTeamDialog = false },
            onAdd = { name, tag, captain, contact, upiOrNumber, feePaid ->
                onAddTeam(activeTournament.id, name, tag, captain, contact, upiOrNumber, feePaid)
                showAddTeamDialog = false
            }
        )
    }

    if (showLogResultDialog && activeTournament != null) {
        LogMatchResultDialog(
            tournament = activeTournament,
            matches = tMatches,
            teams = tTeams,
            onDismiss = { showLogResultDialog = false },
            onSave = { match, entries ->
                onSaveMatchResults(activeTournament, match, entries)
                showLogResultDialog = false
            }
        )
    }

    if (showPaymentSettingsDialog && activeTournament != null) {
        PaymentSettingsDialog(
            tournament = activeTournament,
            onDismiss = { showPaymentSettingsDialog = false },
            onSave = { entry, p1, p2, p3, upi, number ->
                onUpdatePaymentSettings(activeTournament.id, entry, p1, p2, p3, upi, number)
                showPaymentSettingsDialog = false
            }
        )
    }

    editingPayoutTeam?.let { team ->
        val standingRow = standings.firstOrNull { it.team.id == team.id }
        val prize = if (activeTournament != null && standingRow != null) {
            TournamentRepository.prizeForRank(activeTournament, standingRow.rank)
        } else 0
        TeamPayoutDialog(
            team = team,
            entryFee = activeTournament?.entryFee ?: 30,
            prizeAmount = prize,
            onDismiss = { editingPayoutTeam = null },
            onSaveHandle = { handle ->
                onUpdateTeamPayoutHandle(team, handle)
                editingPayoutTeam = null
            },
            onToggleEntryPaid = { onToggleEntryFeePaid(team) },
            onTogglePayoutSent = { onTogglePayoutSent(team) },
            onLaunchUpi = { handle ->
                val ok = openUpiPayment(
                    context = context,
                    upiOrNumber = handle,
                    payeeName = team.name,
                    amountInr = if (prize > 0) prize else (activeTournament?.firstPrize ?: 80),
                    note = "FFI Winner Prize"
                )
                if (!ok) {
                    onShowMessage("Copied $handle — complete transfer via UPI app")
                }
            }
        )
    }

    if (showTeamsSheet && activeTournament != null) {
        AlertDialog(
            onDismissRequest = { showTeamsSheet = false },
            containerColor = SurfaceElevated,
            title = { Text("SQUADS • ₹${activeTournament.entryFee} ENTRY", style = MaterialTheme.typography.headlineSmall, color = TextPrimary) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tTeams, key = { it.id }) { team ->
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (team.entryFeePaid) EmeraldLive.copy(alpha = 0.4f) else BorderHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "#${team.slotNumber}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = FireOrange,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(30.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(team.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = team.payoutUpiOrNumber.ifBlank { "No UPI/number added" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (team.payoutUpiOrNumber.isNotBlank()) NeonCyan else TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                StatusPill(
                                    label = if (team.entryFeePaid) "PAID" else "DUE",
                                    background = if (team.entryFeePaid) EmeraldContainer else CrimsonContainer,
                                    foreground = if (team.entryFeePaid) EmeraldLive else CrimsonAlert,
                                    modifier = Modifier.clickable { onToggleEntryFeePaid(team) }
                                )
                                IconButton(onClick = { onDeleteTeam(team) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove squad", tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTeamsSheet = false }) { Text("Done", color = FireOrange) }
            }
        )
    }
}

@Composable
private fun WinnerPodiumCard(
    row: TeamStanding,
    prizeInr: Int,
    onPayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (accent, bg) = when (row.rank) {
        1 -> AmberGold to AmberGoldContainer.copy(alpha = 0.72f)
        2 -> SilverRank to SurfaceCard
        else -> BronzeRank to SurfaceCard
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        modifier = modifier.clickable(onClick = onPayClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.22f))
            ) {
                Text(text = "#${row.rank}", style = MaterialTheme.typography.labelLarge, color = accent)
            }
            Text(text = row.team.tag, style = MaterialTheme.typography.titleLarge, color = TextPrimary, maxLines = 1)
            Text(
                text = "${row.totalPoints} PTS",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = TextSecondary
            )
            Surface(
                color = if (row.team.payoutSent) EmeraldContainer else accent.copy(alpha = 0.18f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = if (row.team.payoutSent) "₹$prizeInr SENT" else "PAY ₹$prizeInr",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (row.team.payoutSent) EmeraldLive else accent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun AddSquadDialog(
    entryFee: Int,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var captain by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var payoutUpi by remember { mutableStateOf("") }
    var entryPaid by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text("REGISTER SQUAD", style = MaterialTheme.typography.headlineSmall, color = TextPrimary) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Squad Name") },
                        placeholder = { Text("e.g. Phoenix Esports") },
                        singleLine = true,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("input_squad_name")
                    )
                }
                item {
                    OutlinedTextField(
                        value = tag,
                        onValueChange = { tag = it.take(5).uppercase() },
                        label = { Text("Short Tag (max 5)") },
                        placeholder = { Text("e.g. PHX") },
                        singleLine = true,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = payoutUpi,
                        onValueChange = { payoutUpi = it.trim() },
                        label = { Text("Winner Payout UPI ID / Number") },
                        placeholder = { Text("9876543210 or name@ybl") },
                        singleLine = true,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("input_squad_upi")
                    )
                }
                item {
                    OutlinedTextField(
                        value = captain,
                        onValueChange = { captain = it },
                        label = { Text("IGL / Captain Name") },
                        singleLine = true,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = entryPaid,
                            onCheckedChange = { entryPaid = it },
                            colors = CheckboxDefaults.colors(checkedColor = EmeraldLive, checkmarkColor = VoidObsidian)
                        )
                        Text("₹$entryFee Entry Fee Paid via UPI", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, tag, captain, contact, payoutUpi, entryPaid) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                modifier = Modifier.testTag("confirm_add_squad_btn")
            ) { Text("Register") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun PaymentSettingsDialog(
    tournament: TournamentEntity,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int, String, String) -> Unit
) {
    var entryFee by remember { mutableStateOf(tournament.entryFee.toString()) }
    var p1 by remember { mutableStateOf(tournament.firstPrize.toString()) }
    var p2 by remember { mutableStateOf(tournament.secondPrize.toString()) }
    var p3 by remember { mutableStateOf(tournament.thirdPrize.toString()) }
    var upiId by remember { mutableStateOf(tournament.organizerUpiId) }
    var payNumber by remember { mutableStateOf(tournament.organizerPayNumber) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text("ENTRY FEE & UPI SETTINGS", style = MaterialTheme.typography.headlineSmall, color = TextPrimary) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedTextField(
                        value = entryFee,
                        onValueChange = { entryFee = it.filter(Char::isDigit) },
                        label = { Text("Entry Fee per Match (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = p1,
                            onValueChange = { p1 = it.filter(Char::isDigit) },
                            label = { Text("1st (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = p2,
                            onValueChange = { p2 = it.filter(Char::isDigit) },
                            label = { Text("2nd (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = p3,
                            onValueChange = { p3 = it.filter(Char::isDigit) },
                            label = { Text("3rd (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it.trim() },
                        label = { Text("Organizer UPI ID (for Entry Fee)") },
                        placeholder = { Text("yourname@okaxis / @ybl") },
                        singleLine = true,
                        colors = arenaTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("input_organizer_upi")
                    )
                }
                item {
                    OutlinedTextField(
                        value = payNumber,
                        onValueChange = { payNumber = it.filter(Char::isDigit).take(10) },
                        label = { Text("Payment Mobile Number (Optional)") },
                        placeholder = { Text("10-digit GPay / PhonePe number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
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
                        entryFee.toIntOrNull() ?: 30,
                        p1.toIntOrNull() ?: 80,
                        p2.toIntOrNull() ?: 60,
                        p3.toIntOrNull() ?: 50,
                        upiId,
                        payNumber
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian),
                modifier = Modifier.testTag("save_upi_settings_btn")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun TeamPayoutDialog(
    team: TeamEntity,
    entryFee: Int,
    prizeAmount: Int,
    onDismiss: () -> Unit,
    onSaveHandle: (String) -> Unit,
    onToggleEntryPaid: () -> Unit,
    onTogglePayoutSent: () -> Unit,
    onLaunchUpi: (String) -> Unit
) {
    var handle by remember { mutableStateOf(team.payoutUpiOrNumber) }
    var entryPaid by remember { mutableStateOf(team.entryFeePaid) }
    var payoutSent by remember { mutableStateOf(team.payoutSent) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = {
            Column {
                Text("${team.name} [${team.tag}]", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                if (prizeAmount > 0) {
                    Text("Winning Prize: ₹$prizeAmount via UPI / Number", style = MaterialTheme.typography.bodySmall, color = AmberGold)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it.trim() },
                    label = { Text("Winner UPI ID or Mobile Number") },
                    placeholder = { Text("e.g. squad@ybl or 9876543210") },
                    singleLine = true,
                    colors = arenaTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = entryPaid,
                        onClick = {
                            entryPaid = !entryPaid
                            onToggleEntryPaid()
                        },
                        label = { Text("₹$entryFee Entry Paid") },
                        leadingIcon = if (entryPaid) {
                            { Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldContainer,
                            selectedLabelColor = EmeraldLive,
                            containerColor = SurfaceCard,
                            labelColor = TextSecondary
                        )
                    )
                    if (prizeAmount > 0) {
                        FilterChip(
                            selected = payoutSent,
                            onClick = {
                                payoutSent = !payoutSent
                                onTogglePayoutSent()
                            },
                            label = { Text("₹$prizeAmount Sent") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyanContainer,
                                selectedLabelColor = NeonCyan,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
                if (handle.isNotBlank() && prizeAmount > 0) {
                    OutlinedButton(
                        onClick = { onLaunchUpi(handle) },
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (TournamentRepository.isUpiId(handle)) "Pay ₹$prizeAmount via UPI App"
                            else "Copy Number to Pay ₹$prizeAmount"
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveHandle(handle) },
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
        }
    )
}

@Composable
private fun LogMatchResultDialog(
    tournament: TournamentEntity,
    matches: List<MatchEntity>,
    teams: List<TeamEntity>,
    onDismiss: () -> Unit,
    onSave: (MatchEntity, List<Triple<Long, Int, Int>>) -> Unit
) {
    var selectedMatch by remember { mutableStateOf(matches.firstOrNull()) }
    val placements = remember {
        mutableStateMapOf<Long, String>().apply {
            teams.forEachIndexed { idx, team -> put(team.id, (idx + 1).toString()) }
        }
    }
    val kills = remember {
        mutableStateMapOf<Long, String>().apply {
            teams.forEach { team -> put(team.id, "0") }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = {
            Column {
                Text("LOG ROOM POINTS", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text("Points across 6 rooms decide #1 ₹${tournament.firstPrize}, #2 ₹${tournament.secondPrize}, #3 ₹${tournament.thirdPrize}", style = MaterialTheme.typography.bodySmall, color = AmberGold)
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(matches, key = { it.id }) { m ->
                            FilterChip(
                                selected = selectedMatch?.id == m.id,
                                onClick = { selectedMatch = m },
                                label = { Text("M${m.matchNumber} R${m.roomNumber}: ${m.mapName}") },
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
                items(teams, key = { it.id }) { team ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "[${team.tag}]",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = placements[team.id].orEmpty(),
                            onValueChange = { placements[team.id] = it.filter(Char::isDigit).take(2) },
                            label = { Text("Pos") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.width(68.dp)
                        )
                        OutlinedTextField(
                            value = kills[team.id].orEmpty(),
                            onValueChange = { kills[team.id] = it.filter(Char::isDigit).take(2) },
                            label = { Text("Kills") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = arenaTextFieldColors(),
                            modifier = Modifier.width(72.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val match = selectedMatch ?: return@Button
                    val list = teams.map { team ->
                        val pos = placements[team.id]?.toIntOrNull()?.coerceIn(1, 24) ?: 12
                        val k = kills[team.id]?.toIntOrNull()?.coerceIn(0, 48) ?: 0
                        Triple(team.id, pos, k)
                    }
                    onSave(match, list)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange, contentColor = VoidObsidian)
            ) { Text("Save Points") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
