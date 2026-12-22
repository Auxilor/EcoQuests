package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.tasks.service.TaskTemplate

/** One entry of a quest's `tasks` list. */
class TaskOption(
    val template: TaskTemplate,
    val xpExpression: String
)
