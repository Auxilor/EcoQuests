package com.willfp.ecoquests.api.event

import com.willfp.ecoquests.api.quest.Quest
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a player's progress in a quest is cleared, by cancelling it or by a reset. Asynchronous
 * when fired off a server thread, as Bukkit requires.
 */
@Suppress("F010")
class PlayerQuestResetEvent(
    val player: OfflinePlayer,
    override val quest: Quest
) : Event(!Bukkit.isPrimaryThread()), QuestEvent {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
