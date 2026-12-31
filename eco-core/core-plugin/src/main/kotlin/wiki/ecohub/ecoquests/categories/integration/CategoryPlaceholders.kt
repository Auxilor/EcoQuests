package wiki.ecohub.ecoquests.categories.integration

import wiki.ecohub.ecoquests.categories.service.CategoryService
import wiki.ecohub.ecoquests.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoquests.quests.service.CategoryProgressService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecoquests_category_<id>_*%` for each category. */
class CategoryPlaceholders(
    private val categories: CategoryService,
    private val progress: CategoryProgressService
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        categories.getCategories().flatMap { category ->
            val prefix = "category_${category.id}"

            listOf(
                PlayerlessPlaceholder(plugin, "${prefix}_name") { category.name },
                PlayerPlaceholder(plugin, "${prefix}_complete") { progress.isCompleted(it, category).toNiceString() },
                PlayerPlaceholder(plugin, "${prefix}_quests_completed") {
                    progress.completedCount(it, category).toNiceString()
                },
                PlayerPlaceholder(plugin, "${prefix}_quests_remaining") {
                    progress.remainingCount(it, category).toNiceString()
                }
            )
        }
}
