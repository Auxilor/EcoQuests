package com.willfp.ecoquests.categories.service

import com.willfp.ecoquests.api.category.QuestCategoriesManager
import com.willfp.ecoquests.core.registry.ConfigDrivenRegistry

/** The loaded categories. */
class CategoryService(private val registry: ConfigDrivenRegistry<QuestCategory>) : QuestCategoriesManager {
    override fun getCategories(): List<QuestCategory> = registry.all().toList()

    override fun getCategory(id: String): QuestCategory? = registry.find(id)

    /** Every category ID, sorted. */
    fun ids(): Collection<String> = registry.ids()
}
