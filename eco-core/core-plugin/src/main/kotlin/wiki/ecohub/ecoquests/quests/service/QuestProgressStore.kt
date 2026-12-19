package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.core.persistence.StateKeys
import org.bukkit.OfflinePlayer
import wiki.ecohub.game.entity.player.profile

/** Reads and writes when players started and completed quests. */
class QuestProgressStore {
    fun reached(player: OfflinePlayer, keys: StateKeys): Boolean = player.profile.read(keys.flag)

    fun epochOf(player: OfflinePlayer, keys: StateKeys): Int = player.profile.read(keys.epoch)

    fun timeOf(player: OfflinePlayer, keys: StateKeys): Int = player.profile.read(keys.time)

    fun mark(player: OfflinePlayer, keys: StateKeys, time: Int, epoch: Int) {
        player.profile.write(keys.flag, true)
        player.profile.write(keys.time, time)
        player.profile.write(keys.epoch, epoch)
    }

    fun clear(player: OfflinePlayer, keys: StateKeys) {
        player.profile.write(keys.flag, false)
    }
}
