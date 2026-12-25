package dev.chustatsu;

import kotlin.Pair;
import net.minecraft.client.Minecraft;
import org.polyfrost.oneconfig.api.hud.v1.Font;
import org.polyfrost.oneconfig.api.hud.v1.Hud;
import org.polyfrost.oneconfig.api.hud.v1.HudManager;
import org.polyfrost.oneconfig.api.hud.v1.TextHud;

/** Native OneConfig editor handles for the two independently positioned tables. */
public abstract class TableHud extends TextHud {
    private TableHud(String id, String title) {
        super(id, title, Hud.Category.getINFO(), "", "");
        setPadLeft(0);
        setPadRight(0);
        setPadTop(0);
        setPadBottom(0);
        setStaticWidth(true);
        setStaticW(260);
        setStaticH(64);
        setShowBackground(false);
        setShowShadow(false);
        setFont(Font.Poppins);
    }

    /** The font picked for a table in the HUD editor, unless a custom one replaces it. */
    static FontText.Face face(Class<? extends TableHud> type) {
        if (ChuStatsuConfig.FontOptions.useCustomFont) return FontText.Face.CUSTOM;
        TableHud table = active(type);
        return table != null && table.getFont() == Font.Minecraft ? FontText.Face.MINECRAFT : FontText.Face.POPPINS;
    }

    @Override
    protected String getText() {
        // In a world the renderer draws the actual table inside this frame, in the editor too.
        // Text only labels the frame in the HUD picker and on the main menu.
        return isReal() && Minecraft.getMinecraft().theWorld != null ? ""
            : this instanceof TabTable ? "ChuStatsu TAB" : "ChuStatsu HUD";
    }

    @Override
    public boolean hasBackground() {
        return false;
    }

    @Override
    public boolean showByDefault() {
        return true;
    }

    @Override
    public boolean deletable() {
        // Existing profiles can already contain duplicates. The editor may remove extras,
        // while keeping the final handle so the table remains movable.
        return isReal() && HudManager.INSTANCE.getHudsOfType(getClass()).size() > 1;
    }

    @Override
    public boolean multipleInstancesAllowed() {
        return false;
    }

    public void size(float width, float height) {
        setStaticW(Math.max(12, width));
        setStaticH(Math.max(12, height));
    }

    public static <T extends TableHud> T active(Class<T> type) {
        var matches = HudManager.INSTANCE.getHudsOfType(type);
        for (int i = matches.size() - 1; i >= 0; i--) {
            if (!matches.get(i).getHidden()) return matches.get(i);
        }
        return matches.isEmpty() ? null : matches.get(matches.size() - 1);
    }

    public static final class HudTable extends TableHud {
        public HudTable() { super("chustatsu-hud-table", "ChuStatsu HUD"); }

        @Override
        public Pair<Float, Float> defaultPosition() {
            return new Pair<>(8f, 8f);
        }

        @Override
        public boolean shouldShow() {
            return ChuStatsuConfig.enabled && HudConfig.hudEnabled;
        }
    }

    public static final class TabTable extends TableHud {
        public TabTable() { super("chustatsu-tab-table", "ChuStatsu TAB"); }

        @Override
        public Pair<Float, Float> defaultPosition() {
            // OneConfig converts these coordinates into an anchor using its own layout size.
            // Minecraft's scaled window can have a different width while the profile loads.
            var position = StatsController.defaultTabPosition(HudManager.guiScreenWidth, getScaledWidth());
            return new Pair<>(position.x(), position.y());
        }

        @Override
        public boolean shouldShow() {
            return ChuStatsuConfig.enabled && TabConfig.tabEnabled;
        }
    }
}
