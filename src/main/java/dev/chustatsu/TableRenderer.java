package dev.chustatsu;

import dev.chustatsu.stats.StatsView;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import org.lwjgl.opengl.GL11;

/** Measures, animates, and draws one statistics table. The HUD and TAB each own an instance. */
final class TableRenderer {
    private static final int ROW_HEIGHT = 13;
    /** Large player lists use tighter rows so that they still fit on screen. */
    private static final int COMPACT_ROW_HEIGHT = 11;
    private static final int COMPACT_ROWS = 24;
    /** The vanilla theme follows the tab overlay of Stattings; its rows end with a one pixel gap. */
    private static final int VANILLA_ROW_HEIGHT = 12;
    private static final int VANILLA_COMPACT_ROW_HEIGHT = 9;
    private static final int VANILLA_COMPACT_ROWS = 16;
    private static final int VANILLA_LINE_HEIGHT = 9;
    private static final int VANILLA_ROW = 0x20FFFFFF;
    private static final int HEAD_WIDTH = 18;
    private static final int BADGE_WIDTH = 12;
    private static final int NAME_INSET = 5;
    private static final int DIVIDER_COLOR = 0x70C8C8C8;
    private static final int ROW_STRIPE = 0x40000000;
    private static final int ACCENT = 0xA9DC5C;
    private static final int HEADER_COLOR = 0xD6E685;

    private static final String BRAND = "ChuStatsu";

    /** {@code info} is null for HUD rows, which look up their head when drawn and never show a badge. */
    record Row(String name, StatsView stats, int ping, NetworkPlayerInfo info) {}

    /**
     * Measured table. The panel follows the table's size with a resize animation. The lines above and below the
     * table are the server's header and footer, which can make the panel's content wider than the table.
     */
    record Frame(List<String> columns, int[] widths, List<Row> rows, List<TableLayoutMotion.Display<Row>> displayRows,
                 int tableWidth, int panelWidth, int panelHeight, int rowHeight, boolean header, boolean title, long now,
                 int contentWidth, List<String> above, List<String> below) {
        int topRows() { return headerRows(header, title); }
        int tableHeight() { return rowHeight * (rows.size() + topRows()); }
        /** Vertically centers capital letters and heads within a row. */
        int textY() { return (rowHeight - (rowHeight == VANILLA_COMPACT_ROW_HEIGHT ? 1 : 0) - 7) / 2; }
        int contentHeight() { return linesHeight(above) + tableHeight() + linesHeight(below); }
    }

    /** Column names take one row, and the title above them another. */
    static int headerRows(boolean header, boolean title) {
        return !header ? 0 : title ? 2 : 1;
    }

    private final boolean tab;
    private final UnaryOperator<String> displayName;
    private final UnaryOperator<String> secondaryName;
    private final TableMotion visibility = new TableMotion();
    private final TableLayoutMotion<Row> layout = new TableLayoutMotion<>();

    TableRenderer(boolean tab, UnaryOperator<String> displayName, UnaryOperator<String> secondaryName) {
        this.tab = tab;
        this.displayName = displayName;
        this.secondaryName = secondaryName;
    }

    void hide() { visibility.snapHidden(); }

    boolean isHidden() { return visibility.isHidden(); }

    void clearRows() { layout.clear(); }

    float progress(TableStyle style, boolean show) {
        if (!style.animated() || animation(style, show) == 0) {
            visibility.snap(show);
            return show ? 1f : 0f;
        }
        return visibility.progress(show, now(), style.showDuration(), style.hideDuration());
    }

    private static int linesHeight(List<String> lines) {
        return lines.isEmpty() ? 0 : lines.size() * VANILLA_LINE_HEIGHT + 1;
    }

    Frame measure(Minecraft mc, TableStyle style, List<Row> rows, int limit, List<String> columns, boolean header) {
        return measure(mc, style, rows, limit, columns, header, List.of(), List.of());
    }

    /** Column widths fit every given row, although only the first {@code limit} are drawn. */
    Frame measure(Minecraft mc, TableStyle style, List<Row> rows, int limit, List<String> columns, boolean header,
                  List<String> above, List<String> below) {
        FontText.use(style.face());
        Map<String, String> names = new HashMap<>();
        for (Row row : rows) names.put(row.name, displayName.apply(row.name));
        int[] widths = new int[columns.size()];
        for (int c = 0; c < columns.size(); c++) {
            String column = columns.get(c);
            if (column.equals("Head")) {
                widths[c] = HEAD_WIDTH;
                continue;
            }
            widths[c] = FontText.width(header(style, column)) + columnPadding();
            for (Row row : rows) {
                if (ColumnLayout.status(row.stats) != null && !ColumnLayout.isName(column)
                    && !(column.equals("Level") && row.stats.level() != null)) continue;
                int content = FontText.width(cell(mc, column, names.get(row.name), row));
                if (ColumnLayout.isName(column)) {
                    content += NAME_INSET;
                    if (ClientBadge.visible(row.info)) content += BADGE_WIDTH;
                }
                if (column.equals("Dynamic name box")) {
                    String secondary = secondaryName.apply(row.name);
                    if (!secondary.isEmpty()) content += FontText.width(secondary) + 5;
                }
                widths[c] = Math.max(widths[c], content + columnPadding());
            }
        }
        for (Row row : rows) ensureStatusWidth(columns, widths, row.stats);
        int tableWidth = 0;
        for (int width : widths) tableWidth += width;
        boolean title = tab && !style.vanilla();
        if (header && title) tableWidth = Math.max(tableWidth, FontText.width(title()) + 2 * style.insetX());

        List<Row> shown = rows.subList(0, Math.min(limit, rows.size()));
        int rowHeight = style.vanilla()
            ? shown.size() > VANILLA_COMPACT_ROWS ? VANILLA_COMPACT_ROW_HEIGHT : VANILLA_ROW_HEIGHT
            : shown.size() > COMPACT_ROWS ? COMPACT_ROW_HEIGHT : ROW_HEIGHT;
        int contentWidth = tableWidth;
        for (String line : above) contentWidth = Math.max(contentWidth, FontText.width(line));
        for (String line : below) contentWidth = Math.max(contentWidth, FontText.width(line));
        long now = now();
        int resize = style.resizeDuration();
        List<TableLayoutMotion.Display<Row>> displayRows = layout.update(shown, Row::name, now,
            style.exitDuration(), resize, style.animated(), style.exitAnimation() != 0);
        layout.size(contentWidth, rowHeight * (shown.size() + headerRows(header, title))
            + linesHeight(above) + linesHeight(below), now, resize);
        return new Frame(columns, widths, shown, displayRows, tableWidth,
            Math.max(1, Math.round(layout.width(now, resize))),
            Math.max(1, Math.round(layout.height(now, resize))), rowHeight, header, title, now,
            contentWidth, above, below);
    }

    /** Draws with the first cell at {@code x, y}. The optional overview sits below the panel. */
    void draw(Minecraft mc, ScaledResolution window, TableStyle style, Frame frame, int x, int y, float scale,
              boolean show, float progress, String overview) {
        FontText.use(style.face());
        int left = x - style.insetX(), top = y - style.insetY();
        int outerWidth = frame.panelWidth + 2 * style.insetX();
        int outerHeight = frame.panelHeight + 2 * style.insetY();
        GL11.glPushMatrix();
        GL11.glTranslatef(left, top, 0);
        GL11.glScalef(scale, scale, 1f);
        GL11.glTranslatef(-left, -top, 0);
        applyMotion(TableMotion.pose(animation(style, show), progress), x, y, frame.contentWidth, frame.contentHeight());
        if (style.vanilla()) PanelStyle.rounded(left, top, left + outerWidth, top + outerHeight, 0, PanelStyle.alpha(style.opacity()));
        else PanelStyle.panel(left, top, left + outerWidth, top + outerHeight, style.opacity(), style.glass());
        BackgroundImages.draw(tab, left, top, outerWidth, outerHeight);
        // Scissoring cannot follow the show and hide poses, so clip only a settled table.
        boolean clipped = progress >= .999f;
        if (clipped) beginClip(mc, window, left, top, outerWidth, outerHeight, scale);
        int tableX = x + (frame.contentWidth - frame.tableWidth) / 2;
        int tableY = y + linesHeight(frame.above);
        drawLines(frame.above, x, y, frame.contentWidth);
        if (frame.header) drawHeader(style, frame, tableX, tableY);
        for (int i = 0; i < frame.displayRows.size(); i++) drawRow(mc, style, frame, i, tableX, tableY);
        if (style.columnDividers()) drawDividers(frame, tableX, tableY);
        drawLines(frame.below, x, tableY + frame.tableHeight() + 1, frame.contentWidth);
        if (clipped) GL11.glPopAttrib();
        if (overview != null) {
            int width = FontText.width(overview);
            int overviewX = x + (frame.tableWidth - width) / 2;
            int overviewY = y + frame.panelHeight + 11;
            PanelStyle.rounded(overviewX - 5, overviewY - 3, overviewX + width + 5, overviewY + 10, 6, 0xA0141414);
            FontText.draw(overview, overviewX, overviewY);
        }
        GL11.glPopMatrix();
    }

    private static void drawLines(List<String> lines, int x, int y, int width) {
        for (int i = 0; i < lines.size(); i++)
            FontText.draw(lines.get(i), x + (width - FontText.width(lines.get(i))) / 2, y + i * VANILLA_LINE_HEIGHT);
    }

    private static String header(TableStyle style, String column) {
        return style.vanilla() ? ColumnLayout.vanillaHeader(column) : ColumnLayout.header(column);
    }

    private static void drawHeader(TableStyle style, Frame frame, int x, int y) {
        if (style.vanilla())
            PanelStyle.rounded(x, y, x + frame.tableWidth, y + frame.rowHeight - 1, 0, VANILLA_ROW);
        if (frame.title) {
            String title = title();
            float at = x + (frame.panelWidth - FontText.width(title)) / 2f;
            FontText.drawColored(BRAND, at, y + frame.textY(), ACCENT);
            FontText.draw(title.substring(BRAND.length()), at + FontText.width(BRAND), y + frame.textY());
        }
        int columnsY = y + frame.rowHeight * (frame.topRows() - 1) + frame.textY();
        int cellX = x;
        for (int c = 0; c < frame.columns.size(); c++) {
            String column = frame.columns.get(c);
            if (!column.equals("Head")) {
                String header = header(style, column);
                // The HP heart brings its own color, which the accent would tint.
                FontText.drawColored(header, textX(column, header, cellX, frame.widths[c]),
                    columnsY, style.vanilla() || header.startsWith("§") ? 0xFFFFFF : HEADER_COLOR);
            }
            cellX += frame.widths[c];
        }
    }

    private void drawRow(Minecraft mc, TableStyle style, Frame frame, int index, int x, int y) {
        var animated = frame.displayRows.get(index);
        Row row = animated.value();
        int cellX = x + rowOffsetX(style, animated, frame.now);
        int rowY = y + frame.rowHeight * (index + frame.topRows()) + rowOffsetY(style, frame, animated);
        if (style.vanilla())
            PanelStyle.rounded(cellX, rowY, cellX + frame.tableWidth, rowY + frame.rowHeight - 1, 0, VANILLA_ROW);
        if (style.alternatingRows() && (index & 1) == 1)
            PanelStyle.rounded(cellX, rowY, cellX + frame.tableWidth, rowY + frame.rowHeight, 0, ROW_STRIPE);
        String status = ColumnLayout.status(row.stats);
        int[] span = status == null ? null : ColumnLayout.statusSpan(frame.columns, row.stats);
        for (int c = 0; c < frame.columns.size(); c++) {
            String column = frame.columns.get(c);
            int width = frame.widths[c];
            if (span != null && c >= span[0] && c <= span[1]) {
                if (c == span[0]) {
                    int spanWidth = 0;
                    for (int k = span[0]; k <= span[1]; k++) spanWidth += frame.widths[k];
                    FontText.draw(status, cellX + Math.max(0, (spanWidth - FontText.width(status)) / 2), rowY + frame.textY());
                }
            } else if (span == null || row.stats.status() != StatsView.Status.ERROR
                || !ColumnLayout.isStatistic(column)) {
                drawCell(mc, style, frame, column, c, row, cellX, rowY, width);
            }
            cellX += width;
        }
    }

    private void drawCell(Minecraft mc, TableStyle style, Frame frame, String column, int index, Row row,
                          int x, int y, int width) {
        int textY = y + frame.textY();
        if (column.equals("Head")) {
            NetworkPlayerInfo info = row.info != null ? row.info : TeamTracker.playerInfo(mc, row.name);
            if (info != null) drawHead(mc, info, x + 5, textY);
        } else if (style.loadingSkeleton() && ColumnLayout.isStatistic(column)
            && (row.stats == null || row.stats.status() == StatsView.Status.LOADING)) {
            drawLoadingCell(x, y + (frame.rowHeight - 4) / 2f, width, index);
        } else if (ColumnLayout.isName(column)) {
            drawName(column, row, x, textY, width);
        } else {
            String value = cell(mc, column, row.name, row);
            FontText.draw(value, textX(column, value, x, width), textY);
        }
    }

    private void drawName(String column, Row row, int x, int y, int width) {
        String name = displayName.apply(row.name);
        boolean badge = ClientBadge.visible(row.info);
        int nameEnd = x + NAME_INSET + FontText.width(name);
        FontText.draw(name, x + NAME_INSET, y);
        if (column.equals("Dynamic name box")) {
            String secondary = secondaryName.apply(row.name);
            int secondaryX = x + width - rightPadding() - FontText.width(secondary);
            if (!secondary.isEmpty() && secondaryX >= nameEnd + (badge ? BADGE_WIDTH : 0) + 5)
                FontText.draw(secondary, secondaryX, y);
        }
        if (badge) ClientBadge.draw(nameEnd + 2, y + 1);
    }

    private static String cell(Minecraft mc, String column, String name, Row row) {
        String health = null;
        if (column.equals("HP")) {
            String value = health(mc, row.name);
            health = "§7" + (value == null ? "?" : value);
        }
        return ColumnLayout.cell(column, name, row.stats, row.ping, health);
    }

    static String health(Minecraft mc, String name) {
        if (mc.theWorld == null) return null;
        Scoreboard board = mc.theWorld.getScoreboard();
        ScoreObjective objective = board.getObjectiveInDisplaySlot(2);
        if (objective != null) {
            String label = objective.getDisplayName().toLowerCase(Locale.ROOT);
            if ((objective.getRenderType().toString().equalsIgnoreCase("HEARTS")
                || label.contains("health") || label.contains("hp") || label.contains("heart"))
                && board.entityHasObjective(name, objective)) return Integer.toString(board.getValueFromObjective(name, objective).getScorePoints());
        }
        EntityPlayer player = mc.theWorld.getPlayerEntityByName(name);
        return player == null ? null : Integer.toString(Math.round(player.getHealth()));
    }

    private static int textX(String column, String value, int x, int width) {
        return ColumnLayout.isName(column) ? x + NAME_INSET
            : x + Math.max(0, width - rightPadding() - FontText.width(value));
    }

    private static int columnPadding() {
        return 5 + Math.max(0, Math.min(16, ChuStatsuConfig.columnSpacing));
    }

    private static int rightPadding() {
        return Math.max(4, columnPadding() / 2);
    }

    private static void ensureStatusWidth(List<String> columns, int[] widths, StatsView view) {
        String status = ColumnLayout.status(view);
        int[] span = status == null ? null : ColumnLayout.statusSpan(columns, view);
        if (span == null) return;
        int available = 0;
        for (int i = span[0]; i <= span[1]; i++) available += widths[i];
        widths[span[1]] += Math.max(0, FontText.width(status) + 8 - available);
    }

    private static String title() {
        String[] modes = {"Overall", "Solo", "Doubles", "Quads"};
        String[] periods = {"Lifetime", "Weekly", "Monthly", "Yearly"};
        String mode = modes[Math.max(0, Math.min(modes.length - 1, ChuStatsuConfig.mode))];
        String period = periods[Math.max(0, Math.min(periods.length - 1, ChuStatsuConfig.period))];
        return BRAND + " §8• §7" + mode + " §8• §7" + period;
    }

    private static void drawHead(Minecraft mc, NetworkPlayerInfo info, int x, int y) {
        try {
            mc.getTextureManager().bindTexture(info.getLocationSkin());
            GlStateManager.color(1f, 1f, 1f, 1f);
            Gui.drawModalRectWithCustomSizedTexture(x, y, 8f, 8f, 8, 8, 64f, 64f);
            if (ChuStatsuConfig.threeDimensionalHeads) {
                GL11.glPushMatrix();
                try {
                    GL11.glTranslatef(-0.5f, -0.5f, 0f);
                    Gui.drawScaledCustomSizeModalRect(x, y, 40f, 8f, 8, 8, 9, 9, 64f, 64f);
                } finally {
                    GL11.glPopMatrix();
                }
            } else {
                Gui.drawModalRectWithCustomSizedTexture(x, y, 40f, 8f, 8, 8, 64f, 64f);
            }
        } catch (RuntimeException ignored) {
            // A missing skin should not hide the rest of the table.
        }
    }

    private static void drawLoadingCell(int x, float y, int width, int index) {
        int usable = Math.max(3, width - 12);
        float fraction = switch (index % 3) { case 0 -> .62f; case 1 -> .78f; default -> .48f; };
        int fill = Math.max(3, Math.round(usable * fraction));
        double wave = ChuStatsuConfig.lowPerformanceMode ? .5
            : .5 + .5 * Math.sin(System.nanoTime() / 180_000_000.0);
        int alpha = 30 + (int) (wave * 28);
        float left = Math.max(x, x + width - rightPadding() - fill);
        PanelStyle.rounded(left, y, left + fill, y + 4f, 2, (alpha << 24) | 0xAEB5BF);
    }

    /** Draws column dividers with gaps where a row's status text spans several columns. */
    private static void drawDividers(Frame frame, int x, int y) {
        int top = y + frame.rowHeight * Math.max(0, frame.topRows() - 1);
        int rowTop = y + frame.rowHeight * frame.topRows();
        int bottom = y + frame.tableHeight();
        int[][] spans = new int[frame.rows.size()][];
        for (int i = 0; i < spans.length; i++) {
            StatsView view = frame.rows.get(i).stats;
            spans[i] = ColumnLayout.status(view) == null ? null : ColumnLayout.statusSpan(frame.columns, view);
        }
        int at = x;
        for (int c = 0; c + 1 < frame.widths.length; c++) {
            at += frame.widths[c];
            // A head belongs to the column beside it.
            if (frame.columns.get(c).equals("Head")) continue;
            int cursor = top;
            for (int row = 0; row < spans.length; row++) {
                int[] span = spans[row];
                if (span == null || c < span[0] || c >= span[1]) continue;
                int cut = rowTop + row * frame.rowHeight;
                if (cut > cursor) drawDivider(at, cursor, cut);
                cursor = cut + frame.rowHeight;
            }
            if (cursor < bottom) drawDivider(at, cursor, bottom);
        }
    }

    private static void drawDivider(int at, int top, int bottom) {
        if (ChuStatsuConfig.separatorShadows)
            Gui.drawRect(at - 1, top + 1, at, bottom, 0x50000000);
        Gui.drawRect(at - 2, top, at - 1, bottom, DIVIDER_COLOR);
    }

    private static void beginClip(Minecraft mc, ScaledResolution window, int left, int top,
                                  int width, int height, float scale) {
        float px = mc.displayWidth / (float) window.getScaledWidth_double();
        float py = mc.displayHeight / (float) window.getScaledHeight_double();
        int sx = Math.round(left * px);
        int sy = Math.round(mc.displayHeight - (top + height * scale) * py);
        int sw = Math.max(1, Math.round(width * scale * px));
        int sh = Math.max(1, Math.round(height * scale * py));
        // Only the scissor: restoring more behind GlStateManager leaves its cached state wrong.
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(sx, sy, sw, sh);
    }

    private int rowOffsetX(TableStyle style, TableLayoutMotion.Display<Row> row, long now) {
        if (!style.animated()) return 0;
        int mode = row.leaving() ? style.exitAnimation() : style.entryAnimation();
        float amount = travel(style, row, now);
        return Math.round(mode == 1 ? -amount : mode == 2 ? amount : 0);
    }

    private int rowOffsetY(TableStyle style, Frame frame, TableLayoutMotion.Display<Row> row) {
        if (!style.animated()) return 0;
        int mode = row.leaving() ? style.exitAnimation() : style.entryAnimation();
        float offset = mode == 3 ? travel(style, row, frame.now) : 0f;
        if (!row.leaving()) offset += frame.rowHeight * layout.move(row.key(), frame.now, style.resizeDuration());
        return Math.round(offset);
    }

    private float travel(TableStyle style, TableLayoutMotion.Display<Row> row, long now) {
        return 18f * (row.leaving() ? layout.exit(row.key(), now, style.exitDuration())
            : 1f - layout.entry(row.key(), now, style.entryDuration()));
    }

    private static int animation(TableStyle style, boolean show) {
        return show ? style.showAnimation() : style.hideAnimation();
    }

    private static void applyMotion(TableMotion.Pose pose, int x, int y, int width, int height) {
        GL11.glTranslatef(0, pose.y(), 0);
        if (pose.scale() == 1f) return;
        float cx = x + width / 2f;
        float cy = y + height / 2f;
        GL11.glTranslatef(cx, cy, 0);
        GL11.glScalef(pose.scale(), pose.scale(), 1f);
        GL11.glTranslatef(-cx, -cy, 0);
    }

    private static long now() {
        return System.nanoTime() / 1_000_000L;
    }
}
