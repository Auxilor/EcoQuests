package com.willfp.ecoquests.api.progress

import com.willfp.ecoquests.api.category.QuestCategory
import org.bukkit.OfflinePlayer

/** Players' progress through every quest in a category. A category no longer loaded reads as empty. */
interface CategoryProgressManager {
    /** If [player] completed every quest in [category]. */
    fun hasCompleted(player: OfflinePlayer, category: QuestCategory): Boolean

    fun getCompletedCount(player: OfflinePlayer, category: QuestCategory): Int

    fun getRemainingCount(player: OfflinePlayer, category: QuestCategory): Int
}
