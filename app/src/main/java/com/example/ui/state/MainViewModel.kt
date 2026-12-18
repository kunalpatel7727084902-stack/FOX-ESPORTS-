package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BroadcastLogEntity
import com.example.data.CustomMapEntity
import com.example.data.GameMode
import com.example.data.MapPolicy
import com.example.data.MatchEntity
import com.example.data.MatchResultEntity
import com.example.data.RoomStatus
import com.example.data.TeamEntity
import com.example.data.TeamStanding
import com.example.data.TournamentEntity
import com.example.data.TournamentRepository
import com.example.data.TournamentStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppTab(val label: String) {
    TOURNAMENTS("Tournaments"),
    ROOMS("Rooms"),
    MAPS("Maps"),
    STANDINGS("Standings")
}

data class MainUiState(
    val tournaments: List<TournamentEntity> = emptyList(),
    val matches: List<MatchEntity> = emptyList(),
    val teams: List<TeamEntity> = emptyList(),
    val results: List<MatchResultEntity> = emptyList(),
    val customMaps: List<CustomMapEntity> = emptyList(),
    val broadcastLogs: List<BroadcastLogEntity> = emptyList(),
    val selectedTournamentId: Long? = null,
    val isSpinningMap: Boolean = false,
    val pickedMapName: String = "Bermuda",
    val mapHistory: List<String> = emptyList()
) {
    val activeTournament: TournamentEntity?
        get() = tournaments.firstOrNull { it.id == selectedTournamentId } ?: tournaments.firstOrNull()

    val activeStandings: List<TeamStanding>
        get() {
            val tId = activeTournament?.id ?: return emptyList()
            return TournamentRepository.calculateStandings(teams, results, tId)
        }

    val enabledMaps: List<CustomMapEntity>
        get() = customMaps.filter { it.isEnabled && !MapPolicy.isForbiddenMap(it.name) }

    val roomsNeedingIdCount: Int
        get() = matches.count { it.roomId.isBlank() || it.roomPassword.isBlank() }

    val broadcastedCount: Int
        get() = matches.count {
            val s = RoomStatus.fromName(it.roomStatus)
            s == RoomStatus.BROADCASTED || s == RoomStatus.LIVE
        }
}

private data class LocalUiExtras(
    val selectedTournamentId: Long?,
    val isSpinningMap: Boolean,
    val pickedMapName: String,
    val mapHistory: List<String>
)

private data class DbSnapshot(
    val tournaments: List<TournamentEntity>,
    val matches: List<MatchEntity>,
    val teams: List<TeamEntity>,
    val results: List<MatchResultEntity>,
    val customMaps: List<CustomMapEntity>,
    val logs: List<BroadcastLogEntity>
)

class MainViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = TournamentRepository(AppDatabase.getInstance(application))

    private val _selectedTournamentId = MutableStateFlow<Long?>(null)
    private val _isSpinningMap = MutableStateFlow(false)
    private val _pickedMapName = MutableStateFlow("Bermuda")
    private val _mapHistory = MutableStateFlow<List<String>>(listOf("Bermuda", "Purgatory"))

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val dbFlow = combine(
        repository.tournaments,
        repository.matches,
        repository.teams,
        repository.results,
        repository.customMaps
    ) { tournaments, matches, teams, results, maps ->
        DbSnapshot(
            tournaments = tournaments,
            matches = matches,
            teams = teams,
            results = results,
            customMaps = maps.filterNot { MapPolicy.isForbiddenMap(it.name) },
            logs = emptyList()
        )
    }.combine(repository.broadcastLogs) { snap, logs ->
        snap.copy(logs = logs)
    }

    private val extrasFlow = combine(
        _selectedTournamentId,
        _isSpinningMap,
        _pickedMapName,
        _mapHistory
    ) { selectedId, spinning, picked, history ->
        LocalUiExtras(selectedId, spinning, picked, history)
    }

    val uiState: StateFlow<MainUiState> = combine(dbFlow, extrasFlow) { db, extras ->
        val resolvedId = extras.selectedTournamentId?.takeIf { id ->
            db.tournaments.any { it.id == id }
        } ?: db.tournaments.firstOrNull()?.id

        MainUiState(
            tournaments = db.tournaments,
            matches = db.matches,
            teams = db.teams,
            results = db.results,
            customMaps = db.customMaps,
            broadcastLogs = db.logs,
            selectedTournamentId = resolvedId,
            isSpinningMap = extras.isSpinningMap,
            pickedMapName = extras.pickedMapName,
            mapHistory = extras.mapHistory
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun selectTournament(id: Long) {
        _selectedTournamentId.value = id
    }

    fun emitMessage(msg: String) {
        _snackbarMessage.tryEmit(msg)
    }

    fun createTournament(
        name: String,
        gameMode: GameMode,
        organizerName: String,
        prizePool: String,
        totalSlots: Int,
        killPoints: Int,
        rulesNote: String,
        initialMatchCount: Int
    ) {
        if (name.isBlank()) {
            emitMessage("Please enter a tournament name")
            return
        }
        viewModelScope.launch {
            val newId = repository.createTournament(
                name = name,
                gameMode = gameMode,
                organizerName = organizerName,
                prizePool = prizePool,
                totalSlots = totalSlots,
                killPoints = killPoints,
                rulesNote = rulesNote,
                initialMatchCount = initialMatchCount
            )
            _selectedTournamentId.value = newId
            emitMessage("Created \"$name\" with $initialMatchCount matches")
        }
    }

    fun updateTournamentStatus(tournament: TournamentEntity, status: TournamentStatus) {
        viewModelScope.launch {
            repository.updateTournamentStatus(tournament, status)
            emitMessage("${tournament.name} marked ${status.label}")
        }
    }

    fun deleteTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            repository.deleteTournament(tournament)
            emitMessage("Deleted \"${tournament.name}\"")
        }
    }

    fun addMatch(
        tournamentId: Long,
        title: String,
        scheduledTime: String,
        slotLimit: Int,
        customSixthMap: String? = null
    ) {
        if (customSixthMap != null && MapPolicy.isForbiddenMap(customSixthMap)) {
            emitMessage("Alpine map is removed from this tournament pool!")
            return
        }
        viewModelScope.launch {
            val nextNumber = (uiState.value.matches
                .filter { it.tournamentId == tournamentId }
                .maxOfOrNull { it.matchNumber } ?: 0) + 1
            repository.addMatchWithSixRooms(
                tournamentId = tournamentId,
                matchNumber = nextNumber,
                title = title,
                scheduledTime = scheduledTime,
                slotLimit = slotLimit,
                customSixthMap = customSixthMap
            )
            emitMessage("Added Match $nextNumber with 6 rooms (5 fixed + Random)")
        }
    }

    fun addSundaySchedule(tournament: TournamentEntity) {
        viewModelScope.launch {
            val existingNumbers = uiState.value.matches
                .filter { it.tournamentId == tournament.id }
                .map { it.matchNumber }
                .toSet()
            repository.addSundayScheduleMatches(
                tournamentId = tournament.id,
                gameMode = GameMode.fromName(tournament.gameMode),
                existingMatchNumbers = existingNumbers
            )
            emitMessage("Added 8 Sunday matches × 6 rooms (48 rooms total)")
        }
    }

    fun addDailySchedule(tournament: TournamentEntity) {
        viewModelScope.launch {
            val existingNumbers = uiState.value.matches
                .filter { it.tournamentId == tournament.id }
                .map { it.matchNumber }
                .toSet()
            repository.addDailyScheduleMatches(
                tournamentId = tournament.id,
                gameMode = GameMode.fromName(tournament.gameMode),
                existingMatchNumbers = existingNumbers
            )
            emitMessage("Added 5 Daily matches × 6 rooms (30 rooms total)")
        }
    }

    fun rollMapForRoom(match: MatchEntity) {
        val pool = uiState.value.enabledMaps
        if (pool.isEmpty()) {
            emitMessage("Enable at least one map in the Maps tab")
            return
        }
        val picked = pool[Random.nextInt(pool.size)]
        viewModelScope.launch {
            val ok = repository.assignMapToMatch(match.id, picked.name, !picked.isBuiltIn)
            if (ok) {
                _pickedMapName.value = picked.name
                _mapHistory.value = (listOf(picked.name) + _mapHistory.value).take(8)
                emitMessage("M${match.matchNumber} Room ${match.roomNumber} rolled → ${picked.name}!")
            }
        }
    }

    fun deleteMatch(match: MatchEntity) {
        viewModelScope.launch {
            repository.deleteMatch(match)
            emitMessage("Removed ${match.title}")
        }
    }

    fun saveRoomDetails(
        match: MatchEntity,
        roomId: String,
        roomPassword: String,
        status: RoomStatus,
        serverRegion: String,
        perspective: String,
        slotLimit: Int,
        organizerNote: String,
        scheduledTime: String
    ) {
        val autoStatus = if (roomId.isNotBlank() && roomPassword.isNotBlank() && status == RoomStatus.DRAFT) {
            RoomStatus.READY
        } else if (roomId.isBlank() && roomPassword.isBlank()) {
            RoomStatus.DRAFT
        } else {
            status
        }
        viewModelScope.launch {
            repository.saveRoomDetails(
                matchId = match.id,
                roomId = roomId,
                roomPassword = roomPassword,
                status = autoStatus,
                serverRegion = serverRegion,
                perspective = perspective,
                slotLimit = slotLimit,
                organizerNote = organizerNote,
                scheduledTime = scheduledTime
            )
            emitMessage("Saved room details for ${match.title}")
        }
    }

    fun markRoomStatus(match: MatchEntity, status: RoomStatus) {
        viewModelScope.launch {
            repository.setRoomStatus(match.id, status)
            emitMessage("${match.title} → ${status.label}")
        }
    }

    fun recordBroadcast(match: MatchEntity, message: String) {
        val tourney = uiState.value.tournaments.firstOrNull { it.id == match.tournamentId }
        viewModelScope.launch {
            repository.recordBroadcast(
                match = match,
                tournamentName = tourney?.name ?: "FFI Tourney",
                message = message
            )
            emitMessage("Broadcast logged for ${match.title}")
        }
    }

    fun spinRandomMap() {
        if (_isSpinningMap.value) return
        val pool = uiState.value.enabledMaps
        if (pool.isEmpty()) {
            emitMessage("Enable at least one map in the pool")
            return
        }
        viewModelScope.launch {
            _isSpinningMap.value = true
            val steps = if (pool.size == 1) 4 else 14
            var lastName = _pickedMapName.value
            for (i in 0 until steps) {
                val candidate = if (pool.size > 1) {
                    pool.filter { it.name != lastName }.randomOrNull() ?: pool.first()
                } else {
                    pool.first()
                }
                lastName = candidate.name
                _pickedMapName.value = lastName
                val waitMs = 60L + (i * i * 3L)
                delay(waitMs.coerceAtMost(280L))
            }
            val finalPick = pool[Random.nextInt(pool.size)].name
            _pickedMapName.value = finalPick
            _mapHistory.value = (listOf(finalPick) + _mapHistory.value).take(8)
            _isSpinningMap.value = false
            emitMessage("Random map selected: $finalPick (No Alpine)")
        }
    }

    fun selectManualMap(mapName: String) {
        if (MapPolicy.isForbiddenMap(mapName)) {
            emitMessage("Alpine is removed from this tournament pool")
            return
        }
        _pickedMapName.value = mapName
    }

    fun addCustomMap(name: String, description: String, accentHex: Long): String? {
        val clean = name.trim()
        if (clean.isEmpty()) return "Enter a custom map name"
        if (MapPolicy.isForbiddenMap(clean)) {
            return "Alpine map is removed from this tournament pool. Choose a different map!"
        }
        if (uiState.value.customMaps.any { it.name.equals(clean, ignoreCase = true) }) {
            return "\"$clean\" is already in your map pool"
        }
        viewModelScope.launch {
            val ok = repository.addCustomMap(clean, description, accentHex)
            if (ok) {
                _pickedMapName.value = clean
                emitMessage("Added custom map \"$clean\"")
            }
        }
        return null
    }

    fun toggleMapEnabled(map: CustomMapEntity) {
        val enabledCount = uiState.value.enabledMaps.size
        if (map.isEnabled && enabledCount <= 1) {
            emitMessage("Keep at least 1 map active for random rolls")
            return
        }
        viewModelScope.launch {
            repository.toggleMapEnabled(map)
        }
    }

    fun deleteCustomMap(map: CustomMapEntity) {
        viewModelScope.launch {
            repository.deleteCustomMap(map)
            emitMessage("Deleted custom map \"${map.name}\"")
        }
    }

    fun assignMapToMatch(match: MatchEntity, mapName: String) {
        if (MapPolicy.isForbiddenMap(mapName)) {
            emitMessage("Alpine is removed from this tournament pool")
            return
        }
        val isCustom = uiState.value.customMaps.firstOrNull {
            it.name.equals(mapName, ignoreCase = true)
        }?.isBuiltIn == false
        viewModelScope.launch {
            val ok = repository.assignMapToMatch(match.id, mapName, isCustom)
            if (ok) {
                emitMessage("${match.title} set to $mapName")
            }
        }
    }

    fun addTeam(
        tournamentId: Long,
        name: String,
        tag: String,
        captainName: String,
        contact: String,
        payoutUpiOrNumber: String = "",
        entryFeePaid: Boolean = false
    ) {
        if (name.isBlank()) {
            emitMessage("Enter a squad name")
            return
        }
        viewModelScope.launch {
            val existing = uiState.value.teams.filter { it.tournamentId == tournamentId }
            val nextSlot = (existing.maxOfOrNull { it.slotNumber } ?: 0) + 1
            repository.addTeam(
                tournamentId = tournamentId,
                slotNumber = nextSlot,
                name = name,
                tag = tag,
                captainName = captainName,
                contact = contact,
                payoutUpiOrNumber = payoutUpiOrNumber,
                entryFeePaid = entryFeePaid
            )
            emitMessage("Registered squad \"$name\" in Slot #$nextSlot")
        }
    }

    fun toggleEntryFeePaid(team: TeamEntity) {
        viewModelScope.launch {
            repository.toggleEntryFeePaid(team)
            emitMessage(
                if (!team.entryFeePaid) "${team.name}: Entry fee marked PAID"
                else "${team.name}: Entry fee marked pending"
            )
        }
    }

    fun togglePayoutSent(team: TeamEntity) {
        viewModelScope.launch {
            repository.togglePayoutSent(team)
            emitMessage(
                if (!team.payoutSent) "${team.name}: Winning prize marked SENT"
                else "${team.name}: Payout reset to pending"
            )
        }
    }

    fun updateTeamPayoutHandle(team: TeamEntity, upiOrNumber: String) {
        viewModelScope.launch {
            repository.updateTeamPayoutHandle(team.id, upiOrNumber)
            emitMessage("Updated payout UPI/number for ${team.name}")
        }
    }

    fun updatePaymentSettings(
        tournamentId: Long,
        entryFee: Int,
        firstPrize: Int,
        secondPrize: Int,
        thirdPrize: Int,
        organizerUpiId: String,
        organizerPayNumber: String
    ) {
        viewModelScope.launch {
            repository.updatePaymentSettings(
                tournamentId = tournamentId,
                entryFee = entryFee,
                firstPrize = firstPrize,
                secondPrize = secondPrize,
                thirdPrize = thirdPrize,
                organizerUpiId = organizerUpiId,
                organizerPayNumber = organizerPayNumber
            )
            emitMessage("Updated entry fee (₹$entryFee), prizes & UPI settings")
        }
    }

    fun deleteTeam(team: TeamEntity) {
        viewModelScope.launch {
            repository.deleteTeam(team)
            emitMessage("Removed \"${team.name}\"")
        }
    }

    fun saveMatchResults(
        tournament: TournamentEntity,
        match: MatchEntity,
        entries: List<Triple<Long, Int, Int>>
    ) {
        viewModelScope.launch {
            repository.saveMatchResults(
                tournamentId = tournament.id,
                matchId = match.id,
                killPointsMultiplier = tournament.killPoints,
                entries = entries
            )
            emitMessage("Points updated for ${match.title}")
        }
    }
}
