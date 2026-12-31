package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.api.event.PlayerCategoryCompleteEvent
import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.core.event.EventDispatcher
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher

/** Players' progress through the quests of each category. */
class CategoryProgressService(
    private val quests: QuestService,
    private val progress: ProgressService,
    private val events: EventDispatcher
) {
    fun questsIn(category: QuestCategory): List<Quest> = quests.getQuests().filter { it.category?.id == category.id }

    /** If [category] has quests and [player] has completed them all. */
    fun isCompleted(player: OfflinePlayer, category: QuestCategory): Boolean {
        val inCategory = questsIn(category)
        return inCategory.isNotEmpty() && inCategory.all { progress.hasCompleted(player, it) }
    }

    fun completedCount(player: OfflinePlayer, category: QuestCategory): Int =
        questsIn(category).count { progress.hasCompleted(player, it) }

    fun remainingCount(player: OfflinePlayer, category: QuestCategory): Int =
        questsIn(category).count { !progress.hasCompleted(player, it) }

    /** Completes the category of [quest], if it has one, once [player] completes the quest. */
    fun onQuestCompleted(player: Player, quest: Quest) {
        quest.category?.let { checkAndComplete(player, it) }
    }

    /** Runs [category]'s effects and fires [PlayerCategoryCompleteEvent] once [player] completes it. */
    fun checkAndComplete(player: Player, category: QuestCategory) {
        if (isCompleted(player, category)) {
            category.effects?.trigger(player.toDispatcher())
            events.dispatch(PlayerCategoryCompleteEvent(player, category))
        }
    }
}
