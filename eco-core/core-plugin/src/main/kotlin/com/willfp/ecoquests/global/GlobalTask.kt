package com.willfp.ecoquests.global

import com.willfp.eco.core.data.ServerProfile
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.eco.core.data.profile
import com.willfp.eco.core.placeholder.context.placeholderContext
import com.willfp.eco.util.evaluateExpression
import com.willfp.ecoquests.api.event.PlayerTaskCompleteEvent
import com.willfp.ecoquests.plugin
import com.willfp.ecoquests.runOwned
import com.willfp.ecoquests.tasks.Task
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max

private const val NO_EPOCH = -1
private const val SYNCS_BEFORE_COMPLETING = 2

/**
 * The progress every player shares in one task of a global quest.
 */
class GlobalTask internal constructor(private val task: Task) {
    private val keyPrefix = "${task.quest.id}_task_${task.template.id}_global"

    private val goalKey = stringKey("${keyPrefix}_goal")

    private val contributionKey = stringKey("${keyPrefix}_contribution")

    private val completedEpochKey = PersistentDataKey(
        plugin.createNamespacedKey("${keyPrefix}_completed_epoch"),
        PersistentDataKeyType.INT,
        NO_EPOCH
    )

    private val shares = GlobalShares(task.quest, keyPrefix)

    private val hasWarned = AtomicBoolean()

    @Volatile
    private var lastContributor: UUID? = null

    @Volatile
    private var syncsUncompleted = 0

    /**
     * The XP the task requires, or null if its expression gives no usable amount.
     *
     * Saved once per epoch, because expressions can be random or change while the quest is running.
     */
    val requiredXp: Double?
        get() {
            val epoch = task.quest.resetEpoch
            val saved = GlobalGoal.parse(ServerProfile.load().read(goalKey))

            if (saved != null && saved.epoch == epoch && saved.expression == task.xpExpr) {
                return saved.amount
            }

            return evaluateGoal()?.also {
                ServerProfile.load().write(goalKey, GlobalGoal(epoch, it, task.xpExpr).serialize())
            }
        }

    val xp: Double
        get() = shares.total

    val isComplete: Boolean
        get() = requiredXp?.let { isReached(xp, it) } == true

    /**
     * What contributions are a percentage of. Above the required XP only if servers reached the
     * goal at the same time, so that the percentages still add up to 100.
     */
    internal val creditedGoal: Double
        get() = max(a = requiredXp ?: 0.0, b = xp)

    private val isAwaitingCompletion: Boolean
        get() = isComplete && ServerProfile.load().read(completedEpochKey) != task.quest.resetEpoch

    /**
     * What [player] has contributed since the last reset.
     */
    fun getContribution(player: OfflinePlayer): Contribution =
        Contribution.fromGoal(xp = contributedXp(player), goal = creditedGoal)

    /**
     * Add [amount] from [player] to the shared progress. XP over the goal isn't credited to them,
     * and neither is XP for a task that a reset has replaced since it was earned.
     */
    internal fun contribute(player: Player, amount: Double) {
        val canProgress = amount > 0 && task in task.quest.tasks
        val required = if (canProgress) requiredXp?.takeIf { !isReached(xp, it) } else null

        if (required == null || !task.quest.hasActive(player)) {
            return
        }

        val others = shares.others
        val credited = shares.add(amount, capacity = required - others)

        if (credited <= 0) {
            return
        }

        lastContributor = player.uniqueId
        task.quest.global?.recordContribution(player, credited)
        player.profile.write(
            contributionKey,
            GlobalXp(task.quest.resetEpoch, contributedXp(player) + credited).serialize()
        )

        if (isReached(shares.local + others, required)) {
            complete(player)
            task.quest.global?.finishIfComplete()
        }
    }

    /**
     * Complete the task if servers only reached the goal together, so no player finished it.
     * One server does this, for the last player who contributed there. If it has none online, the
     * next server takes over.
     */
    internal fun completeIfReachedTogether() {
        val turn = shares.turn

        if (turn == null || syncsUncompleted < SYNCS_BEFORE_COMPLETING * (turn + 1) || !isAwaitingCompletion) {
            return
        }

        val lastPlayer = lastContributor?.let { Bukkit.getPlayer(it) }
        val player = lastPlayer?.takeIf { canComplete(it) }
            ?: Bukkit.getOnlinePlayers().firstOrNull { contributedXp(it) > 0 && canComplete(it) }

        player?.runOwned {
            if (canComplete(player) && isAwaitingCompletion) {
                complete(player)
            }
        }
    }

    private fun canComplete(player: Player): Boolean = player.isOnline && !plugin.isDisabledIn(player.world)

    private fun complete(player: Player) {
        ServerProfile.load().write(completedEpochKey, task.quest.resetEpoch)
        task.template.onComplete?.trigger(getContribution(player).createTrigger(player))

        Bukkit.getPluginManager().callEvent(PlayerTaskCompleteEvent(player, task.template, task.quest))
    }

    internal fun forgetContribution(player: OfflinePlayer) {
        player.profile.write(contributionKey, "")
    }

    /**
     * Fetch what other servers have saved again. Blocks on the database.
     */
    internal fun refresh() {
        val profile = ServerProfile.load()

        shares.refresh()

        for (key in listOf(goalKey, completedEpochKey)) {
            profile.invalidate(key)
            profile.read(key)
        }

        syncsUncompleted = if (xp > 0 && isAwaitingCompletion) syncsUncompleted + 1 else 0
    }

    private fun evaluateGoal(): Double? {
        val required = evaluateExpression(task.xpExpr, placeholderContext())

        if (required > 0) {
            return required
        }

        if (hasWarned.compareAndSet(false, true)) {
            plugin.logger.warning(
                "Task ${task.template.id} in global quest ${task.quest.id} requires $required XP, which is not " +
                    "above 0, so it can't progress. Player placeholders don't work in global quests."
            )
        }

        return null
    }

    private fun contributedXp(player: OfflinePlayer): Double =
        GlobalXp.amountIn(task.quest.resetEpoch, player.profile.read(contributionKey))

    private fun stringKey(name: String) = PersistentDataKey(
        plugin.createNamespacedKey(name),
        PersistentDataKeyType.STRING,
        ""
    )
}
