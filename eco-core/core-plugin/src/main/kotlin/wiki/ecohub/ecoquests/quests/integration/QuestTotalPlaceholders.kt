package wiki.ecohub.ecoquests.quests.integration

import wiki.ecohub.ecoquests.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.QuestService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecoquests_quests_*%` and `%ecoquests_recent_quest_name%`: totals across every quest. */
class QuestTotalPlaceholders(
    private val quests: QuestService,
    private val progress: ProgressService
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        PlayerlessPlaceholder(plugin, "quests_amount") { quests.getQuests().size.toString() },
        PlayerPlaceholder(plugin, "quests_completed") { player -> completedCount(player).toString() },
        PlayerPlaceholder(plugin, "quests_percent_completed") { player ->
            val completed = completedCount(player)
            val total = quests.getQuests().size
            (if (total == 0) 0.0 else completed.toDouble() / total.toDouble() * PERCENT).toNiceString()
        },
        PlayerPlaceholder(plugin, "quests_active") { progress.activeQuests(it).size.toString() },
        PlayerPlaceholder(plugin, "quests_not_resettable_quests_completed") { player ->
            quests.getQuests().count { !it.isResettable && progress.hasCompleted(player, it) }.toString()
        },
        PlayerPlaceholder(plugin, "quests_resettable_quests_completed") { player ->
            quests.getQuests().count { it.isResettable && progress.hasCompleted(player, it) }.toString()
        },
        PlayerPlaceholder(plugin, "recent_quest_name") { player ->
            progress.activeQuests(player).minByOrNull { progress.minutesSince(player, it, it.keys.started) }?.name
                ?: plugin.langYml.getString("no-recent-quest")
        }
    )

    private fun completedCount(player: Player): Int = quests.getQuests().count { progress.hasCompleted(player, it) }

    private companion object {
        const val PERCENT = 100.0
    }
}
