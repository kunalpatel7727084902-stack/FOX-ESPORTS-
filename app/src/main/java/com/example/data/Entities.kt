package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val gameMode: String = GameMode.SQUAD.name,
    val organizerName: String,
    val prizePool: String = "₹80 / ₹60 / ₹50",
    val entryFee: Int = 30,
    val firstPrize: Int = 80,
    val secondPrize: Int = 60,
    val thirdPrize: Int = 50,
    val organizerUpiId: String = "",
    val organizerPayNumber: String = "",
    val totalSlots: Int = 12,
    val status: String = TournamentStatus.UPCOMING.name,
    val killPoints: Int = 1,
    val rulesNote: String = "Entry ₹30 (UPI) • Winners: 1st ₹80, 2nd ₹60, 3rd ₹50 • Mobile only • No teaming",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "matches",
    foreignKeys = [
        ForeignKey(
            entity = TournamentEntity::class,
            parentColumns = ["id"],
            childColumns = ["tournamentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tournamentId")]
)
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val tournamentId: Long,
    val matchNumber: Int,
    val roomNumber: Int = 1,
    val title: String,
    val mapName: String,
    val isCustomMap: Boolean = false,
    val isRandomSlot: Boolean = false,
    val scheduledTime: String,
    val roomId: String = "",
    val roomPassword: String = "",
    val roomStatus: String = RoomStatus.DRAFT.name,
    val serverRegion: String = "India",
    val perspective: String = "TPP",
    val slotLimit: Int = 48,
    val organizerNote: String = "Room opens 10 mins before start. Do not share password outside squad.",
    val lastBroadcastAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "teams",
    foreignKeys = [
        ForeignKey(
            entity = TournamentEntity::class,
            parentColumns = ["id"],
            childColumns = ["tournamentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tournamentId")]
)
data class TeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val tournamentId: Long,
    val slotNumber: Int,
    val name: String,
    val tag: String,
    val captainName: String = "",
    val contact: String = "",
    val payoutUpiOrNumber: String = "",
    val entryFeePaid: Boolean = false,
    val payoutSent: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "match_results",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TeamEntity::class,
            parentColumns = ["id"],
            childColumns = ["teamId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tournamentId"), Index("matchId"), Index("teamId")]
)
data class MatchResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val tournamentId: Long,
    val matchId: Long,
    val teamId: Long,
    val placement: Int,
    val kills: Int,
    val placementPoints: Int,
    val totalPoints: Int
)

@Entity(tableName = "custom_maps")
data class CustomMapEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "Custom organizer map",
    val accentHex: Long = 0xFFFF5722,
    val isEnabled: Boolean = true,
    val isBuiltIn: Boolean = false
)

@Entity(tableName = "broadcast_logs")
data class BroadcastLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: Long,
    val tournamentName: String,
    val matchTitle: String,
    val roomId: String,
    val mapName: String,
    val messagePreview: String,
    val broadcastedAt: Long = System.currentTimeMillis()
)
