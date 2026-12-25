package wiki.ecohub.ecoquests.tasks

import wiki.ecohub.ecoquests.api.event.PlayerTaskExpGainEvent
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.ecoquests.quests.ui.QuestText
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import net.kyori.adventure.title.Title
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.config.Config
import wiki.ecohub.config.Configs
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.entity.player.PlayerToggle
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.ui.display.bossbar.PlayerBossBars
import wiki.ecohub.ui.display.bossbar.bossBarColorOf
import wiki.ecohub.ui.display.bossbar.bossBarOverlayOf
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.toComponent
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * The message, action bar, title, boss bar and sound shown when a player gains task XP, from
 * config.yml's `tasks.gain-xp`, overridden key by key by the quest's and then the task's `gain-xp`.
 */
class TaskGainXpDisplay(
    private val plugin: EcoPlugin,
    private val services: TaskGainXpServices,
    private val text: QuestText,
    private val toggle: PlayerToggle
) : Listener {
    private val gained = EcoCache.builder<PlayerTask, Double>()
        .expireAfterWrite(Duration.ofSeconds(GAIN_WINDOW_SECONDS))
        .build()

    private val settings = ConcurrentHashMap<Pair<String, String>, TaskGainXpSettings>()

    /** Reads the settings of every task again, warning about boss bar options that do not exist. */
    fun reload() {
        settings.clear()
        services.quests.getQuests().flatMap { services.rotation.poolOf(it) }.forEach(::settingsFor)
    }

    /**
     * Gains close together are shown as one amount. The XP is not given yet here, so a task without
     * any has just started or reset, and earlier gains no longer count.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onGain(event: PlayerTaskExpGainEvent) {
        val player = event.player
        val task = services.quests.getQuest(event.quest.id)?.let { quest ->
            services.rotation.tasksOf(quest).firstOrNull { it.template.id == event.task.id }
        }
        val display = task?.let(::settingsFor)

        if (task != null && display != null && isShown(player, task, display, event.amount)) {
            val key = PlayerTask(player = player.uniqueId, quest = task.quest.id, task = task.template.id)
            val hasProgress = services.taskProgress.experience(player, task) > 0
            val earlier = if (hasProgress) gained.get(key) { 0.0 } else 0.0
            val total = earlier + event.amount
            gained.put(key, total)

            plugin.scheduler.onEntity(player).run {
                show(player, task, display, total)
            }
        }
    }

    private fun isShown(player: Player, task: QuestTask, display: TaskGainXpSettings, amount: Double): Boolean {
        val isWanted = amount > 0 && display.isEnabled
        return isWanted && toggle.isEnabled(player) && !services.taskProgress.isCompleted(player, task)
    }

    private fun settingsFor(task: QuestTask): TaskGainXpSettings =
        settings.computeIfAbsent(task.quest.id to task.template.id) {
            TaskGainXpSettings(
                mergeConfigs(
                    plugin.configYml.getSubsectionOrNull("tasks.gain-xp"),
                    task.quest.display.gainXp,
                    task.template.gainXp
                )
            ).also { created -> warnAboutBossBar(task, created.config) }
        }

    private fun warnAboutBossBar(task: QuestTask, config: Config) {
        if (!config.getBool("boss-bar.enabled")) {
            return
        }

        val place = "in task ${task.template.id} in quest ${task.quest.id}"
        val color = config.getString("boss-bar.color")
        val style = config.getString("boss-bar.style")

        if (bossBarColorOf(color) == null) {
            plugin.logger.warning("Invalid boss bar color '$color' $place, using ${BossBar.Color.BLUE}")
        }

        if (bossBarOverlayOf(style) == null) {
            plugin.logger.warning("Invalid boss bar style '$style' $place, using ${BossBar.Overlay.PROGRESS}")
        }
    }

    private fun show(player: Player, task: QuestTask, display: TaskGainXpSettings, total: Double) {
        val config = display.config
        val experience = services.taskProgress.experience(player, task)
        val required = services.taskProgress.required(player, task)
        val fraction = (experience / required).coerceIn(minimumValue = 0.0, maximumValue = 1.0)
        val replacements = mapOf(
            "%quest%" to task.quest.name,
            "%task%" to text.taskDescription(player, task),
            "%xp%" to experience.toNiceString(),
            "%required_xp%" to required.toNiceString(),
            "%gained_xp%" to total.toNiceString(),
            "%percentage_progress%" to (fraction * PERCENT).toNiceString()
        )

        fun String.format() = replacements.entries
            .fold(this) { line, (placeholder, value) -> line.replace(oldValue = placeholder, newValue = value) }
            .formatEco(placeholderContext(player = player))

        if (config.getBool("message.enabled")) {
            config.getStrings("message.message").forEach { player.sendMessage(it.format()) }
        }

        if (config.getBool("action-bar.enabled")) {
            player.asAudience().sendActionBar(config.getString("action-bar.message").format().toComponent())
        }

        if (config.getBool("title.enabled") && !services.progress.hasCompleted(player, task.quest)) {
            player.asAudience().showTitle(
                Title.title(
                    config.getString("title.title").format().toComponent(),
                    config.getString("title.subtitle").format().toComponent(),
                    Title.Times.times(
                        seconds(config.getDouble("title.fade-in")),
                        seconds(config.getDouble("title.stay")),
                        seconds(config.getDouble("title.fade-out"))
                    )
                )
            )
        }

        if (config.getBool("boss-bar.enabled")) {
            val color = bossBarColorOf(config.getString("boss-bar.color")) ?: BossBar.Color.BLUE
            val overlay = bossBarOverlayOf(config.getString("boss-bar.style")) ?: BossBar.Overlay.PROGRESS
            val name = config.getString("boss-bar.format").format()

            PlayerBossBars.showTemporarily(
                player,
                "ecoquests:xp_${task.quest.id}_${task.template.id}",
                config.getInt("boss-bar.duration").toLong(),
                create = { BossBar.bossBar(Component.empty(), 0f, color, overlay) }
            ) { bar ->
                bar.name(name.toComponent())
                    .progress(fraction.toFloat())
                    .color(color)
                    .overlay(overlay)
            }
        }

        display.sound?.playTo(player)
    }

    private fun seconds(value: Double): Duration = Duration.ofMillis((value * MILLIS_PER_SECOND).toLong())

    private data class PlayerTask(
        val player: UUID,
        val quest: String,
        val task: String
    )

    private companion object {
        const val GAIN_WINDOW_SECONDS = 3L
        const val PERCENT = 100
        const val MILLIS_PER_SECOND = 1000
    }
}

/** The resolved `gain-xp` settings for one task in one quest. */
class TaskGainXpSettings(val config: Config) {
    val sound = config.getSubsectionOrNull("sound")
        ?.takeIf { it.getBool("enabled") }
        ?.let { PlayableSound.create(it) }

    val isEnabled = PARTS.any { config.getBool("$it.enabled") } || sound != null

    private companion object {
        val PARTS = listOf("message", "action-bar", "title", "boss-bar")
    }
}

/** Merges config layers into one, later layers overriding earlier ones key by key. */
internal fun mergeConfigs(vararg layers: Config?): Config {
    val merged = Configs.empty()

    for (layer in layers.filterNotNull()) {
        for (key in layer.getKeys(true)) {
            if (layer.getSubsectionOrNull(key) == null) {
                merged[key] = layer[key]
            }
        }
    }

    return merged
}

/** The quest services [TaskGainXpDisplay] reads progress from. */
class TaskGainXpServices(
    val quests: QuestService,
    val progress: ProgressService,
    val rotation: TaskRotationService,
    val taskProgress: TaskProgressService
)
