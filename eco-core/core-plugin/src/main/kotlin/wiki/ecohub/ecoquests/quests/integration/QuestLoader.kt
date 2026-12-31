package wiki.ecohub.ecoquests.quests.integration

import wiki.ecohub.ecoquests.api.quest.QuestGuiPosition
import wiki.ecohub.ecoquests.api.quest.QuestGuiSettings
import wiki.ecohub.ecoquests.api.quest.QuestResetSchedule
import wiki.ecohub.ecoquests.categories.service.CategoryService
import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.core.error.LoadContext
import wiki.ecohub.ecoquests.core.persistence.QuestDataKeys
import wiki.ecohub.ecoquests.core.registry.ConfigLoader
import wiki.ecohub.ecoquests.quests.model.parseResetSchedule
import wiki.ecohub.ecoquests.quests.model.taskAmountOf
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestDisplay
import wiki.ecohub.ecoquests.quests.service.QuestEffects
import wiki.ecohub.ecoquests.quests.service.QuestRules
import wiki.ecohub.ecoquests.quests.service.TaskOption
import wiki.ecohub.ecoquests.tasks.service.TaskService
import wiki.ecohub.config.Config
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects

class QuestLoader(
    private val keys: QuestDataKeys,
    private val categories: CategoryService,
    private val tasks: TaskService
) : ConfigLoader<Quest> {
    override fun load(id: String, config: Config, context: LoadContext): Quest {
        val pool = pool(config, context)

        return Quest(
            id = id,
            category = category(config, context),
            display = QuestDisplay(
                name = config.getFormattedString("name"),
                description = config.getStringsOrNull("description")
                    ?: listOfNotNull(config.getStringOrNull("description")),
                rewardMessages = config.getStrings("reward-messages"),
                gui = gui(config),
                look = QuestGuiLooks.read(config),
                gainXp = config.getSubsectionOrNull("gain-xp")
            ),
            rules = QuestRules(
                announcesStart = config.getBool("announce-start"),
                autoStarts = config.getBool("auto-start"),
                resetTime = config.getInt("reset-time"),
                resetSchedule = schedule(config, context),
                pool = pool,
                taskAmount = taskAmountOf(configured = config.getInt("task-amount"), poolSize = pool.size)
            ),
            effects = effects(config, context),
            keys = keys.forQuest(id, isGlobal = config.getBoolOrNull("global") == true)
        )
    }

    private fun category(config: Config, context: LoadContext): QuestCategory? {
        val id = runCatching { config.getString("category") }.getOrElse { "" }.takeIf { it.isNotBlank() }
            ?: return null

        return categories.getCategory(id) ?: context.unknown(param = "category", value = id, known = categories.ids())
    }

    private fun pool(config: Config, context: LoadContext): List<TaskOption> =
        config.getSubsections("tasks").mapNotNull { entry ->
            val taskId = entry.getString("task")
            val template = tasks.getTask(taskId)
                ?: context.unknown(param = "tasks.task", value = taskId, known = tasks.ids())

            template?.let { TaskOption(it, entry.getString("xp")) }
        }

    private fun schedule(config: Config, context: LoadContext): QuestResetSchedule? {
        val section = config.getSubsectionOrNull("reset-schedule") ?: return null

        return runCatching {
            parseResetSchedule(
                type = section.getString("type"),
                time = section.getString("time"),
                day = runCatching { section.getString("day") }.getOrNull(),
                timezone = runCatching { section.getString("timezone") }.getOrNull()
            )
        }.onFailure { error ->
            context.violation(
                param = "reset-schedule",
                message = "${error.message.orEmpty()}. Falling back to reset-time."
            )
        }.getOrNull()
    }

    private fun gui(config: Config) = QuestGuiSettings(
        isEnabled = config.getBool("gui.enabled"),
        isAlways = config.getBool("gui.always"),
        hidesLocked = config.getBoolOrNull("gui.hide-locked") == true,
        showsCompleted = config.getBoolOrNull("gui.show-completed") == true,
        position = config.getSubsectionOrNull("gui.position")?.let {
            QuestGuiPosition(page = it.getInt("page"), row = it.getInt("row"), column = it.getInt("column"))
        }
    )

    private fun effects(config: Config, context: LoadContext) = QuestEffects(
        rewards = Effects.compileChain(
            config.getSubsections("rewards"),
            NormalExecutorFactory.create(),
            context.violationContext.with("rewards")
        ),
        start = Effects.compileChain(
            config.getSubsections("start-effects"),
            NormalExecutorFactory.create(),
            context.violationContext.with("start-effects")
        ),
        startConditions = Conditions.compile(
            config.getSubsections("start-conditions"),
            context.violationContext.with("start-conditions")
        )
    )
}
