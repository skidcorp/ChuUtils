package dev.chustatsu;

import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;

/** Reads only client-visible server and sidebar state. */
public final class PikaContext {
    record SidebarState(boolean bedWars, boolean waiting, boolean inGame) {}

    private static final SidebarState NO_SIDEBAR = new SidebarState(false, false, false);
    private PikaContext() {}

    public static boolean isPikaAddress(String address) {
        if (address == null) return false;
        String host = address.toLowerCase(Locale.ROOT).trim().split(":", 2)[0];
        while (host.endsWith(".")) host = host.substring(0, host.length() - 1);
        return host.equals("pika-network.net") || host.endsWith(".pika-network.net")
            || host.equals("pika.host") || host.endsWith(".pika.host");
    }

    /** Unlike {@link #onPika}, this also holds while the player is still loading in. */
    static boolean onPikaServer(Minecraft mc) {
        return mc != null && mc.getCurrentServerData() != null && isPikaAddress(mc.getCurrentServerData().serverIP);
    }

    static boolean onPika(Minecraft mc) {
        return active(mc, false, true, NO_SIDEBAR);
    }

    static boolean active(Minecraft mc, boolean bedWarsOnly, boolean onlyOnPika, SidebarState sidebar) {
        if (mc == null || mc.theWorld == null || mc.thePlayer == null || mc.isSingleplayer()) return false;
        if (onlyOnPika && !onPikaServer(mc)) return false;
        return !bedWarsOnly || sidebar.bedWars();
    }

    public static boolean inWaitingRoom(Minecraft mc) {
        return mc != null && mc.thePlayer != null && !mc.isSingleplayer()
            && sidebarState(mc).waiting();
    }

    public static boolean inGame(Minecraft mc) {
        return mc != null && mc.thePlayer != null && !mc.isSingleplayer()
            && sidebarState(mc).inGame();
    }

    static SidebarState sidebarState(Minecraft mc) {
        return mc == null || mc.theWorld == null ? NO_SIDEBAR : classifyLines(sidebarLines(mc));
    }

    static SidebarState classifyLines(List<String> lines) {
        boolean bedWars = false, map = false, red = false;
        for (String line : lines) {
            String normalized = plain(line);
            if (!bedWars && containsWithoutWhitespace(normalized, "bedwars")) bedWars = true;
            if (!map && normalized.contains("map:")) map = true;
            if (!red && normalized.contains("red")) red = true;
        }
        return new SidebarState(bedWars, bedWars && map && !red, bedWars && red);
    }

    public static List<String> sidebarLines(Minecraft mc) {
        if (mc == null || mc.theWorld == null) return List.of();
        Scoreboard board = mc.theWorld.getScoreboard();
        if (board == null) return List.of();
        ScoreObjective sidebar = null;
        if (mc.thePlayer != null) {
            ScorePlayerTeam localTeam = board.getPlayersTeam(mc.thePlayer.getName());
            if (localTeam != null && localTeam.getChatFormat() != null && localTeam.getChatFormat().isColor()) {
                sidebar = board.getObjectiveInDisplaySlot(3 + localTeam.getChatFormat().getColorIndex());
            }
        }
        if (sidebar == null) sidebar = board.getObjectiveInDisplaySlot(1);
        if (sidebar == null) return List.of();
        ArrayList<String> lines = new ArrayList<>();
        lines.add(sidebar.getDisplayName());
        for (Score score : board.getSortedScores(sidebar)) {
            String owner = score.getPlayerName();
            if (owner == null || owner.startsWith("#")) continue;
            ScorePlayerTeam team = board.getPlayersTeam(owner);
            lines.add(team == null ? owner : team.formatString(owner));
        }
        return lines;
    }

    static String plain(String value) {
        if (value == null) return "";
        StringBuilder result = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current == '§' && i + 1 < value.length() && formattingCode(value.charAt(i + 1))) {
                i++;
            } else result.append(current);
        }
        return result.toString().toLowerCase(Locale.ROOT);
    }

    private static boolean formattingCode(char code) {
        char lower = code >= 'A' && code <= 'Z' ? (char) (code + ('a' - 'A')) : code;
        return lower >= '0' && lower <= '9' || lower >= 'a' && lower <= 'f'
            || lower >= 'k' && lower <= 'o' || lower == 'r';
    }

    private static boolean containsWithoutWhitespace(String value, String needle) {
        int matched = 0;
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current == ' ' || current >= '\t' && current <= '\r') continue;
            matched = current == needle.charAt(matched) ? matched + 1
                : current == needle.charAt(0) ? 1 : 0;
            if (matched == needle.length()) return true;
        }
        return false;
    }
}
