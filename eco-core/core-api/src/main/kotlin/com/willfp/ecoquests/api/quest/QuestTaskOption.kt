package com.willfp.ecoquests.api.quest

/** One entry of a quest's `tasks` list: a task and the XP expression it needs. */
data class QuestTaskOption(
    val taskId: String,
    val xpExpression: String
)
