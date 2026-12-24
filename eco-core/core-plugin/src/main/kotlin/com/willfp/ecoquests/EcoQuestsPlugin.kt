package com.willfp.ecoquests

import com.willfp.eco.core.bstats.EcoMetricsChart
import com.willfp.eco.core.command.impl.PluginCommand
import com.willfp.eco.core.integrations.IntegrationLoader
import com.willfp.eco.core.placeholder.PlayerPlaceholder
import com.willfp.eco.core.placeholder.PlayerlessPlaceholder
import com.willfp.eco.util.toNiceString
import com.willfp.ecoquests.categories.Categories
import com.willfp.ecoquests.commands.CommandEcoQuests
import com.willfp.ecoquests.commands.CommandQuests
import com.willfp.ecoquests.global.GlobalServers
import com.willfp.ecoquests.gui.PreviousQuestsGUI
import com.willfp.ecoquests.gui.QuestsGUI
import com.willfp.ecoquests.integrations.LuckPermsIntegration
import com.willfp.ecoquests.libreforge.ConditionHasCompletedCategory
import com.willfp.ecoquests.libreforge.ConditionHasCompletedQuest
import com.willfp.ecoquests.libreforge.ConditionHasCompletedTask
import com.willfp.ecoquests.libreforge.ConditionHasQuestActive
import com.willfp.ecoquests.libreforge.EffectGainTaskXp
import com.willfp.ecoquests.libreforge.EffectGiveTaskXp
import com.willfp.ecoquests.libreforge.EffectQuestXpMultiplier
import com.willfp.ecoquests.libreforge.EffectStartQuest
import com.willfp.ecoquests.libreforge.FilterCategory
import com.willfp.ecoquests.libreforge.FilterQuest
import com.willfp.ecoquests.libreforge.FilterTask
import com.willfp.ecoquests.libreforge.TriggerCompleteCategory
import com.willfp.ecoquests.libreforge.TriggerCompleteQuest
import com.willfp.ecoquests.libreforge.TriggerCompleteTask
import com.willfp.ecoquests.libreforge.TriggerGainTaskXp
import com.willfp.ecoquests.libreforge.TriggerStartQuest
import com.willfp.ecoquests.quests.MaxActiveQuests
import com.willfp.ecoquests.quests.QuestCompleteDisplay
import com.willfp.ecoquests.quests.QuestStartDisplay
import com.willfp.ecoquests.quests.Quests
import com.willfp.ecoquests.tasks.TaskGainXpDisplay
import com.willfp.ecoquests.tasks.Tasks
import com.willfp.libreforge.conditions.Conditions
import com.willfp.libreforge.effects.Effects
import com.willfp.libreforge.filters.Filters
import com.willfp.libreforge.loader.LibreforgePlugin
import com.willfp.libreforge.loader.configs.ConfigCategory
import com.willfp.libreforge.triggers.Triggers
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.Listener

internal lateinit var plugin: EcoQuestsPlugin
    private set

private const val GLOBAL_REFRESH_TICKS = 100L

class EcoQuestsPlugin : LibreforgePlugin() {
    init {
        plugin = this
    }

    override fun handleEnable() {
        Conditions.register(ConditionHasCompletedCategory)
        Conditions.register(ConditionHasCompletedQuest)
        Conditions.register(ConditionHasCompletedTask)
        Conditions.register(ConditionHasQuestActive)
        Effects.register(EffectGainTaskXp)
        Effects.register(EffectGiveTaskXp)
        Effects.register(EffectQuestXpMultiplier)
        Effects.register(EffectStartQuest)
        Filters.register(FilterCategory)
        Filters.register(FilterQuest)
        Filters.register(FilterTask)
        Triggers.register(TriggerCompleteCategory)
        Triggers.register(TriggerCompleteQuest)
        Triggers.register(TriggerCompleteTask)
        Triggers.register(TriggerGainTaskXp)
        Triggers.register(TriggerStartQuest)

        PlayerlessPlaceholder(this, "quests_amount") {
            Quests.values().size.toString()
        }.register()

        PlayerPlaceholder(this, "quests_completed") {
            Quests.getCompletedQuests(it).size.toString()
        }.register()

        PlayerPlaceholder(this, "quests_percent_completed") { player ->
            val completed = Quests.getCompletedQuests(player).size
            val total = Quests.values().size
            val percent = if (total == 0) 0.0 else completed.toDouble() / total.toDouble() * 100.0
            percent.toNiceString()
        }.register()

        PlayerPlaceholder(this, "quests_active") {
            Quests.getActiveQuests(it).size.toString()
        }.register()

        PlayerPlaceholder(this, "quests_not_resettable_quests_completed") { player ->
            Quests.values().count { quest -> !quest.isResettable && quest.hasCompleted(player) }.toString()
        }.register()

        PlayerPlaceholder(this, "quests_resettable_quests_completed") { player ->
            Quests.values().count { quest -> quest.isResettable && quest.hasCompleted(player) }.toString()
        }.register()

        PlayerPlaceholder(this, "recent_quest_name") { player ->
            Quests.getActiveQuests(player).minByOrNull { quest -> quest.getTimeSinceStart(player) }?.name
                ?: langYml.getString("no-recent-quest")
        }.register()
    }

    override fun handleReload() {
        PreviousQuestsGUI.reload()
        QuestsGUI.reload()
    }

    override fun createTasks() {
        val scanInterval = this.configYml.getInt("scan-interval").toLong().coerceAtLeast(1)
        this.scheduler.global().runTimer(scanInterval, scanInterval) {
            for (player in Bukkit.getOnlinePlayers()) {
                player.runOwned { autoStartQuests(player) }
            }
        }

        this.scheduler.global().runTimer(20, 20) {
            for (quest in Quests.values()) {
                quest.adoptSharedRound()
                quest.resetIfNeeded()
                quest.tasks.forEach { it.global?.completeIfReachedTogether() }
                quest.global?.finishIfComplete()
                quest.global?.rewardOnlinePlayers()
            }
        }

        this.scheduler.async().runTimer(GLOBAL_REFRESH_TICKS, GLOBAL_REFRESH_TICKS) {
            refreshGlobalQuests()
        }
    }

    private fun refreshGlobalQuests() {
        val quests = Quests.values().filter { it.isGlobal }

        if (quests.isEmpty()) return

        GlobalServers.refresh()

        if (GlobalServers.otherIds.isNotEmpty()) {
            quests.forEach { it.refreshGlobal() }
        }
    }

    private fun autoStartQuests(player: Player) {
        if (!player.isOnline) return

        val max = Quests.getMaxActiveQuests(player)
        if (max == 0) return
        var active = if (max == -1) 0 else Quests.getLimitedQuests(player).size
        for (quest in Quests.values()) {
            if (max != -1 && active >= max) break
            if (quest.shouldStart(player)) {
                quest.start(player)
                if (max != -1) active++
            }
        }
    }

    override fun loadListeners(): List<Listener> {
        return listOf(
            QuestCompleteDisplay,
            QuestStartDisplay,
            TaskGainXpDisplay,
            MaxActiveQuests
        )
    }

    override fun loadIntegrationLoaders(): List<IntegrationLoader> {
        return listOf(
            IntegrationLoader("LuckPerms") { LuckPermsIntegration.load() }
        )
    }

    override fun loadPluginCommands(): List<PluginCommand> {
        return listOf(
            CommandEcoQuests,
            CommandQuests
        )
    }

    override fun loadConfigCategories(): List<ConfigCategory> {
        return listOf(
            Tasks,
            Categories,
            Quests
        )
    }

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_quests") { Quests.values().size },
        EcoMetricsChart.SingleLine("total_tasks") { Tasks.values().size },
        EcoMetricsChart.SimplePie("click_to_start") {
            if (configYml.getBool("click-to-start")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("complete_title_enabled") {
            if (configYml.getBool("complete.title.enabled")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("start_title_enabled") {
            if (configYml.getBool("start.title.enabled")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("use_local_storage") {
            if (configYml.getBool("use-local-storage")) "local" else "shared"
        }
    )
}
