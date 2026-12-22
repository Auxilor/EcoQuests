package wiki.ecohub.ecoquests.quests.model

/** Which of a quest's icons and names the menu shows. */
enum class QuestGuiState(val configKey: String) {
    DEFAULT("default"),
    STARTED("started"),
    COMPLETED("completed"),
    LOCKED("locked");

    companion object {
        fun from(started: Boolean, completed: Boolean, locked: Boolean = false): QuestGuiState = when {
            completed -> COMPLETED
            started -> STARTED
            locked -> LOCKED
            else -> DEFAULT
        }
    }
}
