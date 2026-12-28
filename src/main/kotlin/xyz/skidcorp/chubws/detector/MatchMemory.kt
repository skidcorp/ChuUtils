package xyz.skidcorp.chubws.detector

import xyz.skidcorp.chubws.game.MatchPhase
import xyz.skidcorp.chubws.game.TeamColor
import xyz.skidcorp.chubws.game.TeamStatus

/**
 * Keeps the running match while the world is replaced. That happens on a server switch, but the server may
 * also do it when we respawn, and then the same match goes on.
 */
internal class MatchMemory {
    data class Match(
        val ownTeam: TeamColor?,
        val teams: Map<TeamColor, TeamStatus>,
        val mode: String?,
        val mapName: String?,
        val destroyedBeds: Set<TeamColor>,
        val eliminated: Set<TeamColor>,
        val sawStart: Boolean
    )

    private var match: Match? = null
    private var pollsElsewhere = 0

    fun save(running: Match) {
        match = running
        pollsElsewhere = 0
    }

    fun forget() {
        match = null
    }

    /**
     * Call for every sidebar read outside a match. The sidebar's lines arrive one by one, so a running match
     * can look like a waiting room at first; only one that stays is real.
     */
    fun elsewhere(phase: MatchPhase) {
        if (phase == MatchPhase.LOBBY || ++pollsElsewhere >= POLLS_TO_FORGET) forget()
    }

    /** The match to continue, or null if this is a new one. */
    fun resume(mapName: String?): Match? {
        val saved = match
        forget()
        return saved?.takeIf { mapName == null || it.mapName == null || it.mapName == mapName }
    }

    companion object {
        /** 3 seconds of the detector's polls. */
        const val POLLS_TO_FORGET = 12
    }
}
