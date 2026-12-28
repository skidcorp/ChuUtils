package xyz.skidcorp.chubws

import net.minecraft.scoreboard.IScoreObjectiveCriteria
import net.minecraft.scoreboard.Scoreboard
import org.junit.jupiter.api.Test
import xyz.skidcorp.chubws.features.teammates.Teammates
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TeammateHealthTest {
    private val board = Scoreboard()

    private fun show(slot: Int, label: String, score: Int) {
        val objective = board.addScoreObjective("slot$slot", IScoreObjectiveCriteria.DUMMY)
        objective.displayName = label
        board.setObjectiveInDisplaySlot(slot, objective)
        board.getValueFromObjective("Alex", objective).scorePoints = score
    }

    @Test
    fun `tab list health comes first`() {
        show(0, "tab", 14)
        show(2, "§c❤", 9)
        assertEquals(14f, Teammates.scoreboardHealth(board, "Alex"))
    }

    @Test
    fun `falls back to health below the name`() {
        show(0, "tab", 0)
        show(2, "§c❤", 9)
        assertEquals(9f, Teammates.scoreboardHealth(board, "Alex"))
    }

    @Test
    fun `ignores other numbers below the name and missing scores`() {
        show(2, "Wins", 300)
        assertNull(Teammates.scoreboardHealth(board, "Alex"))
        assertNull(Teammates.scoreboardHealth(board, "Steve"))
    }
}
