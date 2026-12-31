package wiki.ecohub.ecoquests.api.quest

/** One entry of a quest's `tasks` list: a task and the XP expression it needs. */
data class QuestTaskOption(
    /** The task's ID. */
    val taskId: String,
    /** The XP the task needs, as an expression. */
    val xpExpression: String
)
