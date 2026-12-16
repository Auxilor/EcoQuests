package com.willfp.ecoquests.util

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.items.Items
import org.bukkit.inventory.ItemStack

internal fun Config.getItemOrDefault(path: String, default: ItemStack): ItemStack =
    getStringOrNull(path)?.let { Items.lookup(it).item } ?: default
