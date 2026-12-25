package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.quests.model.NO_LIMIT
import wiki.ecohub.ecoquests.quests.model.StartRefusal
import org.bukkit.entity.Player

/** Whether players may start quests, and starting them on their own once they may. */
class StartService(
    private val quests: QuestService,
    private val progress: ProgressService,
    private val limits: LimitService,
    private val conditionsMet: (Player, Quest) -> Boolean
) {
    fun meetsStartConditions(player: Player, quest: Quest): Boolean = conditionsMet(player, quest)

    /** With `gui.hide-locked`, if [player] meets [quest]'s start conditions; always true without it. */
    fun isUnlockedFor(player: Player, quest: Quest): Boolean =
        !quest.gui.hidesLocked || meetsStartConditions(player, quest)

    /** Why [player] cannot start [quest] now; null when they can. */
    fun refusalFor(player: Player, quest: Quest): StartRefusal? = when {
        progress.hasCompleted(player, quest) -> StartRefusal.COMPLETED
        progress.hasStarted(player, quest) -> StartRefusal.STARTED
        !meetsStartConditions(player, quest) -> StartRefusal.CONDITIONS
        limits.hasReachedMax(player) -> StartRefusal.LIMIT
        else -> null
    }

    fun isStartableBy(player: Player, quest: Quest): Boolean = refusalFor(player, quest) == null

    /** Starts each `auto-start` quest [player] meets the start conditions of, up to their limit. */
    fun autoStart(player: Player) {
        val max = limits.getMaxActiveQuests(player)
        var active = if (max == NO_LIMIT) 0 else progress.activeQuests(player).withoutGlobal().size

        for (quest in quests.getQuests()) {
            if (max != NO_LIMIT && active >= max) {
                break
            }

            if (shouldStart(player, quest)) {
                progress.start(player, quest)
                active++
            }
        }
    }

    private fun shouldStart(player: Player, quest: Quest): Boolean =
        quest.autoStarts && !progress.hasStarted(player, quest) && meetsStartConditions(player, quest)
}
