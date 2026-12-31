package wiki.ecohub.ecoquests.quests.service

import org.bukkit.Bukkit
import wiki.ecohub.core.platform.isTickThread
import wiki.ecohub.ecoquests.api.event.QuestResetEvent
import wiki.ecohub.ecoquests.core.event.EventDispatcher
import wiki.ecohub.ecoquests.global.service.GlobalQuests
import wiki.ecohub.ecoquests.quests.model.FixedResetSchedule
import wiki.ecohub.ecoquests.quests.model.minuteOf
import wiki.ecohub.ecoquests.quests.model.minutesUntilTimedReset
import java.time.Clock

/** When quests reset for everyone, and the resets themselves. */
class ResetService(
    private val server: QuestServerStore,
    private val rotation: TaskRotationService,
    private val events: EventDispatcher,
    private val clock: Clock,
    private val global: GlobalQuests
) {
    /** Minutes until [quest] next resets; [Int.MAX_VALUE] when it never does. */
    fun minutesUntilReset(quest: Quest): Int {
        val now = minuteOf(clock.instant())
        val schedule = quest.resetSchedule

        return if (schedule != null) {
            (FixedResetSchedule(schedule).nextResetMinute(clock.instant()) - now)
                .coerceAtMost(Int.MAX_VALUE.toLong())
                .toInt()
        } else {
            minutesUntilTimedReset(resetTime = quest.resetTime, lastReset = server.lastResetTime(quest.keys), now = now)
        }
    }

    /** Resets [quest] when its schedule or timer is due. */
    fun resetIfNeeded(quest: Quest) {
        if (quest.isResettable && isDue(quest)) {
            reset(quest)
        }
    }

    /**
     * Resets [quest] for every player at once by moving to the next epoch, and picks its tasks again.
     * Each player's own keys are rewritten when they next start it.
     */
    fun reset(quest: Quest) {
        finishIfGlobal(quest)
        server.markReset(quest.keys, minuteOf(clock.instant()))
        rotation.rotate(quest)
        events.dispatch(QuestResetEvent(quest, isAsync = !Bukkit.getServer().isTickThread()))
    }

    /**
     * Resets every player's progress in [quest] by moving to the next epoch, keeping its tasks and
     * its reset timer.
     */
    fun resetForAllPlayers(quest: Quest) {
        finishIfGlobal(quest)
        server.advanceEpoch(quest.keys)

        if (quest.isGlobal) {
            rotation.startRound(quest)
        }
    }

    /** Starts the reset timers of the global quests in [quests] that never ran, as nobody starts those quests. */
    fun startGlobalTimers(quests: List<Quest>) {
        quests.filter { it.isGlobal }.forEach { startTimer(it) }
    }

    private fun startTimer(quest: Quest) {
        if (server.lastResetTime(quest.keys) == 0) {
            server.setLastResetTime(quest.keys, minuteOf(clock.instant()))
        }
    }

    // Contributors are still owed their rewards if the goal was reached just before the reset.
    private fun finishIfGlobal(quest: Quest) {
        if (quest.isGlobal) {
            global.finishIfComplete(quest)
        }
    }

    private fun isDue(quest: Quest): Boolean {
        val schedule = quest.resetSchedule ?: return minutesUntilReset(quest) <= 0

        return FixedResetSchedule(schedule).previousResetMinute(clock.instant()) > server.lastResetTime(quest.keys)
    }
}
