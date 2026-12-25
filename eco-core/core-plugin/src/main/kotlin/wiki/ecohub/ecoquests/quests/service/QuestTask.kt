package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.core.persistence.GlobalTaskKeys
import wiki.ecohub.ecoquests.core.persistence.TaskKeys
import wiki.ecohub.ecoquests.quests.model.SavedTask
import wiki.ecohub.ecoquests.tasks.service.TaskTemplate
import wiki.ecohub.rules.counter.Counter

/** A task as one quest uses it, with its own XP requirement and its own copies of the XP gain methods. */
class QuestTask(
    val quest: Quest,
    val template: TaskTemplate,
    val xpExpression: String,
    val keys: TaskKeys,
    val xpGainMethods: List<Counter>,
    private val global: GlobalTaskKeys? = null
) {
    /** `<quest>:<task>`. */
    val id: String
        get() = "${quest.id}:${template.id}"

    /** The keys of this task's shared progress, which only the tasks of global quests have. */
    val globalKeys: GlobalTaskKeys
        get() = checkNotNull(global) { "Task $id is not in a global quest" }

    fun toSaved(): SavedTask = SavedTask(template.id, xpExpression)
}
