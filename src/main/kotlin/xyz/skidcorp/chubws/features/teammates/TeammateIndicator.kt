package xyz.skidcorp.chubws.features.teammates

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Gui
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.entity.Entity
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.Vec3
import org.lwjgl.opengl.GL11
import xyz.skidcorp.chubws.config.ChubwsConfig
import xyz.skidcorp.chubws.detector.PikaGameDetector
import xyz.skidcorp.chubws.event.ClientTickEvents
import xyz.skidcorp.chubws.event.LevelRenderEvents
import xyz.skidcorp.chubws.event.RenderWorldLastEvent
import xyz.skidcorp.chubws.game.PikaGameState
import xyz.skidcorp.chubws.utils.argbOf
import kotlin.math.roundToInt

/** Marks living teammates above their head, also through blocks. Only ever players on our own team. */
object TeammateIndicator {
    private const val SCALE = 0.02
    /** Above the vanilla name tag. */
    private const val HEIGHT = 0.8
    /** Markers keep their apparent size from this distance on, so they stay readable. */
    private const val FULL_SIZE_DISTANCE = 10.0
    private const val BACKGROUND = 0x60000000
    private const val ARROW = "▼"

    private var teammates: List<EntityPlayer> = emptyList()

    fun register() {
        ClientTickEvents.END_CLIENT_TICK.register { teammates = find() }
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(::onWorldRender)
    }

    private fun find(): List<EntityPlayer> {
        if (!ChubwsConfig.teammateIndicator || !PikaGameState.inGame || PikaGameState.isSolo) return emptyList()
        val ownTeam = PikaGameState.ownTeam ?: return emptyList()
        val mc = Minecraft.getMinecraft()
        val net = mc.netHandler ?: return emptyList()
        return mc.theWorld?.playerEntities.orEmpty().filter { player ->
            player !== mc.thePlayer && player.isEntityAlive &&
                net.getPlayerInfo(player.uniqueID)?.let(PikaGameDetector::teamOf) == ownTeam
        }
    }

    private fun onWorldRender(event: RenderWorldLastEvent) {
        if (teammates.isEmpty()) return
        val mc = Minecraft.getMinecraft()
        val view = mc.renderViewEntity ?: return
        val color = argbOf((PikaGameState.ownTeam ?: return).code)
        val camera = positionOf(view, event.partialTicks)

        GlStateManager.disableLighting()
        GlStateManager.disableFog()
        GlStateManager.disableDepth()
        GlStateManager.disableCull()
        teammates.filter { it !== view && it.worldObj === mc.theWorld }
            .map { it to positionOf(it, event.partialTicks).subtract(camera) }
            .sortedByDescending { it.second.lengthVector() }
            .forEach { (player, offset) -> draw(mc, player, offset, color) }
        GlStateManager.color(1f, 1f, 1f, 1f)
        GlStateManager.enableCull()
        GlStateManager.enableDepth()
        GlStateManager.enableFog()
    }

    private fun positionOf(entity: Entity, partialTicks: Float) = Vec3(
        entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks,
        entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks,
        entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks
    )

    /** [offset] is where the teammate's feet are from the camera's feet. */
    private fun draw(mc: Minecraft, player: EntityPlayer, offset: Vec3, color: Int) {
        val font = mc.fontRendererObj
        val distance = offset.lengthVector()
        val scale = SCALE * maxOf(1.0, distance / FULL_SIZE_DISTANCE)
        val text = listOfNotNull(
            player.name.takeIf { ChubwsConfig.teammateIndicatorName },
            "§f${distance.roundToInt()}m".takeIf { ChubwsConfig.teammateIndicatorDistance }
        ).joinToString(" ")

        GlStateManager.pushMatrix()
        GlStateManager.translate(offset.xCoord, offset.yCoord + player.height + HEIGHT, offset.zCoord)
        GlStateManager.rotate(-mc.renderManager.playerViewY, 0f, 1f, 0f)
        GlStateManager.rotate(mc.renderManager.playerViewX, 1f, 0f, 0f)
        GlStateManager.scale(-scale, -scale, scale)

        val arrowTop = -font.FONT_HEIGHT
        val textTop = arrowTop - font.FONT_HEIGHT - 2
        val halfWidth = font.getStringWidth(text) / 2
        if (text.isNotEmpty()) Gui.drawRect(-halfWidth - 2, textTop - 2, halfWidth + 2, textTop + font.FONT_HEIGHT, BACKGROUND)
        // drawRect leaves blending off
        GlStateManager.enableBlend()
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO)
        font.drawString(ARROW, -font.getStringWidth(ARROW) / 2, arrowTop, color)
        if (text.isNotEmpty()) font.drawString(text, -halfWidth, textTop, color)
        GlStateManager.popMatrix()
    }
}
