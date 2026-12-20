package wiki.ecohub.ecoquests.categories.service

import wiki.ecohub.ecoquests.api.category.CategoryGuiPosition
import org.bukkit.inventory.ItemStack

/** A category's icon in the categories menu. */
class CategoryGui(
    val showsInGui: Boolean,
    val position: CategoryGuiPosition?,
    val item: ItemStack,
    val lore: List<String>,
    /** Shown once the player has started any quest in the category. */
    val startedItem: ItemStack = item,
    /** Shown once the player has completed every quest in the category. */
    val completedItem: ItemStack = item
)
