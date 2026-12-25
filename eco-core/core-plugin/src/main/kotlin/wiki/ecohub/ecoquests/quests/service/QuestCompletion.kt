package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.api.event.PlayerQuestCompleteEvent
import wiki.ecohub.ecoquests.core.event.EventDispatcher
import wiki.ecohub.ecoquests.quests.model.minuteOf
import org.bukkit.entity.Player
import java.time.Clock

/** Completes quests for players, and rewards them. */
class QuestCompletion(
    private val progress: ProgressService,
    private val stores: QuestStores,
    private val events: EventDispatcher,
    private val clock: Clock,
    private val onComplete: (Player, Quest) -> Unit
) {
    /** Completes [quest] for [player] once every task in use is complete. */
    fun check(player: Player, quest: Quest) {
        if (!progress.hasCompleted(player, quest) && progress.areTasksCompleted(player, quest)) {
            complete(player, quest)
        }
    }

    /**
     * Completes [quest] for [player]. A late reward for an older [epoch] doesn't undo their completion
     * of the current one.
     */
    fun complete(player: Player, quest: Quest, epoch: Int = stores.server.epoch(quest.keys)) {
        if (!progress.hasCompleted(player, quest)) {
            stores.progress.mark(
                player,
                keys = quest.keys.completed,
                time = minuteOf(clock.instant()),
                epoch = epoch
            )
        }

        quest.effects.rewards?.trigger(progress.global.contribution(player, quest).createTrigger(player))
        events.dispatch(PlayerQuestCompleteEvent(player, quest))
        onComplete(player, quest)
    }
}
