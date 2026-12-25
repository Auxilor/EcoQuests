package wiki.ecohub.ecoquests.core.api

import wiki.ecohub.ecoquests.api.progress.QuestProgressManager
import wiki.ecohub.ecoquests.api.quest.Quest
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.StartService
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** [QuestProgressManager] over the loaded quests. */
class QuestProgressAdapter(
    private val quests: QuestService,
    private val progress: ProgressService,
    private val start: StartService
) : QuestProgressManager {
    override fun hasStarted(player: OfflinePlayer, quest: Quest): Boolean =
        quests.loaded(quest)?.let { progress.hasStarted(player, it) } == true

    override fun hasCompleted(player: OfflinePlayer, quest: Quest): Boolean =
        quests.loaded(quest)?.let { progress.hasCompleted(player, it) } == true

    override fun isActive(player: OfflinePlayer, quest: Quest): Boolean =
        quests.loaded(quest)?.let { progress.isActive(player, it) } == true

    override fun getActiveQuests(player: OfflinePlayer): List<Quest> = progress.activeQuests(player)

    override fun getCompletedQuests(player: OfflinePlayer): List<Quest> =
        quests.getQuests().filter { progress.hasCompleted(player, it) }

    override fun canStart(player: Player, quest: Quest): Boolean =
        quests.loaded(quest)?.let { start.isStartableBy(player, it) } == true

    override fun start(player: Player, quest: Quest): Boolean {
        val startable = quests.loaded(quest)
            ?.takeUnless { it.isGlobal || progress.hasStarted(player, it) || progress.hasCompleted(player, it) }

        startable?.let { progress.start(player, it) }

        return startable != null
    }

    override fun cancel(player: Player, quest: Quest): Boolean =
        quests.loaded(quest)?.let { progress.cancel(player, it) } == true

    override fun reset(player: OfflinePlayer, quest: Quest) {
        quests.loaded(quest)?.let { progress.reset(player, it) }
    }
}
