package com.willfp.ecoquests.api.category

interface QuestCategoriesManager {
    /** Every category, sorted by ID. */
    fun getCategories(): List<QuestCategory>

    fun getCategory(id: String): QuestCategory?
}
