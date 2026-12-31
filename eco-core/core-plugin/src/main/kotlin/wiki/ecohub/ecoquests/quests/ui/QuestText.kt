package wiki.ecohub.ecoquests.quests.ui

import wiki.ecohub.ecoquests.core.persistence.StateKeys
import wiki.ecohub.ecoquests.core.text.formatDuration
import wiki.ecohub.ecoquests.core.text.replaceEach
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.ecoquests.quests.service.ResetService
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.lineWrap

/** Quest and task text with their placeholders filled in for one player. */
class QuestText(
    private val plugin: EcoPlugin,
    private val progress: ProgressService,
    private val taskProgress: TaskProgressService,
    private val rotation: TaskRotationService,
    private val resets: ResetService
) {
    /** The task's `description`, with `%xp%`, `%required-xp%`, `%contribution%` and
     * `%contribution_percent%`. */
    fun taskDescription(player: Player, task: QuestTask): String {
        val contribution = progress.global.tasks.contribution(player, task)

        return task.template.description
            .replaceEach(
                "%xp%" to taskProgress.experience(player, task).toNiceString(),
                "%required-xp%" to taskProgress.required(player, task).toNiceString(),
                "%contribution%" to contribution.xp.toNiceString(),
                "%contribution_percent%" to contribution.percent.toNiceString()
            )
            .formatEco(player)
    }

    /** [taskDescription] in `tasks.completed` or `tasks.not-completed`. */
    fun completedDescription(player: Player, task: QuestTask): String {
        val path = if (taskProgress.isCompleted(player, task)) "tasks.completed" else "tasks.not-completed"

        return plugin.configYml
            .getString(path)
            .replace(oldValue = "%description%", newValue = taskDescription(player, task))
    }

    fun description(player: Player, quest: Quest): List<String> =
        format(quest.description, player, quest, expandDescription = false)

    /** `time-since.completed`, `time-since.started` or `time-since.never`, by [player]'s progress. */
    fun timeSince(player: Player, quest: Quest): String = when {
        progress.hasCompleted(player, quest) -> since(player, quest, "time-since.completed", quest.keys.completed)
        progress.hasStarted(player, quest) -> since(player, quest, "time-since.started", quest.keys.started)
        else -> plugin.langYml.getString("time-since.never")
    }.formatEco(player)

    /**
     * Fills in [lines]: a line with `%rewards%`, `%tasks%` or `%description%` becomes those lines,
     * indented like it, then `%quest%`, `%category%`, `%time_until_reset%`, `%time_since%`,
     * `%contribution%` and `%contribution_percent%`.
     */
    fun format(lines: List<String>, player: Player, quest: Quest): List<String> =
        format(lines, player, quest, expandDescription = true)

    private fun format(
        lines: List<String>,
        player: Player,
        quest: Quest,
        expandDescription: Boolean
    ): List<String> = lines
        .flatMap { expand(it, player, quest, expandDescription) }
        .map { line ->
            line.replaceEach(
                "%quest%" to quest.name,
                "%category%" to (quest.category?.name ?: plugin.langYml.getString("no-category")),
                "%time_until_reset%" to formatDuration(resets.minutesUntilReset(quest)),
                "%time_since%" to timeSince(player, quest),
                "%contribution%" to progress.global.contribution(player, quest).xp.toNiceString(),
                "%contribution_percent%" to progress.global.contribution(player, quest).percent.toNiceString()
            )
        }
        .formatEco(placeholderContext(player = player))
        .lineWrap(plugin.configYml.getInt("quests.icon.line-wrap"), true)

    private fun expand(line: String, player: Player, quest: Quest, expandDescription: Boolean): List<String> {
        val margin = " ".repeat(line.length - line.trimStart().length)

        return when {
            line.contains("%rewards%") -> quest.rewardMessages
            line.contains("%tasks%") -> rotation.tasksOf(quest).map { completedDescription(player, it) }
            expandDescription && line.contains("%description%") -> description(player, quest)
            else -> return listOf(line)
        }.map { margin + it }
    }

    private fun since(player: Player, quest: Quest, langKey: String, state: StateKeys): String = plugin.langYml
        .getString(langKey)
        .replace(oldValue = "%time%", newValue = formatDuration(progress.minutesSince(player, quest, state)))
}
