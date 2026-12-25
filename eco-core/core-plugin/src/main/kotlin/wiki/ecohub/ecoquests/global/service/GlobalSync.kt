package wiki.ecohub.ecoquests.global.service

import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.data.profile.ServerProfile
import java.util.concurrent.ConcurrentHashMap

private const val SYNCS_BEFORE_COMPLETING = 2

/** Brings the progress of global quests on other servers here. */
class GlobalSync(
    private val servers: GlobalServers,
    private val shares: GlobalShares,
    private val rotation: TaskRotationService,
    private val global: GlobalQuests
) {
    private val syncsUncompleted = ConcurrentHashMap<String, Int>()

    /** Creates the data keys that the tasks of [quests] need for each known server. */
    fun prepare(quests: List<Quest>) {
        quests.filter { it.isGlobal }
            .flatMap { rotation.poolOf(it) + rotation.tasksOf(it) }
            .forEach { shares.prepare(it) }
    }

    /** Fetches what other servers have saved for the global quests in [quests]. Blocks on the database. */
    fun refresh(quests: List<Quest>) {
        val shared = quests.filter { it.isGlobal }

        if (shared.isEmpty()) {
            return
        }

        servers.refresh()

        if (servers.otherIds.isNotEmpty()) {
            shared.forEach { refresh(it) }
        }
    }

    /**
     * If servers only reached the goal of [task] together, so no player finished it, and it is this
     * server's turn to complete it. If it can't, the next server takes over.
     */
    fun isCompletionDue(task: QuestTask): Boolean {
        val turn = shares.turn(task) ?: return false
        val syncs = syncsUncompleted[task.id] ?: 0

        return syncs >= SYNCS_BEFORE_COMPLETING * (turn + 1) && global.tasks.isAwaitingCompletion(task)
    }

    // The reset time is read last: a new round with the old time would reset the quest twice.
    private fun refreshRound(quest: Quest) {
        val profile = ServerProfile.load()

        for (key in listOf(quest.globalKeys.round, quest.keys.lastResetTime)) {
            profile.invalidate(key)
            profile.read(key)
        }
    }

    private fun refresh(quest: Quest) {
        refreshRound(quest)
        global.refresh(quest)

        for (task in rotation.tasksOf(quest)) {
            val isWaiting = global.tasks.experience(task) > 0 && global.tasks.isAwaitingCompletion(task)
            syncsUncompleted.compute(task.id) { _, syncs -> if (isWaiting) (syncs ?: 0) + 1 else 0 }
        }
    }
}
