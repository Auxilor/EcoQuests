package wiki.ecohub.ecoquests.quests.integration

import wiki.ecohub.ecoquests.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoquests.core.text.formatDuration
import wiki.ecohub.ecoquests.global.model.Contribution
import wiki.ecohub.ecoquests.quests.model.taskAmountOf
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.ecoquests.quests.service.ResetService
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.ecoquests.quests.ui.QuestText
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecoquests_quest_<id>_*%`, and `%ecoquests_<quest>_task_<task>_*%` for each task a quest can pick. */
class QuestPlaceholders(
    private val quests: QuestService,
    private val progress: ProgressService,
    private val taskProgress: TaskProgressService,
    private val rotation: TaskRotationService,
    private val resets: ResetService,
    private val text: QuestText
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = quests.getQuests().flatMap { quest ->
        basicPlaceholders(plugin, quest) +
            globalPlaceholders(plugin, quest) +
            indexPlaceholders(plugin, quest) +
            poolPlaceholders(plugin, quest)
    }

    private fun basicPlaceholders(plugin: EcoPlugin, quest: Quest): List<Placeholder> {
        val prefix = "quest_${quest.id}"

        return listOf(
            PlayerlessPlaceholder(plugin, "${prefix}_name") { quest.name },
            PlayerPlaceholder(plugin, "${prefix}_description") { text.description(it, quest).joinToString(" ") },
            PlayerlessPlaceholder(plugin, "${prefix}_tasks") { rotation.tasksOf(quest).size.toNiceString() },
            PlayerPlaceholder(plugin, "${prefix}_started") { progress.hasStarted(it, quest).toNiceString() },
            PlayerPlaceholder(plugin, "${prefix}_completed") { progress.hasCompleted(it, quest).toNiceString() },
            PlayerPlaceholder(plugin, "${prefix}_tasks_completed") { player ->
                rotation.tasksOf(quest).count { taskProgress.isCompleted(player, it) }.toNiceString()
            },
            PlayerlessPlaceholder(plugin, "${prefix}_time_until_reset") {
                formatDuration(resets.minutesUntilReset(quest))
            },
            PlayerPlaceholder(plugin, "${prefix}_time_since_start") { player ->
                if (progress.hasStarted(player, quest)) {
                    formatDuration(progress.minutesSince(player, quest, quest.keys.started))
                } else {
                    ""
                }
            },
            PlayerPlaceholder(plugin, "${prefix}_time_since_completed") { player ->
                if (progress.hasCompleted(player, quest)) {
                    formatDuration(progress.minutesSince(player, quest, quest.keys.completed))
                } else {
                    ""
                }
            },
            PlayerPlaceholder(plugin, "${prefix}_time_since") { text.timeSince(it, quest) }
        )
    }

    private fun globalPlaceholders(plugin: EcoPlugin, quest: Quest): List<Placeholder> {
        val prefix = "quest_${quest.id}"

        fun placeholder(suffix: String, value: (Contribution) -> String) =
            PlayerPlaceholder(plugin, "${prefix}_$suffix") { value(progress.global.contribution(it, quest)) }

        return listOf(
            placeholder("contributed") { (it.xp > 0).toNiceString() },
            placeholder("contribution") { it.xp.toNiceString() },
            placeholder("contribution_percent") { it.percent.toNiceString() }
        ).takeIf { quest.isGlobal }.orEmpty()
    }

    private fun indexPlaceholders(plugin: EcoPlugin, quest: Quest): List<Placeholder> {
        val taskAmount = taskAmountOf(configured = quest.taskAmount, poolSize = quest.rules.pool.size)

        return (1..rotation.tasksOf(quest).size.coerceAtLeast(taskAmount)).flatMap { index ->
            taskPlaceholders(plugin, quest, "quest_${quest.id}_task_$index") {
                rotation.tasksOf(quest).getOrNull(index - 1)
            } +
                PlayerPlaceholder(plugin, "quest_${quest.id}_task_${index}_completed_description") { player ->
                    rotation.tasksOf(quest).getOrNull(index - 1)?.let { text.completedDescription(player, it) }
                }
        }
    }

    private fun poolPlaceholders(plugin: EcoPlugin, quest: Quest): List<Placeholder> =
        quest.tasks.pool
            .asSequence()
            .map { it.taskId }
            .distinct()
            .toList()
            .flatMap { taskId ->
                taskPlaceholders(plugin, quest, "${quest.id}_task_$taskId") {
                    rotation.taskOf(quest, taskId) ?: rotation.poolOf(quest).firstOrNull { it.template.id == taskId }
                }
            }

    private fun taskPlaceholders(
        plugin: EcoPlugin,
        quest: Quest,
        prefix: String,
        taskOf: () -> QuestTask?
    ): List<Placeholder> {
        val placeholders = listOf(
            taskPlaceholder(plugin, "${prefix}_required_xp", taskOf) { player, task ->
                taskProgress.required(player, task).toNiceString()
            },
            taskPlaceholder(plugin, "${prefix}_xp", taskOf) { player, task ->
                taskProgress.experience(player, task).toNiceString()
            },
            taskPlaceholder(plugin, "${prefix}_description", taskOf) { player, task ->
                text.taskDescription(player, task)
            },
            taskPlaceholder(plugin, "${prefix}_completed", taskOf) { player, task ->
                taskProgress.isCompleted(player, task).toNiceString()
            }
        )

        val tasks = progress.global.tasks
        val contributions = listOf(
            taskPlaceholder(plugin, "${prefix}_contribution", taskOf) { player, task ->
                tasks.contribution(player, task).xp.toNiceString()
            },
            taskPlaceholder(plugin, "${prefix}_contribution_percent", taskOf) { player, task ->
                tasks.contribution(player, task).percent.toNiceString()
            }
        )

        return if (quest.isGlobal) placeholders + contributions else placeholders
    }

    private fun taskPlaceholder(
        plugin: EcoPlugin,
        identifier: String,
        taskOf: () -> QuestTask?,
        value: (Player, QuestTask) -> String
    ): Placeholder = PlayerPlaceholder(plugin, identifier) { player -> taskOf()?.let { value(player, it) } }
}
