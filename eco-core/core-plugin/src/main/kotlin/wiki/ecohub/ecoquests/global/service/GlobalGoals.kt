package wiki.ecohub.ecoquests.global.service

import wiki.ecohub.ecoquests.global.model.GlobalGoal
import wiki.ecohub.ecoquests.quests.service.QuestServerStore
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.data.profile.ServerProfile
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger

/** The XP the tasks of global quests require, which is the same for every player. */
class GlobalGoals(
    private val server: QuestServerStore,
    private val evaluate: (String) -> Double,
    private val logger: Logger
) {
    private val warned = ConcurrentHashMap.newKeySet<String>()

    /**
     * The XP [task] requires, or null if its expression gives no usable amount.
     *
     * Saved once per epoch, because expressions can be random or change while the quest is running.
     */
    fun required(task: QuestTask): Double? {
        val epoch = server.epoch(task.quest.keys)
        val saved = GlobalGoal.parse(ServerProfile.load().read(task.globalKeys.goal))

        return if (saved != null && saved.epoch == epoch && saved.expression == task.xpExpression) {
            saved.amount
        } else {
            evaluateGoal(task)?.also { amount ->
                val goal = GlobalGoal(epoch, amount, task.xpExpression)
                ServerProfile.load().write(task.globalKeys.goal, goal.serialize())
            }
        }
    }

    private fun evaluateGoal(task: QuestTask): Double? {
        val required = evaluate(task.xpExpression)

        if (required <= 0 && warned.add("${task.quest.id}:${task.template.id}")) {
            logger.warning(
                "Task ${task.template.id} in global quest ${task.quest.id} requires $required XP, which is not " +
                    "above 0, so it can't progress. Player placeholders don't work in global quests."
            )
        }

        return required.takeIf { it > 0 }
    }
}
