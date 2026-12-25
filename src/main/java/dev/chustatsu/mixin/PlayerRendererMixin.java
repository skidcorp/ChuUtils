package dev.chustatsu.mixin;

import dev.chustatsu.ChuStatsu;
import dev.chustatsu.ChuStatsuConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPlayer.class)
public abstract class PlayerRendererMixin {
    @ModifyVariable(method = "renderOffsetLivingLabel", at = @At("HEAD"), argsOnly = true)
    private String chustatsu$decorateNametag(String original, AbstractClientPlayer player) {
        return ChuStatsu.controller().decorateNametag(player.getName(), original);
    }

    @Inject(method = "renderOffsetLivingLabel(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDLjava/lang/String;FD)V",
        at = @At("TAIL"))
    private void chustatsu$aboveNametag(AbstractClientPlayer player, double x, double y, double z,
                                         String original, float scale, double distanceSquared, CallbackInfo ci) {
        if (ChuStatsuConfig.nametagDisplayMode != 0) return;
        String value = ChuStatsu.controller().nametagValue(player.getName());
        if (value == null) return;
        boolean belowName = distanceSquared < 100 && player.getWorldScoreboard().getObjectiveInDisplaySlot(2) != null;
        double line = Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT * 1.15 * scale;
        ((EntityRendererLabelInvoker) this).chustatsu$drawLabel(player, value,
            x, y + line * (belowName ? 2 : 1), z, player.isSneaking() ? 32 : 64);
    }
}
