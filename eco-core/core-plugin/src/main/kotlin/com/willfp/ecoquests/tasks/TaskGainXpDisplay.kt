package com.willfp.ecoquests.tasks

import com.willfp.eco.core.bossbar.TemporaryBossBar
import com.willfp.eco.core.bossbar.TemporaryBossBars
import com.willfp.eco.core.cache.EcoCache
import com.willfp.eco.core.config.Configs
import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.eco.core.data.profile
import com.willfp.eco.core.placeholder.context.placeholderContext
import com.willfp.eco.core.sound.PlayableSound
import com.willfp.eco.util.formatEco
import com.willfp.eco.util.toComponent
import com.willfp.eco.util.toNiceString
import com.willfp.ecoquests.api.event.PlayerTaskExpGainEvent
import com.willfp.ecoquests.plugin
import net.kyori.adventure.title.Title
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarStyle
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import java.time.Duration
import java.util.UUID

private val gainXpDisplayEnabledKey = PersistentDataKey(
    plugin.createNamespacedKey("gain_xp_display_enabled"),
    PersistentDataKeyType.BOOLEAN,
    true
)

val Player.isTaskGainXpDisplayEnabled: Boolean
    get() = this.profile.read(gainXpDisplayEnabledKey)

fun Player.toggleTaskGainXpDisplay() {
    this.profile.write(gainXpDisplayEnabledKey, !this.isTaskGainXpDisplayEnabled)
}

/**
 * Merge config layers into one, later layers overriding earlier ones key by key.
 */
internal fun mergeConfigs(vararg layers: Config?): Config {
    val merged = Configs.empty()

    for (layer in layers.filterNotNull()) {
        for (key in layer.getKeys(true)) {
            if (layer.getSubsectionOrNull(key) == null) {
                merged.set(key, layer.get(key))
            }
        }
    }

    return merged
}

private fun Task.progressOf(player: Player): Double =
    (getExperience(player) / getExperienceRequired(player)).coerceIn(minimumValue = 0.0, maximumValue = 1.0)

private data class PlayerTask(
    val player: UUID,
    val quest: String,
    val task: String
)

object TaskGainXpDisplay : Listener {
    private val gainCache: EcoCache<PlayerTask, Double> = EcoCache.builder<PlayerTask, Double>()
        .expireAfterWrite(Duration.ofSeconds(3))
        .build()

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerTaskExpGainEvent) {
        val player = event.player
        val task = event.quest.getTask(event.task)

        if (task == null || !shouldShow(player, task, event.amount)) {
            return
        }

        val key = PlayerTask(player = player.uniqueId, quest = event.quest.id, task = event.task.id)
        val gained = gainCache.get(key) { 0.0 } + event.amount
        gainCache.put(key, gained)

        plugin.scheduler.on(player).run {
            task.gainXpDisplay.show(player, task, gained)
        }
    }

    private fun shouldShow(player: Player, task: Task, amount: Double): Boolean =
        amount > 0 &&
            task.gainXpDisplay.isEnabled &&
            !task.hasCompleted(player) &&
            player.isTaskGainXpDisplayEnabled
}

/**
 * The resolved gain-xp display settings for one task in one quest.
 */
class TaskGainXpSettings(
    private val config: Config,
    context: String
) {
    private val barColor = enumOrWarn("color", BarColor.BLUE, context)

    private val barStyle = enumOrWarn("style", BarStyle.SOLID, context)

    private val sound = config.getSubsectionOrNull("sound")
        ?.takeIf { it.getBool("enabled") }
        ?.let { PlayableSound.create(it) }

    val isEnabled = PARTS.any { config.getBool("$it.enabled") } || sound != null

    fun show(player: Player, task: Task, gained: Double) {
        val progress = task.progressOf(player)
        val replacements = mapOf(
            "%quest%" to task.quest.name,
            "%task%" to task.getDescription(player),
            "%xp%" to task.getExperience(player).toNiceString(),
            "%required_xp%" to task.getExperienceRequired(player).toNiceString(),
            "%gained_xp%" to gained.toNiceString(),
            "%percentage_progress%" to (progress * PERCENT).toNiceString()
        )

        fun String.format() = replacements.entries
            .fold(this) { text, (placeholder, value) -> text.replace(oldValue = placeholder, newValue = value) }
            .formatEco(placeholderContext(player = player))

        if (config.getBool("message.enabled")) {
            config.getStrings("message.message").forEach { player.sendMessage(it.format()) }
        }

        if (config.getBool("action-bar.enabled")) {
            player.sendActionBar(config.getString("action-bar.message").format().toComponent())
        }

        if (config.getBool("title.enabled") && !task.quest.hasCompleted(player)) {
            player.showTitle(
                Title.title(
                    config.getString("title.title").format().toComponent(),
                    config.getString("title.subtitle").format().toComponent(),
                    Title.Times.times(
                        seconds("title.fade-in"),
                        seconds("title.stay"),
                        seconds("title.fade-out")
                    )
                )
            )
        }

        if (config.getBool("boss-bar.enabled")) {
            TemporaryBossBars.show(
                plugin,
                player,
                "${task.quest.id}_${task.template.id}",
                TemporaryBossBar(
                    config.getString("boss-bar.format").format(),
                    progress,
                    barColor,
                    barStyle,
                    config.getInt("boss-bar.duration").toLong()
                )
            )
        }

        sound?.playTo(player)
    }

    private fun seconds(path: String) =
        Duration.ofMillis((config.getDouble(path) * MILLIS_PER_SECOND).toLong())

    private inline fun <reified T : Enum<T>> enumOrWarn(key: String, default: T, context: String): T {
        val value = config.getString("boss-bar.$key")

        return enumValues<T>().firstOrNull { it.name.equals(value, ignoreCase = true) } ?: default.also { fallback ->
            if (config.getBool("boss-bar.enabled")) {
                plugin.logger.warning("Invalid boss bar $key '$value' in $context, using $fallback")
            }
        }
    }

    companion object {
        private const val PERCENT = 100
        private const val MILLIS_PER_SECOND = 1000

        private val PARTS = listOf("message", "action-bar", "title", "boss-bar")
    }
}
