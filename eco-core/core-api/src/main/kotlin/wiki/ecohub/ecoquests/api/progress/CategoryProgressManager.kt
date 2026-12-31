package wiki.ecohub.ecoquests.api.progress

import wiki.ecohub.ecoquests.api.category.QuestCategory
import org.bukkit.OfflinePlayer

/** Players' progress through every quest in a category. A category no longer loaded reads as empty. */
interface CategoryProgressManager {
    /** If [player] completed every quest in [category]. */
    fun hasCompleted(player: OfflinePlayer, category: QuestCategory): Boolean

    /**
     * Get how many quests in a category a player has completed.
     *
     * @param player The player.
     * @param category The category.
     * @return The count.
     */
    fun getCompletedCount(player: OfflinePlayer, category: QuestCategory): Int

    /**
     * Get how many quests in a category a player has not completed.
     *
     * @param player The player.
     * @param category The category.
     * @return The count.
     */
    fun getRemainingCount(player: OfflinePlayer, category: QuestCategory): Int
}
