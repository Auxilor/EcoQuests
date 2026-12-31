package wiki.ecohub.ecoquests.effectssystem.conditions

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class ConditionHasCompletedQuest(
    private val quests: QuestService,
    private val progress: ProgressService
) : Condition<NoCompileData>("has_completed_quest") {
    override val description = "Passes when the player has completed the specified quest."

    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "quest",
            message = "You must specify the quest ID!",
            description = "The ID of the quest that must be completed.",
            type = ArgType.STRING,
            example = "mining_master"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return quests.getQuest(config.getString("quest"))?.let { progress.hasCompleted(player, it) } == true
    }
}
