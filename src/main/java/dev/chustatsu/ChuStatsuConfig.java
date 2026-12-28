package dev.chustatsu;

import java.util.Arrays;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown;
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider;
import org.polyfrost.oneconfig.api.config.v1.annotations.Info;
import org.polyfrost.oneconfig.api.config.v1.annotations.Button;
import org.polyfrost.oneconfig.api.config.v1.annotations.Keybind;
import org.polyfrost.oneconfig.api.config.v1.annotations.Text;
import org.polyfrost.oneconfig.api.config.v1.annotations.Accordion;
import org.polyfrost.oneconfig.api.hud.v1.HudManager;
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper;
import org.polyfrost.oneconfig.api.ui.v1.keybind.OneConfigKeybind;

/** Settings shared by TAB, the HUD and nametags, persisted and displayed by the installed OneConfig v1 runtime. */
public final class ChuStatsuConfig extends Config {
    @Switch(title = "Enabled", description = "Show ChuStatsu on PikaNetwork BedWars")
    public static boolean enabled = true;

    @Info(title = "TAB and HUD have their own menus; the settings here apply to both", category = "General")
    private static Void tablesInfo = null;

    @Switch(title = "Automatically fetch API key", description = "Run /apikey in a PikaNetwork lobby when a key is missing or rejected",
        category = "API Key")
    public static boolean automaticApiKey = true;

    @Text(title = "API key", description = "Saved locally. Enter your key from /apikey here or with /setapikey when automatic fetching is disabled. Keep it private.",
        category = "API Key", placeholder = "pika_...")
    public static volatile String apiKey = "";

    @Keybind(title = "Toggle ChuStatsu", category = "General")
    public static OneConfigKeybind toggleMod = KeybindHelper.builder()
        .name("Toggle ChuStatsu").category("ChuStatsu")
        .action((Runnable) () -> {
            enabled = !enabled;
            ChuStatsu.saveConfig();
        }).register();

    @Switch(title = "Nametag statistics", description = "Append BedWars statistics to player nametags", category = "Nametag")
    public static boolean nametagEnabled = true;

    @Switch(title = "Nametags always show", category = "Nametag", subcategory = "Stats")
    public static boolean nametagAlwaysShow = true;

    @Switch(title = "Nametags in waiting room", category = "Nametag", subcategory = "Stats")
    public static boolean nametagShowWaiting = false;

    @Switch(title = "Nametags in game", category = "Nametag", subcategory = "Stats")
    public static boolean nametagShowInGame = false;

    @Dropdown(title = "Nametag statistic", options = {"FKDR", "Level", "WLR", "Winstreak", "Final kills", "Wins", "Beds"}, category = "Nametag", subcategory = "Stats")
    public static int nametagStat = 0;

    @Dropdown(title = "Nametag display mode", options = {"Above username", "With username"},
        category = "Nametag", subcategory = "Stats")
    public static int nametagDisplayMode = 0;

    @Switch(title = "Only on PikaNetwork", category = "General")
    public static boolean onlyOnPika = true;

    @Switch(title = "Only make API requests in game and waiting lobby",
        description = "Show heads and names elsewhere without requesting statistics", category = "General")
    public static boolean apiOnlyInMatchOrWaiting = true;

    @Switch(title = "Show HP only in game", category = "General")
    public static boolean hpOnlyInGame = true;

    @Slider(title = "Background opacity", description = "Used by the HUD and by TAB in both themes. Minecraft's own player list uses 50",
        min = 0, max = 100, step = 1, category = "General", subcategory = "Appearance")
    public static int backgroundOpacity = 50;

    @Switch(title = "Text shadows", category = "General", subcategory = "Appearance")
    public static boolean textShadows = true;

    @Switch(title = "3D player heads", description = "Draw a slightly larger hat layer over heads in TAB and the HUD",
        category = "General", subcategory = "Appearance")
    public static boolean threeDimensionalHeads = false;

    @Switch(title = "Separator shadows", description = "Add a subtle shadow beside table dividers",
        category = "General", subcategory = "Appearance")
    public static boolean separatorShadows = true;

    @Switch(title = "Sort match teams by color",
        description = "Use Red, Blue, Green, Yellow, Aqua, White, Pink, Gray order in HUD and TAB",
        category = "General", subcategory = "Stats")
    public static boolean sortMatchTeams = true;

    @Switch(title = "Keep team color while spectating",
        description = "Keep the team color and italicize names during respawn",
        category = "General", subcategory = "Appearance")
    public static boolean spectatorTeamColor = true;

    @Switch(title = "Low performance mode", description = "Disable animation and glass backgrounds", category = "General")
    public static boolean lowPerformanceMode = false;

    @Slider(title = "Column spacing", min = 0, max = 16, step = 1, category = "General")
    public static int columnSpacing = 6;

    @Switch(title = "Remove ms from ping", category = "General")
    public static boolean removePingMs = false;

    @Accordion(title = "Font", category = "General", subcategory = "Appearance")
    public static final class FontOptions {
        @Switch(title = "Use custom TTF",
            description = "Off: each table uses the Minecraft or Poppins font chosen for it in the HUD editor")
        public static boolean useCustomFont = false;

        @Text(title = "Custom TTF filename")
        public static String customFont = "custom.ttf";
    }

    @Switch(title = "Keep image size when table changes", category = "General", subcategory = "Assets")
    public static boolean staticImageSize = false;

    @Button(title = "Reload images and fonts", text = "Reload", category = "General", subcategory = "Assets")
    private static void reloadBackgroundImages() {
        BackgroundImages.reload();
        FontText.reload();
    }

    @Switch(title = "Show denicked name", description = "Show the real name beside a resolved nick", category = "Denick")
    public static boolean showDenickedName = true;

    @Switch(title = "Highlight party", description = "Mark party members in TAB and the HUD", category = "Party")
    public static boolean highlightParty = true;

    @Switch(title = "Party members first", category = "Party")
    public static boolean partyFirst = true;

    @Switch(title = "Highlight friends", description = "Mark profile friends in TAB and the HUD", category = "Friends")
    public static boolean highlightFriends = true;

    @Switch(title = "Friends after party", category = "Friends")
    public static boolean friendsAfterParty = true;

    @Switch(title = "Group other arrivals", description = "Experimental: simultaneous waiting-room arrivals may share a color", category = "Party")
    public static boolean detectOtherParties = false;

    @Slider(title = "Arrival window (ms)", min = 50, max = 2000, step = 50, category = "Party")
    public static int otherPartyWindowMs = 350;

    @Switch(title = "Denick", description = "Show real statistics for nicked players when their name can be found", category = "Denick")
    public static boolean denickEnabled = false;

    @Switch(title = "Waiting room only", description = "Only trust team changes seen while joining or in the waiting room",
        category = "Denick")
    public static boolean denickWaitingOnly = true;

    @Switch(title = "BedWars only", description = "Require a BedWars sidebar", category = "General")
    public static boolean bedWarsOnly = true;

    @Dropdown(title = "Mode", options = {"Overall", "Solo", "Doubles", "Quads"}, category = "General", subcategory = "Stats")
    public static int mode = 0;

    @Dropdown(title = "Period", options = {"Lifetime", "Weekly", "Monthly", "Yearly"}, category = "General", subcategory = "Stats")
    public static int period = 0;

    @Slider(title = "Cache duration (seconds)", min = 300, max = 600, step = 30, category = "Debug")
    public static int cacheSeconds = 300;

    @Slider(title = "Max API players", min = 1, max = 40, step = 1, category = "Debug")
    public static int maxApiPlayers = 16;

    @Switch(title = "Debug mode", category = "Debug")
    public static boolean debugMode = false;

    @Button(title = "Save raw TAB data", text = "Write file", category = "Debug")
    private static void saveRawTabData() {
        if (debugMode && ChuStatsu.controller() != null) ChuStatsu.controller().dumpTabData();
    }

    @Button(title = "Move HUD and TAB tables", text = "Open HUD editor", category = "General")
    private static void openHudEditor() {
        HudManager.INSTANCE.openEditor();
    }

    public ChuStatsuConfig() {
        super("chustatsu.json", "/assets/chustatsu/icon.png", "ChuStatsu (ChuUtils)", Category.HUD);
    }

    @Override
    protected Tree makeTree() {
        ConfigSplit.migrateActiveProfile();
        return super.makeTree();
    }

    static boolean migrateNameColumns() {
        boolean old = Arrays.asList(TabConfig.tabColumns).contains("Name")
            || Arrays.asList(HudConfig.hudColumns).contains("Name");
        if (!old) return false;
        TabConfig.tabColumns = Arrays.stream(TabConfig.tabColumns)
            .map(name -> name.equals("Name") ? "Dynamic name box" : name).toArray(String[]::new);
        HudConfig.hudColumns = Arrays.stream(HudConfig.hudColumns)
            .map(name -> name.equals("Name") ? "Dynamic name box" : name).toArray(String[]::new);
        if (columnSpacing == 0) columnSpacing = 6;
        return true;
    }
}
