package dev.chustatsu.mixin;

import dev.chustatsu.ChuStatsu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;

@Mixin(GuiPlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    @Inject(method = "renderPlayerlist", at = @At("HEAD"), cancellable = true)
    private void chustatsu$replaceTab(int width, Scoreboard scoreboard, ScoreObjective objective, CallbackInfo ci) {
        if (ChuStatsu.controller().shouldSuppressVanillaTab()) ci.cancel();
    }

    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void chustatsu$decorateName(NetworkPlayerInfo info, CallbackInfoReturnable<String> cir) {
        String name = info.getGameProfile().getName();
        cir.setReturnValue(ChuStatsu.controller().decorateTabName(name, cir.getReturnValue()));
    }
}
