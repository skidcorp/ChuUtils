package dev.chustatsu;

/** One frame's snapshot of the settings that differ between the HUD and TAB tables. */
record TableStyle(int insetX, int insetY, boolean glass, int opacity,
                  boolean alternatingRows, boolean columnDividers, boolean loadingSkeleton,
                  int showAnimation, int showDuration, int hideAnimation, int hideDuration,
                  int entryAnimation, int entryDuration, int exitAnimation, int exitDuration,
                  int resizeDuration, FontText.Face face) {
    static TableStyle hud() {
        return new TableStyle(6, 3, HudConfig.hudGlass, HudConfig.hudBackgroundOpacity,
            HudConfig.hudAlternatingRows, HudConfig.hudColumnDividers, HudConfig.hudLoadingSkeleton,
            HudConfig.hudShowAnimation, HudConfig.hudShowDuration,
            HudConfig.hudHideAnimation, HudConfig.hudHideDuration,
            HudConfig.hudEntryAnimation, HudConfig.hudEntryDuration,
            HudConfig.hudExitAnimation, HudConfig.hudExitDuration,
            ChuStatsuConfig.lowPerformanceMode ? 0 : HudConfig.hudResizeDuration,
            TableHud.face(TableHud.HudTable.class));
    }

    static TableStyle tab() {
        return new TableStyle(7, 4, TabConfig.tabGlass, TabConfig.tabBackgroundOpacity,
            TabConfig.tabAlternatingRows, TabConfig.tabColumnDividers, TabConfig.tabLoadingSkeleton,
            TabConfig.tabShowAnimation, TabConfig.tabShowDuration,
            TabConfig.tabHideAnimation, TabConfig.tabHideDuration,
            TabConfig.tabEntryAnimation, TabConfig.tabEntryDuration,
            TabConfig.tabExitAnimation, TabConfig.tabExitDuration,
            ChuStatsuConfig.lowPerformanceMode ? 0 : TabConfig.tabResizeDuration,
            TableHud.face(TableHud.TabTable.class));
    }
}
