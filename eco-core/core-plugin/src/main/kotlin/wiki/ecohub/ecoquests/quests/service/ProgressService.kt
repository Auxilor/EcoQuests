package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.core.platform.isTickThread
import wiki.ecohub.ecoquests.api.event.PlayerQuestCancelEvent
import wiki.ecohub.ecoquests.api.event.PlayerQuestResetEvent
import wiki.ecohub.ecoquests.api.event.PlayerQuestStartEvent
import wiki.ecohub.ecoquests.core.event.EventDispatcher
import wiki.ecohub.ecoquests.core.persistence.StateKeys
import wiki.ecohub.ecoquests.global.service.GlobalQuests
import wiki.ecohub.ecoquests.quests.model.minuteOf
import java.time.Clock
import org.bukkit.Bukkit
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
    val global: GlobalQuests
) {
    /** Which reset of its quest each player's task progress is from. */
    val taskEpochs = TaskEpochs(stores)

    /** If [player] has started [quest]. Nobody starts a global quest: it runs while they meet its conditions. */
    fun hasStarted(player: OfflinePlayer, quest: Quest): Boolean =
        if (quest.isGlobal) global.isRunningFor(player, quest) else isCurrent(player, quest, quest.keys.started)

    fun hasCompleted(player: OfflinePlayer, quest: Quest): Boolean = isCurrent(player, quest, quest.keys.completed)

    fun isActive(player: OfflinePlayer, quest: Quest): Boolean =
        !global.isComplete(quest) && hasStarted(player, quest) && !hasCompleted(player, quest)

    fun activeQuests(player: OfflinePlayer): List<Quest> = quests.getQuests().filter { isActive(player, it) }

    /** Minutes since [player] reached [state] in [quest]: its `keys.started` or `keys.completed`. */
    fun minutesSince(player: OfflinePlayer, quest: Quest, state: StateKeys): Int {
        val time = if (quest.isGlobal && state === quest.keys.started) {
            stores.server.lastResetTime(quest.keys)
        } else {
            stores.progress.timeOf(player, state)
        }

        return minuteOf(clock.instant()) - time
    }

    fun isTaskCompleted(player: OfflinePlayer, task: QuestTask): Boolean =
        if (task.quest.isGlobal) {
            global.tasks.isComplete(task)
        } else {
            hasStarted(player, task.quest) &&
                !taskEpochs.isStale(player, task) &&
                stores.tasks.isCompleted(player, task.keys)
        }

    /** If [player] has completed every task in use in [quest]. */
    fun areTasksCompleted(player: OfflinePlayer, quest: Quest): Boolean =
        rotation.tasksOf(quest).all { isTaskCompleted(player, it) }

    /**
     * Starts [quest] for [player] with fresh tasks, unless they started or completed it already or it
     * is global.
     */
    fun start(player: Player, quest: Quest) {
        if (quest.isGlobal || hasStarted(player, quest) || hasCompleted(player, quest)) {
            return
        }

        quest.effects.start?.trigger(player.toDispatcher())
        stores.progress.mark(
            player,
            keys = quest.keys.started,
            time = minuteOf(clock.instant()),
            epoch = stores.server.epoch(quest.keys)
        )
        taskEpochs.reset(player, rotation.tasksOf(quest))
        events.dispatch(PlayerQuestStartEvent(player, quest))
    }

    /** Clears [player]'s start, completion and task progress in [quest], then fires the reset event. */
    fun reset(player: OfflinePlayer, quest: Quest) {
        stores.progress.clear(player, quest.keys.started)
        stores.progress.clear(player, quest.keys.completed)
        taskEpochs.reset(player, rotation.tasksOf(quest))

        if (quest.isGlobal) {
            global.forget(player, quest)
        }

        events.dispatch(PlayerQuestResetEvent(player, quest, isAsync = !Bukkit.getServer().isTickThread()))
    }

    /**
     * Resets [player]'s active [quest] unless it is global or the cancel event is cancelled; false when
     * nothing was reset.
     */
    fun cancel(player: Player, quest: Quest): Boolean {
        val isCancellable = !quest.isGlobal && isActive(player, quest)
        val cancelled = isCancellable && events.dispatch(PlayerQuestCancelEvent(player, quest))

        if (cancelled) {
            reset(player, quest)
        }

        return cancelled
    }

    private fun isCurrent(player: OfflinePlayer, quest: Quest, keys: StateKeys): Boolean =
        stores.progress.reached(player, keys) &&
            stores.progress.epochOf(player, keys) == stores.server.epoch(quest.keys)
}
