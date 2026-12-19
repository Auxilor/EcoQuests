package wiki.ecohub.ecoquests.core.api

import wiki.ecohub.ecoquests.api.progress.TaskProgressManager
import wiki.ecohub.ecoquests.api.quest.Quest
import wiki.ecohub.ecoquests.api.task.Task
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** [TaskProgressManager] over the tasks each loaded quest uses now. */
class TaskProgressAdapter(
    private val quests: QuestService,
    private val rotation: TaskRotationService,
    private val taskProgress: TaskProgressService
) : TaskProgressManager {
    override fun getActiveTasks(quest: Quest): List<Task> =
        quests.loaded(quest)?.let { loaded -> rotation.tasksOf(loaded).map { it.template } }.orEmpty()

    override fun getXp(player: OfflinePlayer, quest: Quest, task: Task): Double =
        taskOf(quest, task)?.let { taskProgress.experience(player, it) } ?: 0.0

    override fun getRequiredXp(player: Player, quest: Quest, task: Task): Double =
        taskOf(quest, task)?.let { taskProgress.required(player, it) } ?: 0.0

    override fun hasCompleted(player: OfflinePlayer, quest: Quest, task: Task): Boolean =
        taskOf(quest, task)?.let { taskProgress.isCompleted(player, it) } == true

    override fun giveXp(player: Player, quest: Quest, task: Task, xp: Double): Boolean {
        val questTask = taskOf(quest, task)

        questTask?.let { taskProgress.gainExperience(player, it, xp) }

        return questTask != null
    }

    private fun taskOf(quest: Quest, task: Task): QuestTask? =
        quests.loaded(quest)?.let { rotation.taskOf(it, task.id) }
}
