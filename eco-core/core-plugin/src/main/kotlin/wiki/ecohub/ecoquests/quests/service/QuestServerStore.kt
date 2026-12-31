package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.core.persistence.QuestKeys
import wiki.ecohub.ecoquests.global.model.GlobalRound
import org.bukkit.NamespacedKey
import wiki.ecohub.data.profile.ServerProfile
import java.util.concurrent.ConcurrentHashMap

/** Reads and writes each quest's server-wide reset state and tasks in use. */
class QuestServerStore {
    private val roundEpochs = ConcurrentHashMap<NamespacedKey, Int>()

    fun lastResetTime(keys: QuestKeys): Int = ServerProfile.load().read(keys.lastResetTime)

    fun setLastResetTime(keys: QuestKeys, time: Int) {
        ServerProfile.load().write(keys.lastResetTime, time)
    }

    /**
     * The epoch players' progress counts towards. In a global quest it only changes together with the
     * tasks in use, so XP never counts towards the wrong tasks.
     */
    fun epoch(keys: QuestKeys): Int =
        if (keys.global == null) storedEpoch(keys) else roundEpochs[keys.resetEpoch.key] ?: newestEpoch(keys)

    /** The epoch of the last reset on this server. */
    fun storedEpoch(keys: QuestKeys): Int = ServerProfile.load().read(keys.resetEpoch)

    /** The epoch and tasks of a global quest that any server saved last. */
    fun roundOf(keys: QuestKeys): GlobalRound? =
        keys.global?.let { GlobalRound.parse(ServerProfile.load().read(it.round)) }

    /** Counts progress in a global quest towards [epoch], by default the newest one. */
    fun useEpoch(keys: QuestKeys, epoch: Int = newestEpoch(keys)) {
        roundEpochs[keys.resetEpoch.key] = epoch
    }

    /**
     * Records a reset at [time] and moves to the next epoch, which makes every player's progress
     * stale at once instead of clearing it player by player.
     */
    fun markReset(keys: QuestKeys, time: Int) {
        setLastResetTime(keys, time)
        advanceEpoch(keys)
    }

    /** Moves to the next epoch without recording a reset, which makes every player's progress stale. */
    fun advanceEpoch(keys: QuestKeys) {
        ServerProfile.load().write(keys.resetEpoch, newestEpoch(keys) + 1)
    }

    /** The tasks in use, as last saved. */
    fun savedTasks(keys: QuestKeys): List<String> =
        roundOf(keys)?.takeIf { it.epoch == epoch(keys) }?.tasks ?: ServerProfile.load().read(keys.savedTasks)

    /** Saves the tasks in use, for a global quest together with the epoch. */
    fun saveTasks(keys: QuestKeys, serialized: List<String>) {
        val key = keys.global?.round ?: keys.savedTasks
        val value = if (keys.global == null) serialized else GlobalRound(epoch(keys), serialized).serialize()
        val profile = ServerProfile.load()

        if (profile.read(key) != value) {
            profile.write(key, value)
        }
    }

    private fun newestEpoch(keys: QuestKeys): Int = maxOf(
        a = storedEpoch(keys),
        b = roundOf(keys)?.epoch ?: 0,
        c = roundEpochs[keys.resetEpoch.key] ?: 0
    )
}
