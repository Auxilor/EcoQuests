package wiki.ecohub.ecoquests.core.persistence

import wiki.ecohub.data.PersistentDataKey
import java.util.concurrent.ConcurrentHashMap

/** What a global quest saves besides [QuestKeys]: its shared state, and each player's part in it. */
class GlobalQuestKeys(
    /** Server: the reset epoch and the tasks picked for it. */
    val round: PersistentDataKey<List<String>>,
    /** Server: the epochs in which every task was completed, with the XP they took. */
    val finishedEpochs: PersistentDataKey<List<String>>,
    /** Player: the XP they earned in each epoch they have not been rewarded for. */
    val unclaimed: PersistentDataKey<List<String>>,
    /** Player: the XP they earned in the newest epoch. */
    val contribution: PersistentDataKey<String>
)

/** What a task of a global quest saves besides [TaskKeys]. */
class GlobalTaskKeys(
    /** Server: the XP needed in this epoch. */
    val goal: PersistentDataKey<String>,
    /** Server: the last epoch the task was completed in. */
    val completedEpoch: PersistentDataKey<Int>,
    /** Player: the XP they earned in the newest epoch. */
    val contribution: PersistentDataKey<String>,
    private val createShare: (serverId: String) -> PersistentDataKey<String>
) {
    private val shares = ConcurrentHashMap<String, PersistentDataKey<String>>()

    /** Server: the XP earned on the server with [serverId]. */
    fun shareOf(serverId: String): PersistentDataKey<String> = shares.computeIfAbsent(serverId) { createShare(it) }
}
