package com.willfp.ecoquests.categories.integration

import com.willfp.ecoquests.api.category.CategoryGuiPosition
import com.willfp.ecoquests.categories.service.CategoryGui
import com.willfp.ecoquests.categories.service.QuestCategory
import com.willfp.ecoquests.core.error.LoadContext
import com.willfp.ecoquests.core.registry.ConfigLoader
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.effect.Effects

class CategoryLoader : ConfigLoader<QuestCategory> {
    override fun load(id: String, config: Config, context: LoadContext): QuestCategory = QuestCategory(
        id = id,
        name = config.getFormattedString("name"),
        gui = CategoryGui(
            showsInGui = config.getBoolOrNull("gui.enabled") != false,
            position = config.getSubsectionOrNull("gui.position")?.let {
                CategoryGuiPosition(row = it.getInt("row"), column = it.getInt("column"))
            },
            item = Items.lookup(config.getStringOrNull("gui.item") ?: "book").getItem(),
            lore = config.getStrings("gui.lore")
        ),
        effects = Effects.compileChain(
            config.getSubsections("effects"),
            NormalExecutorFactory.create(),
            context.violationContext.with("effects")
        )
    )
}
