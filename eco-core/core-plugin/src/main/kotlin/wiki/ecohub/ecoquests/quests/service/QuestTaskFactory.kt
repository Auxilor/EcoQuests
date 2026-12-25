package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.core.persistence.QuestDataKeys

/** Makes the [QuestTask]s a quest picks from. */
class QuestTaskFactory(private val keys: QuestDataKeys) {
    fun create(quest: Quest, option: TaskOption): QuestTask = QuestTask(
        quest = quest,
        template = option.template,
        xpExpression = option.xpExpression,
        keys = keys.forTask(questId = quest.id, taskId = option.template.id),
        xpGainMethods = option.template.xpGainMethods.map { it.clone() },
        global = if (quest.isGlobal) keys.forGlobalTask(questId = quest.id, taskId = option.template.id) else null
    )
}
