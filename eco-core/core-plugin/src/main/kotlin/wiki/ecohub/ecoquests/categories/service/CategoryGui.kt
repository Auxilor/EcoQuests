package wiki.ecohub.ecoquests.categories.service

import wiki.ecohub.ecoquests.api.category.CategoryGuiPosition
import org.bukkit.inventory.ItemStack

/** A category's icon in the categories menu. */
class CategoryGui(
    val showsInGui: Boolean,
    val position: CategoryGuiPosition?,
    val item: ItemStack,
    val lore: List<String>
)
