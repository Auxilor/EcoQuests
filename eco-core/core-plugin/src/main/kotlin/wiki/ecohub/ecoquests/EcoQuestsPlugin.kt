package wiki.ecohub.ecoquests

import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecoquests.api.EcoQuestsApi
import wiki.ecohub.ecoquests.categories.integration.CategoryLoader
import wiki.ecohub.ecoquests.categories.integration.CategoryPlaceholders
import wiki.ecohub.ecoquests.categories.service.CategoryService
import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.commands.CommandServices
import wiki.ecohub.ecoquests.commands.PlayerCommandServices
import wiki.ecohub.ecoquests.commands.TaskStateServices
import wiki.ecohub.ecoquests.commands.ecoQuestsCommand
import wiki.ecohub.ecoquests.commands.questsCommand
import wiki.ecohub.ecoquests.core.api.CategoryProgressAdapter
import wiki.ecohub.ecoquests.core.api.EcoQuestsServices
import wiki.ecohub.ecoquests.core.api.QuestProgressAdapter
import wiki.ecohub.ecoquests.core.api.QuestResetsAdapter
import wiki.ecohub.ecoquests.core.api.TaskProgressAdapter
import wiki.ecohub.ecoquests.core.error.LoadReport
import wiki.ecohub.ecoquests.core.event.BukkitEventDispatcher
import wiki.ecohub.ecoquests.core.lifecycle.LifecycleManager
import wiki.ecohub.ecoquests.core.persistence.QuestDataKeys
import wiki.ecohub.ecoquests.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecoquests.core.registry.CategoryOptions
import wiki.ecohub.ecoquests.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoquests.effectssystem.EffectsSystemRegistrations
import wiki.ecohub.ecoquests.global.integration.GlobalQuestUpdates
import wiki.ecohub.ecoquests.global.integration.GlobalSyncTick
import wiki.ecohub.ecoquests.global.service.GlobalContributions
import wiki.ecohub.ecoquests.global.service.GlobalGoals
import wiki.ecohub.ecoquests.global.service.GlobalQuests
import wiki.ecohub.ecoquests.global.service.GlobalRewards
import wiki.ecohub.ecoquests.global.service.GlobalServers
import wiki.ecohub.ecoquests.global.service.GlobalShares
import wiki.ecohub.ecoquests.global.service.GlobalSync
import wiki.ecohub.ecoquests.global.service.GlobalTasks
import wiki.ecohub.ecoquests.quests.integration.AutoStartTick
import wiki.ecohub.ecoquests.quests.integration.LimitListener
import wiki.ecohub.ecoquests.quests.integration.LuckPermsIntegration
import wiki.ecohub.ecoquests.quests.integration.QuestLoader
import wiki.ecohub.ecoquests.quests.integration.QuestPlaceholders
import wiki.ecohub.ecoquests.quests.integration.QuestSettings
import wiki.ecohub.ecoquests.quests.integration.QuestTotalPlaceholders
import wiki.ecohub.ecoquests.quests.integration.ResetTick
import wiki.ecohub.ecoquests.quests.integration.TaskAccumulators
import wiki.ecohub.ecoquests.quests.service.CategoryProgressService
import wiki.ecohub.ecoquests.quests.service.LimitService
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestCompletion
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.QuestStores
import wiki.ecohub.ecoquests.quests.service.QuestTask
import wiki.ecohub.ecoquests.quests.service.QuestTaskFactory
import wiki.ecohub.ecoquests.quests.service.ResetService
import wiki.ecohub.ecoquests.quests.service.StartService
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRequirements
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.ecoquests.quests.service.VisibilityService
import wiki.ecohub.ecoquests.quests.service.withoutGlobal
import wiki.ecohub.ecoquests.quests.ui.CategoryIcons
import wiki.ecohub.ecoquests.quests.ui.QuestAnnouncements
import wiki.ecohub.ecoquests.quests.ui.QuestIcons
import wiki.ecohub.ecoquests.quests.ui.QuestText
import wiki.ecohub.ecoquests.quests.ui.menu.CategoriesMenu
import wiki.ecohub.ecoquests.quests.ui.menu.CompletedQuestsMenu
import wiki.ecohub.ecoquests.quests.ui.menu.QuestMenus
import wiki.ecohub.ecoquests.quests.ui.menu.QuestNavigation
import wiki.ecohub.ecoquests.tasks.TaskGainXpDisplay
import wiki.ecohub.ecoquests.tasks.TaskGainXpServices
import wiki.ecohub.ecoquests.tasks.integration.TaskLoader
import wiki.ecohub.ecoquests.tasks.service.TaskService
import wiki.ecohub.ecoquests.tasks.service.TaskTemplate
import wiki.ecohub.game.entity.player.PlayerToggle
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.IntegrationInfo
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.ui.placeholder.placeholderContext
import java.time.Clock
import wiki.ecohub.ecoquests.api.category.QuestCategory as QuestCategoryApi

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
        report = report
    )
    private val questCategories = CategoryService(categoryRegistry)

    private val questRegistry = ConfigDrivenRegistry<Quest>(
        id = "quest",
        directory = "quests",
        displayName = "quests",
        loader = QuestLoader(keys, questCategories, tasks),
        report = report,
        options = CategoryOptions(onBeforeReload = wiring::releaseQuests)
    )
    private val quests = QuestService(questRegistry)

    private val rotation = TaskRotationService(
        server = stores.server,
        tasks = tasks,
        factory = QuestTaskFactory(keys),
        accumulatorFor = wiring::accumulatorFor,
        logger = logger
    )

    private val globalServers = GlobalServers(keys.globalServers)
    private val globalShares = GlobalShares(stores.server, globalServers)
    private val globalQuests = GlobalQuests(
        tasks = GlobalTasks(
            server = stores.server,
            goals = GlobalGoals(stores.server, { evaluateExpression(it, placeholderContext()) }, logger),
            shares = globalShares
        ),
        server = stores.server,
        rotation = rotation,
        conditionsMet = ::meetsStartConditions
    )
    private val globalSync = GlobalSync(globalServers, globalShares, rotation, globalQuests)

    private val progress = ProgressService(
        quests = quests,
        stores = stores,
        rotation = rotation,
        events = BukkitEventDispatcher,
        clock = clock,
        global = globalQuests
    )
    private val completion = QuestCompletion(
        progress = progress,
        stores = stores,
        events = BukkitEventDispatcher,
        clock = clock,
        onComplete = wiring::onQuestCompleted
    )
    private val categoryProgress = CategoryProgressService(quests, progress, BukkitEventDispatcher)
    private val contributions = GlobalContributions(progress, rotation, BukkitEventDispatcher)
    private val taskProgress = TaskProgressService(
        store = stores.tasks,
        progress = progress,
        events = BukkitEventDispatcher,
        requirements = TaskRequirements(
            store = stores.tasks,
            progress = progress,
            evaluate = { player, expression -> evaluateExpression(expression, placeholderContext(player = player)) },
            logger = logger
        ),
        completion = completion,
        contributions = contributions
    )
    private val accumulators = TaskAccumulators(this, progress, taskProgress)
    private val resets = ResetService(stores.server, rotation, BukkitEventDispatcher, clock, globalQuests)
    private val limits = LimitService(settings::maxActiveQuests) { progress.activeQuests(it).withoutGlobal().size }
    private val start = StartService(quests, progress, limits, ::meetsStartConditions)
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

    private val globalUpdates = GlobalQuestUpdates(
        plugin = this,
        rotation = rotation,
        services = GlobalQuestUpdates.Services(
            quests = globalQuests,
            contributions = contributions,
            rewards = GlobalRewards(globalQuests, completion),
            sync = globalSync
        )
    )

    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val lifecycle = LifecycleManager(
        this,
        listOf(
            AutoStartTick(this, start, settings),
            ResetTick(quests, resets, globalUpdates),
            GlobalSyncTick(quests, globalSync)
        )
    )

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(
        taskRegistry,
        categoryRegistry,
        questRegistry
    )

    override fun handleEnable() {
        EffectsSystemRegistrations(
            quests,
            questCategories,
            progress,
            categoryProgress,
            rotation,
            taskProgress
        ).register()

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
        globalSync.prepare(quests.getQuests())
        resets.startGlobalTimers(quests.getQuests())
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
        @IntegrationInfo(description = "EcoQuests quest limits by permission")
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

    private fun meetsStartConditions(player: Player, quest: Quest): Boolean =
        quest.effects.startConditions.areMet(player.toDispatcher(), EmptyProvidedHolder)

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
