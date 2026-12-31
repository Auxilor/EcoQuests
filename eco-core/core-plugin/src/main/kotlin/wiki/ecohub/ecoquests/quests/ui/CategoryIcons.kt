package wiki.ecohub.ecoquests.quests.ui

import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.core.text.replaceEach
import wiki.ecohub.ecoquests.quests.service.CategoryProgressService
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.ui.menu.QuestNavigation
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.game.item.modify
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.text.formatEco

/** Each category's icon in the categories menu, which opens the category's quests on click. */
class CategoryIcons(
    private val plugin: EcoPlugin,
    private val categoryProgress: CategoryProgressService,
    private val progress: ProgressService,
    private val navigation: QuestNavigation
) {
    @Volatile
    private var slots = emptyMap<String, Slot>()

    fun rebuild(categories: List<QuestCategory>) {
        slots = categories.associate { category ->
            category.id to slot({ player, _ -> icon(player, category) }) {
                onLeftClick { player, _, _, _ -> navigation.openCategory(player, category) }
            }
        }
    }

    fun slotOf(category: QuestCategory): Slot? = slots[category.id]

    private fun icon(player: Player, category: QuestCategory): ItemStack {
        val lines = format(
            listOf(plugin.configYml.getString("categories-gui.category-icon.name")) +
                category.guiLore +
                plugin.configYml.getStrings("categories-gui.category-icon.lore"),
            player,
            category
        )

        return itemFor(player, category).clone().modify {
            setDisplayName(lines.first())
            addLoreLines(lines.drop(1))
        }
    }

    private fun itemFor(player: Player, category: QuestCategory): ItemStack = when {
        categoryProgress.isCompleted(player, category) -> category.gui.completedItem
        categoryProgress.questsIn(category).any { progress.hasStarted(player, it) } -> category.gui.startedItem
        else -> category.gui.item
    }

    private fun format(lines: List<String>, player: Player, category: QuestCategory): List<String> {
        val quests = categoryProgress.questsIn(category)
        val completed = quests.count { progress.hasCompleted(player, it) }.toNiceString()
        val active = quests.count { progress.isActive(player, it) }.toNiceString()

        return lines.map { line ->
            line.replaceEach(
                "%category%" to category.name,
                "%quests_completed%" to completed,
                "%quests_active%" to active,
                "%quests_total%" to quests.size.toNiceString()
            ).formatEco(player, formatPlaceholders = true)
        }
    }
}
