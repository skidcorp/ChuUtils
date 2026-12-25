package dev.chustatsu.mixin;

import dev.chustatsu.ChuStatsu;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.network.play.server.S47PacketPlayerListHeaderFooter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "handleTeams", at = @At("TAIL"))
    private void chustatsu$observeTeam(S3EPacketTeams packet, CallbackInfo ci) {
        ChuStatsu.controller().observeTeam(packet);
    }

    @Inject(method = "handlePlayerListHeaderFooter", at = @At("TAIL"))
    private void chustatsu$observeTabList(S47PacketPlayerListHeaderFooter packet, CallbackInfo ci) {
        ChuStatsu.controller().observeTabList(packet);
    }

    @Inject(method = "handlePlayerListItem", at = @At("TAIL"))
    private void chustatsu$observePlayerInfo(S38PacketPlayerListItem packet, CallbackInfo ci) {
        ChuStatsu.controller().observePlayerInfo(packet);
    }
}
