package com.willfp.ecoquests.api.event

import com.willfp.ecoquests.api.quest.Quest
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player is cancelling an active quest. Cancel it to keep their progress. */
class PlayerQuestCancelEvent(
    who: Player,
    override val quest: Quest
) : PlayerEvent(who), QuestEvent, Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
