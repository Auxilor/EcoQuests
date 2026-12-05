package com.willfp.ecoquests.quests.model

/** Which of a quest's icons and names the menu shows. */
enum class QuestGuiState(val configKey: String) {
    DEFAULT("default"),
    STARTED("started"),
    COMPLETED("completed");

    companion object {
        fun from(started: Boolean, completed: Boolean): QuestGuiState = when {
            completed -> COMPLETED
            started -> STARTED
            else -> DEFAULT
        }
    }
}
