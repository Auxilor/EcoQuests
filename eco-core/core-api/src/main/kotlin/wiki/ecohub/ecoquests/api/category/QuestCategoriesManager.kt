package wiki.ecohub.ecoquests.api.category

/** Looks up quest categories. */
interface QuestCategoriesManager {
    /** Every category, sorted by ID. */
    fun getCategories(): List<QuestCategory>

    /**
     * Get a category by ID.
     *
     * @param id The ID.
     * @return The category, or null if there is none.
     */
    fun getCategory(id: String): QuestCategory?
}
