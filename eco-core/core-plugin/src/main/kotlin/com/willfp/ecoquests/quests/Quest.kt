package com.willfp.ecoquests.quests

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.data.ServerProfile
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.eco.core.data.profile
import com.willfp.eco.core.gui.menu.Menu
import com.willfp.eco.core.gui.onLeftClick
import com.willfp.eco.core.gui.slot
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.builder.modify
import com.willfp.eco.core.placeholder.PlayerPlaceholder
import com.willfp.eco.core.placeholder.PlayerlessPlaceholder
import com.willfp.eco.core.placeholder.RegistrablePlaceholder
import com.willfp.eco.core.placeholder.context.placeholderContext
import com.willfp.eco.core.registry.KRegistrable
import com.willfp.eco.util.formatEco
import com.willfp.eco.util.lineWrap
import com.willfp.eco.util.toNiceString
import com.willfp.ecoquests.api.event.PlayerQuestCompleteEvent
import com.willfp.ecoquests.api.event.PlayerQuestStartEvent
import com.willfp.ecoquests.categories.Categories
import com.willfp.ecoquests.categories.Category
import com.willfp.ecoquests.global.Contribution
import com.willfp.ecoquests.global.GlobalQuest
import com.willfp.ecoquests.global.GlobalRound
import com.willfp.ecoquests.gui.QuestsGUI
import com.willfp.ecoquests.tasks.Task
import com.willfp.ecoquests.tasks.TaskTemplate
import com.willfp.ecoquests.tasks.Tasks
import com.willfp.ecoquests.util.fillFrom
import com.willfp.ecoquests.util.formatDuration
import com.willfp.ecoquests.util.getItemOrDefault
import com.willfp.ecoquests.util.randomlyPick
import com.willfp.libreforge.EmptyProvidedHolder
import com.willfp.libreforge.ViolationContext
import com.willfp.libreforge.conditions.Conditions
import com.willfp.libreforge.effects.Effects
import com.willfp.libreforge.effects.executors.impl.NormalExecutorFactory
import com.willfp.libreforge.toDispatcher
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.time.Instant
import kotlin.random.Random

val currentTimeMinutes: Int
    get() = (System.currentTimeMillis() / 1000 / 60).toInt()

class Quest(
    private val plugin: EcoPlugin,
    override val id: String,
    val config: Config
) : KRegistrable {
    val name = config.getFormattedString("name")

    val category: Category? = runCatching { config.getString("category") }
        .getOrElse { "" }
        .takeIf { it.isNotBlank() }
        ?.let { categoryId ->
            Categories[categoryId].also { cat ->
                if (cat == null) {
                    plugin.logger.warning("Quest $id references unknown category '$categoryId'")
                }
            }
        }

    val announcesStart = config.getBool("announce-start")

    val autoStarts = config.getBool("auto-start")

    /**
     * The progress shared by the whole server, or null if every player has their own.
     */
    val global: GlobalQuest? = if (config.getBoolOrNull("global") == true) GlobalQuest(this) else null

    val isGlobal: Boolean
        get() = global != null

    private val guiItem = Items.lookup(config.getString("gui.item")).item

    private val startedGuiItem = config.getItemOrDefault(path = "gui.started-item", default = guiItem)

    private val completedGuiItem = config.getItemOrDefault(path = "gui.completed-item", default = guiItem)

    private val lockedGuiItem = config.getItemOrDefault(path = "gui.locked-item", default = guiItem)

    private fun guiItemFor(player: Player) = when {
        hasCompleted(player) || global?.isComplete == true -> completedGuiItem
        hasStarted(player) -> startedGuiItem
        !meetsStartConditions(player) -> lockedGuiItem
        else -> guiItem
    }

    val slot = slot({ player, _ ->
        guiItemFor(player).clone().modify {
            addLoreLines(
                addPlaceholdersInto(
                    plugin.configYml.getStrings("quests.icon.lore"),
                    player
                )
            )

            addLoreLines(
                startConditions.getNotMetLines(player.toDispatcher(), EmptyProvidedHolder)
            )

            if (
                plugin.configYml.getBool("gui.click-to-start") &&
                isStartableBy(player)
            ) {
                addLoreLines(
                    addPlaceholdersInto(
                        plugin.configYml.getStrings("quests.icon.click-to-start-lore"),
                        player
                    )
                )
            }

            setDisplayName(
                addPlaceholdersInto(
                    listOf(plugin.configYml.getString("quests.icon.name")),
                    player
                ).first()
            )
        }
    }) {
        onLeftClick { player, _, _, menu ->
            tryStartFromGui(player, menu)
        }
    }

    val showsInGui = config.getBool("gui.enabled")

    val alwaysInGUI = config.getBool("gui.always")

    val hidesLocked = config.getBoolOrNull("gui.hide-locked") == true

    // Absent = auto-placed. Coordinates are absolute menu coords; validated
    // against gui.quest-area bounds once at GUI reload (see QuestLayout).
    val position: QuestPosition? = config.getSubsectionOrNull("gui.position")?.let {
        QuestPosition(it.getInt("page"), it.getInt("row"), it.getInt("column"))
    }

    // NEW — keep the quest visible in the main GUI after completion, in its
    // normal slot, instead of only appearing in PreviousQuestsGUI.
    val showsCompleted: Boolean = config.getBoolOrNull("gui.show-completed") ?: false

    private val lastResetTimeKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_last_reset_time"),
        PersistentDataKeyType.INT,
        0
    )

    private val resetEpochKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_reset_epoch"),
        PersistentDataKeyType.INT,
        0
    )

    private val globalRoundKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_global_round"),
        PersistentDataKeyType.STRING_LIST,
        emptyList()
    )

    private val sharedRound: GlobalRound?
        get() = GlobalRound.parse(ServerProfile.load().read(globalRoundKey))

    @Volatile
    private var boundTasksEpoch = maxOf(a = sharedRound?.epoch ?: 0, b = ServerProfile.load().read(resetEpochKey))

    private val resetTime = config.getInt("reset-time")

    private val fixedResetSchedule = config.getSubsectionOrNull("reset-schedule")?.let { scheduleConfig ->
        runCatching {
            FixedResetSchedule.parse(
                type = scheduleConfig.getString("type"),
                time = scheduleConfig.getString("time"),
                day = runCatching { scheduleConfig.getString("day") }.getOrNull(),
                timezone = runCatching { scheduleConfig.getString("timezone") }.getOrNull()
            )
        }.onFailure { error ->
            plugin.logger.warning("Quest $id has an invalid reset-schedule: ${error.message}. Falling back to reset-time.")
        }.getOrNull()
    }

    val isResettable: Boolean
        get() = fixedResetSchedule != null || resetTime >= 0

    val minutesUntilReset: Int
        get() {
            fixedResetSchedule?.let { schedule ->
                return (schedule.nextResetMinute(Instant.now()) - currentTimeMinutes)
                    .coerceAtMost(Int.MAX_VALUE.toLong())
                    .toInt()
            }

            return if (resetTime < 0) {
                Int.MAX_VALUE
            } else {
                val previousTime = ServerProfile.load().read(lastResetTimeKey)

                resetTime - currentTimeMinutes + previousTime
            }
        }

    // The pool of available tasks to pick from
    private val availableTasks = config.getSubsections("tasks")
        .mapNotNull {
            Tasks[it.getString("task")]
                ?.create(this, it.getString("xp"))
        }

    // The amount of tasks to use from the pool
    val taskAmount = config.getInt("task-amount").let {
        if (it < 0) {
            availableTasks.size
        } else {
            it.coerceAtMost(availableTasks.size)
        }
    }

    private val savedTasksKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_tasks"),
        PersistentDataKeyType.STRING_LIST,
        emptyList()
    )

    // The tasks that are actually in use
    @Volatile
    var tasks = run {
        if (taskAmount == availableTasks.size) {
            // If taskAmount is equal to availableTasks.size then tasks are ordered as configured
            availableTasks.take(taskAmount)
        } else {
            // If taskAmount is less than availableTasks.size then tasks are selected and ordered randomly,
            // and the selection is kept until the quest resets.
            (loadTasks()?.takeIf { isResettable || it.isInPool() }
                ?: availableTasks.randomlyPick(taskAmount, taskPicker(boundTasksEpoch)))
                .also { saveTasks(it) }
        }
    }
        private set

    init {
        if (isGlobal) {
            saveTasks()
        }
    }

    private val hasStartedKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_has_started"),
        PersistentDataKeyType.BOOLEAN,
        false
    )

    private val startedTimeKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_started_time"),
        PersistentDataKeyType.INT,
        Int.MAX_VALUE
    )

    private val startedEpochKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_started_epoch"),
        PersistentDataKeyType.INT,
        0
    )

    private val hasCompletedKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_has_completed"),
        PersistentDataKeyType.BOOLEAN,
        false
    )

    private val completedTimeKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_completed_time"),
        PersistentDataKeyType.INT,
        Int.MAX_VALUE
    )

    private val completedEpochKey = PersistentDataKey(
        plugin.createNamespacedKey("quest_${id}_completed_epoch"),
        PersistentDataKeyType.INT,
        0
    )

    private val rewardMessages = config.getStrings("reward-messages")

    private val rewards = Effects.compileChain(
        config.getSubsections("rewards"),
        NormalExecutorFactory.create(),
        ViolationContext(plugin, "quest $id rewards")
    )

    private val startEffects = Effects.compileChain(
        config.getSubsections("start-effects"),
        NormalExecutorFactory.create(),
        ViolationContext(plugin, "quest $id start-effects")
    )

    private val startConditions = Conditions.compile(
        config.getSubsections("start-conditions"),
        ViolationContext(plugin, "quest $id start-conditions")
    )

    private val placeholders = listOf(
        PlayerlessPlaceholder(plugin, "quest_${id}_name") {
            this.name
        },

        PlayerPlaceholder(plugin, "quest_${id}_description") {
            this.getDescription(it).joinToString(" ")
        },

        PlayerlessPlaceholder(plugin, "quest_${id}_tasks") {
            this.tasks.size.toNiceString()
        },

        PlayerPlaceholder(plugin, "quest_${id}_started") {
            hasStarted(it).toNiceString()
        },

        PlayerPlaceholder(plugin, "quest_${id}_completed") {
            hasCompleted(it).toNiceString()
        },

        PlayerPlaceholder(plugin, "quest_${id}_tasks_completed") {
            this.tasks.count { t -> t.hasCompleted(it) }.toNiceString()
        },

        PlayerlessPlaceholder(plugin, "quest_${id}_time_until_reset") {
            formatDuration(this.minutesUntilReset)
        },

        PlayerPlaceholder(plugin, "quest_${id}_time_since_start") {
            if (hasStarted(it)) formatDuration(this.getTimeSinceStart(it)) else ""
        },

        PlayerPlaceholder(plugin, "quest_${id}_time_since_completed") {
            if (hasCompleted(it)) formatDuration(this.getTimeSinceCompletion(it)) else ""
        },

        PlayerPlaceholder(plugin, "quest_${id}_time_since") {
            if (hasCompleted(it)) {
                plugin.langYml.getString("time-since.completed")
                    .replace("%time%", formatDuration(this.getTimeSinceCompletion(it)))
                    .formatEco(it)
            } else if (hasStarted(it)) {
                plugin.langYml.getString("time-since.started")
                    .replace("%time%", formatDuration(this.getTimeSinceStart(it)))
                    .formatEco(it)
            } else {
                plugin.langYml.getString("time-since.never")
                    .formatEco(it)
            }
        }
    ) + global?.let { globalPlaceholders(it) }.orEmpty() +
        (1..tasks.size.coerceAtLeast(taskAmount)).flatMap { taskPlaceholders(it) }

    private val allPlaceholders: List<RegistrablePlaceholder>
        get() = placeholders + (availableTasks + tasks).flatMap { it.placeholders }

    private fun taskPlaceholders(number: Int): List<RegistrablePlaceholder> {
        fun placeholder(suffix: String, value: (Task, Player) -> String) =
            PlayerPlaceholder(plugin, "quest_${id}_task_${number}_$suffix") { player ->
                tasks.getOrNull(number - 1)?.let { value(it, player) }.orEmpty()
            }

        fun contribution(suffix: String, value: (Contribution) -> Double) =
            placeholder(suffix) { task, player ->
                value(task.global?.getContribution(player) ?: Contribution.NONE).toNiceString()
            }.takeIf { isGlobal }

        return listOfNotNull(
            placeholder("required_xp") { task, player -> task.getExperienceRequired(player).toNiceString() },
            placeholder("xp") { task, player -> task.getExperience(player).toNiceString() },
            placeholder("description") { task, player -> task.getDescription(player) },
            placeholder("completed") { task, player -> task.hasCompleted(player).toNiceString() },
            placeholder("completed_description") { task, player -> task.getCompletedDescription(player) },
            contribution("contribution") { it.xp },
            contribution("contribution_percent") { it.percent }
        )
    }

    private fun globalPlaceholders(globalQuest: GlobalQuest): List<RegistrablePlaceholder> = listOf(
        PlayerPlaceholder(plugin, "quest_${id}_contributed") {
            globalQuest.hasContributed(it).toNiceString()
        },

        PlayerPlaceholder(plugin, "quest_${id}_contribution") {
            globalQuest.getContribution(it).xp.toNiceString()
        },

        PlayerPlaceholder(plugin, "quest_${id}_contribution_percent") {
            globalQuest.getContribution(it).percent.toNiceString()
        }
    )

    override fun onRegister() {
        allPlaceholders.forEach { it.register() }

        for (task in tasks) {
            task.bind()
        }

        initGlobalStartTime()
    }

    private fun initGlobalStartTime() {
        if (isGlobal && ServerProfile.load().read(lastResetTimeKey) == 0) {
            ServerProfile.load().write(lastResetTimeKey, currentTimeMinutes)
        }
    }

    override fun onRemove() {
        if (!isGlobal) {
            saveTasks()
        }

        allPlaceholders.forEach { it.unregister() }

        for (task in tasks) {
            task.unbind()
        }
    }

    fun getTask(template: TaskTemplate): Task? {
        return tasks.firstOrNull { it.template == template }
    }

    fun getDescription(player: Player): List<String> {
        val descriptions = config.getStringsOrNull("description")
            ?: listOfNotNull(config.getStringOrNull("description"))
        return addPlaceholdersInto(descriptions, player, expandDescription = false)
    }

    fun hasActive(player: OfflinePlayer): Boolean {
        val isRunning = global?.isComplete != true
        return isRunning && hasStarted(player) && !hasCompleted(player)
    }

    // Progress from an older epoch is stale, so a reset doesn't have to clear it
    // player by player. See reset().
    internal val resetEpoch: Int
        get() = if (isGlobal) boundTasksEpoch else ServerProfile.load().read(resetEpochKey)

    fun hasCompleted(player: OfflinePlayer): Boolean {
        return player.profile.read(hasCompletedKey)
            && player.profile.read(completedEpochKey) == resetEpoch
    }

    fun isUnlockedFor(player: Player): Boolean =
        !hidesLocked || meetsStartConditions(player)

    fun meetsStartConditions(player: Player): Boolean {
        return startConditions.areMet(player.toDispatcher(), EmptyProvidedHolder)
    }

    fun shouldStart(player: Player): Boolean =
        autoStarts && !hasStarted(player) && meetsStartConditions(player)

    fun hasStarted(player: OfflinePlayer): Boolean {
        if (isGlobal) {
            return player.player?.let { meetsStartConditions(it) } != false
        }

        return player.profile.read(hasStartedKey)
            && player.profile.read(startedEpochKey) == resetEpoch
    }

    fun reset(player: OfflinePlayer) {
        player.profile.write(hasStartedKey, false)
        player.profile.write(hasCompletedKey, false)
        global?.forgetContribution(player)

        for (task in tasks) {
            task.reset(player)
        }
    }

    fun isStartableBy(player: Player): Boolean {
        return !hasCompleted(player) && !hasStarted(player) && meetsStartConditions(player)
            && !Quests.hasReachedMaxActiveQuests(player)
    }

    fun tryStartFromGui(player: Player, menu: Menu) {
        if (!plugin.configYml.getBool("gui.click-to-start")) {
            return
        }

        if (hasCompleted(player)) {
            player.sendMessage(plugin.langYml.getMessage("cannot-start-completed"))
            return
        }

        if (hasStarted(player)) {
            player.sendMessage(plugin.langYml.getMessage("already-started"))
            return
        }

        if (!meetsStartConditions(player)) {
            player.sendMessage(plugin.langYml.getMessage("cannot-start-conditions"))
            return
        }

        if (Quests.hasReachedMaxActiveQuests(player)) {
            player.sendMessage(plugin.langYml.getMessage("max-active-quests"))
            return
        }

        start(player)

        player.sendMessage(
            plugin.langYml.getMessage("started-quest-self")
                .replace("%quest%", name)
        )

        QuestsGUI.invalidateLayout(player)
        menu.refresh(player)
    }

    fun start(player: Player) {
        if (isGlobal || hasStarted(player) || hasCompleted(player)) {
            return
        }

        startEffects?.trigger(player.toDispatcher())
        player.profile.write(hasStartedKey, true)
        player.profile.write(startedTimeKey, currentTimeMinutes)
        player.profile.write(startedEpochKey, resetEpoch)

        // Reset tasks to generate new xp requirements
        for (task in tasks) {
            task.reset(player)
        }

        Bukkit.getPluginManager().callEvent(PlayerQuestStartEvent(player, this))
    }

    fun getTimeSinceStart(player: OfflinePlayer): Int {
        if (isGlobal) {
            return currentTimeMinutes - ServerProfile.load().read(lastResetTimeKey)
        }

        return currentTimeMinutes - player.profile.read(startedTimeKey)
    }

    fun getTimeSinceCompletion(player: OfflinePlayer): Int {
        return currentTimeMinutes - player.profile.read(completedTimeKey)
    }

    fun getTimeSincePlaceholder(player: Player): String {
        return if (hasCompleted(player)) {
            plugin.langYml.getString("time-since.completed")
                .replace("%time%", formatDuration(this.getTimeSinceCompletion(player)))
                .formatEco(player)
        } else if (hasStarted(player)) {
            plugin.langYml.getString("time-since.started")
                .replace("%time%", formatDuration(this.getTimeSinceStart(player)))
                .formatEco(player)
        } else {
            plugin.langYml.getString("time-since.never")
                .formatEco(player)
        }
    }

    fun resetIfNeeded() {
        if (!isResettable) {
            return
        }

        val lastResetTime = ServerProfile.load().read(lastResetTimeKey)
        val shouldReset = fixedResetSchedule?.let { schedule ->
            schedule.previousResetMinute(Instant.now()) > lastResetTime
        } ?: (minutesUntilReset <= 0)

        if (!shouldReset) {
            return
        }

        reset()
    }

    fun reset() {
        // Bumping the epoch invalidates every player's progress at once; each player's
        // own keys are rewritten lazily, when they next start the quest. Clearing them here
        // instead meant one database transaction per key per player on the entire roster,
        // online and offline, every time a quest reset. The time is kept for
        // minutesUntilReset, which still schedules off the clock.
        ServerProfile.load().write(lastResetTimeKey, currentTimeMinutes)
        startNextEpoch { availableTasks.randomlyPick(taskAmount, taskPicker(it)) }
    }

    private fun taskPicker(epoch: Int): Random =
        if (isGlobal) Random("$id:$epoch".hashCode()) else Random

    private fun replaceTasks(newTasks: List<Task>) {
        // Unbind old tasks
        for (task in tasks) {
            task.unbind()
            task.placeholders.forEach { it.unregister() }
        }

        tasks = newTasks

        allPlaceholders.forEach { it.register() }

        // Bind new tasks
        for (task in tasks) {
            task.bind()
        }
    }

    /**
     * Fetch the shared state of a global quest again, so that progress and resets on other
     * servers show here. Blocks on the database.
     *
     * The reset time is read last: a new round with the old time would reset the quest twice.
     */
    internal fun refreshGlobal() {
        val globalQuest = global ?: return
        val profile = ServerProfile.load()

        for (key in listOf(globalRoundKey, lastResetTimeKey)) {
            profile.invalidate(key)
            profile.read(key)
        }

        globalQuest.refresh()
    }

    /**
     * Use the epoch and tasks another server picked when it reset this global quest. Its reset
     * only shows here once this has run, so XP never counts towards the wrong tasks.
     */
    internal fun adoptSharedRound() {
        val round = sharedRound?.takeIf { isGlobal } ?: return

        if (taskAmount != availableTasks.size && round.tasks != tasks.serialize()) {
            loadTasks(round.tasks)
                ?.takeIf { it.serialize() != tasks.serialize() }
                ?.let { replaceTasks(it) }
        }

        boundTasksEpoch = round.epoch
    }

    /**
     * Contributors to a global quest are still owed their rewards if the goal was reached just
     * before the reset.
     */
    fun resetForAllPlayers() {
        startNextEpoch { tasks }
    }

    private fun startNextEpoch(pickTasks: (epoch: Int) -> List<Task>) {
        global?.finishIfComplete()

        val epoch = maxOf(a = resetEpoch, b = sharedRound?.takeIf { isGlobal }?.epoch ?: 0) + 1
        ServerProfile.load().write(resetEpochKey, epoch)

        val nextTasks = pickTasks(epoch)

        if (nextTasks !== tasks) {
            replaceTasks(nextTasks)
        }

        boundTasksEpoch = epoch
        saveTasks()
    }

    private fun readSavedTasks(): List<String> =
        sharedRound?.takeIf { isGlobal && it.epoch == boundTasksEpoch }?.tasks
            ?: ServerProfile.load().read(savedTasksKey)

    private fun loadTasks(serialized: List<String> = readSavedTasks()): List<Task>? {
        if (serialized.isEmpty()) {
            return null
        }

        val savedTasks = mutableListOf<Task>()

        for (s in serialized) {
            val split = s.split(":", limit = 2)
            if (split.size != 2) {
                plugin.logger.warning("Quest $id has a malformed saved task '$s', skipping it.")
                continue
            }
            val taskId = split[0]
            val xpExpr = split[1]

            val template = Tasks[taskId] ?: continue

            savedTasks += template.create(this, xpExpr)
        }

        return savedTasks.fillFrom(availableTasks, amount = serialized.size.coerceAtMost(taskAmount)) { it.template }
    }

    private fun List<Task>.isInPool(): Boolean {
        return size == taskAmount && all { task ->
            availableTasks.any { it.template == task.template && it.xpExpr == task.xpExpr }
        }
    }

    private fun List<Task>.serialize(): List<String> = map { "${it.template.id}:${it.xpExpr}" }

    private fun saveTasks(tasks: List<Task> = this.tasks) {
        val serialized = tasks.serialize()

        if (isGlobal) {
            saveIfChanged(globalRoundKey, GlobalRound(boundTasksEpoch, serialized).serialize())
        } else {
            saveIfChanged(savedTasksKey, serialized)
        }
    }

    private fun saveIfChanged(key: PersistentDataKey<List<String>>, value: List<String>) {
        val profile = ServerProfile.load()

        if (profile.read(key) != value) {
            profile.write(key, value)
        }
    }

    fun checkCompletion(player: Player): Boolean {
        // Check if the player has completed the Quest before
        if (hasCompleted(player)) {
            return true
        }

        if (tasks.all { it.hasCompleted(player) }) {
            complete(player)
            return true
        }

        return false
    }

    /**
     * Complete the quest for [player]. A late reward for an older [epoch] doesn't undo their
     * completion of the current one.
     */
    internal fun complete(player: Player, epoch: Int = resetEpoch) {
        if (!hasCompleted(player)) {
            player.profile.write(hasCompletedKey, true)
            player.profile.write(completedTimeKey, currentTimeMinutes)
            player.profile.write(completedEpochKey, epoch)
        }

        rewards?.trigger((global?.getContribution(player) ?: Contribution.NONE).createTrigger(player))

        Bukkit.getPluginManager().callEvent(PlayerQuestCompleteEvent(player, this))
        category?.checkAndComplete(player)
    }

    private fun List<String>.addMargin(margin: Int): List<String> {
        return this.map { s -> " ".repeat(margin) + s }
    }

    fun addPlaceholdersInto(
        strings: List<String>,
        player: Player
    ): List<String> = addPlaceholdersInto(strings, player, expandDescription = true)

    private fun addPlaceholdersInto(
        strings: List<String>,
        player: Player,
        expandDescription: Boolean
    ): List<String> {
        val contribution = global?.getContribution(player) ?: Contribution.NONE
        val quest = this // I just hate the @ notation kotlin uses
        fun String.addPlaceholders() = this
            .replace("%quest%", quest.name)
            .replace("%category%", quest.category?.name ?: plugin.langYml.getString("no-category"))
            .replace("%time_until_reset%", formatDuration(quest.minutesUntilReset))
            .replace("%time_since%", getTimeSincePlaceholder(player))
            .replace("%contribution%", contribution.xp.toNiceString())
            .replace("%contribution_percent%", contribution.percent.toNiceString())

        // Replace multi-line placeholders.
        val processed = strings.flatMap { s ->
            val margin = s.length - s.trimStart().length

            if (s.contains("%rewards%")) {
                rewardMessages
                    .addMargin(margin)
            } else if (s.contains("%tasks%")) {
                tasks.map { task -> task.getCompletedDescription(player) }
                    .addMargin(margin)
            } else if (expandDescription && s.contains("%description%")) {
                getDescription(player)
                    .addMargin(margin)
            } else {
                listOf(s)
            }
        }.map { it.addPlaceholders() }

        return processed.formatEco(
            placeholderContext(
                player = player
            )
        ).lineWrap(plugin.configYml.getInt("quests.icon.line-wrap"), true)
    }
}
