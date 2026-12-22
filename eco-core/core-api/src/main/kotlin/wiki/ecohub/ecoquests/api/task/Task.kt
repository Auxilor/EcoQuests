package wiki.ecohub.ecoquests.api.task

/** A task template, from the `tasks` folder. Quests use it with their own XP requirement. */
interface Task {
    /** The task's ID. */
    val id: String

    /** The description, before `%xp%` and `%required-xp%`. */
    val description: String
}
