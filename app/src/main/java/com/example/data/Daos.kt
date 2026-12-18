package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TournamentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tournament: TournamentEntity): Long

    @Update
    suspend fun update(tournament: TournamentEntity)

    @Delete
    suspend fun delete(tournament: TournamentEntity)

    @Query("SELECT COUNT(*) FROM tournaments")
    suspend fun count(): Int

    @Query(
        """
        UPDATE tournaments
        SET entryFee = :entryFee,
            firstPrize = :firstPrize,
            secondPrize = :secondPrize,
            thirdPrize = :thirdPrize,
            prizePool = :prizePool,
            organizerUpiId = :organizerUpiId,
            organizerPayNumber = :organizerPayNumber
        WHERE id = :tournamentId
        """
    )
    suspend fun updatePaymentSettings(
        tournamentId: Long,
        entryFee: Int,
        firstPrize: Int,
        secondPrize: Int,
        thirdPrize: Int,
        prizePool: String,
        organizerUpiId: String,
        organizerPayNumber: String
    )
}

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY tournamentId DESC, matchNumber ASC")
    fun observeAll(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE tournamentId = :tournamentId ORDER BY matchNumber ASC")
    fun observeByTournament(tournamentId: Long): Flow<List<MatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(match: MatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(matches: List<MatchEntity>)

    @Update
    suspend fun update(match: MatchEntity)

    @Delete
    suspend fun delete(match: MatchEntity)

    @Query(
        """
        UPDATE matches 
        SET roomId = :roomId, 
            roomPassword = :roomPassword, 
            roomStatus = :roomStatus,
            serverRegion = :serverRegion,
            perspective = :perspective,
            slotLimit = :slotLimit,
            organizerNote = :organizerNote,
            scheduledTime = :scheduledTime
        WHERE id = :matchId
        """
    )
    suspend fun updateRoomDetails(
        matchId: Long,
        roomId: String,
        roomPassword: String,
        roomStatus: String,
        serverRegion: String,
        perspective: String,
        slotLimit: Int,
        organizerNote: String,
        scheduledTime: String
    )

    @Query("UPDATE matches SET roomStatus = :status, lastBroadcastAt = :timestamp WHERE id = :matchId")
    suspend fun markBroadcasted(matchId: Long, status: String, timestamp: Long)

    @Query("UPDATE matches SET roomStatus = :status WHERE id = :matchId")
    suspend fun updateStatus(matchId: Long, status: String)

    @Query("UPDATE matches SET mapName = :mapName, isCustomMap = :isCustom WHERE id = :matchId")
    suspend fun updateMap(matchId: Long, mapName: String, isCustom: Boolean)
}

@Dao
interface TeamDao {
    @Query("SELECT * FROM teams ORDER BY tournamentId DESC, slotNumber ASC")
    fun observeAll(): Flow<List<TeamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(team: TeamEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(teams: List<TeamEntity>): List<Long>

    @Delete
    suspend fun delete(team: TeamEntity)

    @Query("UPDATE teams SET entryFeePaid = :paid WHERE id = :teamId")
    suspend fun updateEntryFeePaid(teamId: Long, paid: Boolean)

    @Query("UPDATE teams SET payoutSent = :sent WHERE id = :teamId")
    suspend fun updatePayoutSent(teamId: Long, sent: Boolean)

    @Query("UPDATE teams SET payoutUpiOrNumber = :upiOrNumber WHERE id = :teamId")
    suspend fun updatePayoutHandle(teamId: Long, upiOrNumber: String)
}

@Dao
interface MatchResultDao {
    @Query("SELECT * FROM match_results ORDER BY placement ASC")
    fun observeAll(): Flow<List<MatchResultEntity>>

    @Query("DELETE FROM match_results WHERE matchId = :matchId")
    suspend fun deleteForMatch(matchId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(results: List<MatchResultEntity>)
}

@Dao
interface CustomMapDao {
    @Query("SELECT * FROM custom_maps ORDER BY isBuiltIn DESC, id ASC")
    fun observeAll(): Flow<List<CustomMapEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(map: CustomMapEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(maps: List<CustomMapEntity>)

    @Update
    suspend fun update(map: CustomMapEntity)

    @Delete
    suspend fun delete(map: CustomMapEntity)

    @Query("SELECT COUNT(*) FROM custom_maps")
    suspend fun count(): Int
}

@Dao
interface BroadcastLogDao {
    @Query("SELECT * FROM broadcast_logs ORDER BY broadcastedAt DESC LIMIT 30")
    fun observeRecent(): Flow<List<BroadcastLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: BroadcastLogEntity)
}
