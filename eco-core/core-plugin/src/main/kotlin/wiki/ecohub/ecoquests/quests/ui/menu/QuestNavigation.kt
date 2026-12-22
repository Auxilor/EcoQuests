package wiki.ecohub.ecoquests.quests.ui.menu

import wiki.ecohub.ecoquests.api.menu.QuestMenusManager
import org.bukkit.entity.Player

/** Opens the quest menus, so menus can open each other without holding each other. */
interface QuestNavigation : QuestMenusManager {
    /** The quests menu [player] last opened. */
    fun reopen(player: Player)

    /** Places quests again the next time [player] opens a quests menu. */
    fun invalidateLayout(player: Player)
}
