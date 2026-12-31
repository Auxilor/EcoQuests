package wiki.ecohub.ecoquests.global.service

import wiki.ecohub.ecoquests.global.model.Contribution
import wiki.ecohub.ecoquests.global.model.GlobalXp
import wiki.ecohub.ecoquests.global.model.withXp
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestServerStore
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.data.profile.ServerProfile
import wiki.ecohub.game.entity.player.profile
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * The state of the quests that the whole server completes together.
 *
 * Finished epochs are kept with the total XP they required, so a contributor who was offline when
 * the goal was reached is still rewarded when they are next online, even if the quest has reset
 * since.
 */
class GlobalQuests(
    val tasks: GlobalTasks,
    private val server: QuestServerStore,
    private val rotation: TaskRotationService,
    private val conditionsMet: (Player, Quest) -> Boolean
) {
    private val beingRewarded = ConcurrentHashMap<Pair<UUID, String>, Contribution>()

    /** Global quests are always running, for every player who meets the start conditions. */
    fun isRunningFor(player: OfflinePlayer, quest: Quest): Boolean =
        player.player?.let { conditionsMet(it, quest) } != false

    /** If [quest] is global and every task of it was completed in this epoch. */
    fun isComplete(quest: Quest): Boolean =
        quest.isGlobal && finishedXp(quest, server.epoch(quest.keys)) != null

    /**
     * What [player] has contributed to [quest] since the last reset; nothing if it is not global.
     * While they are being rewarded, what they contributed to the completion they are rewarded for.
     */
    fun contribution(player: OfflinePlayer, quest: Quest): Contribution =
        if (quest.isGlobal) {
            beingRewarded[player.uniqueId to quest.id] ?: Contribution.fromGoal(
                xp = xpIn(server.epoch(quest.keys), player, quest),
                goal = goal(quest)
            )
        } else {
            Contribution.NONE
        }

    /**
     * Remembers that [player] earned [xp] and is owed the rewards of the current epoch. Earlier
     * epochs stay unclaimed, since another server may have finished one without it showing here yet.
     */
    fun record(player: Player, quest: Quest, xp: Double) {
        val epoch = server.epoch(quest.keys)
        val contributed = GlobalXp(epoch, xpIn(epoch, player, quest) + xp)

        player.profile.write(quest.globalKeys.contribution, contributed.serialize())
        player.profile.compute(quest.globalKeys.unclaimed) { it.withXp(contributed) }
    }

    fun forget(player: OfflinePlayer, quest: Quest) {
        player.profile.write(quest.globalKeys.unclaimed, emptyList())
        player.profile.write(quest.globalKeys.contribution, "")
        rotation.tasksOf(quest).forEach { tasks.forget(player, it) }
    }

    /** Marks [quest] as finished in this epoch if every task has reached its goal. */
    fun finishIfComplete(quest: Quest) {
        val current = rotation.tasksOf(quest)

        if (!isComplete(quest) && current.isNotEmpty() && current.all { tasks.isComplete(it) }) {
            val finished = GlobalXp(server.epoch(quest.keys), goal(quest)).serialize()
            ServerProfile.load().compute(quest.globalKeys.finishedEpochs) { (it + finished).distinct() }
        }
    }

    /** The total XP that [quest] required in [epoch], if it was finished. */
    fun finishedXp(quest: Quest, epoch: Int): GlobalXp? =
        ServerProfile.load().read(quest.globalKeys.finishedEpochs)
            .firstNotNullOfOrNull { saved -> GlobalXp.parse(saved)?.takeIf { it.epoch == epoch } }

    /** Runs [block] with [contribution] as what [player] has contributed to [quest]. */
    fun whileRewarding(player: Player, quest: Quest, contribution: Contribution, block: () -> Unit) {
        val key = player.uniqueId to quest.id
        beingRewarded[key] = contribution

        try {
            block()
        } finally {
            beingRewarded.remove(key)
        }
    }

    /** Fetches what other servers have saved for [quest] again. Blocks on the database. */
    fun refresh(quest: Quest) {
        ServerProfile.load().invalidate(quest.globalKeys.finishedEpochs)
        ServerProfile.load().read(quest.globalKeys.finishedEpochs)
        rotation.tasksOf(quest).forEach { tasks.refresh(it) }
    }

    private fun goal(quest: Quest): Double = rotation.tasksOf(quest).sumOf { tasks.creditedGoal(it) }

    private fun xpIn(epoch: Int, player: OfflinePlayer, quest: Quest): Double =
        GlobalXp.amountIn(epoch, player.profile.read(quest.globalKeys.contribution))
}
