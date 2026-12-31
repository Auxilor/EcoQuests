package wiki.ecohub.ecoquests.quests.service

import org.bukkit.entity.Player

/** Which quests each player sees in the quest menus. */
class VisibilityService(
    private val quests: QuestService,
    private val progress: ProgressService,
    private val start: StartService
) {
    /**
     * Quests with `gui.enabled` that [player] has active, may start (`gui.always`, unless locked by
     * `gui.hide-locked`), or has completed with `gui.show-completed`.
     */
    fun shownQuests(player: Player): List<Quest> = quests.getQuests().filter { it.gui.isEnabled && isShown(player, it) }

    /** Quests with `gui.enabled` that [player] has completed. */
    fun shownCompletedQuests(player: Player): List<Quest> =
        quests.getQuests().filter { it.gui.isEnabled && progress.hasCompleted(player, it) }

    private fun isShown(player: Player, quest: Quest): Boolean {
        val completed = progress.hasCompleted(player, quest)

        return progress.isActive(player, quest) ||
            quest.gui.isAlways && !completed && start.isUnlockedFor(player, quest) ||
            quest.gui.showsCompleted && completed
    }
}
