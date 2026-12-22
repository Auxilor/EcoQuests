package wiki.ecohub.ecoquests.quests.ui.menu

import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.quests.integration.QuestSettings
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.VisibilityService
import wiki.ecohub.ecoquests.quests.ui.QuestIcons
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * The `gui` quests menus: one with every quest, one for quests with no category, and one for each
 * category. Remembers which one each player last opened. Rebuilt on reload.
 */
class QuestMenus(
    private val plugin: EcoPlugin,
    private val settings: QuestSettings,
    private val visibility: VisibilityService,
    private val icons: QuestIcons,
    private val categoriesMenu: CategoriesMenu,
    private val navigation: QuestNavigation
) {
    private class QuestMenu(val menu: Menu, val layout: QuestLayout)

    @Volatile
    private var allQuests: QuestMenu? = null

    @Volatile
    private var uncategorised: QuestMenu? = null

    @Volatile
    private var byCategory = emptyMap<String, QuestMenu>()

    private val lastCategory = ConcurrentHashMap<UUID, String>()

    fun rebuild(categories: List<QuestCategory>, quests: List<Quest>) {
        lastCategory.clear()

        allQuests = build(plugin.configYml.getFormattedString("gui.title"), quests, hasBackButton = false) { true }

        uncategorised = build(
            categoryTitle(plugin.configYml.getFormattedString("categories-gui.uncategorised.category-name")),
            quests,
            hasBackButton = true
        ) { it.category == null }

        byCategory = categories.associate { category ->
            category.id to build(categoryTitle(category.name), quests, hasBackButton = true) { it.category == category }
        }
    }

    /** The categories menu when `categories-gui` is enabled, else the menu with every quest. */
    fun open(player: Player) {
        lastCategory.remove(player.uniqueId)

        if (!categoriesMenu.open(player)) {
            allQuests?.let { open(player, it) }
        }
    }

    fun open(player: Player, category: QuestCategory) {
        val questMenu = byCategory[category.id] ?: return

        lastCategory[player.uniqueId] = category.id
        open(player, questMenu)
    }

    fun openUncategorised(player: Player) {
        lastCategory[player.uniqueId] = UNCATEGORISED
        uncategorised?.let { open(player, it) }
    }

    /** The menu [player] last opened: a category's quests, the uncategorised quests, or the main menu. */
    fun reopen(player: Player) {
        val lastOpened = lastCategory[player.uniqueId]
        val categoryMenu = lastOpened?.let { byCategory[it] }

        when {
            lastOpened == UNCATEGORISED -> openUncategorised(player)
            categoryMenu != null -> open(player, categoryMenu)
            else -> open(player)
        }
    }

    fun invalidateLayout(player: Player) {
        for (questMenu in listOfNotNull(allQuests, uncategorised) + byCategory.values) {
            questMenu.layout.invalidate(player)
        }
    }

    private fun open(player: Player, questMenu: QuestMenu) {
        questMenu.layout.invalidate(player)
        questMenu.menu.open(player)
    }

    private fun categoryTitle(categoryName: String): String =
        (plugin.configYml.getFormattedStringOrNull("gui.category-title")
            ?: plugin.configYml.getFormattedString("gui.title"))
            .replace(oldValue = "%category%", newValue = categoryName)

    private fun build(
        menuTitle: String,
        quests: List<Quest>,
        hasBackButton: Boolean,
        includes: (Quest) -> Boolean
    ): QuestMenu {
        val config = plugin.configYml
        val questLayout = QuestLayout(
            config.getSubsection("gui.quest-area"),
            quests.filter(includes),
            { player -> visibility.shownQuests(player).filter(includes) },
            plugin.logger
        )
        val questArea = QuestAreaComponent(config.getSubsection("gui.quest-area"), questLayout, icons::slotOf)
        val pageChangeSound = PlayableSound.create(config.getSubsection("gui.page-change-sound"))

        val menu = menu(config.getGUIRows("gui")) {
            setTitle(menuTitle)

            maxPages { questArea.getPages(it) }

            setMask(config, "gui")

            addComponent(QuestInfoComponent(config.getSubsection("gui.quest-info"), navigation::openCompleted))

            addComponent(closeButton(config.getSubsection("gui.close")))

            if (hasBackButton && settings.categoriesGuiEnabled) {
                addComponent(ConfigButton(config.getSubsection("gui.back")) { player, _, _, _ ->
                    navigation.openQuests(player)
                })
            }

            addPageChanger(config, "gui.prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)

            addPageChanger(config, "gui.next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

            addComponent(questArea)

            addCustomSlots(config, "gui")
        }

        return QuestMenu(menu, questLayout)
    }

    private companion object {
        const val UNCATEGORISED = "#uncategorised"
    }
}
