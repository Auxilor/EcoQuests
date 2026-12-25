package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.api.event.PlayerTaskCompleteEvent
import wiki.ecohub.ecoquests.api.event.PlayerTaskExpGainEvent
import wiki.ecohub.ecoquests.core.event.EventDispatcher
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger

/** Players' XP in the tasks of the quests they have started. */
class TaskProgressService(
    private val store: TaskProgressStore,
    private val progress: ProgressService,
    private val events: EventDispatcher,
    private val evaluate: (Player, String) -> Double,
    private val logger: Logger
) {
    private val warnedRequirements = ConcurrentHashMap.newKeySet<String>()

    fun isCompleted(player: OfflinePlayer, task: QuestTask): Boolean = progress.isTaskCompleted(player, task)

    /** [player]'s XP in [task]; 0 when they have not started its quest. */
    fun experience(player: OfflinePlayer, task: QuestTask): Double =
        if (progress.hasStarted(player, task.quest) && !progress.taskEpochs.isStale(player, task)) {
            store.xpOf(player, task.keys)
        } else {
            0.0
        }

    /**
     * The XP [player] needs in [task], worked out from its expression the first time and again
     * whenever the expression changes. A result that is not above 0 is replaced by 1.
     */
    fun required(player: Player, task: QuestTask): Double {
        progress.taskEpochs.clearStale(player, task)

        val stored = store.required(player, task.keys)

        return if (stored > 0 && store.expression(player, task.keys) == task.xpExpression) {
            stored
        } else {
            regenerate(player, task)
        }
    }

    /**
     * Fires [PlayerTaskExpGainEvent], then gives the amount listeners leave, unless one cancels it.
     * Does nothing when [player] has not started the quest of [task].
     */
    fun gainExperience(player: Player, task: QuestTask, amount: Double) {
        if (!progress.hasStarted(player, task.quest)) {
            return
        }

        val event = PlayerTaskExpGainEvent(player, task.template, task.quest, amount)

        if (events.dispatch(event)) {
            giveExperience(player, task, event.amount)
        }
    }

    /**
     * Gives [amount] XP with no event, completing [task] once it reaches its requirement. Does nothing
     * when [player] has not started its quest.
     */
    fun giveExperience(player: Player, task: QuestTask, amount: Double) {
        if (!progress.hasStarted(player, task.quest) || isCompleted(player, task)) {
            return
        }

        val required = required(player, task)
        val newXp = experience(player, task) + amount
        store.setXp(player, task.keys, newXp.coerceAtMost(required))
        progress.taskEpochs.markCurrent(player, task)

        if (newXp >= required) {
            store.markCompleted(player, task.keys)
            task.template.onComplete?.trigger(player.toDispatcher())
            events.dispatch(PlayerTaskCompleteEvent(player, task.template, task.quest))
            progress.checkCompletion(player, task.quest)
        }
    }

    private fun regenerate(player: Player, task: QuestTask): Double {
        val required = evaluate(player, task.xpExpression)

        if (required > 0) {
            store.setRequirement(player, task.keys, required, task.xpExpression)
        } else if (warnedRequirements.add("${task.quest.id}:${task.template.id}")) {
            logger.warning(
                "Task ${task.template.id} in quest ${task.quest.id} requires $required XP, which is not above 0; " +
                    "using 1 instead"
            )
        }

        return if (required > 0) required else 1.0
    }
}
