package com.willfp.ecoquests

import com.willfp.ecoquests.api.EcoQuestsApi
import com.willfp.ecoquests.api.category.QuestCategory as QuestCategoryApi
import com.willfp.ecoquests.categories.integration.CategoryLoader
import com.willfp.ecoquests.categories.integration.CategoryPlaceholders
import com.willfp.ecoquests.categories.service.CategoryService
import com.willfp.ecoquests.categories.service.QuestCategory
import com.willfp.ecoquests.commands.CommandServices
import com.willfp.ecoquests.commands.PlayerCommandServices
import com.willfp.ecoquests.commands.TaskStateServices
import com.willfp.ecoquests.commands.ecoQuestsCommand
import com.willfp.ecoquests.commands.questsCommand
import com.willfp.ecoquests.core.api.CategoryProgressAdapter
import com.willfp.ecoquests.core.api.EcoQuestsServices
import com.willfp.ecoquests.core.api.QuestProgressAdapter
import com.willfp.ecoquests.core.api.QuestResetsAdapter
import com.willfp.ecoquests.core.api.TaskProgressAdapter
import com.willfp.ecoquests.core.error.LoadReport
import com.willfp.ecoquests.core.event.BukkitEventDispatcher
import com.willfp.ecoquests.core.lifecycle.LifecycleManager
import com.willfp.ecoquests.core.persistence.QuestDataKeys
import com.willfp.ecoquests.core.placeholders.PlaceholderRegistrar
import com.willfp.ecoquests.core.registry.CategoryOptions
import com.willfp.ecoquests.core.registry.ConfigDrivenRegistry
import com.willfp.ecoquests.libreforge.LibreforgeRegistrations
import com.willfp.ecoquests.quests.integration.AutoStartTick
import com.willfp.ecoquests.quests.integration.LimitListener
import com.willfp.ecoquests.quests.integration.LuckPermsIntegration
import com.willfp.ecoquests.quests.integration.QuestLoader
import com.willfp.ecoquests.quests.integration.QuestPlaceholders
import com.willfp.ecoquests.quests.integration.QuestSettings
import com.willfp.ecoquests.quests.integration.QuestTotalPlaceholders
import com.willfp.ecoquests.quests.integration.ResetTick
import com.willfp.ecoquests.quests.integration.TaskAccumulators
import com.willfp.ecoquests.quests.service.CategoryProgressService
import com.willfp.ecoquests.quests.service.LimitService
import com.willfp.ecoquests.quests.service.ProgressService
import com.willfp.ecoquests.quests.service.Quest
import com.willfp.ecoquests.quests.service.QuestService
import com.willfp.ecoquests.quests.service.QuestStores
import com.willfp.ecoquests.quests.service.QuestTask
import com.willfp.ecoquests.quests.service.QuestTaskFactory
import com.willfp.ecoquests.quests.service.ResetService
import com.willfp.ecoquests.quests.service.StartService
import com.willfp.ecoquests.quests.service.TaskProgressService
import com.willfp.ecoquests.quests.service.TaskRotationService
import com.willfp.ecoquests.quests.service.VisibilityService
import com.willfp.ecoquests.quests.ui.CategoryIcons
import com.willfp.ecoquests.quests.ui.QuestAnnouncements
import com.willfp.ecoquests.quests.ui.QuestIcons
import com.willfp.ecoquests.quests.ui.QuestText
import com.willfp.ecoquests.quests.ui.menu.CategoriesMenu
import com.willfp.ecoquests.quests.ui.menu.CompletedQuestsMenu
import com.willfp.ecoquests.quests.ui.menu.QuestMenus
import com.willfp.ecoquests.quests.ui.menu.QuestNavigation
import com.willfp.ecoquests.tasks.TaskGainXpDisplay
import com.willfp.ecoquests.tasks.TaskGainXpServices
import com.willfp.ecoquests.tasks.integration.TaskLoader
import com.willfp.ecoquests.tasks.service.TaskService
import com.willfp.ecoquests.tasks.service.TaskTemplate
import java.time.Clock
import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerToggle
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.ui.placeholder.placeholderContext

/** Composition root: wiring only. */
class EcoQuestsPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val keys = QuestDataKeys(this)
    private val settings = QuestSettings(this)
    private val stores = QuestStores()
    private val clock = Clock.systemUTC()
    private val wiring = Wiring()

    private val taskRegistry = ConfigDrivenRegistry<TaskTemplate>(
        id = "task",
        directory = "tasks",
        displayName = "tasks",
        loader = TaskLoader(),
        report = report
    )
    private val tasks = TaskService(taskRegistry)

    private val categoryRegistry = ConfigDrivenRegistry<QuestCategory>(
        id = "category",
        directory = "categories",
        displayName = "categories",
        loader = CategoryLoader(),
        report = report,
        options = CategoryOptions(supportsSharing = false)
    )
    private val questCategories = CategoryService(categoryRegistry)

    private val questRegistry = ConfigDrivenRegistry<Quest>(
        id = "quest",
        directory = "quests",
        displayName = "quests",
        loader = QuestLoader(keys, questCategories, tasks),
        report = report,
        options = CategoryOptions(supportsSharing = false, onBeforeReload = wiring::releaseQuests)
    )
    private val quests = QuestService(questRegistry)

    private val rotation = TaskRotationService(
        server = stores.server,
        tasks = tasks,
        factory = QuestTaskFactory(keys),
        accumulatorFor = wiring::accumulatorFor,
        logger = logger
    )
    private val progress = ProgressService(
        quests = quests,
        stores = stores,
        rotation = rotation,
        events = BukkitEventDispatcher,
        clock = clock,
        onComplete = wiring::onQuestCompleted
    )
    private val categoryProgress = CategoryProgressService(quests, progress, BukkitEventDispatcher)
    private val taskProgress = TaskProgressService(
        store = stores.tasks,
        progress = progress,
        events = BukkitEventDispatcher,
        evaluate = { player, expression -> evaluateExpression(expression, placeholderContext(player = player)) },
        logger = logger
    )
    private val accumulators = TaskAccumulators(this, progress, taskProgress)
    private val resets = ResetService(stores.server, rotation, BukkitEventDispatcher, clock)
    private val limits = LimitService(settings::maxActiveQuests) { progress.activeQuests(it).size }
    private val start = StartService(quests, progress, limits) { player, quest ->
        quest.effects.startConditions.areMet(player.toDispatcher(), EmptyProvidedHolder)
    }
    private val visibility = VisibilityService(quests, progress, start)

    private val text = QuestText(this, progress, taskProgress, rotation, resets)
    private val navigation = Navigation()
    private val questIcons = QuestIcons(this, settings, progress, start, text, navigation)
    private val categoryIcons = CategoryIcons(this, categoryProgress, progress, navigation)
    private val categoriesMenu = CategoriesMenu(this, settings, categoryIcons, navigation)
    private val questMenus = QuestMenus(this, settings, visibility, questIcons, categoriesMenu, navigation)
    private val completedMenu = CompletedQuestsMenu(this, visibility, questIcons, navigation)

    private val progressToggle = PlayerToggle(keys.taskGainXpDisplayEnabled)
    private val taskGainXpDisplay = TaskGainXpDisplay(
        plugin = this,
        services = TaskGainXpServices(quests, progress, rotation, taskProgress),
        text = text,
        toggle = progressToggle
    )

    private val commandServices = CommandServices(
        quests,
        tasks,
        questCategories,
        progress,
        TaskStateServices(rotation, taskProgress),
        PlayerCommandServices(resets, navigation, progressToggle)
    )

    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val lifecycle = LifecycleManager(
        this,
        listOf(AutoStartTick(this, start, settings), ResetTick(quests, resets))
    )

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(
        taskRegistry,
        categoryRegistry,
        questRegistry
    )

    override fun handleEnable() {
        LibreforgeRegistrations(quests, questCategories, progress, categoryProgress, rotation, taskProgress).register()

        server.servicesManager.register(
            EcoQuestsApi::class.java,
            EcoQuestsServices(
                content = EcoQuestsServices.Content(quests, questCategories, tasks),
                players = EcoQuestsServices.Players(
                    progress = QuestProgressAdapter(quests, progress, start),
                    taskProgress = TaskProgressAdapter(quests, rotation, taskProgress),
                    categoryProgress = CategoryProgressAdapter(questCategories, categoryProgress),
                    resets = QuestResetsAdapter(quests, resets),
                    limits = limits
                ),
                menus = navigation
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        rotation.load(quests.getQuests())
        taskGainXpDisplay.reload()
        questIcons.rebuild(quests.getQuests())
        categoryIcons.rebuild(questCategories.getCategories())
        categoriesMenu.rebuild(questCategories.getCategories(), quests.getQuests())
        questMenus.rebuild(questCategories.getCategories(), quests.getQuests())
        completedMenu.rebuild()
        placeholderRegistrar.registerAll(
            listOf(
                QuestTotalPlaceholders(quests, progress),
                QuestPlaceholders(quests, progress, taskProgress, rotation, resets, text),
                CategoryPlaceholders(questCategories, categoryProgress)
            )
        )
        lifecycle.restart()

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun handleDisable() {
        lifecycle.stop()
    }

    override fun loadListeners(): List<Listener> = listOf(
        QuestAnnouncements(this, quests, text),
        taskGainXpDisplay,
        LimitListener(limits)
    )

    override fun getExternalProviderLoaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("LuckPerms") { LuckPermsIntegration(limits) }
    )

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        ecoQuestsCommand(commandServices, resets),
        questsCommand(commandServices, navigation)
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_quests") { quests.getQuests().size },
        EcoMetricsChart.SingleLine("total_tasks") { tasks.getTasks().size },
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

    /** Calls into services built after the ones that need them. */
    private inner class Wiring {
        fun accumulatorFor(task: QuestTask): Accumulator = accumulators.accumulatorFor(task)

        fun onQuestCompleted(player: Player, quest: Quest) {
            categoryProgress.onQuestCompleted(player, quest)
        }

        fun releaseQuests() {
            rotation.release()
            limits.invalidateAll()
        }
    }

    private inner class Navigation : QuestNavigation {
        override fun openQuests(player: Player) {
            questMenus.open(player)
        }

        override fun openCategory(player: Player, category: QuestCategoryApi) {
            questCategories.getCategory(category.id)?.let { questMenus.open(player, it) }
        }

        override fun openUncategorised(player: Player) {
            questMenus.openUncategorised(player)
        }

        override fun openCompleted(player: Player) {
            completedMenu.open(player)
        }

        override fun reopen(player: Player) {
            questMenus.reopen(player)
        }

        override fun invalidateLayout(player: Player) {
            questMenus.invalidateLayout(player)
        }
    }
}
