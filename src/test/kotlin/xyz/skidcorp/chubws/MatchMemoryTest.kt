package xyz.skidcorp.chubws

import xyz.skidcorp.chubws.detector.MatchMemory
import xyz.skidcorp.chubws.game.MatchPhase
import xyz.skidcorp.chubws.game.TeamColor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MatchMemoryTest {
    private val match = MatchMemory.Match(TeamColor.RED, emptyMap(), "Solo", "Castle", setOf(TeamColor.BLUE), emptySet(), true)
    private val memory = MatchMemory().apply { save(match) }

    @Test
    fun `respawning continues the match once`() {
        // The sidebar is still loading, so it looks like a waiting room for a moment
        repeat(3) { memory.elsewhere(MatchPhase.WAITING) }
        assertEquals(match, memory.resume(null))
        assertNull(memory.resume(null))
    }

    @Test
    fun `the lobby ends the match`() {
        memory.elsewhere(MatchPhase.LOBBY)
        assertNull(memory.resume("Castle"))
    }

    @Test
    fun `a real waiting room or the hub ends the match`() {
        repeat(MatchMemory.POLLS_TO_FORGET) { memory.elsewhere(MatchPhase.WAITING) }
        assertNull(memory.resume("Castle"))
        memory.save(match)
        repeat(MatchMemory.POLLS_TO_FORGET) { memory.elsewhere(MatchPhase.NONE) }
        assertNull(memory.resume("Castle"))
    }

    @Test
    fun `another map is another match`() {
        assertNull(memory.resume("Harbor"))
    }
}
