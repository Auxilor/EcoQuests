package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.quests.model.SavedTask
import wiki.ecohub.ecoquests.quests.model.fillFrom
import wiki.ecohub.ecoquests.quests.model.isInPool
import wiki.ecohub.ecoquests.quests.model.randomlyPick
import wiki.ecohub.ecoquests.tasks.service.TaskService
import wiki.ecohub.rules.counter.Accumulator
import java.util.logging.Logger

/**
 * Owns which tasks each quest uses, keeps the choice on the server so it lasts until the quest
 * resets, and binds the XP gain methods of the tasks in use.
 */
class TaskRotationService(
    private val server: QuestServerStore,
    private val tasks: TaskService,
    private val factory: QuestTaskFactory,
    private val accumulatorFor: (QuestTask) -> Accumulator,
    private val logger: Logger
) {
    @Volatile
    private var rotations = emptyMap<String, QuestRotation>()

    /** The tasks [quest] uses now, in order. */
    fun tasksOf(quest: Quest): List<QuestTask> = rotations[quest.id]?.current.orEmpty()

    /** Every task [quest] can pick from, in config order. */
    fun poolOf(quest: Quest): List<QuestTask> = rotations[quest.id]?.pool.orEmpty()

    /** The task in use in [quest] made from the task [taskId]; null when the quest does not use it now. */
    fun taskOf(quest: Quest, taskId: String): QuestTask? = tasksOf(quest).firstOrNull { it.template.id == taskId }

    /** Picks or restores the tasks of every quest in [quests] and binds them. */
    fun load(quests: List<Quest>) {
        rotations = quests.associate { quest ->
            val pool = quest.rules.pool.map { factory.create(quest, it) }
            val current = select(quest, pool)
            current.forEach(::bind)
            quest.id to QuestRotation(quest, pool, current)
        }
    }

    /** Picks new tasks for [quest] at random, binds them in place of the old ones, and saves the choice. */
    fun rotate(quest: Quest) {
        val rotation = rotations[quest.id] ?: return
        rotation.current.forEach(::unbind)

        val picked = rotation.pool.randomlyPick(quest.taskAmount)
        picked.forEach(::bind)
        save(quest, picked)

        rotations = rotations + (quest.id to QuestRotation(quest = quest, pool = rotation.pool, current = picked))
    }

    /** Saves and unbinds the tasks of every quest, before a reload replaces them. */
    fun release() {
        for (rotation in rotations.values) {
            save(rotation.quest, rotation.current)
            rotation.current.forEach(::unbind)
        }

        rotations = emptyMap()
    }

    private fun select(quest: Quest, pool: List<QuestTask>): List<QuestTask> {
        if (quest.taskAmount == pool.size) {
            return pool
        }

        val saved = restore(quest, pool)?.takeIf { restored ->
            quest.isResettable || isInPool(
                saved = restored.map { it.toSaved() },
                pool = pool.map { it.toSaved() },
                amount = quest.taskAmount
            )
        }

        return (saved ?: pool.randomlyPick(quest.taskAmount)).also { save(quest, it) }
    }

    private fun restore(quest: Quest, pool: List<QuestTask>): List<QuestTask>? {
        val savedTasks = server.savedTasks(quest.keys).takeIf { it.isNotEmpty() } ?: return null

        return savedTasks.mapNotNull { serialized ->
            val saved = SavedTask.parse(serialized)
            if (saved == null) {
                logger.warning("Quest ${quest.id} has a malformed saved task '$serialized', skipping it.")
            }
            saved?.let { tasks.getTask(it.taskId) }?.let { factory.create(quest, TaskOption(it, saved.xpExpression)) }
        }.fillFrom(pool, amount = savedTasks.size.coerceAtMost(quest.taskAmount)) { it.template.id }
    }

    private fun save(quest: Quest, current: List<QuestTask>) {
        server.saveTasks(quest.keys, current.map { it.toSaved().serialize() })
    }

    private fun bind(task: QuestTask) {
        val accumulator = accumulatorFor(task)
        task.xpGainMethods.forEach { it.bind(accumulator) }
    }

    private fun unbind(task: QuestTask) {
        task.xpGainMethods.forEach { it.unbind() }
    }
}
