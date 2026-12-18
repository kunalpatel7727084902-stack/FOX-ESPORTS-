package com.example.data

enum class TournamentStatus(val label: String) {
    UPCOMING("Upcoming"),
    LIVE("Live"),
    COMPLETED("Completed");

    companion object {
        fun fromName(name: String): TournamentStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: UPCOMING
    }
}

enum class RoomStatus(val label: String) {
    DRAFT("Needs ID"),
    READY("Ready"),
    BROADCASTED("Broadcasted"),
    LIVE("Live"),
    COMPLETED("Done");

    companion object {
        fun fromName(name: String): RoomStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: DRAFT
    }
}

enum class GameMode(val label: String, val defaultSlots: Int) {
    SQUAD("BR Squad", 12),
    DUO("BR Duo", 24),
    SOLO("BR Solo", 48),
    CLASH_SQUAD("Clash Squad", 2);

    companion object {
        fun fromName(name: String): GameMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: SQUAD
    }
}

/**
 * Enforces the tournament map pool rule: Alpine (and spelling variants) is strictly
 * removed. Each match has 6 rooms: 5 fixed maps (Bermuda, NeXTerra, Purgatory, Solara,
 * Kalahari) + Room 6 as a Random/Custom map chosen by the organizer.
 */
object MapPolicy {
    private val forbiddenTokens = listOf("alpine", "alpain", "alpin")

    val fixedFiveMaps: List<String> = listOf(
        "Bermuda",
        "NeXTerra",
        "Purgatory",
        "Solara",
        "Kalahari"
    )

    val defaultAllowedMaps: List<Triple<String, String, Long>> = listOf(
        Triple("Bermuda", "Classic tropical island • Balanced drops", 0xFF10B981),
        Triple("NeXTerra", "Anti-gravity zones • Fast close-range", 0xFFA855F7),
        Triple("Purgatory", "River valley & bridges • Long rotations", 0xFF38BDF8),
        Triple("Solara", "Coastal solar arena • High-tempo fights", 0xFFFF7A00),
        Triple("Kalahari", "Desert canyons • High-ground fights", 0xFFF59E0B)
    )

    fun isForbiddenMap(mapName: String): Boolean {
        val normalized = mapName.trim().lowercase()
        return forbiddenTokens.any { normalized.contains(it) }
    }

    fun sanitizedDefaultMap(candidate: String?): String {
        val clean = candidate?.trim().orEmpty()
        return if (clean.isEmpty() || isForbiddenMap(clean)) "Bermuda" else clean
    }
}

data class RoomBlueprint(
    val roomNumber: Int,
    val mapName: String,
    val isRandomSlot: Boolean
) {
    companion object {
        val sixRoomsPerMatch: List<RoomBlueprint> = listOf(
            RoomBlueprint(1, "Bermuda", false),
            RoomBlueprint(2, "NeXTerra", false),
            RoomBlueprint(3, "Purgatory", false),
            RoomBlueprint(4, "Solara", false),
            RoomBlueprint(5, "Kalahari", false),
            RoomBlueprint(6, "Random", true)
        )
    }
}

data class SundayMatchSlot(
    val matchNumber: Int,
    val title: String,
    val shortTime: String,
    val timeLabel: String
)

object SundaySchedule {
    val slots: List<SundayMatchSlot> = listOf(
        SundayMatchSlot(1, "Match 1 • Morning Drop", "9:00 AM", "Sunday, 9:00 AM IST"),
        SundayMatchSlot(2, "Match 2 • Mid-Morning", "11:00 AM", "Sunday, 11:00 AM IST"),
        SundayMatchSlot(3, "Match 3 • Midday Clash", "1:00 PM", "Sunday, 1:00 PM IST"),
        SundayMatchSlot(4, "Match 4 • Afternoon Heat", "3:00 PM", "Sunday, 3:00 PM IST"),
        SundayMatchSlot(5, "Match 5 • Rush Hour", "5:00 PM", "Sunday, 5:00 PM IST"),
        SundayMatchSlot(6, "Match 6 • Sunset Battle", "6:30 PM", "Sunday, 6:30 PM IST"),
        SundayMatchSlot(7, "Match 7 • Prime Time", "9:00 PM", "Sunday, 9:00 PM IST"),
        SundayMatchSlot(8, "Match 8 • Night Finale", "11:00 PM", "Sunday, 11:00 PM IST")
    )
}

object DailySchedule {
    val slots: List<SundayMatchSlot> = listOf(
        SundayMatchSlot(1, "Match 1 • Morning Opening", "8:00 AM", "Daily, 8:00 AM IST"),
        SundayMatchSlot(2, "Match 2 • Evening Start", "5:00 PM", "Daily, 5:00 PM IST"),
        SundayMatchSlot(3, "Match 3 • Sunset Rush", "6:30 PM", "Daily, 6:30 PM IST"),
        SundayMatchSlot(4, "Match 4 • Prime Battle", "8:00 PM", "Daily, 8:00 PM IST"),
        SundayMatchSlot(5, "Match 5 • Last Finale", "9:30 PM", "Daily, 9:30 PM IST")
    )
}

data class TeamStanding(
    val rank: Int,
    val team: TeamEntity,
    val matchesPlayed: Int,
    val booyahs: Int,
    val totalKills: Int,
    val placementPoints: Int,
    val totalPoints: Int
)
