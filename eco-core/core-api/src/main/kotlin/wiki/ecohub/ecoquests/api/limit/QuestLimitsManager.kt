package wiki.ecohub.ecoquests.api.limit

import org.bukkit.entity.Player

/** How many quests each player can have active at once. */
interface QuestLimitsManager {
    /** From the highest `ecoquests.quests.max.<amount>` permission, else `max-active-quests`; -1 for no limit. */
    fun getMaxActiveQuests(player: Player): Int

    /** If [player] has as many active quests as their limit allows. */
    fun hasReachedMax(player: Player): Boolean
}
