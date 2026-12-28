package dev.chustatsu;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.annotations.Button;
import org.polyfrost.oneconfig.api.config.v1.annotations.DraggableList;
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown;
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
import org.polyfrost.oneconfig.api.config.v1.annotations.Text;

/** Settings of the HUD table. What it shares with TAB is in {@link ChuStatsuConfig}. */
public final class HudConfig extends Config {
    @Switch(title = "HUD", description = "Show BedWars statistics in the HUD", category = "General")
    public static boolean hudEnabled = true;

    @Switch(title = "HUD animations", description = "Animate showing, hiding, resizing and player changes",
        category = "General")
    public static boolean hudAnimations = true;

    @Switch(title = "HUD always show", category = "Appearance")
    public static boolean hudAlwaysShow = false;

    @Switch(title = "HUD in waiting room", category = "Appearance")
    public static boolean hudShowWaiting = true;

    @Switch(title = "HUD in game", category = "Appearance")
    public static boolean hudShowInGame = false;

    @Switch(title = "Hide HUD while TAB is open", category = "Appearance")
    public static boolean hideHudWhileTab = true;

    @Slider(title = "Max HUD players", min = 1, max = 40, step = 1, category = "Appearance")
    public static int hudMaxPlayers = 16;

    @Switch(title = "HUD header", description = "Show the column names above the statistics", category = "Appearance")
    public static boolean hudShowHeader = true;

    @Switch(title = "Combine HUD rank with name", category = "Appearance")
    public static boolean hudCombineRankWithName = true;

    @Switch(title = "HUD loading skeleton", description = "Show placeholders while statistics load",
        category = "Appearance")
    public static boolean hudLoadingSkeleton = true;

    @Switch(title = "Alternating HUD rows", category = "Appearance")
    public static boolean hudAlternatingRows = true;

    @Switch(title = "HUD column dividers", category = "Appearance")
    public static boolean hudColumnDividers = true;

    @Switch(title = "Frosted glass blur", description = "Blur the scene behind the HUD", category = "Appearance")
    public static boolean hudGlass = false;

    @Dropdown(title = "HUD show animation", options = {"None", "Slide", "Zoom", "Bounce", "Pop"},
        category = "Appearance")
    public static int hudShowAnimation = 1;

    @Slider(title = "HUD show duration (ms)", min = 40, max = 500, step = 10,
        category = "Appearance")
    public static int hudShowDuration = 120;

    @Dropdown(title = "HUD hide animation", options = {"None", "Slide", "Zoom", "Bounce", "Pop"},
        category = "Appearance")
    public static int hudHideAnimation = 4;

    @Slider(title = "HUD hide duration (ms)", min = 40, max = 500, step = 10,
        category = "Appearance")
    public static int hudHideDuration = 120;

    @Slider(title = "HUD resize duration (ms)", min = 40, max = 500, step = 10,
        category = "Animation")
    public static int hudResizeDuration = 150;

    @Dropdown(title = "HUD new player animation", options = {"None", "Slide left", "Slide right", "Slide up"},
        category = "Animation")
    public static int hudEntryAnimation = 1;

    @Slider(title = "HUD new player duration (ms)", min = 40, max = 500, step = 10,
        category = "Animation")
    public static int hudEntryDuration = 160;

    @Dropdown(title = "HUD disconnect animation", options = {"None", "Slide left", "Slide right", "Slide down"},
        category = "Animation")
    public static int hudExitAnimation = 1;

    @Slider(title = "HUD disconnect duration (ms)", min = 40, max = 500, step = 10,
        category = "Animation")
    public static int hudExitDuration = 160;

    @Switch(title = "HUD background image", category = "Image")
    public static boolean hudImageEnabled = false;

    @Text(title = "HUD PNG filename", category = "Image")
    public static String hudImageFile = "background.png";

    @Switch(title = "Random HUD image from folder", category = "Image")
    public static boolean hudRandomBackground = false;

    @Switch(title = "Fetch a random waifu (Catbox)", category = "Image")
    public static boolean hudCatboxImage = false;

    @Button(title = "Request new waifu image", text = "Fetch", category = "Image")
    private static void requestHudWaifu() { BackgroundImages.requestNewCatbox(false); }

    @Slider(title = "HUD image opacity", min = 10, max = 100, step = 1,
        category = "Image")
    public static int hudImageOpacity = 60;

    @Slider(title = "HUD image size (%)", min = 10, max = 200, step = 5,
        category = "Image")
    public static int hudImageSize = 100;

    @Dropdown(title = "HUD image position", options = {"Left", "Center", "Right"},
        category = "Image")
    public static int hudImagePosition = 2;

    @Switch(title = "Sort waiting-room HUD", category = "Appearance")
    public static boolean sortHud = true;

    @Dropdown(title = "HUD sort statistic", options = {"FKDR", "WLR", "Winstreak", "Final kills", "Wins", "Beds", "Level"},
        category = "Appearance")
    public static int hudSortStat = 0;

    @DraggableList(title = "HUD columns", description = "Drag to reorder; uncheck to hide", category = "Columns", checkable = true,
        options = {"Head", "Dynamic name box", "Static name box", "Level", "FKDR", "WLR", "Winstreak", "Final kills", "Wins", "Beds", "Guild", "Rank", "Ping"})
    public static String[] hudColumns = {"Head", "Level", "Dynamic name box", "FKDR", "WLR", "Winstreak"};

    public HudConfig() {
        super("chustatsu-hud.json", "/assets/chustatsu/icon.png", "ChuStatsu HUD (ChuUtils)", Category.HUD);
        for (String setting : new String[] {"ShowAnimation", "ShowDuration", "HideAnimation", "HideDuration",
            "ResizeDuration", "EntryAnimation", "EntryDuration", "ExitAnimation", "ExitDuration"})
            addDependency("hud" + setting, "hudAnimations");
    }

    @Override
    protected Tree makeTree() {
        ConfigSplit.migrateActiveProfile();
        return super.makeTree();
    }
}
