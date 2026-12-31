package wiki.ecohub.ecoquests.api.progress

import wiki.ecohub.ecoquests.api.quest.Quest
import wiki.ecohub.ecoquests.api.task.Task
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' XP in the tasks quests use now. A task the quest does not use now reads as no progress. */
interface TaskProgressManager {
    /** The tasks [quest] uses now, picked from its task pool. */
    fun getActiveTasks(quest: Quest): List<Task>

    /** 0 until [player] starts [quest]. */
    fun getXp(player: OfflinePlayer, quest: Quest, task: Task): Double

    /** The XP [task] needs in [quest], from its XP expression for [player]. */
    fun getRequiredXp(player: Player, quest: Quest, task: Task): Double

    /**
     * Get if a player has completed a task in a quest.
     *
     * @param player The player.
     * @param quest The quest.
     * @param task The task.
     * @return If completed.
     */
    fun hasCompleted(player: OfflinePlayer, quest: Quest, task: Task): Boolean

    /**
     * Gives XP as `/ecoquests addexp` does: fires the XP gain event, then the task and quest
     * complete events when they complete. Gives nothing when the player has not started [quest].
     *
     * @return False when [quest] does not use [task] now.
     */
    fun giveXp(player: Player, quest: Quest, task: Task, xp: Double): Boolean
}
