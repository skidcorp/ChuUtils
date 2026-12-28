package dev.chustatsu.mixin;

import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiPlayerTabOverlay.class)
public interface PlayerTabOverlayAccessor {
    @Accessor("header")
    IChatComponent chustatsu$header();

    @Accessor("footer")
    IChatComponent chustatsu$footer();
}
