package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.tasks.service.TaskService
import wiki.ecohub.rules.counter.Accumulator
import java.util.logging.Logger

/**
 * Owns which tasks each quest uses, keeps the choice on the server so it lasts until the quest
 * resets, and binds the XP gain methods of the tasks in use.
 */
class TaskRotationService(
    private val server: QuestServerStore,
    tasks: TaskService,
    private val factory: QuestTaskFactory,
    private val accumulatorFor: (QuestTask) -> Accumulator,
    logger: Logger
) {
    private val picker = TaskPicker(server, tasks, factory, logger)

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

            if (quest.isGlobal) {
                server.useEpoch(quest.keys)
            }

            val current = picker.select(quest, pool)

            if (quest.isGlobal) {
                picker.save(quest, current)
            }

            current.forEach(::bind)
            quest.id to QuestRotation(quest, pool, current)
        }
    }

    /** Picks new tasks for [quest] at random, binds them in place of the old ones, and saves the choice. */
    fun rotate(quest: Quest) {
        val rotation = rotations[quest.id] ?: return

        replace(rotation, picker.pick(quest, rotation.pool, server.storedEpoch(quest.keys)))
        startRound(quest)
    }

    /** Saves the tasks in use, for a global quest as those of the epoch it was just reset to. */
    fun startRound(quest: Quest) {
        if (quest.isGlobal) {
            server.useEpoch(quest.keys)
        }

        picker.save(quest, tasksOf(quest))
    }

    /**
     * Uses the epoch and tasks another server picked when it reset the global [quest]. Its reset only
     * shows here once this has run, so XP never counts towards the wrong tasks.
     */
    fun adoptRound(quest: Quest) {
        val rotation = rotations[quest.id]
        val round = server.roundOf(quest.keys)

        if (rotation == null || round == null) {
            return
        }

        if (quest.taskAmount != rotation.pool.size && round.tasks != rotation.current.serialized()) {
            picker.restore(quest, rotation.pool, round.tasks)
                ?.takeIf { it.serialized() != rotation.current.serialized() }
                ?.let { replace(rotation, it) }
        }

        server.useEpoch(quest.keys, round.epoch)
    }

    /** Saves and unbinds the tasks of every quest, before a reload replaces them. */
    fun release() {
        for (rotation in rotations.values) {
            if (!rotation.quest.isGlobal) {
                picker.save(rotation.quest, rotation.current)
            }

            rotation.current.forEach(::unbind)
        }

        rotations = emptyMap()
    }

    private fun replace(rotation: QuestRotation, picked: List<QuestTask>) {
        rotation.current.forEach(::unbind)
        picked.forEach(::bind)
        rotations = rotations + (rotation.quest.id to rotation.copyWith(picked))
    }

    private fun bind(task: QuestTask) {
        val accumulator = accumulatorFor(task)
        task.xpGainMethods.forEach { it.bind(accumulator) }
    }

    private fun unbind(task: QuestTask) {
        task.xpGainMethods.forEach { it.unbind() }
    }
}
