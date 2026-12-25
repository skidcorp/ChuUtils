@file:OptIn(ExperimentalOneConfigUiApi::class)

package xyz.skidcorp.chuutils

import androidx.compose.runtime.Composable
import net.ornithemc.osl.entrypoints.api.ModInitializer
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPage
import org.polyfrost.oneconfig.api.ui.v1.page.OneConfigPages
import org.polyfrost.oneconfig.api.ui.v1.page.PageGroup
import org.polyfrost.oneconfig.api.ui.v1.page.PageText
import org.polyfrost.oneconfig.internal.ui.screens.ModConfig

/** Lists each part's settings as its own entry in a chuutils section of the OneConfig sidebar. */
class ChuUtils : ModInitializer {
    override fun init() {
        // Between OneConfig's own Mods & Options (100) and Personalization (200) sections.
        val group = PageGroup.create("chuutils:main", PageText.literal("chuutils"), 150)
        OneConfigPages.register(ConfigPage("chubws", "chubws (ChuUtils)", "combat", 0, group))
        OneConfigPages.register(ConfigPage("chustatsu", "ChuStatsu (ChuUtils)", "hud", 1, group))
        OneConfigPages.register(ConfigPage("chustatsu-tab", "ChuStatsu TAB (ChuUtils)", "hud", 2, group))
        OneConfigPages.register(ConfigPage("chustatsu-hud", "ChuStatsu HUD (ChuUtils)", "hud", 3, group))
    }

    private class ConfigPage(val slug: String, title: String, icon: String, override val order: Int, group: PageGroup) :
        OneConfigPage("chuutils:$slug", PageText.literal(title), icon, group) {
        @Composable
        override fun Content() = ModConfig("$slug.json")
    }
}
