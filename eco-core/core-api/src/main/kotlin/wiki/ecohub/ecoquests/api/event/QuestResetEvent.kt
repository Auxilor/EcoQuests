package wiki.ecohub.ecoquests.api.event

import wiki.ecohub.ecoquests.api.quest.Quest
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a quest resets for every player, on its timer, its schedule or `/ecoquests reset`.
 * Asynchronous when fired off a server thread, as Bukkit requires.
 *
 * @property quest The quest that reset.
 * @param isAsync Whether the event is fired off a server thread.
 */
class QuestResetEvent(
    override val quest: Quest,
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
