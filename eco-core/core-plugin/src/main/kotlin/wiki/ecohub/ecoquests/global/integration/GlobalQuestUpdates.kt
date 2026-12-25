package wiki.ecohub.ecoquests.global.integration

import wiki.ecohub.ecoquests.global.service.GlobalContributions
import wiki.ecohub.ecoquests.global.service.GlobalQuests
import wiki.ecohub.ecoquests.global.service.GlobalRewards
import wiki.ecohub.ecoquests.global.service.GlobalSync
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned

/** Completes global quests and rewards the online players who contributed. */
class GlobalQuestUpdates(
    private val plugin: EcoPlugin,
    private val rotation: TaskRotationService,
    private val services: Services
) {
    /** Uses the epoch and tasks another server picked when it reset [quest]. */
    fun adoptRound(quest: Quest) {
        if (quest.isGlobal) {
            rotation.adoptRound(quest)
        }
    }

    /** Completes what is due in [quest], and gives players in enabled worlds the rewards they are owed. */
    fun update(quest: Quest) {
        if (!quest.isGlobal) {
            return
        }

        rotation.tasksOf(quest).filter { services.sync.isCompletionDue(it) }.forEach { completeTogether(it) }
        services.quests.finishIfComplete(quest)

        for (player in Bukkit.getOnlinePlayers()) {
            player.runOwned(plugin) {
                if (canReceive(player)) {
                    services.rewards.giveUnclaimed(player, quest)
                }
            }
        }
    }

    private fun completeTogether(task: QuestTask) {
        val tasks = services.quests.tasks
        val player = services.contributions.lastContributor(task)
            ?.let { Bukkit.getPlayer(it) }
            ?.takeIf { canReceive(it) }
            ?: Bukkit.getOnlinePlayers().firstOrNull { canReceive(it) && tasks.contribution(it, task).xp > 0 }

        player?.runOwned(plugin) {
            if (canReceive(player) && tasks.isAwaitingCompletion(task)) {
                services.contributions.complete(player, task)
            }
        }
    }

    private fun canReceive(player: Player): Boolean = player.isOnline && !plugin.isDisabledIn(player.world)

    /** The global quest services this uses. */
    class Services(
        val quests: GlobalQuests,
        val contributions: GlobalContributions,
        val rewards: GlobalRewards,
        val sync: GlobalSync
    )
}
