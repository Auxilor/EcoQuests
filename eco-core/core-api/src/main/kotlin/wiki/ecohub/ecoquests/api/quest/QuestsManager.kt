package wiki.ecohub.ecoquests.api.quest

/** Looks up quests. */
interface QuestsManager {
    /** Every quest, sorted by ID. */
    fun getQuests(): List<Quest>

    /**
     * Get a quest by ID.
     *
     * @param id The ID.
     * @return The quest, or null if there is none.
     */
    fun getQuest(id: String): Quest?
}
