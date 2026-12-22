package wiki.ecohub.ecoquests.api.event

import wiki.ecohub.ecoquests.api.quest.Quest
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a player's progress in a quest is cleared, by cancelling it or by a reset. Asynchronous
 * when fired off a server thread, as Bukkit requires.
 */
class PlayerQuestResetEvent(
    /** The player whose progress was cleared. */
    val player: OfflinePlayer,
    override val quest: Quest,
    /** Whether the event is fired off a server thread. */
    isAsync: Boolean
) : Event(isAsync), QuestEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list shared by every instance of this event. */
    companion object {
        /** The handler list, exposed statically as Bukkit requires. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
