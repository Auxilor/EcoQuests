package wiki.ecohub.ecoquests.categories.service

import wiki.ecohub.ecoquests.api.category.CategoryGuiPosition
import wiki.ecohub.ecoquests.api.category.QuestCategory as QuestCategoryApi
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.rules.chain.Chain
import java.util.Objects

/** One loaded category config. */
class QuestCategory(
    override val id: String,
    override val name: String,
    val gui: CategoryGui,
    /** Runs when a player completes every quest in the category. */
    val effects: Chain?
) : QuestCategoryApi, KRegistrable {
    override val showsInGui: Boolean
        get() = gui.showsInGui

    override val guiLore: List<String>
        get() = gui.lore

    override val guiPosition: CategoryGuiPosition?
        get() = gui.position

    override fun equals(other: Any?): Boolean = other is QuestCategory && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)
}
