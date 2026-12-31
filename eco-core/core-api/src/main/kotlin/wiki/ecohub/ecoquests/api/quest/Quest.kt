package wiki.ecohub.ecoquests.api.quest

/** A quest, from the `quests` folder. */
interface Quest {
    /** The quest's ID. */
    val id: String

    /** The display name, formatted. */
    val name: String

    /** The ID of the category this quest is in; null when it has none. */
    val categoryId: String?

    /** The description lines, before placeholders. */
    val description: List<String>

    /** The lines `%rewards%` expands to. */
    val rewardMessages: List<String>

    /** `announce-start`: if starting the quest sends the start message and title. */
    val announcesStart: Boolean

    /** `auto-start`: if the quest starts on its own once its start conditions are met. */
    val autoStarts: Boolean

    /** When the quest resets for everyone. */
    val reset: QuestResetSettings

    /** The tasks the quest picks from. */
    val tasks: QuestTaskSettings

    /** How the quest shows in the quests menu. */
    val gui: QuestGuiSettings
}
