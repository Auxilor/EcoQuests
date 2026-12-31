package wiki.ecohub.ecoquests.effectssystem.conditions

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class ConditionHasCompletedTask(
    private val quests: QuestService,
    private val rotation: TaskRotationService,
    private val taskProgress: TaskProgressService
) : Condition<NoCompileData>("has_completed_task") {
    override val description = "Passes when the player has completed the specified task within the specified quest."

    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "quest",
            message = "You must specify the quest ID!",
            description = "The ID of the quest that contains the task.",
            type = ArgType.STRING,
            example = "mining_master"
        )
        require(
            name = "task",
            message = "You must specify the task ID!",
            description = "The ID of the task that must be completed.",
            type = ArgType.STRING,
            example = "chop_10_logs"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        val task = quests.getQuest(config.getString("quest"))?.let { rotation.taskOf(it, config.getString("task")) }

        return task != null && taskProgress.isCompleted(player, task)
    }
}
