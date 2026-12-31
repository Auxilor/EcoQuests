package wiki.ecohub.ecoquests.api.event

import wiki.ecohub.ecoquests.api.category.QuestCategory
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player completed every quest in a category, after its effects ran. */
class PlayerCategoryCompleteEvent(
    who: Player,
    /** The category that was completed. */
    val category: QuestCategory
) : PlayerEvent(who), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list shared by every instance of this event. */
    companion object {
        /** The handler list, exposed statically as Bukkit requires. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
