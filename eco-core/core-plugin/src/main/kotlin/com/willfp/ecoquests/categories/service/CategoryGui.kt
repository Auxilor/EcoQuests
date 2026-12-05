package com.willfp.ecoquests.categories.service

import com.willfp.ecoquests.api.category.CategoryGuiPosition
import org.bukkit.inventory.ItemStack

/** A category's icon in the categories menu. */
class CategoryGui(
    val showsInGui: Boolean,
    val position: CategoryGuiPosition?,
    val item: ItemStack,
    val lore: List<String>
)
