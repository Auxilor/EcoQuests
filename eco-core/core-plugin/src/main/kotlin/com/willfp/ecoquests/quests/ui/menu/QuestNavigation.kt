package com.willfp.ecoquests.quests.ui.menu

import com.willfp.ecoquests.categories.service.QuestCategory
import org.bukkit.entity.Player

/** Opens the quest menus, so menus can open each other without holding each other. */
interface QuestNavigation {
    /** The categories menu when `categories-gui` is enabled, else every quest. */
    fun openQuests(player: Player)

    fun openCategory(player: Player, category: QuestCategory)

    fun openUncategorised(player: Player)

    fun openCompleted(player: Player)

    /** The quests menu [player] last opened. */
    fun reopen(player: Player)

    /** Places quests again the next time [player] opens a quests menu. */
    fun invalidateLayout(player: Player)
}
