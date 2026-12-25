package dev.chustatsu;

import dev.chustatsu.TableRenderer.Frame;
import dev.chustatsu.TableRenderer.Row;
import dev.chustatsu.stats.StatsView;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;

/** Sample players for the HUD editor, drawn by the same renderer and settings as the live tables. */
final class TablePreview {
    private record Sample(String color, String name, String rank, int ping, StatsView stats) {}

    private static final List<Sample> SAMPLES = List.of(
        ready("§9", "liywy", "§6VIP", 42, 25, 164, 1100, 694, 485, 13, 310, "Pika"),
        ready("§9", "movi6287", "", 90, 6, 49, 110, 98, 50, 5, 40, "Pika"),
        new Sample("§a", "NewPlayer", "", 109, StatsView.error("NewPlayer", StatsView.Status.NO_STATS, "No stats")),
        ready("§a", "BedBreaker", "§bMVP", 156, 41, 820, 760, 4210, 1320, 38, 2950, "Sweats"),
        new Sample("§c", "SomeNick", "", 213, StatsView.error("SomeNick", StatsView.Status.NICKED, "Nicked")),
        ready("§e", "xX_Rusher_Xx", "", 243, 10, 22, 157, 79, 155, 2, 31, ""));

    private final boolean tab;
    private final TableRenderer renderer;

    TablePreview(boolean tab) {
        this.tab = tab;
        renderer = new TableRenderer(tab, name -> sample(name).color + name,
            name -> sample(name).rank.isEmpty() ? "§7-" : sample(name).rank);
    }

    TableRenderer renderer() { return renderer; }

    Frame measure(Minecraft mc, TableStyle style) {
        // Every sample borrows the local player's head, since their own skins are not loaded.
        NetworkPlayerInfo head = mc.thePlayer == null ? null : TeamTracker.playerInfo(mc, mc.thePlayer.getName());
        List<Row> rows = new ArrayList<>();
        for (Sample sample : SAMPLES) rows.add(new Row(sample.name, sample.stats, sample.ping, head));
        return renderer.measure(mc, style, rows,
            tab ? ChuStatsuConfig.tabMaxPlayers : ChuStatsuConfig.hudMaxPlayers,
            ColumnLayout.visible(tab ? ChuStatsuConfig.tabColumns : ChuStatsuConfig.hudColumns, tab, true, true),
            tab ? ChuStatsuConfig.tabShowHeader : ChuStatsuConfig.hudShowHeader);
    }

    private static Sample ready(String color, String name, String rank, int ping, int level, int wins, int losses,
                                int finalKills, int finalDeaths, int winstreak, int beds, String guild) {
        return new Sample(color, name, rank, ping, new StatsView(name, StatsView.Status.READY, level, wins, losses,
            finalKills, finalDeaths, winstreak, beds, guild, FormatCodes.strip(rank), ""));
    }

    private static Sample sample(String name) {
        for (Sample sample : SAMPLES) if (sample.name.equals(name)) return sample;
        throw new IllegalArgumentException("Unknown preview player " + name);
    }
}
