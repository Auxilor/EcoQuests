package wiki.ecohub.ecoquests.quests.ui

import wiki.ecohub.ecoquests.api.event.PlayerQuestCompleteEvent
import wiki.ecohub.ecoquests.api.event.PlayerQuestStartEvent
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestService
import net.kyori.adventure.title.Title
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.ui.text.toComponent
import java.time.Duration

/** The message, title and sound from `quests.start` and `quests.complete`. */
class QuestAnnouncements(
    private val plugin: EcoPlugin,
    private val quests: QuestService,
    private val text: QuestText
) : Listener {
    private val startSound by lazy { PlayableSound.create(plugin.configYml.getSubsection("quests.start.sound")) }

    private val completeSound by lazy { PlayableSound.create(plugin.configYml.getSubsection("quests.complete.sound")) }

    @EventHandler
    fun handle(event: PlayerQuestStartEvent) {
        val quest = quests.loaded(event.quest)

        if (quest != null && quest.announcesStart) {
            announce(event.player, quest, "quests.start")
            startSound?.playTo(event.player)
        }
    }

    @EventHandler
    fun handle(event: PlayerQuestCompleteEvent) {
        val quest = quests.loaded(event.quest) ?: return

        announce(event.player, quest, "quests.complete")
        completeSound?.playTo(event.player)
    }

    private fun announce(player: Player, quest: Quest, path: String) {
        val config = plugin.configYml

        if (config.getBool("$path.message.enabled")) {
            text.format(config.getStrings("$path.message.message"), player, quest).forEach { player.sendMessage(it) }
        }

        if (config.getBool("$path.title.enabled")) {
            val (title, subtitle) = text.format(
                listOf(config.getString("$path.title.title"), config.getString("$path.title.subtitle")),
                player,
                quest
            )

            player.asAudience().showTitle(
                Title.title(
                    title.toComponent(),
                    subtitle.toComponent(),
                    Title.Times.times(
                        seconds(config.getDouble("$path.title.fade-in")),
                        seconds(config.getDouble("$path.title.stay")),
                        seconds(config.getDouble("$path.title.fade-out"))
                    )
                )
            )
        }
    }

    private fun seconds(value: Double): Duration = Duration.ofMillis((value * MILLIS_PER_SECOND).toLong())

    private companion object {
        const val MILLIS_PER_SECOND = 1000
    }
}
