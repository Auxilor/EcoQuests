package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.core.persistence.QuestKeys
import wiki.ecohub.data.profile.ServerProfile

/** Reads and writes each quest's server-wide reset state and tasks in use. */
class QuestServerStore {
    fun lastResetTime(keys: QuestKeys): Int = ServerProfile.load().read(keys.lastResetTime)

    fun epoch(keys: QuestKeys): Int = ServerProfile.load().read(keys.resetEpoch)

    /**
     * Records a reset at [time] and moves to the next epoch, which makes every player's progress
     * stale at once instead of clearing it player by player.
     */
    fun markReset(keys: QuestKeys, time: Int) {
        ServerProfile.load().write(keys.lastResetTime, time)
        advanceEpoch(keys)
    }

    /** Moves to the next epoch without recording a reset, which makes every player's progress stale. */
    fun advanceEpoch(keys: QuestKeys) {
        ServerProfile.load().write(keys.resetEpoch, epoch(keys) + 1)
    }

    fun savedTasks(keys: QuestKeys): List<String> = ServerProfile.load().read(keys.savedTasks)

    fun saveTasks(keys: QuestKeys, serialized: List<String>) {
        val profile = ServerProfile.load()

        if (profile.read(keys.savedTasks) != serialized) {
            profile.write(keys.savedTasks, serialized)
        }
    }
}
