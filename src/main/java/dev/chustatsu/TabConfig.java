package dev.chustatsu;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Property;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.annotations.Button;
import org.polyfrost.oneconfig.api.config.v1.annotations.DraggableList;
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown;
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
import org.polyfrost.oneconfig.api.config.v1.annotations.Text;

/** Settings of the TAB table. What it shares with the HUD is in {@link ChuStatsuConfig}. */
public final class TabConfig extends Config {
    /** Settings that the vanilla theme replaces with its own fixed look. */
    private static final String[] MODERN_ONLY = {"tabLoadingSkeleton", "tabMatchOverview", "tabAlternatingRows",
        "tabColumnDividers", "tabGlass"};

    @Switch(title = "TAB statistics", description = "Replace the player list with BedWars statistics", category = "General")
    public static boolean tabEnabled = true;

    @Switch(title = "TAB animations", description = "Animate showing, hiding, resizing and player changes",
        category = "General")
    public static boolean tabAnimations = true;

    @Dropdown(title = "TAB theme", description = "Modern is the ChuStatsu panel. Vanilla looks like Minecraft's own player list, with the server's footer and optionally its header",
        options = {"Modern", "Vanilla"}, category = "General")
    public static int tabTheme = 0;

    @Switch(title = "Server header", description = "Vanilla theme: show the server's text above the player list",
        category = "General")
    public static boolean tabServerHeader = false;

    @Switch(title = "TAB lock", description = "Double-tap TAB to keep the table open, and double-tap again to close it",
        category = "General")
    public static boolean tabLock = true;

    @Slider(title = "TAB lock double-tap window (ms)", min = 150, max = 600, step = 10, category = "General")
    public static int tabLockWindowMs = 300;

    @Switch(title = "TAB always show", category = "Appearance")
    public static boolean tabAlwaysShow = true;

    @Switch(title = "TAB in waiting room", category = "Appearance")
    public static boolean tabShowWaiting = true;

    @Switch(title = "TAB in game", category = "Appearance")
    public static boolean tabShowInGame = true;

    @Slider(title = "Max TAB players", min = 1, max = 40, step = 1, category = "Appearance")
    public static int tabMaxPlayers = 20;

    @Switch(title = "Sort waiting-room TAB", category = "Appearance")
    public static boolean sortTab = true;

    @Dropdown(title = "TAB sort statistic", options = {"FKDR", "WLR", "Winstreak", "Final kills", "Wins", "Beds", "Level"},
        category = "Appearance")
    public static int tabSortStat = 0;

    @Switch(title = "TAB header", category = "Appearance")
    public static boolean tabShowHeader = true;

    @Switch(title = "Combine TAB rank with name", category = "Appearance")
    public static boolean tabCombineRankWithName = true;

    @Switch(title = "TAB loading skeleton", description = "Show placeholders while statistics load",
        category = "Appearance")
    public static boolean tabLoadingSkeleton = true;

    @Switch(title = "Match overview", category = "Appearance")
    public static boolean tabMatchOverview = true;

    @Switch(title = "Show installed client badge", category = "Appearance")
    public static boolean tabClientIndicator = true;

    @Switch(title = "Alternating TAB rows", category = "Appearance")
    public static boolean tabAlternatingRows = true;

    @Switch(title = "TAB column dividers", category = "Appearance")
    public static boolean tabColumnDividers = true;

    @Switch(title = "Frosted glass blur", description = "Blur the scene behind TAB", category = "Appearance")
    public static boolean tabGlass = false;

    @Dropdown(title = "TAB show animation", options = {"None", "Slide", "Zoom", "Bounce", "Pop"},
        category = "Appearance")
    public static int tabShowAnimation = 1;

    @Slider(title = "TAB show duration (ms)", min = 40, max = 500, step = 10,
        category = "Appearance")
    public static int tabShowDuration = 120;

    @Dropdown(title = "TAB hide animation", options = {"None", "Slide", "Zoom", "Bounce", "Pop"},
        category = "Appearance")
    public static int tabHideAnimation = 4;

    @Slider(title = "TAB hide duration (ms)", min = 40, max = 500, step = 10,
        category = "Appearance")
    public static int tabHideDuration = 120;

    @Slider(title = "TAB resize duration (ms)", min = 40, max = 500, step = 10,
        category = "Animation")
    public static int tabResizeDuration = 150;

    @Dropdown(title = "TAB new player animation", options = {"None", "Slide left", "Slide right", "Slide up"},
        category = "Animation")
    public static int tabEntryAnimation = 1;

    @Slider(title = "TAB new player duration (ms)", min = 40, max = 500, step = 10,
        category = "Animation")
    public static int tabEntryDuration = 160;

    @Dropdown(title = "TAB disconnect animation", options = {"None", "Slide left", "Slide right", "Slide down"},
        category = "Animation")
    public static int tabExitAnimation = 1;

    @Slider(title = "TAB disconnect duration (ms)", min = 40, max = 500, step = 10,
        category = "Animation")
    public static int tabExitDuration = 160;

    @Switch(title = "TAB background image", category = "Image")
    public static boolean tabImageEnabled = false;

    @Text(title = "TAB PNG filename", category = "Image")
    public static String tabImageFile = "background.png";

    @Switch(title = "Random TAB image from folder", category = "Image")
    public static boolean tabRandomBackground = false;

    @Switch(title = "Fetch a random waifu (Catbox)", category = "Image")
    public static boolean tabCatboxImage = false;

    @Button(title = "Request new waifu image", text = "Fetch", category = "Image")
    private static void requestTabWaifu() { BackgroundImages.requestNewCatbox(true); }

    @Slider(title = "TAB image opacity", min = 10, max = 100, step = 1,
        category = "Image")
    public static int tabImageOpacity = 60;

    @Slider(title = "TAB image size (%)", min = 10, max = 200, step = 5,
        category = "Image")
    public static int tabImageSize = 100;

    @Dropdown(title = "TAB image position", options = {"Left", "Center", "Right"},
        category = "Image")
    public static int tabImagePosition = 2;

    @DraggableList(title = "TAB columns", description = "Drag to reorder; uncheck to hide", category = "Columns", checkable = true,
        options = {"Head", "Dynamic name box", "Static name box", "Level", "FKDR", "WLR", "Winstreak", "Final kills", "Wins", "Beds", "Guild", "Rank", "Ping", "HP"})
    public static String[] tabColumns = {"Head", "Level", "Dynamic name box", "FKDR", "WLR", "Winstreak",
        "Final kills", "Wins", "Ping", "HP"};

    public TabConfig() {
        super("chustatsu-tab.json", "/assets/chustatsu/icon.png", "ChuStatsu TAB (ChuUtils)", Category.HUD);
        for (String setting : new String[] {"ShowAnimation", "ShowDuration", "HideAnimation", "HideDuration",
            "ResizeDuration", "EntryAnimation", "EntryDuration", "ExitAnimation", "ExitDuration"})
            addDependency("tab" + setting, "tabAnimations");
        addDependency("tabLockWindowMs", "tabLock");
        addDependency("tabServerHeader", "tabTheme", () -> vanilla() ? Property.Display.SHOWN : Property.Display.HIDDEN);
        for (String modernOnly : MODERN_ONLY)
            addDependency(modernOnly, "tabTheme", () -> vanilla() ? Property.Display.HIDDEN : Property.Display.SHOWN);
    }

    static boolean vanilla() { return tabTheme == 1; }

    @Override
    protected Tree makeTree() {
        ConfigSplit.migrateActiveProfile();
        return super.makeTree();
    }
}
