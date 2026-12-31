package wiki.ecohub.ecoquests.quests.integration

import org.bukkit.entity.Player
import wiki.ecohub.core.platform.highestNumericalPermission
import wiki.ecohub.core.plugin.EcoPlugin

/** The config.yml values the quests slice reads. */
class QuestSettings(private val plugin: EcoPlugin) {
    /** `scan-interval`: ticks between checks for quests to auto-start, at least 1. */
    val scanInterval: Long
        get() = plugin.configYml.getInt("scan-interval").toLong().coerceAtLeast(1)

    /** `gui.click-to-start`: if clicking a quest's icon starts it. */
    val clickToStart: Boolean
        get() = plugin.configYml.getBool("gui.click-to-start")

    /** `categories-gui.enabled`: if `/quests` opens the categories menu first. */
    val categoriesGuiEnabled: Boolean
        get() = plugin.configYml.getBool("categories-gui.enabled")

    /** [player]'s `max-active-quests`, raised by `ecoquests.quests.max.<number>`; -1 means no limit. */
    fun maxActiveQuests(player: Player): Int = player.highestNumericalPermission(
        PERMISSION_PREFIX,
        plugin.configYml.getInt("max-active-quests").toDouble()
    ).toInt()

    private companion object {
        const val PERMISSION_PREFIX = "ecoquests.quests.max"
    }
}
