package wiki.ecohub.ecoquests.api.menu

import wiki.ecohub.ecoquests.api.category.QuestCategory
import org.bukkit.entity.Player

/** Opens the quest menus. */
interface QuestMenusManager {
    /** The categories menu when `categories-gui` is enabled, else every quest, as `/quests` opens. */
    fun openQuests(player: Player)

    /** The quests menu for [category]. */
    fun openCategory(player: Player, category: QuestCategory)

    /** The quests menu for quests with no category. */
    fun openUncategorised(player: Player)

    /** The menu of quests [player] completed. */
    fun openCompleted(player: Player)
}
