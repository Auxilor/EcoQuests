package com.willfp.ecoquests.quests.service

import com.willfp.ecoquests.tasks.service.TaskTemplate

/** One entry of a quest's `tasks` list. */
class TaskOption(
    val template: TaskTemplate,
    val xpExpression: String
)
