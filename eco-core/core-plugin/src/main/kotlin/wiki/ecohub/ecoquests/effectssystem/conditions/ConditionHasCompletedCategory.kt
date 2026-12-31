package wiki.ecohub.ecoquests.effectssystem.conditions

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoquests.categories.service.CategoryService
import wiki.ecohub.ecoquests.quests.service.CategoryProgressService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class ConditionHasCompletedCategory(
    private val questCategories: CategoryService,
    private val progress: CategoryProgressService
) : Condition<NoCompileData>("has_completed_category") {
    override val description = "Passes when the player has completed all quests in the specified category."

    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "category",
            message = "You must specify the category ID!",
            description = "The ID of the category to check.",
            type = ArgType.STRING,
            example = "woodcutting"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return questCategories
            .getCategory(config.getString("category"))
            ?.let { progress.isCompleted(player, it) } == true
    }
}
