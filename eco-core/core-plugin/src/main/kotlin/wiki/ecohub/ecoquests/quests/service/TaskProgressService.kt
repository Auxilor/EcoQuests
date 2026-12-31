package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.api.event.PlayerTaskCompleteEvent
import wiki.ecohub.ecoquests.api.event.PlayerTaskExpGainEvent
import wiki.ecohub.ecoquests.core.event.EventDispatcher
import wiki.ecohub.ecoquests.global.service.GlobalContributions
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher

/** Players' XP in the tasks of the quests they have started. */
class TaskProgressService(
    private val store: TaskProgressStore,
    private val progress: ProgressService,
    private val events: EventDispatcher,
    private val requirements: TaskRequirements,
    private val completion: QuestCompletion,
    private val contributions: GlobalContributions
) {
    fun isCompleted(player: OfflinePlayer, task: QuestTask): Boolean = progress.isTaskCompleted(player, task)

    /**
     * [player]'s XP in [task]; 0 when they have not started its quest. In a global quest, the XP every
     * player has earned.
     */
    fun experience(player: OfflinePlayer, task: QuestTask): Double = when {
        task.quest.isGlobal -> {
            val tasks = progress.global.tasks
            tasks.experience(task).coerceAtMost(tasks.required(task) ?: 0.0)
        }

        progress.hasStarted(player, task.quest) && !progress.taskEpochs.isStale(player, task) -> {
            store.xpOf(player, task.keys)
        }

        else -> {
            0.0
        }
    }

    /** The XP [player] needs in [task]. */
    fun required(player: Player, task: QuestTask): Double = requirements.required(player, task)

    /**
     * Fires [PlayerTaskExpGainEvent], then gives the amount listeners leave, unless one cancels it.
     * Does nothing when [player] has not started the quest of [task].
     */
    fun gainExperience(player: Player, task: QuestTask, amount: Double) {
        if (!progress.hasStarted(player, task.quest)) {
            return
        }

        val event = PlayerTaskExpGainEvent(player, task.template, task.quest, amount)

        if (events.dispatch(event)) {
            giveExperience(player, task, event.amount)
        }
    }

    /**
     * Gives [amount] XP with no event, completing [task] once it reaches its requirement. Does nothing
     * when [player] has not started its quest. In a global quest, the XP goes to the shared progress.
     */
    fun giveExperience(player: Player, task: QuestTask, amount: Double) {
        if (task.quest.isGlobal) {
            contributions.contribute(player, task, amount)
            return
        }

        if (!progress.hasStarted(player, task.quest) || isCompleted(player, task)) {
            return
        }

        val required = required(player, task)
        val newXp = experience(player, task) + amount
        store.setXp(player, task.keys, newXp.coerceAtMost(required))
        progress.taskEpochs.markCurrent(player, task)

        if (newXp >= required) {
            store.markCompleted(player, task.keys)
            task.template.onComplete?.trigger(player.toDispatcher())
            events.dispatch(PlayerTaskCompleteEvent(player, task.template, task.quest))
            completion.check(player, task.quest)
        }
    }
}
