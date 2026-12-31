package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.quests.model.SavedTask
import wiki.ecohub.ecoquests.quests.model.fillFrom
import wiki.ecohub.ecoquests.quests.model.isInPool
import wiki.ecohub.ecoquests.quests.model.randomlyPick
import wiki.ecohub.ecoquests.tasks.service.TaskService
import java.util.logging.Logger
import kotlin.random.Random

/** Picks the tasks each quest uses, and keeps the choice on the server. */
class TaskPicker(
    private val server: QuestServerStore,
    private val tasks: TaskService,
    private val factory: QuestTaskFactory,
    private val logger: Logger
) {
    /** The saved tasks of [quest] while they are still valid, or new ones from [pool]. */
    fun select(quest: Quest, pool: List<QuestTask>): List<QuestTask> {
        if (quest.taskAmount == pool.size) {
            return pool
        }

        val saved = restore(quest, pool, server.savedTasks(quest.keys))?.takeIf { restored ->
            quest.isResettable || isInPool(
                saved = restored.map { it.toSaved() },
                pool = pool.map { it.toSaved() },
                amount = quest.taskAmount
            )
        }

        return (saved ?: pick(quest, pool, server.epoch(quest.keys))).also { save(quest, it) }
    }

    /** Picks tasks from [pool] at random. Every server picks the same ones for an [epoch] of a global quest. */
    fun pick(quest: Quest, pool: List<QuestTask>, epoch: Int): List<QuestTask> {
        val random = if (quest.isGlobal) Random("${quest.id}:$epoch".hashCode()) else Random

        return pool.randomlyPick(quest.taskAmount, random)
    }

    /** The tasks in [serialized], filled up from [pool] in place of those that no longer exist; null if empty. */
    fun restore(quest: Quest, pool: List<QuestTask>, serialized: List<String>): List<QuestTask>? {
        if (serialized.isEmpty()) {
            return null
        }

        return serialized.mapNotNull { entry ->
            val saved = SavedTask.parse(entry)

            if (saved == null) {
                logger.warning("Quest ${quest.id} has a malformed saved task '$entry', skipping it.")
            }

            saved?.let { tasks.getTask(it.taskId) }?.let { factory.create(quest, TaskOption(it, saved.xpExpression)) }
        }.fillFrom(pool, amount = serialized.size.coerceAtMost(quest.taskAmount)) { it.template.id }
    }

    fun save(quest: Quest, current: List<QuestTask>) {
        server.saveTasks(quest.keys, current.serialized())
    }
}

/** These tasks as they are saved on the server. */
fun List<QuestTask>.serialized(): List<String> = map { it.toSaved().serialize() }
