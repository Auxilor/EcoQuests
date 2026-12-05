package com.willfp.ecoquests.api.event

import com.willfp.ecoquests.api.category.QuestCategory
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player completed every quest in a category, after its effects ran. */
class PlayerCategoryCompleteEvent(
    who: Player,
    val category: QuestCategory
) : PlayerEvent(who), Cancellable {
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
