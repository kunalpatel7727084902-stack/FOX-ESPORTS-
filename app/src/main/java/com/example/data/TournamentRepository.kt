package com.example.data

import kotlinx.coroutines.flow.Flow
import java.security.SecureRandom

class TournamentRepository(private val db: AppDatabase) {

    val tournaments: Flow<List<TournamentEntity>> = db.tournamentDao().observeAll()
    val matches: Flow<List<MatchEntity>> = db.matchDao().observeAll()
    val teams: Flow<List<TeamEntity>> = db.teamDao().observeAll()
    val results: Flow<List<MatchResultEntity>> = db.matchResultDao().observeAll()
    val customMaps: Flow<List<CustomMapEntity>> = db.customMapDao().observeAll()
    val broadcastLogs: Flow<List<BroadcastLogEntity>> = db.broadcastLogDao().observeRecent()

    suspend fun createTournament(
        name: String,
        gameMode: GameMode,
        organizerName: String,
        prizePool: String,
        totalSlots: Int,
        killPoints: Int,
        rulesNote: String,
        initialMatchCount: Int
    ): Long {
        val id = db.tournamentDao().insert(
            TournamentEntity(
                name = name.trim(),
                gameMode = gameMode.name,
                organizerName = organizerName.trim().ifBlank { "Organizer" },
                prizePool = prizePool.trim().ifBlank { "₹0" },
                totalSlots = totalSlots.coerceIn(2, 48),
                status = TournamentStatus.UPCOMING.name,
                killPoints = killPoints.coerceIn(0, 5),
                rulesNote = rulesNote.trim()
            )
        )
        val count = initialMatchCount.coerceIn(1, 8)
        val slotLimit = if (gameMode == GameMode.CLASH_SQUAD) 8 else 48
        val allRooms = mutableListOf<MatchEntity>()

        val scheduleList = when (count) {
            5 -> DailySchedule.slots
            else -> SundaySchedule.slots
        }
        for (matchIdx in 1..count) {
            val slotPreset = scheduleList.getOrNull(matchIdx - 1)
            val baseTitle = slotPreset?.title ?: "Match $matchIdx"
            val timeLabel = slotPreset?.timeLabel ?: "Schedule TBD"
            RoomBlueprint.sixRoomsPerMatch.forEach { bp ->
                allRooms += MatchEntity(
                    tournamentId = id,
                    matchNumber = matchIdx,
                    roomNumber = bp.roomNumber,
                    title = "$baseTitle • R${bp.roomNumber}",
                    mapName = bp.mapName,
                    isCustomMap = false,
                    isRandomSlot = bp.isRandomSlot,
                    scheduledTime = timeLabel,
                    slotLimit = slotLimit,
                    organizerNote = if (bp.isRandomSlot) {
                        "Room 6 is Random Map — roll before broadcasting (Alpine excluded)."
                    } else {
                        "Room opens 10 mins before start."
                    }
                )
            }
        }
        db.matchDao().insertAll(allRooms)
        return id
    }

    suspend fun addSundayScheduleMatches(tournamentId: Long, gameMode: GameMode, existingMatchNumbers: Set<Int>) {
        val startNum = (existingMatchNumbers.maxOrNull() ?: 0)
        val slotLimit = if (gameMode == GameMode.CLASH_SQUAD) 8 else 48
        val allRooms = mutableListOf<MatchEntity>()
        SundaySchedule.slots.forEachIndexed { idx, slot ->
            val mNum = startNum + idx + 1
            RoomBlueprint.sixRoomsPerMatch.forEach { bp ->
                allRooms += MatchEntity(
                    tournamentId = tournamentId,
                    matchNumber = mNum,
                    roomNumber = bp.roomNumber,
                    title = "${slot.title} • R${bp.roomNumber}",
                    mapName = bp.mapName,
                    isCustomMap = false,
                    isRandomSlot = bp.isRandomSlot,
                    scheduledTime = slot.timeLabel,
                    slotLimit = slotLimit
                )
            }
        }
        db.matchDao().insertAll(allRooms)
    }

    suspend fun addDailyScheduleMatches(tournamentId: Long, gameMode: GameMode, existingMatchNumbers: Set<Int>) {
        val startNum = (existingMatchNumbers.maxOrNull() ?: 0)
        val slotLimit = if (gameMode == GameMode.CLASH_SQUAD) 8 else 48
        val allRooms = mutableListOf<MatchEntity>()
        DailySchedule.slots.forEachIndexed { idx, slot ->
            val mNum = startNum + idx + 1
            RoomBlueprint.sixRoomsPerMatch.forEach { bp ->
                allRooms += MatchEntity(
                    tournamentId = tournamentId,
                    matchNumber = mNum,
                    roomNumber = bp.roomNumber,
                    title = "${slot.title} • R${bp.roomNumber}",
                    mapName = bp.mapName,
                    isCustomMap = false,
                    isRandomSlot = bp.isRandomSlot,
                    scheduledTime = slot.timeLabel,
                    slotLimit = slotLimit
                )
            }
        }
        db.matchDao().insertAll(allRooms)
    }

    suspend fun updateTournamentStatus(tournament: TournamentEntity, status: TournamentStatus) {
        db.tournamentDao().update(tournament.copy(status = status.name))
    }

    suspend fun deleteTournament(tournament: TournamentEntity) {
        db.tournamentDao().delete(tournament)
    }

    /**
     * Adds a full 6-room match block (Bermuda, NeXTerra, Purgatory, Solara, Kalahari + Random)
     * or a single custom room if singleRoomOnly is true.
     */
    suspend fun addMatchWithSixRooms(
        tournamentId: Long,
        matchNumber: Int,
        title: String,
        scheduledTime: String,
        slotLimit: Int,
        customSixthMap: String? = null
    ) {
        val cleanTitle = title.trim().ifBlank { "Match $matchNumber" }
        val cleanTime = scheduledTime.trim().ifBlank { "TBD" }
        val sixthMap = customSixthMap?.trim()?.takeIf { it.isNotEmpty() && !MapPolicy.isForbiddenMap(it) } ?: "Random"
        val rooms = RoomBlueprint.sixRoomsPerMatch.map { bp ->
            val mapName = if (bp.isRandomSlot) sixthMap else bp.mapName
            MatchEntity(
                tournamentId = tournamentId,
                matchNumber = matchNumber,
                roomNumber = bp.roomNumber,
                title = "$cleanTitle • R${bp.roomNumber}",
                mapName = mapName,
                isCustomMap = bp.isRandomSlot && sixthMap != "Random",
                isRandomSlot = bp.isRandomSlot,
                scheduledTime = cleanTime,
                slotLimit = slotLimit.coerceIn(2, 48)
            )
        }
        db.matchDao().insertAll(rooms)
    }

    suspend fun deleteMatch(match: MatchEntity) {
        db.matchDao().delete(match)
    }

    suspend fun saveRoomDetails(
        matchId: Long,
        roomId: String,
        roomPassword: String,
        status: RoomStatus,
        serverRegion: String,
        perspective: String,
        slotLimit: Int,
        organizerNote: String,
        scheduledTime: String
    ) {
        db.matchDao().updateRoomDetails(
            matchId = matchId,
            roomId = roomId.trim(),
            roomPassword = roomPassword.trim(),
            roomStatus = status.name,
            serverRegion = serverRegion.trim().ifBlank { "India" },
            perspective = perspective.trim().ifBlank { "TPP" },
            slotLimit = slotLimit.coerceIn(2, 48),
            organizerNote = organizerNote.trim(),
            scheduledTime = scheduledTime.trim().ifBlank { "TBD" }
        )
    }

    suspend fun recordBroadcast(
        match: MatchEntity,
        tournamentName: String,
        message: String
    ) {
        val now = System.currentTimeMillis()
        db.matchDao().markBroadcasted(match.id, RoomStatus.BROADCASTED.name, now)
        db.broadcastLogDao().insert(
            BroadcastLogEntity(
                matchId = match.id,
                tournamentName = tournamentName,
                matchTitle = "M${match.matchNumber} R${match.roomNumber} (${match.mapName})",
                roomId = match.roomId,
                mapName = match.mapName,
                messagePreview = "ID: ${match.roomId} | PASS: ${match.roomPassword} | ${match.mapName}",
                broadcastedAt = now
            )
        )
    }

    suspend fun setRoomStatus(matchId: Long, status: RoomStatus) {
        db.matchDao().updateStatus(matchId, status.name)
    }

    suspend fun assignMapToMatch(matchId: Long, mapName: String, isCustom: Boolean): Boolean {
        if (MapPolicy.isForbiddenMap(mapName)) return false
        db.matchDao().updateMap(matchId, mapName.trim(), isCustom)
        return true
    }

    suspend fun addCustomMap(name: String, description: String, accentHex: Long): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || MapPolicy.isForbiddenMap(trimmed)) return false
        db.customMapDao().insert(
            CustomMapEntity(
                name = trimmed,
                description = description.trim().ifBlank { "Organizer custom map" },
                accentHex = accentHex,
                isEnabled = true,
                isBuiltIn = false
            )
        )
        return true
    }

    suspend fun toggleMapEnabled(map: CustomMapEntity) {
        db.customMapDao().update(map.copy(isEnabled = !map.isEnabled))
    }

    suspend fun deleteCustomMap(map: CustomMapEntity) {
        if (!map.isBuiltIn) {
            db.customMapDao().delete(map)
        }
    }

    suspend fun addTeam(
        tournamentId: Long,
        slotNumber: Int,
        name: String,
        tag: String,
        captainName: String,
        contact: String,
        payoutUpiOrNumber: String = "",
        entryFeePaid: Boolean = false
    ) {
        db.teamDao().insert(
            TeamEntity(
                tournamentId = tournamentId,
                slotNumber = slotNumber,
                name = name.trim(),
                tag = tag.trim().uppercase().take(5).ifBlank { "SQD" },
                captainName = captainName.trim(),
                contact = contact.trim(),
                payoutUpiOrNumber = payoutUpiOrNumber.trim(),
                entryFeePaid = entryFeePaid
            )
        )
    }

    suspend fun toggleEntryFeePaid(team: TeamEntity) {
        db.teamDao().updateEntryFeePaid(team.id, !team.entryFeePaid)
    }

    suspend fun togglePayoutSent(team: TeamEntity) {
        db.teamDao().updatePayoutSent(team.id, !team.payoutSent)
    }

    suspend fun updateTeamPayoutHandle(teamId: Long, upiOrNumber: String) {
        db.teamDao().updatePayoutHandle(teamId, upiOrNumber.trim())
    }

    suspend fun updatePaymentSettings(
        tournamentId: Long,
        entryFee: Int,
        firstPrize: Int,
        secondPrize: Int,
        thirdPrize: Int,
        organizerUpiId: String,
        organizerPayNumber: String
    ) {
        db.tournamentDao().updatePaymentSettings(
            tournamentId = tournamentId,
            entryFee = entryFee.coerceAtLeast(0),
            firstPrize = firstPrize.coerceAtLeast(0),
            secondPrize = secondPrize.coerceAtLeast(0),
            thirdPrize = thirdPrize.coerceAtLeast(0),
            prizePool = "₹$firstPrize/₹$secondPrize/₹$thirdPrize",
            organizerUpiId = organizerUpiId.trim(),
            organizerPayNumber = organizerPayNumber.trim()
        )
    }

    suspend fun deleteTeam(team: TeamEntity) {
        db.teamDao().delete(team)
    }

    suspend fun saveMatchResults(
        tournamentId: Long,
        matchId: Long,
        killPointsMultiplier: Int,
        entries: List<Triple<Long, Int, Int>>
    ) {
        db.matchResultDao().deleteForMatch(matchId)
        val entities = entries.map { (teamId, placement, kills) ->
            val pPts = placementPointsForRank(placement)
            val total = pPts + (kills * killPointsMultiplier)
            MatchResultEntity(
                tournamentId = tournamentId,
                matchId = matchId,
                teamId = teamId,
                placement = placement,
                kills = kills,
                placementPoints = pPts,
                totalPoints = total
            )
        }
        db.matchResultDao().insertAll(entities)
        db.matchDao().updateStatus(matchId, RoomStatus.COMPLETED.name)
    }

    companion object {
        private val random = SecureRandom()

        fun placementPointsForRank(rank: Int): Int = when (rank) {
            1 -> 12
            2 -> 9
            3 -> 8
            4 -> 7
            5 -> 6
            6 -> 5
            7 -> 4
            8 -> 3
            9 -> 2
            10 -> 1
            else -> 0
        }

        fun generateRoomPassword(prefix: String = "FFI"): String {
            val digits = (100..999).random()
            val letters = "ABCDEFGHJKLMNPQRSTUVWXYZ"
            val tag = if (prefix.isNotBlank() && !prefix.equals("Random", ignoreCase = true)) {
                prefix.take(3).uppercase()
            } else {
                "${letters[random.nextInt(letters.length)]}${letters[random.nextInt(letters.length)]}"
            }
            return "$tag$digits"
        }

        fun generateSampleRoomId(): String {
            val num = 100_000_000L + (random.nextInt(899_999_999))
            return num.toString()
        }

        /**
         * Calculates standings either across the entire tournament (matchNumber == null)
         * or across all 6 rooms of a single match slot (matchNumber != null) to determine
         * the Match Winner (₹80), 2nd (₹60), and 3rd (₹50).
         */
        fun calculateStandings(
            teams: List<TeamEntity>,
            results: List<MatchResultEntity>,
            tournamentId: Long,
            matches: List<MatchEntity> = emptyList(),
            matchNumber: Int? = null
        ): List<TeamStanding> {
            val tTeams = teams.filter { it.tournamentId == tournamentId }
            val allowedMatchIds = if (matchNumber != null && matches.isNotEmpty()) {
                matches.filter { it.tournamentId == tournamentId && it.matchNumber == matchNumber }
                    .map { it.id }
                    .toSet()
            } else null

            val tResults = results.filter { res ->
                res.tournamentId == tournamentId && (allowedMatchIds == null || res.matchId in allowedMatchIds)
            }
            val grouped = tResults.groupBy { it.teamId }

            val raw = tTeams.map { team ->
                val list = grouped[team.id].orEmpty()
                TeamStanding(
                    rank = 0,
                    team = team,
                    matchesPlayed = list.size,
                    booyahs = list.count { it.placement == 1 },
                    totalKills = list.sumOf { it.kills },
                    placementPoints = list.sumOf { it.placementPoints },
                    totalPoints = list.sumOf { it.totalPoints }
                )
            }.sortedWith(
                compareByDescending<TeamStanding> { it.totalPoints }
                    .thenByDescending { it.booyahs }
                    .thenByDescending { it.totalKills }
                    .thenBy { it.team.slotNumber }
            )

            return raw.mapIndexed { index, standing -> standing.copy(rank = index + 1) }
        }

        fun prizeForRank(tournament: TournamentEntity, rank: Int): Int = when (rank) {
            1 -> tournament.firstPrize
            2 -> tournament.secondPrize
            3 -> tournament.thirdPrize
            else -> 0
        }

        fun buildEntryFeeRequestMessage(tournament: TournamentEntity): String = buildString {
            appendLine("💸 *${tournament.name} — ENTRY FEE PAYMENT* 💸")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("🎮 Entry Fee: *₹${tournament.entryFee}* per match")
            appendLine("🏆 Winners (Top Points across 6 Rooms):")
            appendLine("🥇 1st Winner: ₹${tournament.firstPrize}")
            appendLine("🥈 2nd Winner: ₹${tournament.secondPrize}")
            appendLine("🥉 3rd Winner: ₹${tournament.thirdPrize}")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            if (tournament.organizerUpiId.isNotBlank()) {
                appendLine("📲 *Pay via UPI ID:* `${tournament.organizerUpiId}`")
            }
            if (tournament.organizerPayNumber.isNotBlank()) {
                appendLine("📞 *UPI Number:* `${tournament.organizerPayNumber}`")
            }
            if (tournament.organizerUpiId.isBlank() && tournament.organizerPayNumber.isBlank()) {
                appendLine("📲 Contact organizer for UPI ID / Payment Number")
            }
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            append("Send payment screenshot + your Squad Name & Payout UPI/Number to confirm slot!")
        }

        fun isUpiId(handle: String): Boolean {
            val trimmed = handle.trim()
            return trimmed.contains("@") && !trimmed.contains(" ")
        }

        fun buildRoomBroadcastMessage(
            tournament: TournamentEntity?,
            match: MatchEntity,
            customNote: String = match.organizerNote
        ): String {
            val modeLabel = GameMode.fromName(tournament?.gameMode ?: GameMode.SQUAD.name).label
            val tourneyName = tournament?.name ?: "FOX-ESPORTS"
            val rules = tournament?.rulesNote.orEmpty()
            val slotTag = if (match.isRandomSlot) " (Random Slot)" else ""
            val prizeLine = tournament?.let {
                "💰 Entry: ₹${it.entryFee} | Prizes: 🥇₹${it.firstPrize} 🥈₹${it.secondPrize} 🥉₹${it.thirdPrize}"
            }
            return buildString {
                appendLine("🦊 *FOX-ESPORTS — FREE FIRE INDIA ROOM* 🔥")
                appendLine("━━━━━━━━━━━━━━━━━━━━")
                appendLine("🏆 Tournament: $tourneyName")
                appendLine("🎮 Match #${match.matchNumber} — *Room ${match.roomNumber} of 6*")
                appendLine("🗺️ Map: *${match.mapName}*$slotTag")
                appendLine("👥 Mode: $modeLabel (${match.perspective}) • ${match.slotLimit} Players")
                appendLine("⏰ Start Time: ${match.scheduledTime}")
                if (prizeLine != null) appendLine(prizeLine)
                appendLine("🌏 Server: ${match.serverRegion}")
                appendLine("━━━━━━━━━━━━━━━━━━━━")
                appendLine("🆔 *ROOM ID:* `${match.roomId.ifBlank { "PENDING" }}`")
                appendLine("🔐 *PASSWORD:* `${match.roomPassword.ifBlank { "PENDING" }}`")
                appendLine("━━━━━━━━━━━━━━━━━━━━")
                if (customNote.isNotBlank()) {
                    appendLine("📢 Note: $customNote")
                }
                if (rules.isNotBlank()) {
                    appendLine("📜 Rules: $rules")
                }
                append("⚡ Join your assigned slot early. Good luck & BOOYAH!")
            }
        }

        fun buildStandingsMessage(
            tournament: TournamentEntity,
            standings: List<TeamStanding>,
            matchNumber: Int? = null
        ): String = buildString {
            val heading = if (matchNumber != null) {
                "${tournament.name} — MATCH #$matchNumber (6 ROOMS) WINNERS"
            } else {
                "${tournament.name} — POINTS TABLE"
            }
            appendLine("🏆 *$heading* 🏆")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            standings.forEach { row ->
                val medal = when (row.rank) {
                    1 -> "🥇"
                    2 -> "🥈"
                    3 -> "🥉"
                    else -> "#${row.rank}"
                }
                val prize = prizeForRank(tournament, row.rank)
                val prizeText = if (prize > 0) " • ₹$prize" else ""
                appendLine("$medal [${row.team.tag}] ${row.team.name} — ${row.totalPoints} PTS (${row.booyahs}W • ${row.totalKills}K)$prizeText")
            }
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            append("Entry: ₹${tournament.entryFee} (UPI) | Prizes via UPI / Number • ${tournament.organizerName}")
        }
    }
}
