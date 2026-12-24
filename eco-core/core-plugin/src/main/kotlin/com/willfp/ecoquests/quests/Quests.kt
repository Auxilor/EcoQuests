package com.willfp.ecoquests.quests

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.registry.Registry
import com.willfp.ecoquests.plugin
import com.willfp.libreforge.loader.LibreforgePlugin
import com.willfp.libreforge.loader.configs.ConfigCategory
import org.bukkit.entity.Player

object Quests : ConfigCategory("quest", "quests") {
    override val supportsSharing = false

    private val registry = Registry<Quest>()

    override fun clear(plugin: LibreforgePlugin) {
        registry.clear()
        MaxActiveQuests.invalidateAll()
    }

    override fun acceptConfig(plugin: LibreforgePlugin, id: String, config: Config) {
        registry.register(Quest(plugin, id, config))
    }

    operator fun get(id: String?) = registry[id ?: ""]

    fun values(): Collection<Quest> = registry.values()

    fun getShownQuests(player: Player): List<Quest> {
        return values()
            .filter { it.showsInGui }
            .filter { quest ->
                quest.hasActive(player) ||
                    quest.alwaysInGUI && !quest.hasCompleted(player) && quest.isUnlockedFor(player) ||
                    quest.showsCompleted && quest.hasCompleted(player)
            }
    }

    fun getActiveQuests(player: Player): List<Quest> {
        return values()
            .filter { it.hasActive(player) }
    }

    fun getCompletedQuests(player: Player): List<Quest> {
        return values()
            .filter { it.hasCompleted(player) }
    }

    fun getMaxActiveQuests(player: Player): Int = MaxActiveQuests.get(player)

    /**
     * The active quests that count towards the player's limit. Global quests don't.
     */
    fun getLimitedQuests(player: Player): List<Quest> {
        return getActiveQuests(player)
            .filter { !it.isGlobal }
    }

    fun hasReachedMaxActiveQuests(player: Player): Boolean {
        val max = getMaxActiveQuests(player)
        return max != -1 && getLimitedQuests(player).size >= max
    }

    fun getShownCompletedQuests(player: Player): List<Quest> {
        return values()
            .filter { it.showsInGui }
            .filter { it.hasCompleted(player) }
    }
}

