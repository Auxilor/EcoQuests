package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.core.persistence.LEGACY_TASK_EPOCH
import wiki.ecohub.ecoquests.api.event.PlayerQuestCancelEvent
import wiki.ecohub.ecoquests.api.event.PlayerQuestCompleteEvent
import wiki.ecohub.ecoquests.api.event.PlayerQuestResetEvent
import wiki.ecohub.ecoquests.api.event.PlayerQuestStartEvent
import wiki.ecohub.ecoquests.core.event.EventDispatcher
import wiki.ecohub.ecoquests.core.persistence.StateKeys
import wiki.ecohub.ecoquests.quests.model.minuteOf
import java.time.Clock
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher

/**
 * Players' start and completion of quests. Progress from an older reset epoch is stale, so a
 * reset never has to clear it player by player.
 */
class ProgressService(
    private val quests: QuestService,
    private val stores: QuestStores,
    private val rotation: TaskRotationService,
    private val events: EventDispatcher,
    private val clock: Clock,
    private val onComplete: (Player, Quest) -> Unit
) {
    fun hasStarted(player: OfflinePlayer, quest: Quest): Boolean = isCurrent(player, quest, quest.keys.started)

    fun hasCompleted(player: OfflinePlayer, quest: Quest): Boolean = isCurrent(player, quest, quest.keys.completed)

    fun isActive(player: OfflinePlayer, quest: Quest): Boolean =
        hasStarted(player, quest) && !hasCompleted(player, quest)

    fun activeQuests(player: OfflinePlayer): List<Quest> = quests.getQuests().filter { isActive(player, it) }

    /** Minutes since [player] reached [state]: a quest's `keys.started` or `keys.completed`. */
    fun minutesSince(player: OfflinePlayer, state: StateKeys): Int =
        minuteOf(clock.instant()) - stores.progress.timeOf(player, state)

    fun isTaskCompleted(player: OfflinePlayer, task: QuestTask): Boolean =
        hasStarted(player, task.quest) && !isTaskStale(player, task) && stores.tasks.isCompleted(player, task.keys)

    /** If [player]'s progress in [task] is from an older reset of its quest, such as a task picked again after a reset. */
    fun isTaskStale(player: OfflinePlayer, task: QuestTask): Boolean =
        stores.tasks.epochOf(player, task.keys).let { it != LEGACY_TASK_EPOCH && it != stores.server.epoch(task.quest.keys) }

    /** Clears [player]'s progress in [task] if it is stale, so it counts from 0 in this reset. */
    fun clearStaleTask(player: OfflinePlayer, task: QuestTask) {
        if (isTaskStale(player, task)) {
            stores.tasks.reset(player, listOf(task.keys))
            markTaskCurrent(player, task)
        }
    }

    /** Marks [player]'s progress in [task] as from the current reset of its quest. */
    fun markTaskCurrent(player: OfflinePlayer, task: QuestTask) {
        stores.tasks.setEpoch(player, task.keys, stores.server.epoch(task.quest.keys))
    }

    private fun resetTasks(player: OfflinePlayer, quest: Quest) {
        val tasks = rotation.tasksOf(quest)
        stores.tasks.reset(player, tasks.map { it.keys })
        tasks.forEach { markTaskCurrent(player, it) }
    }

    /** Starts [quest] for [player] with fresh tasks, unless they started or completed it already. */
    fun start(player: Player, quest: Quest) {
        if (hasStarted(player, quest) || hasCompleted(player, quest)) {
            return
        }

        quest.effects.start?.trigger(player.toDispatcher())
        stores.progress.mark(
            player,
            keys = quest.keys.started,
            time = minuteOf(clock.instant()),
            epoch = stores.server.epoch(quest.keys)
        )
        resetTasks(player, quest)
        events.dispatch(PlayerQuestStartEvent(player, quest))
    }

    /** Clears [player]'s start, completion and task progress in [quest], then fires the reset event. */
    fun reset(player: OfflinePlayer, quest: Quest) {
        stores.progress.clear(player, quest.keys.started)
        stores.progress.clear(player, quest.keys.completed)
        resetTasks(player, quest)
        events.dispatch(PlayerQuestResetEvent(player, quest))
    }

    /** Resets [player]'s active [quest] unless the cancel event is cancelled; false when nothing was reset. */
    fun cancel(player: Player, quest: Quest): Boolean {
        val cancelled = isActive(player, quest) && events.dispatch(PlayerQuestCancelEvent(player, quest))

        if (cancelled) {
            reset(player, quest)
        }

        return cancelled
    }

    /** Completes [quest] for [player] once every task in use is complete. */
    fun checkCompletion(player: Player, quest: Quest) {
        val tasks = rotation.tasksOf(quest)

        if (!hasCompleted(player, quest) && tasks.all { isTaskCompleted(player, it) }) {
            stores.progress.mark(
                player,
                keys = quest.keys.completed,
                time = minuteOf(clock.instant()),
                epoch = stores.server.epoch(quest.keys)
            )
            quest.effects.rewards?.trigger(player.toDispatcher())
            events.dispatch(PlayerQuestCompleteEvent(player, quest))
            onComplete(player, quest)
        }
    }

    private fun isCurrent(player: OfflinePlayer, quest: Quest, keys: StateKeys): Boolean =
        stores.progress.reached(player, keys) &&
            stores.progress.epochOf(player, keys) == stores.server.epoch(quest.keys)
}
