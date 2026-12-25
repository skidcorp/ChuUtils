package xyz.skidcorp.chubws.features.autoplay

import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.WorldClient
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import xyz.skidcorp.chubws.config.ChubwsConfig
import xyz.skidcorp.chubws.detector.PikaGameDetector
import xyz.skidcorp.chubws.detector.PikaMessage
import xyz.skidcorp.chubws.event.ClientTickEvents
import xyz.skidcorp.chubws.game.MatchPhase
import xyz.skidcorp.chubws.game.PikaGameState
import xyz.skidcorp.chubws.utils.Constants
import xyz.skidcorp.chubws.utils.Debug

/** Joins another game of the mode just played, once per match. */
object Autoplay {
    private class Pending(val command: String, val dueAt: Long, val world: WorldClient)

    private var pending: Pending? = null
    private var handledMatch = 0

    fun register() {
        PikaGameDetector.onMessage(::onMessage)
        ClientTickEvents.START_CLIENT_TICK.register(::onTick)
    }

    /** Mode names come from the sidebar or from [xyz.skidcorp.chubws.detector.PikaParser.modeOf]. */
    fun commandFor(mode: String?): String? {
        val name = mode?.trim()?.lowercase() ?: return null
        return when {
            name.startsWith("solo") -> "/bw1"
            name.startsWith("duo") || name.startsWith("double") -> "/bw2"
            name.startsWith("trio") || name.startsWith("triple") -> "/bw3"
            name.startsWith("quad") -> "/bw4"
            else -> null
        }
    }

    private fun onMessage(message: PikaMessage) {
        if (!ChubwsConfig.autoplay || !inMatch()) return
        val over = message is PikaMessage.MatchEnd ||
            message is PikaMessage.TeamEliminated && ChubwsConfig.autoplayWhenEliminated && message.team == PikaGameState.ownTeam
        if (!over || handledMatch == PikaGameState.matchId) return
        val world = Minecraft.getMinecraft().theWorld ?: return
        handledMatch = PikaGameState.matchId

        val command = commandFor(PikaGameState.mode)
        Debug.log("Autoplay: mode ${PikaGameState.mode}, command $command")
        if (command == null) {
            Notifications.send(Constants.MOD_NAME, "Autoplay: couldn't tell which mode this game was.")
            return
        }
        val seconds = ChubwsConfig.autoplayDelay
        pending = Pending(command, System.currentTimeMillis() + (seconds * 1000).toLong(), world)
        if (seconds > 0) Notifications.send(Constants.MOD_NAME, "Autoplay: $command in ${"%.1f".format(seconds)}s")
    }

    private fun onTick(mc: Minecraft) {
        val next = pending ?: return
        // Leaving in the meantime, by hand or with the party, cancels it
        if (!ChubwsConfig.autoplay || mc.theWorld !== next.world || !inMatch()) {
            pending = null
            return
        }
        if (System.currentTimeMillis() < next.dueAt) return
        pending = null
        mc.thePlayer?.sendChatMessage(next.command)
    }

    private fun inMatch() = PikaGameState.phase == MatchPhase.PLAYING || PikaGameState.phase == MatchPhase.ENDED
}
