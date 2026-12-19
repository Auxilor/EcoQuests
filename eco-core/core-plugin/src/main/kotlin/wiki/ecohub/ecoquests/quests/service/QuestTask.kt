package wiki.ecohub.ecoquests.quests.service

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
    val xpGainMethods: List<Counter>
) {
    fun toSaved(): SavedTask = SavedTask(template.id, xpExpression)
}
