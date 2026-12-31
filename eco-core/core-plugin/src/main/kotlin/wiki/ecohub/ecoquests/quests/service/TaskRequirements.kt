package wiki.ecohub.ecoquests.quests.service

import org.bukkit.entity.Player
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger

/** The XP players need in tasks. */
class TaskRequirements(
    private val store: TaskProgressStore,
    private val progress: ProgressService,
    private val evaluate: (Player, String) -> Double,
    private val logger: Logger
) {
    private val warnedRequirements = ConcurrentHashMap.newKeySet<String>()

    /**
     * The XP [player] needs in [task], worked out from its expression the first time and again
     * whenever the expression changes. A result that is not above 0 is replaced by 1. In a global
     * quest, it is the same for every player.
     */
    fun required(player: Player, task: QuestTask): Double =
        if (task.quest.isGlobal) progress.global.tasks.required(task) ?: 1.0 else personal(player, task)

    private fun personal(player: Player, task: QuestTask): Double {
        progress.taskEpochs.clearStale(player, task)

        val stored = store.required(player, task.keys)

        return if (stored > 0 && store.expression(player, task.keys) == task.xpExpression) {
            stored
        } else {
            regenerate(player, task)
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
