package wiki.ecohub.ecoquests.api.event

import wiki.ecohub.ecoquests.api.quest.Quest
import wiki.ecohub.ecoquests.api.task.Task
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player reached the XP a task in a quest needs. */
class PlayerTaskCompleteEvent(
    who: Player,
    override val task: Task,
    override val quest: Quest
) : PlayerEvent(who), TaskEvent, QuestEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list shared by every instance of this event. */
    companion object {
        /** The handler list, exposed statically as Bukkit requires. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
