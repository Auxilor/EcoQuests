package wiki.ecohub.ecoquests.global.service

import wiki.ecohub.ecoquests.global.model.Contribution
import wiki.ecohub.ecoquests.global.model.GlobalXp
import wiki.ecohub.ecoquests.global.model.withoutEpoch
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestCompletion
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.player.profile

/** Completes finished global quests for the players who contributed to them. */
class GlobalRewards(
    private val global: GlobalQuests,
    private val completion: QuestCompletion
) {
    /** Completes [quest] for [player] once for each finished epoch they contributed to. */
    fun giveUnclaimed(player: Player, quest: Quest) {
        for (contributed in player.profile.read(quest.globalKeys.unclaimed).mapNotNull { GlobalXp.parse(it) }) {
            global.finishedXp(quest, contributed.epoch)?.let { reward(player, quest, contributed, it) }
        }
    }

    private fun reward(player: Player, quest: Quest, contributed: GlobalXp, finished: GlobalXp) {
        val contribution = Contribution.fromGoal(xp = contributed.amount, goal = finished.amount)

        player.profile.compute(quest.globalKeys.unclaimed) { it.withoutEpoch(finished.epoch) }
        global.whileRewarding(player, quest, contribution) {
            completion.complete(player, quest, finished.epoch)
        }
    }
}
