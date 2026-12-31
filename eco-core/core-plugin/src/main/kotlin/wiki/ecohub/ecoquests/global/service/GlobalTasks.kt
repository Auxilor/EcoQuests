package wiki.ecohub.ecoquests.global.service

import wiki.ecohub.ecoquests.global.model.Contribution
import wiki.ecohub.ecoquests.global.model.GlobalXp
import wiki.ecohub.ecoquests.global.model.isReached
import wiki.ecohub.ecoquests.quests.service.QuestServerStore
import wiki.ecohub.ecoquests.quests.service.QuestTask
import org.bukkit.OfflinePlayer
import wiki.ecohub.data.profile.ServerProfile
import wiki.ecohub.game.entity.player.profile
import kotlin.math.max

/** The progress every player shares in the tasks of global quests. */
class GlobalTasks(
    private val server: QuestServerStore,
    private val goals: GlobalGoals,
    private val shares: GlobalShares
) {
    /** The XP [task] requires, or null if its expression gives no usable amount. */
    fun required(task: QuestTask): Double? = goals.required(task)

    fun experience(task: QuestTask): Double = shares.total(task)

    fun isComplete(task: QuestTask): Boolean =
        required(task)?.let { isReached(xp = experience(task), required = it) } == true

    /**
     * What contributions to [task] are a percentage of. Above the required XP only if servers reached
     * the goal at the same time, so that the percentages still add up to 100.
     */
    fun creditedGoal(task: QuestTask): Double = max(a = required(task) ?: 0.0, b = experience(task))

    /** What [player] has contributed to [task] since the last reset; nothing if its quest is not global. */
    fun contribution(player: OfflinePlayer, task: QuestTask): Contribution =
        if (task.quest.isGlobal) {
            Contribution.fromGoal(xp = contributedXp(player, task), goal = creditedGoal(task))
        } else {
            Contribution.NONE
        }

    /** Adds up to [amount] from [player] to [task], keeping the total within [goal]. */
    fun credit(player: OfflinePlayer, task: QuestTask, amount: Double, goal: Double): GlobalShares.Addition {
        val addition = shares.add(task, amount, goal)

        if (addition.added > 0) {
            val contributed = GlobalXp(server.epoch(task.quest.keys), contributedXp(player, task) + addition.added)
            player.profile.write(task.globalKeys.contribution, contributed.serialize())
        }

        return addition
    }

    fun forget(player: OfflinePlayer, task: QuestTask) {
        player.profile.write(task.globalKeys.contribution, "")
    }

    /** If [task] has reached its goal in this epoch, and no player has completed it. */
    fun isAwaitingCompletion(task: QuestTask): Boolean {
        val completedEpoch = ServerProfile.load().read(task.globalKeys.completedEpoch)

        return isComplete(task) && completedEpoch != server.epoch(task.quest.keys)
    }

    fun markCompleted(task: QuestTask) {
        ServerProfile.load().write(task.globalKeys.completedEpoch, server.epoch(task.quest.keys))
    }

    /** Fetches what other servers have saved for [task] again. Blocks on the database. */
    fun refresh(task: QuestTask) {
        val profile = ServerProfile.load()

        shares.refresh(task)

        for (key in listOf(task.globalKeys.goal, task.globalKeys.completedEpoch)) {
            profile.invalidate(key)
            profile.read(key)
        }
    }

    private fun contributedXp(player: OfflinePlayer, task: QuestTask): Double = GlobalXp.amountIn(
        epoch = server.epoch(task.quest.keys),
        value = player.profile.read(task.globalKeys.contribution)
    )
}
