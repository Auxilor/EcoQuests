package com.willfp.ecoquests.api.event

import com.willfp.ecoquests.api.quest.Quest
import com.willfp.ecoquests.api.task.Task
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player is about to gain XP towards a task in a quest. Listeners may change [amount] or cancel the gain. */
class PlayerTaskExpGainEvent(
    who: Player,
    override val task: Task,
    override val quest: Quest,
    var amount: Double
) : PlayerEvent(who), TaskEvent, QuestEvent, Cancellable {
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
