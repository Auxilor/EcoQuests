package wiki.ecohub.ecoquests.categories.service

import wiki.ecohub.ecoquests.api.category.QuestCategoriesManager
import wiki.ecohub.ecoquests.core.registry.ConfigDrivenRegistry

/** The loaded categories. */
class CategoryService(private val registry: ConfigDrivenRegistry<QuestCategory>) : QuestCategoriesManager {
    override fun getCategories(): List<QuestCategory> = registry.all().toList()

    override fun getCategory(id: String): QuestCategory? = registry.find(id)

    /** Every category ID, sorted. */
    fun ids(): Collection<String> = registry.ids()
}
