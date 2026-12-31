package wiki.ecohub.ecoquests.quests.service

import org.bukkit.OfflinePlayer
import wiki.ecohub.ecoquests.core.persistence.LEGACY_TASK_EPOCH

/** Tracks which reset of its quest a player's progress in a task is from. */
class TaskEpochs(private val stores: QuestStores) {
    /**
     * If [player]'s progress in [task] is from an older reset of its quest, such as a task
     * picked again after a reset.
     */
    fun isStale(player: OfflinePlayer, task: QuestTask): Boolean {
        val epoch = stores.tasks.epochOf(player, task.keys)

        return epoch != LEGACY_TASK_EPOCH && epoch != stores.server.epoch(task.quest.keys)
    }

    /** Clears [player]'s progress in [task] if it is stale, so it counts from 0 in this reset. */
    fun clearStale(player: OfflinePlayer, task: QuestTask) {
        if (isStale(player, task)) {
            reset(player, listOf(task))
        }
    }

    /** Marks [player]'s progress in [task] as from the current reset of its quest. */
    fun markCurrent(player: OfflinePlayer, task: QuestTask) {
        stores.tasks.setEpoch(player, task.keys, stores.server.epoch(task.quest.keys))
    }

    /** Clears [player]'s progress in [tasks] and marks it as from the current reset. */
    fun reset(player: OfflinePlayer, tasks: List<QuestTask>) {
        stores.tasks.reset(player, tasks.map { it.keys })
        tasks.forEach { markCurrent(player, it) }
    }
}
