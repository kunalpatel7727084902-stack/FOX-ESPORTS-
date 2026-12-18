package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        TournamentEntity::class,
        MatchEntity::class,
        TeamEntity::class,
        MatchResultEntity::class,
        CustomMapEntity::class,
        BroadcastLogEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tournamentDao(): TournamentDao
    abstract fun matchDao(): MatchDao
    abstract fun teamDao(): TeamDao
    abstract fun matchResultDao(): MatchResultDao
    abstract fun customMapDao(): CustomMapDao
    abstract fun broadcastLogDao(): BroadcastLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private val seedScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ffi_tourney.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            seedScope.launch {
                                INSTANCE?.let { seedInitialData(it) }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private suspend fun seedInitialData(db: AppDatabase) {
            // Seed 5 allowed maps: Bermuda, NeXTerra, Purgatory, Solara, Kalahari (Strictly NO Alpine!)
            if (db.customMapDao().count() == 0) {
                val allowedMaps = MapPolicy.defaultAllowedMaps.map { (name, desc, color) ->
                    CustomMapEntity(
                        name = name,
                        description = desc,
                        accentHex = color,
                        isEnabled = true,
                        isBuiltIn = true
                    )
                }
                db.customMapDao().insertAll(allowedMaps)
            }

            // Seed Sunday 8-Match Cup with 6 rooms per match (5 fixed maps + 1 Random room = 48 rooms!)
            if (db.tournamentDao().count() == 0) {
                val now = System.currentTimeMillis()
                val tId = db.tournamentDao().insert(
                    TournamentEntity(
                        name = "FFI Sunday 8-Match Cup",
                        gameMode = GameMode.SQUAD.name,
                        organizerName = "Bharat Esports Hub",
                        prizePool = "₹80/₹60/₹50",
                        entryFee = 30,
                        firstPrize = 80,
                        secondPrize = 60,
                        thirdPrize = 50,
                        organizerUpiId = "",
                        organizerPayNumber = "",
                        totalSlots = 12,
                        status = TournamentStatus.LIVE.name,
                        killPoints = 1,
                        rulesNote = "Entry ₹30 (UPI) • Per Match: 1st ₹80, 2nd ₹60, 3rd ₹50 • Highest points across 6 rooms wins • No Alpine",
                        createdAt = now - 3600_000L * 4
                    )
                )

                var m1r1Id = 0L
                var m1r2Id = 0L
                val roomsToInsert = mutableListOf<MatchEntity>()

                SundaySchedule.slots.forEach { slot ->
                    RoomBlueprint.sixRoomsPerMatch.forEach { blueprint ->
                        val status = when {
                            slot.matchNumber == 1 && blueprint.roomNumber == 1 -> RoomStatus.COMPLETED
                            slot.matchNumber == 1 && blueprint.roomNumber == 2 -> RoomStatus.BROADCASTED
                            slot.matchNumber == 1 && blueprint.roomNumber == 3 -> RoomStatus.READY
                            slot.matchNumber == 1 && blueprint.roomNumber == 4 -> RoomStatus.READY
                            else -> RoomStatus.DRAFT
                        }
                        val roomId = when {
                            slot.matchNumber == 1 && blueprint.roomNumber == 1 -> "482910374"
                            slot.matchNumber == 1 && blueprint.roomNumber == 2 -> "609412885"
                            slot.matchNumber == 1 && blueprint.roomNumber == 3 -> "734291502"
                            slot.matchNumber == 1 && blueprint.roomNumber == 4 -> "819044213"
                            else -> ""
                        }
                        val roomPass = when {
                            slot.matchNumber == 1 && blueprint.roomNumber == 1 -> "BER10"
                            slot.matchNumber == 1 && blueprint.roomNumber == 2 -> "NXT22"
                            slot.matchNumber == 1 && blueprint.roomNumber == 3 -> "PUR34"
                            slot.matchNumber == 1 && blueprint.roomNumber == 4 -> "SOL45"
                            else -> ""
                        }
                        val note = if (blueprint.isRandomSlot) {
                            "Room 6 is Random Map — roll your choice before broadcasting (No Alpine)."
                        } else {
                            "Room opens 10 mins before ${slot.shortTime}. Stay in assigned slot!"
                        }
                        roomsToInsert += MatchEntity(
                            tournamentId = tId,
                            matchNumber = slot.matchNumber,
                            roomNumber = blueprint.roomNumber,
                            title = "${slot.title} • R${blueprint.roomNumber}",
                            mapName = blueprint.mapName,
                            isCustomMap = false,
                            isRandomSlot = blueprint.isRandomSlot,
                            scheduledTime = slot.timeLabel,
                            roomId = roomId,
                            roomPassword = roomPass,
                            roomStatus = status.name,
                            serverRegion = "India",
                            perspective = "TPP",
                            slotLimit = 48,
                            organizerNote = note,
                            lastBroadcastAt = when {
                                slot.matchNumber == 1 && blueprint.roomNumber == 1 -> now - 3600_000L * 2
                                slot.matchNumber == 1 && blueprint.roomNumber == 2 -> now - 15 * 60_000L
                                else -> null
                            }
                        )
                    }
                }

                roomsToInsert.forEach { entity ->
                    val id = db.matchDao().insert(entity)
                    if (entity.matchNumber == 1 && entity.roomNumber == 1) m1r1Id = id
                    if (entity.matchNumber == 1 && entity.roomNumber == 2) m1r2Id = id
                }

                val teamSpecs = listOf(
                    Triple("Orangutan Elite", "OGE", "Pahadi"),
                    Triple("Total Gaming Esports", "TG", "FoZyAjay"),
                    Triple("Team Soul", "SOUL", "Goblin"),
                    Triple("TSG Army", "TSG", "Legend"),
                    Triple("GodLike India", "GODL", "Jonathan"),
                    Triple("Global Esports", "GE", "Vasiyo"),
                    Triple("Gujarat Tigers", "GT", "Raghav"),
                    Triple("Mumbai Strikers", "MS", "Karan")
                )
                val teamIds = db.teamDao().insertAll(
                    teamSpecs.mapIndexed { idx, (name, tag, captain) ->
                        TeamEntity(
                            tournamentId = tId,
                            slotNumber = idx + 1,
                            name = name,
                            tag = tag,
                            captainName = captain,
                            contact = "Slot ${idx + 1} Captain"
                        )
                    }
                )

                // Match 1 Room 1 results so standings leaderboard pops on first launch
                val m1Stats = listOf(
                    Triple(0, 1, 11),
                    Triple(1, 2, 8),
                    Triple(2, 3, 7),
                    Triple(3, 4, 5),
                    Triple(4, 5, 6),
                    Triple(5, 6, 3),
                    Triple(6, 7, 4),
                    Triple(7, 8, 2)
                )
                db.matchResultDao().insertAll(
                    m1Stats.map { (idx, place, kills) ->
                        val pPts = TournamentRepository.placementPointsForRank(place)
                        MatchResultEntity(
                            tournamentId = tId,
                            matchId = m1r1Id,
                            teamId = teamIds[idx],
                            placement = place,
                            kills = kills,
                            placementPoints = pPts,
                            totalPoints = pPts + kills
                        )
                    }
                )

                db.broadcastLogDao().insert(
                    BroadcastLogEntity(
                        matchId = m1r2Id,
                        tournamentName = "FFI Sunday 8-Match Cup",
                        matchTitle = "Match 1 • R2 (NeXTerra)",
                        roomId = "609412885",
                        mapName = "NeXTerra",
                        messagePreview = "ID: 609412885 | PASS: NXT22 | NeXTerra | 9:00 AM IST",
                        broadcastedAt = now - 15 * 60_000L
                    )
                )
            }
        }
    }
}
