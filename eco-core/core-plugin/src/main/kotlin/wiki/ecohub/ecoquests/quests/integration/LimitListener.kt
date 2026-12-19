package wiki.ecohub.ecoquests.quests.integration

import wiki.ecohub.ecoquests.quests.service.LimitService
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent

/** Drops a player's cached active quest limit when they leave. */
class LimitListener(private val limits: LimitService) : Listener {
    @EventHandler
    fun handle(event: PlayerQuitEvent) {
        limits.forget(event.player.uniqueId)
    }
}
