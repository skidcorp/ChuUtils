package dev.chustatsu;

/** One frame's snapshot of the settings that differ between the HUD and TAB tables. */
record TableStyle(boolean vanilla, boolean animated, int insetX, int insetY, boolean glass, int opacity,
                  boolean alternatingRows, boolean columnDividers, boolean loadingSkeleton,
                  int showAnimation, int showDuration, int hideAnimation, int hideDuration,
                  int entryAnimation, int entryDuration, int exitAnimation, int exitDuration,
                  int resizeDuration, FontText.Face face) {
    static TableStyle hud() {
        return new TableStyle(false, HudConfig.hudAnimations && !ChuStatsuConfig.lowPerformanceMode, 6, 3, HudConfig.hudGlass, ChuStatsuConfig.backgroundOpacity,
            HudConfig.hudAlternatingRows, HudConfig.hudColumnDividers, HudConfig.hudLoadingSkeleton,
            HudConfig.hudShowAnimation, HudConfig.hudShowDuration,
            HudConfig.hudHideAnimation, HudConfig.hudHideDuration,
            HudConfig.hudEntryAnimation, HudConfig.hudEntryDuration,
            HudConfig.hudExitAnimation, HudConfig.hudExitDuration,
            HudConfig.hudAnimations && !ChuStatsuConfig.lowPerformanceMode ? HudConfig.hudResizeDuration : 0,
            TableHud.face(TableHud.HudTable.class));
    }

    static TableStyle tab() {
        boolean vanilla = TabConfig.vanilla();
        return new TableStyle(vanilla, TabConfig.tabAnimations && !ChuStatsuConfig.lowPerformanceMode, 7, vanilla ? 1 : 4, TabConfig.tabGlass, ChuStatsuConfig.backgroundOpacity,
            !vanilla && TabConfig.tabAlternatingRows, !vanilla && TabConfig.tabColumnDividers,
            !vanilla && TabConfig.tabLoadingSkeleton,
            TabConfig.tabShowAnimation, TabConfig.tabShowDuration,
            TabConfig.tabHideAnimation, TabConfig.tabHideDuration,
            TabConfig.tabEntryAnimation, TabConfig.tabEntryDuration,
            TabConfig.tabExitAnimation, TabConfig.tabExitDuration,
            TabConfig.tabAnimations && !ChuStatsuConfig.lowPerformanceMode ? TabConfig.tabResizeDuration : 0,
            vanilla ? FontText.Face.MINECRAFT : TableHud.face(TableHud.TabTable.class));
    }
}
