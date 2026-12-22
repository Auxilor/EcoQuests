package wiki.ecohub.ecoquests.categories.integration

import wiki.ecohub.ecoquests.api.category.CategoryGuiPosition
import wiki.ecohub.ecoquests.categories.service.CategoryGui
import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.core.error.LoadContext
import wiki.ecohub.ecoquests.core.registry.ConfigLoader
import wiki.ecohub.config.Config
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.effect.Effects

class CategoryLoader : ConfigLoader<QuestCategory> {
    override fun load(id: String, config: Config, context: LoadContext): QuestCategory {
        val item = Items.lookup(config.getStringOrNull("gui.item") ?: "book").getItem()

        return QuestCategory(
            id = id,
            name = config.getFormattedString("name"),
            gui = CategoryGui(
                showsInGui = config.getBoolOrNull("gui.enabled") != false,
                position = config.getSubsectionOrNull("gui.position")?.let {
                    CategoryGuiPosition(row = it.getInt("row"), column = it.getInt("column"))
                },
                item = item,
                lore = config.getStrings("gui.lore"),
                startedItem = config.itemOr("gui.started-item", item),
                completedItem = config.itemOr("gui.completed-item", item)
            ),
            effects = Effects.compileChain(
                config.getSubsections("effects"),
                NormalExecutorFactory.create(),
                context.violationContext.with("effects")
            )
        )
    }

    private fun Config.itemOr(path: String, default: ItemStack): ItemStack =
        getStringOrNull(path)?.let { Items.lookup(it).getItem() } ?: default
}
