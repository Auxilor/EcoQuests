package com.willfp.ecoquests.categories

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.gui.SlotLocation
import com.willfp.eco.core.gui.onLeftClick
import com.willfp.eco.core.gui.slot
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.builder.modify
import com.willfp.eco.core.placeholder.PlayerPlaceholder
import com.willfp.eco.core.placeholder.PlayerlessPlaceholder
import com.willfp.eco.core.registry.KRegistrable
import com.willfp.eco.util.formatEco
import com.willfp.eco.util.toNiceString
import com.willfp.ecoquests.api.event.PlayerCategoryCompleteEvent
import com.willfp.ecoquests.gui.QuestsGUI
import com.willfp.ecoquests.quests.Quest
import com.willfp.ecoquests.quests.Quests
import com.willfp.ecoquests.util.getItemOrDefault
import com.willfp.libreforge.ViolationContext
import com.willfp.libreforge.effects.Effects
import com.willfp.libreforge.effects.executors.impl.NormalExecutorFactory
import com.willfp.libreforge.toDispatcher
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

class Category(
    private val plugin: EcoPlugin,
    override val id: String,
    val config: Config
) : KRegistrable {
    val name = config.getFormattedString("name")

    val showsInGui = config.getBoolOrNull("gui.enabled") != false

    val position: SlotLocation? = config.getSubsectionOrNull("gui.position")?.let {
        SlotLocation(row = it.getInt("row"), column = it.getInt("column"))
    }

    private val guiItem = Items.lookup(config.getStringOrNull("gui.item") ?: "book").item

    private val startedGuiItem = config.getItemOrDefault(path = "gui.started-item", default = guiItem)

    private val completedGuiItem = config.getItemOrDefault(path = "gui.completed-item", default = guiItem)

    private fun guiItemFor(player: Player, quests: List<Quest>) = when {
        quests.areCompletedBy(player) -> completedGuiItem
        quests.any { it.hasStarted(player) } -> startedGuiItem
        else -> guiItem
    }

    val slot = slot({ player, _ ->
        val quests = quests()

        guiItemFor(player, quests).clone().modify {
            val lines = addPlaceholdersInto(
                quests,
                listOf(plugin.configYml.getString("categories-gui.category-icon.name")) +
                    config.getStrings("gui.lore") +
                    plugin.configYml.getStrings("categories-gui.category-icon.lore"),
                player
            )

            setDisplayName(lines.first())
            addLoreLines(lines.drop(1))
        }
    }) {
        onLeftClick { player, _, _, _ ->
            QuestsGUI.open(player, this@Category)
        }
    }

    private val effects = Effects.compileChain(
        config.getSubsections("effects"),
        NormalExecutorFactory.create(),
        ViolationContext(plugin, "category $id effects")
    )

    init {
        PlayerlessPlaceholder(plugin, "category_${id}_name") {
            name
        }.register()

        PlayerPlaceholder(plugin, "category_${id}_complete") { player ->
            isCompleted(player).toNiceString()
        }.register()

        PlayerPlaceholder(plugin, "category_${id}_quests_completed") { player ->
            getCompletedCount(player).toNiceString()
        }.register()

        PlayerPlaceholder(plugin, "category_${id}_quests_remaining") { player ->
            getRemainingCount(player).toNiceString()
        }.register()
    }

    private fun quests() = Quests.values().filter { it.category == this }

    private fun List<Quest>.areCompletedBy(player: OfflinePlayer): Boolean =
        isNotEmpty() && all { it.hasCompleted(player) }

    private fun addPlaceholdersInto(quests: List<Quest>, lines: List<String>, player: Player): List<String> {
        val completed = quests.count { it.hasCompleted(player) }.toNiceString()
        val active = quests.count { it.hasActive(player) }.toNiceString()

        return lines.map { line ->
            line.replace(oldValue = "%category%", newValue = name)
                .replace(oldValue = "%quests_completed%", newValue = completed)
                .replace(oldValue = "%quests_active%", newValue = active)
                .replace(oldValue = "%quests_total%", newValue = quests.size.toNiceString())
                .formatEco(player, formatPlaceholders = true)
        }
    }

    fun isCompleted(player: OfflinePlayer): Boolean =
        quests().areCompletedBy(player)

    fun getCompletedCount(player: OfflinePlayer): Int =
        quests().count { it.hasCompleted(player) }

    fun getRemainingCount(player: OfflinePlayer): Int =
        quests().count { !it.hasCompleted(player) }

    fun checkAndComplete(player: Player) {
        if (isCompleted(player)) {
            effects?.trigger(player.toDispatcher())
            Bukkit.getPluginManager().callEvent(PlayerCategoryCompleteEvent(player, this))
        }
    }

    override fun onRegister() {}
    override fun onRemove() {}
}
