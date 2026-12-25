package dev.chustatsu.mixin;

import dev.chustatsu.ChuStatsu;
import net.minecraft.client.gui.GuiIngame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public abstract class GameGuiMixin {
    @Inject(method = "renderGameOverlay", at = @At("TAIL"))
    private void chustatsu$renderHud(float tickDelta, CallbackInfo ci) {
        ChuStatsu.controller().renderHud();
        ChuStatsu.controller().renderTab();
    }
}
