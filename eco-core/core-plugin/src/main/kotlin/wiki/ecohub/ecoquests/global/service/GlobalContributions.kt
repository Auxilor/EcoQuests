package wiki.ecohub.ecoquests.global.service

import wiki.ecohub.ecoquests.api.event.PlayerTaskCompleteEvent
import wiki.ecohub.ecoquests.core.event.EventDispatcher
import wiki.ecohub.ecoquests.global.model.isReached
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Players' XP going into the tasks of global quests, and completing those tasks. */
class GlobalContributions(
    private val progress: ProgressService,
    private val rotation: TaskRotationService,
    private val events: EventDispatcher
) {
    private val global = progress.global
    private val lastContributors = ConcurrentHashMap<String, UUID>()

    /**
     * Adds [amount] from [player] to the shared progress of [task]. XP over the goal isn't credited to
     * them, and neither is XP for a task that a reset has replaced since it was earned.
     */
    fun contribute(player: Player, task: QuestTask, amount: Double) {
        val canProgress = amount > 0 && task in rotation.tasksOf(task.quest) && progress.isActive(player, task.quest)
        val goal = if (canProgress) global.tasks.required(task) else null

        if (goal == null || isReached(xp = global.tasks.experience(task), required = goal)) {
            return
        }

        val credited = global.tasks.credit(player, task, amount, goal)

        if (credited.added > 0) {
            lastContributors[task.id] = player.uniqueId
            global.record(player, task.quest, credited.added)

            if (isReached(xp = credited.total, required = goal)) {
                complete(player, task)
                global.finishIfComplete(task.quest)
            }
        }
    }

    /** The last player who added XP to [task] on this server since it started. */
    fun lastContributor(task: QuestTask): UUID? = lastContributors[task.id]

    /** Completes [task] for everyone, running its effects for [player]. */
    fun complete(player: Player, task: QuestTask) {
        global.tasks.markCompleted(task)
        task.template.onComplete?.trigger(global.tasks.contribution(player, task).createTrigger(player))
        events.dispatch(PlayerTaskCompleteEvent(player, task.template, task.quest))
    }
}
