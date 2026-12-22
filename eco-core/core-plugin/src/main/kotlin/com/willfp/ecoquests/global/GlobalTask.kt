package com.willfp.ecoquests.global

import com.willfp.eco.core.data.ServerProfile
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.eco.core.data.profile
import com.willfp.eco.core.placeholder.context.placeholderContext
import com.willfp.eco.util.evaluateExpression
import com.willfp.ecoquests.api.event.PlayerTaskCompleteEvent
import com.willfp.ecoquests.plugin
import com.willfp.ecoquests.tasks.Task
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

/**
 * The progress every player shares in one task of a global quest.
 *
 * The XP keys are created on load, because eco only moves keys it knows about when an owner
 * changes the data handler.
 */
class GlobalTask internal constructor(private val task: Task) {
    private val keyPrefix = "${task.quest.id}_task_${task.template.id}_global"

    private val goalKey = stringKey("${keyPrefix}_goal")

    private val contributionKey = stringKey("${keyPrefix}_contribution")

    private val xpKeys = ConcurrentHashMap<String, PersistentDataKey<String>>()

    private val hasWarned = AtomicBoolean()

    init {
        GlobalServers.allIds.forEach { xpKey(it) }
    }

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

    private val otherServersXp: Double
        get() = GlobalServers.otherIds.sumOf { readXp(it) }

    val xp: Double
        get() = GlobalServers.allIds.sumOf { readXp(it) }

    val isComplete: Boolean
        get() = requiredXp?.let { xp >= it } == true

    /**
     * What [player] has contributed since the last reset.
     */
    fun getContribution(player: OfflinePlayer): Contribution =
        Contribution.fromGoal(xp = contributedXp(player), goal = requiredXp ?: 0.0)

    /**
     * Add [amount] from [player] to the shared progress. XP over the goal isn't credited to them.
     */
    internal fun contribute(player: Player, amount: Double) {
        val required = requiredXp?.takeIf { amount > 0 && xp < it }

        if (required == null || !task.quest.hasActive(player)) {
            return
        }

        val previous = add(amount)
        val credited = (required - previous).coerceIn(minimumValue = 0.0, maximumValue = amount)

        if (credited <= 0) {
            return
        }

        task.quest.global?.recordContribution(player, credited)
        player.profile.write(
            contributionKey,
            GlobalXp(task.quest.resetEpoch, contributedXp(player) + credited).serialize()
        )

        if (previous + amount >= required) {
            task.template.onComplete?.trigger(getContribution(player).createTrigger(player))

            Bukkit.getPluginManager().callEvent(PlayerTaskCompleteEvent(player, task.template, task.quest))

            task.quest.global?.finishIfComplete()
        }
    }

    internal fun forgetContribution(player: OfflinePlayer) {
        player.profile.write(contributionKey, "")
    }

    private fun add(amount: Double): Double {
        val epoch = task.quest.resetEpoch
        val others = otherServersXp
        var previous = 0.0

        ServerProfile.load().compute(xpKey(GlobalServers.localId)) { saved ->
            previous = GlobalXp.amountIn(epoch, saved)
            GlobalXp(epoch, previous + amount).serialize()
        }

        return previous + others
    }

    /**
     * Fetch what other servers have saved again. Blocks on the database.
     */
    internal fun refresh() {
        val profile = ServerProfile.load()

        for (key in GlobalServers.otherIds.map { xpKey(it) } + goalKey) {
            profile.invalidate(key)
            profile.read(key)
        }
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

    private fun readXp(serverId: String): Double =
        GlobalXp.amountIn(task.quest.resetEpoch, ServerProfile.load().read(xpKey(serverId)))

    private fun xpKey(serverId: String) =
        xpKeys.computeIfAbsent(serverId) { stringKey("${keyPrefix}_xp_$it") }

    private fun stringKey(name: String) = PersistentDataKey(
        plugin.createNamespacedKey(name),
        PersistentDataKeyType.STRING,
        ""
    )
}
