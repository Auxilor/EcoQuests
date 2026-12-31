package wiki.ecohub.ecoquests.core.api

import wiki.ecohub.ecoquests.api.category.QuestCategory
import wiki.ecohub.ecoquests.api.progress.CategoryProgressManager
import wiki.ecohub.ecoquests.categories.service.CategoryService
import wiki.ecohub.ecoquests.quests.service.CategoryProgressService
import org.bukkit.OfflinePlayer

/** [CategoryProgressManager] over the loaded categories. */
class CategoryProgressAdapter(
    private val categories: CategoryService,
    private val progress: CategoryProgressService
) : CategoryProgressManager {
    override fun hasCompleted(player: OfflinePlayer, category: QuestCategory): Boolean =
        categories.getCategory(category.id)?.let { progress.isCompleted(player, it) } == true

    override fun getCompletedCount(player: OfflinePlayer, category: QuestCategory): Int =
        categories.getCategory(category.id)?.let { progress.completedCount(player, it) } ?: 0

    override fun getRemainingCount(player: OfflinePlayer, category: QuestCategory): Int =
        categories.getCategory(category.id)?.let { progress.remainingCount(player, it) } ?: 0
}
