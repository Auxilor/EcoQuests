package com.willfp.ecoquests.tasks

import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.eco.core.data.profile
import com.willfp.eco.core.placeholder.PlayerPlaceholder
import com.willfp.eco.core.placeholder.context.placeholderContext
import com.willfp.eco.util.evaluateExpression
import com.willfp.eco.util.formatEco
import com.willfp.eco.util.toNiceString
import com.willfp.ecoquests.api.event.PlayerTaskCompleteEvent
import com.willfp.ecoquests.api.event.PlayerTaskExpGainEvent
import com.willfp.ecoquests.plugin
import com.willfp.ecoquests.quests.Quest
import com.willfp.libreforge.counters.Accumulator
import com.willfp.libreforge.toDispatcher
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min

private const val LEGACY_EPOCH = -1

private val warnedInvalidRequirements = ConcurrentHashMap.newKeySet<String>()

private fun warnInvalidRequirement(questId: String, taskId: String, requirement: Double) {
    if (!warnedInvalidRequirements.add("$questId:$taskId")) {
        return
    }

    plugin.logger.warning(
        "Task $taskId in quest $questId requires $requirement XP, which is not above 0; using 1 instead"
    )
}

class Task(
    val template: TaskTemplate,
    val quest: Quest,
    internal val xpExpr: String
) {
    private val xpKey = PersistentDataKey(
        plugin.createNamespacedKey("${quest.id}_task_${template.id}_xp"),
        PersistentDataKeyType.DOUBLE,
        0.0
    )

    private val xpRequiredKey = PersistentDataKey(
        plugin.createNamespacedKey("${quest.id}_task_${template.id}_xp_required"),
        PersistentDataKeyType.DOUBLE,
        0.0
    )

    private val xpExprKey = PersistentDataKey(
        plugin.createNamespacedKey("${quest.id}_task_${template.id}_xp_expr"),
        PersistentDataKeyType.STRING,
        ""
    )

    private val hasCompletedKey = PersistentDataKey(
        plugin.createNamespacedKey("${quest.id}_task_${template.id}_has_completed"),
        PersistentDataKeyType.BOOLEAN,
        false
    )

    private val epochKey = PersistentDataKey(
        plugin.createNamespacedKey("${quest.id}_task_${template.id}_epoch"),
        PersistentDataKeyType.INT,
        LEGACY_EPOCH
    )

    private val xpGainMethods = template.xpGainMethods.map { it.clone() }

    internal val gainXpDisplay = TaskGainXpSettings(
        mergeConfigs(
            plugin.configYml.getSubsectionOrNull("tasks.gain-xp"),
            quest.config.getSubsectionOrNull("gain-xp"),
            template.config.getSubsectionOrNull("gain-xp")
        ),
        "task ${template.id} in quest ${quest.id}"
    )

    private val accumulator = object : Accumulator {
        override fun accept(player: Player, count: Double) {
            if (!quest.hasActive(player) || plugin.isDisabledIn(player.world)) {
                return
            }

            this@Task.gainExperience(player, count)
        }
    }

    internal val placeholders = listOf(
        PlayerPlaceholder(plugin, "${quest.id}_task_${template.id}_required_xp") {
            getExperienceRequired(it).toNiceString()
        },

        PlayerPlaceholder(plugin, "${quest.id}_task_${template.id}_xp") {
            getExperience(it).toNiceString()
        },

        PlayerPlaceholder(plugin, "${quest.id}_task_${template.id}_description") {
            getDescription(it)
        },

        PlayerPlaceholder(plugin, "${quest.id}_task_${template.id}_completed") {
            hasCompleted(it).toNiceString()
        }
    )

    fun bind() {
        for (counter in xpGainMethods) {
            counter.bind(accumulator)
        }
    }

    fun unbind() {
        for (counter in xpGainMethods) {
            counter.unbind()
        }
    }

    fun reset(player: OfflinePlayer) {
        player.profile.write(xpKey, 0.0)
        player.profile.write(xpRequiredKey, 0.0)
        player.profile.write(xpExprKey, "")
        player.profile.write(hasCompletedKey, false)
        player.profile.write(epochKey, quest.resetEpoch)
    }

    private fun hasStaleProgress(player: OfflinePlayer): Boolean =
        player.profile.read(epochKey).let { it != LEGACY_EPOCH && it != quest.resetEpoch }

    fun hasCompleted(player: OfflinePlayer): Boolean =
        quest.hasStarted(player) && !hasStaleProgress(player) && player.profile.read(hasCompletedKey)

    fun getExperienceRequired(player: Player): Double {
        if (hasStaleProgress(player)) {
            reset(player)
        }

        val required = player.profile.read(xpRequiredKey)
        val cachedExpr = player.profile.read(xpExprKey)

        return if (required <= 0 || cachedExpr != xpExpr) {
            val newRequired = evaluateExpression(xpExpr, placeholderContext(player = player))

            if (newRequired <= 0) {
                warnInvalidRequirement(questId = quest.id, taskId = template.id, requirement = newRequired)
                return 1.0
            }

            player.profile.write(xpRequiredKey, newRequired)
            player.profile.write(xpExprKey, xpExpr)
            newRequired
        } else {
            required
        }
    }

    fun getExperience(player: OfflinePlayer): Double =
        if (quest.hasStarted(player) && !hasStaleProgress(player)) player.profile.read(xpKey) else 0.0

    /**
     * Gain experience naturally.
     */
    fun gainExperience(player: Player, amount: Double) {
        val event = PlayerTaskExpGainEvent(player, template, quest, amount)

        Bukkit.getPluginManager().callEvent(event)

        if (event.isCancelled) {
            return
        }

        giveExperience(player, event.amount)
    }

    /**
     * Give experience directly
     */
    fun giveExperience(player: Player, amount: Double) {

        if (hasCompleted(player)) {
            return
        }

        val requiredXp = getExperienceRequired(player)
        val newXp = getExperience(player) + amount

        player.profile.write(xpKey, min(newXp, requiredXp))
        player.profile.write(epochKey, quest.resetEpoch)

        if (newXp >= requiredXp) {
            player.profile.write(hasCompletedKey, true)
            template.onComplete?.trigger(player.toDispatcher())

            Bukkit.getPluginManager().callEvent(PlayerTaskCompleteEvent(player, template, quest))

            quest.checkCompletion(player)
        }
    }

    fun getDescription(player: Player): String {
        return template.config.getString("description")
            .replace("%xp%", getExperience(player).toNiceString())
            .replace("%required-xp%", getExperienceRequired(player).toNiceString())
            .formatEco(player)
    }

    fun getCompletedDescription(player: Player): String {
        return if (hasCompleted(player)) {
            plugin.configYml.getString("tasks.completed")
                .replace("%description%", getDescription(player))
        } else {
            plugin.configYml.getString("tasks.not-completed")
                .replace("%description%", getDescription(player))
        }
    }
}
