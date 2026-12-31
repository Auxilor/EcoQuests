package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.core.persistence.TaskKeys
import org.bukkit.OfflinePlayer
import wiki.ecohub.game.entity.player.profile

/** Reads and writes players' XP in quest tasks. */
class TaskProgressStore {
    fun xpOf(player: OfflinePlayer, keys: TaskKeys): Double = player.profile.read(keys.xp)

    fun setXp(player: OfflinePlayer, keys: TaskKeys, xp: Double) {
        player.profile.write(keys.xp, xp)
    }

    fun required(player: OfflinePlayer, keys: TaskKeys): Double = player.profile.read(keys.xpRequired)

    fun expression(player: OfflinePlayer, keys: TaskKeys): String = player.profile.read(keys.xpExpression)

    /** Stores the XP needed and the expression it came from, so a changed expression is worked out again. */
    fun setRequirement(player: OfflinePlayer, keys: TaskKeys, required: Double, expression: String) {
        player.profile.write(keys.xpRequired, required)
        player.profile.write(keys.xpExpression, expression)
    }

    fun epochOf(player: OfflinePlayer, keys: TaskKeys): Int = player.profile.read(keys.epoch)

    fun setEpoch(player: OfflinePlayer, keys: TaskKeys, epoch: Int) {
        player.profile.write(keys.epoch, epoch)
    }

    fun isCompleted(player: OfflinePlayer, keys: TaskKeys): Boolean = player.profile.read(keys.hasCompleted)

    fun markCompleted(player: OfflinePlayer, keys: TaskKeys) {
        player.profile.write(keys.hasCompleted, true)
    }

    /** XP, requirement and completion back to the start for each of [keys]. */
    fun reset(player: OfflinePlayer, keys: List<TaskKeys>) {
        for (task in keys) {
            player.profile.write(task.xp, 0.0)
            player.profile.write(task.xpRequired, 0.0)
            player.profile.write(task.xpExpression, "")
            player.profile.write(task.hasCompleted, false)
        }
    }
}
