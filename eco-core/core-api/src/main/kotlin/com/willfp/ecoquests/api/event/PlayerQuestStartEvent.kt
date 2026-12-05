package com.willfp.ecoquests.api.event

import com.willfp.ecoquests.api.quest.Quest
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player started a quest. */
class PlayerQuestStartEvent(
    who: Player,
    override val quest: Quest
) : PlayerEvent(who), QuestEvent {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
