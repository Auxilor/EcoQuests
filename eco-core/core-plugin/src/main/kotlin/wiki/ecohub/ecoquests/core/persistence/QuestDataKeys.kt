package wiki.ecohub.ecoquests.core.persistence

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/** The epoch of task progress saved before task epochs were kept, which is never stale. */
const val LEGACY_TASK_EPOCH = -1

private const val NEVER_COMPLETED = -1

/** Every persistent data key the plugin writes, created in one place. */
class QuestDataKeys(private val plugin: EcoPlugin) {
    /** If a player sees task progress messages. */
    val taskGainXpDisplayEnabled = PersistentDataKey(
        plugin.createNamespacedKey("gain_xp_display_enabled"),
        PersistentDataKeyType.BOOLEAN,
        true
    )

    /** The IDs of the servers that share global quest progress. */
    val globalServers = listKey("global_quest_servers")

    /** A player's progress in the quest with [id], and the server's reset state for it. */
    fun forQuest(id: String, isGlobal: Boolean) = QuestKeys(
        started = stateKeys(id = id, state = "started", flag = "has_started"),
        completed = stateKeys(id = id, state = "completed", flag = "has_completed"),
        lastResetTime = intKey("quest_${id}_last_reset_time", 0),
        resetEpoch = intKey("quest_${id}_reset_epoch", 0),
        savedTasks = listKey("quest_${id}_tasks"),
        global = if (isGlobal) globalKeys("quest_${id}_global") else null
    )

    /** A player's progress in the task [taskId] of the quest [questId]. */
    fun forTask(questId: String, taskId: String): TaskKeys {
        val prefix = "${questId}_task_$taskId"

        return TaskKeys(
            xp = doubleKey("${prefix}_xp"),
            xpRequired = doubleKey("${prefix}_xp_required"),
            xpExpression = stringKey("${prefix}_xp_expr"),
            hasCompleted = PersistentDataKey(
                plugin.createNamespacedKey("${prefix}_has_completed"),
                PersistentDataKeyType.BOOLEAN,
                false
            ),
            epoch = intKey("${prefix}_epoch", LEGACY_TASK_EPOCH)
        )
    }

    /** The progress every player shares in the task [taskId] of the global quest [questId]. */
    fun forGlobalTask(questId: String, taskId: String): GlobalTaskKeys {
        val prefix = "${questId}_task_${taskId}_global"

        return GlobalTaskKeys(
            goal = stringKey("${prefix}_goal"),
            completedEpoch = intKey("${prefix}_completed_epoch", NEVER_COMPLETED),
            contribution = stringKey("${prefix}_contribution"),
            createShare = { serverId -> stringKey("${prefix}_xp_$serverId") }
        )
    }

    private fun globalKeys(prefix: String) = GlobalQuestKeys(
        round = listKey("${prefix}_round"),
        finishedEpochs = listKey("${prefix}_finished_epochs"),
        unclaimed = listKey("${prefix}_unclaimed"),
        contribution = stringKey("${prefix}_contribution")
    )

    private fun stateKeys(id: String, state: String, flag: String) = StateKeys(
        flag = PersistentDataKey(
            plugin.createNamespacedKey("quest_${id}_$flag"),
            PersistentDataKeyType.BOOLEAN,
            false
        ),
        time = intKey("quest_${id}_${state}_time", Int.MAX_VALUE),
        epoch = intKey("quest_${id}_${state}_epoch", 0)
    )

    private fun intKey(name: String, default: Int) =
        PersistentDataKey(plugin.createNamespacedKey(name), PersistentDataKeyType.INT, default)

    private fun doubleKey(name: String) =
        PersistentDataKey(plugin.createNamespacedKey(name), PersistentDataKeyType.DOUBLE, 0.0)

    private fun stringKey(name: String) =
        PersistentDataKey(plugin.createNamespacedKey(name), PersistentDataKeyType.STRING, "")

    private fun listKey(name: String) =
        PersistentDataKey(plugin.createNamespacedKey(name), PersistentDataKeyType.STRING_LIST, emptyList())
}
