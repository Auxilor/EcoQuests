package wiki.ecohub.ecoquests.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectGiveTaskXp(
    private val quests: QuestService,
    private val rotation: TaskRotationService,
    private val taskProgress: TaskProgressService
) : Effect<NoCompileData>("give_task_xp") {
    override val description = "Directly gives the player experience towards a task, without firing the " +
        "task xp gain event."

    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "task",
            message = "You must specify the task ID!",
            description = "The ID of the task to give experience towards.",
            type = ArgType.STRING,
            example = "chop_10_logs"
        )
        require(
            name = "quest",
            message = "You must specify the quest ID!",
            description = "The ID of the quest that contains the task.",
            type = ArgType.STRING,
            example = "mining_master"
        )
        require(
            name = "xp",
            message = "You must specify the amount of xp to give!",
            description = "The amount of task experience to give.",
            type = ArgType.EXPRESSION,
            example = "10 + %level% * 5"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val task = quests.getQuest(config.getString("quest"))?.let { rotation.taskOf(it, config.getString("task")) }

        if (player == null || task == null) {
            return false
        }

        taskProgress.giveExperience(player, task, config.getDoubleFromExpression("xp", data))

        return true
    }
}
