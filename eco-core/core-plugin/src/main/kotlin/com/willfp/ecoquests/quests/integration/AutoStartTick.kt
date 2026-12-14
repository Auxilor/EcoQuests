package com.willfp.ecoquests.quests.integration

import com.willfp.ecoquests.core.lifecycle.Tickable
import com.willfp.ecoquests.quests.service.StartService
import org.bukkit.Bukkit
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned

/** Starts each online player's `auto-start` quests every `scan-interval` ticks. */
class AutoStartTick(
    private val plugin: EcoPlugin,
    private val start: StartService,
    private val settings: QuestSettings
) : Tickable {
    override val tickInterval: Long
        get() = settings.scanInterval

    override fun tick() {
        for (player in Bukkit.getOnlinePlayers()) {
            player.runOwned(plugin) {
                if (player.isOnline) {
                    start.autoStart(player)
                }
            }
        }
    }
}
