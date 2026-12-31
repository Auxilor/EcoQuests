package wiki.ecohub.ecoquests.api.progress

import wiki.ecohub.ecoquests.api.quest.Quest
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' start and completion of quests. A quest that is no longer loaded reads as not started. */
interface QuestProgressManager {
    /** If [player] started [quest] since its last reset, completed or not. */
    fun hasStarted(player: OfflinePlayer, quest: Quest): Boolean

    /** If [player] completed [quest] since its last reset. */
    fun hasCompleted(player: OfflinePlayer, quest: Quest): Boolean

    /** Started and not yet completed. */
    fun isActive(player: OfflinePlayer, quest: Quest): Boolean

    /**
     * Get the quests a player has started and not completed.
     *
     * @param player The player.
     * @return The quests.
     */
    fun getActiveQuests(player: OfflinePlayer): List<Quest>

    /**
     * Get the quests a player has completed since their last reset.
     *
     * @param player The player.
     * @return The quests.
     */
    fun getCompletedQuests(player: OfflinePlayer): List<Quest>

    /**
     * If [player] can start [quest] from the quests menu: not started or completed, under their
     * active quest limit, and with its start conditions met.
     */
    fun canStart(player: Player, quest: Quest): Boolean

    /**
     * Starts [quest] as `/ecoquests start` does, without checking the limit or start conditions.
     * Fires the start event.
     *
     * @return False when [player] already started or completed it.
     */
    fun start(player: Player, quest: Quest): Boolean

    /**
     * Cancels an active quest as `/quests cancel` does. Fires the cancel event, then the reset event.
     *
     * @return False when the quest is not active or the cancel event was cancelled.
     */
    fun cancel(player: Player, quest: Quest): Boolean

    /** Clears [player]'s progress in [quest] as `/ecoquests resetplayer` does. Fires the reset event. */
    fun reset(player: OfflinePlayer, quest: Quest)
}
