package wiki.ecohub.ecoquests.quests.ui.menu

import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.quests.integration.QuestSettings
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.ui.CategoryIcons
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.slot.getSlotArea

/** The `categories-gui` menu, built only when it is enabled and has categories to show. */
class CategoriesMenu(
    private val plugin: EcoPlugin,
    private val settings: QuestSettings,
    private val icons: CategoryIcons,
    private val navigation: QuestNavigation
) {
    @Volatile
    private var menu: Menu? = null

    fun rebuild(categories: List<QuestCategory>, quests: List<Quest>) {
        val shown = categories.filter { it.showsInGui }

        menu = if (settings.categoriesGuiEnabled && shown.isNotEmpty()) build(shown, quests) else null
    }

    /** @return False when the menu is not built, so the caller opens the quests menu instead. */
    fun open(player: Player): Boolean {
        val categoriesMenu = menu ?: return false
        categoriesMenu.open(player)
        return true
    }

    private fun build(categories: List<QuestCategory>, quests: List<Quest>): Menu {
        val config = plugin.configYml

        return menu(config.getGUIRows("categories-gui")) {
            setTitle(config.getFormattedString("categories-gui.title"))

            setMask(config, "categories-gui")

            addComponent(
                QuestInfoComponent(config.getSubsection("categories-gui.quest-info"), navigation::openCompleted)
            )

            addComponent(closeButton(config.getSubsection("categories-gui.close")))

            addComponent(
                CategoryAreaComponent(
                    config.getSlotArea("categories-gui.category-area"),
                    categories,
                    icons::slotOf,
                    plugin.logger
                )
            )

            addComponent(
                ConfigButton(
                    config.getSubsection("categories-gui.uncategorised"),
                    enabledByDefault = quests.any { it.gui.isEnabled && it.category == null }
                ) { player, _, _, _ ->
                    navigation.openUncategorised(player)
                }
            )

            addCustomSlots(config, "categories-gui")
        }
    }
}
