package wiki.ecohub.ecoquests.global.service

import wiki.ecohub.ecoquests.global.model.GlobalXp
import wiki.ecohub.ecoquests.quests.service.QuestServerStore
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.data.profile.ServerProfile

/** The XP each server has added to the tasks of global quests. */
class GlobalShares(
    private val server: QuestServerStore,
    private val servers: GlobalServers
) {
    /** Creates the keys of [task], because eco only moves keys it knows when the data handler changes. */
    fun prepare(task: QuestTask) {
        servers.allIds.forEach { task.globalKeys.shareOf(it) }
    }

    fun total(task: QuestTask): Double = servers.allIds.sumOf { xpOf(it, task) }

    /** This server's place among the servers that added XP to [task], from 0; null if it added none. */
    fun turn(task: QuestTask): Int? = servers.allIds
        .filter { xpOf(it, task) > 0 }
        .sorted()
        .indexOf(servers.localId)
        .takeIf { it >= 0 }

    /** Adds up to [amount] to this server's share of [task], keeping the total within [goal]. */
    fun add(task: QuestTask, amount: Double, goal: Double): Addition {
        val epoch = server.epoch(task.quest.keys)
        val others = servers.otherIds.sumOf { xpOf(it, task) }
        var addition = Addition(added = 0.0, total = others)

        ServerProfile.load().compute(task.globalKeys.shareOf(servers.localId)) { saved ->
            val previous = GlobalXp.amountIn(epoch, saved)
            val added = (goal - others - previous).coerceIn(minimumValue = 0.0, maximumValue = amount)

            addition = Addition(added = added, total = others + previous + added)
            GlobalXp(epoch, previous + added).serialize()
        }

        return addition
    }

    /** Fetches what other servers have added to [task] again. Blocks on the database. */
    fun refresh(task: QuestTask) {
        val profile = ServerProfile.load()

        for (key in servers.otherIds.map { task.globalKeys.shareOf(it) }) {
            profile.invalidate(key)
            profile.read(key)
        }
    }

    private fun xpOf(serverId: String, task: QuestTask): Double = GlobalXp.amountIn(
        epoch = server.epoch(task.quest.keys),
        value = ServerProfile.load().read(task.globalKeys.shareOf(serverId))
    )

    /** The XP that was [added] to a task, and the [total] every server has added since. */
    class Addition(val added: Double, val total: Double)
}
