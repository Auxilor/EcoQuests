package com.willfp.ecoquests.global

import com.willfp.eco.core.data.ServerProfile
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.eco.core.data.profile
import com.willfp.ecoquests.plugin
import com.willfp.ecoquests.quests.Quest
import com.willfp.ecoquests.runOwned
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * The state of a quest that the whole server completes together.
 *
 * Finished epochs are kept with the total XP they required, so a contributor who was offline when
 * the goal was reached is still rewarded when they are next online, even if the quest has reset
 * since.
 */
class GlobalQuest internal constructor(private val quest: Quest) {
    private val finishedEpochsKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${quest.id}_global_finished_epochs"),
        PersistentDataKeyType.STRING_LIST,
        emptyList()
    )

    private val unclaimedKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${quest.id}_global_unclaimed"),
        PersistentDataKeyType.STRING_LIST,
        emptyList()
    )

    private val contributionKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${quest.id}_global_contribution"),
        PersistentDataKeyType.STRING,
        ""
    )

    private val beingRewarded = ConcurrentHashMap<UUID, Contribution>()

    val isComplete: Boolean
        get() = finishedEpoch(quest.resetEpoch) != null

    private val goal: Double
        get() = quest.tasks.sumOf { it.global?.creditedGoal ?: 0.0 }

    fun hasContributed(player: OfflinePlayer): Boolean =
        getContribution(player).xp > 0

    /**
     * What [player] has contributed since the last reset. While they are being rewarded, this is
     * what they contributed to the completion they are rewarded for.
     */
    fun getContribution(player: OfflinePlayer): Contribution =
        beingRewarded[player.uniqueId] ?: Contribution.fromGoal(xp = xpIn(quest.resetEpoch, player), goal = goal)

    /**
     * Remember that [player] earned [xp] and is owed the rewards of the current epoch. Earlier
     * epochs stay unclaimed, since another server may have finished one without it showing here yet.
     */
    internal fun recordContribution(player: Player, xp: Double) {
        val epoch = quest.resetEpoch
        val contributed = GlobalXp(epoch, xpIn(epoch, player) + xp)

        player.profile.write(contributionKey, contributed.serialize())
        player.profile.compute(unclaimedKey) { it.withXp(contributed) }
    }

    internal fun forgetContribution(player: OfflinePlayer) {
        player.profile.write(unclaimedKey, emptyList())
        player.profile.write(contributionKey, "")

        quest.tasks.forEach { it.global?.forgetContribution(player) }
    }

    /**
     * Mark the quest as finished if every task has reached its goal.
     */
    internal fun finishIfComplete() {
        if (isComplete || quest.tasks.isEmpty() || !quest.tasks.all { it.global?.isComplete == true }) {
            return
        }

        val finished = GlobalXp(quest.resetEpoch, goal).serialize()
        ServerProfile.load().compute(finishedEpochsKey) { (it + finished).distinct() }
    }

    internal fun rewardOnlinePlayers() {
        for (player in Bukkit.getOnlinePlayers()) {
            player.runOwned {
                if (player.isOnline && !plugin.isDisabledIn(player.world)) {
                    giveUnclaimedRewards(player)
                }
            }
        }
    }

    /**
     * Fetch what other servers have saved again. Blocks on the database.
     */
    internal fun refresh() {
        ServerProfile.load().invalidate(finishedEpochsKey)
        ServerProfile.load().read(finishedEpochsKey)

        quest.tasks.forEach { it.global?.refresh() }
    }

    private fun giveUnclaimedRewards(player: Player) {
        for (contributed in player.profile.read(unclaimedKey).mapNotNull { GlobalXp.parse(it) }) {
            finishedEpoch(contributed.epoch)?.let { reward(player, contributed, it) }
        }
    }

    private fun reward(player: Player, contributed: GlobalXp, finished: GlobalXp) {
        player.profile.compute(unclaimedKey) { it.withoutEpoch(finished.epoch) }
        beingRewarded[player.uniqueId] = Contribution.fromGoal(xp = contributed.amount, goal = finished.amount)

        try {
            quest.complete(player, finished.epoch)
        } finally {
            beingRewarded.remove(player.uniqueId)
        }
    }

    private fun xpIn(epoch: Int, player: OfflinePlayer): Double =
        GlobalXp.amountIn(epoch, player.profile.read(contributionKey))

    private fun finishedEpoch(epoch: Int): GlobalXp? =
        ServerProfile.load().read(finishedEpochsKey)
            .firstNotNullOfOrNull { saved -> GlobalXp.parse(saved)?.takeIf { it.epoch == epoch } }
}
