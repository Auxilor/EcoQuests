package wiki.ecohub.ecoquests.api.event

import wiki.ecohub.ecoquests.api.quest.Quest
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player completed every task in a quest, after its rewards ran. */
class PlayerQuestCompleteEvent(
    who: Player,
    override val quest: Quest
) : PlayerEvent(who), QuestEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list shared by every instance of this event. */
    companion object {
        /** The handler list, exposed statically as Bukkit requires. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
