package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.api.quest.QuestGuiSettings
import wiki.ecohub.ecoquests.api.quest.QuestResetSchedule
import wiki.ecohub.ecoquests.categories.service.CategoryGui
import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.core.event.EventDispatcher
import wiki.ecohub.ecoquests.core.persistence.QuestKeys
import wiki.ecohub.ecoquests.core.persistence.StateKeys
import wiki.ecohub.ecoquests.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestDisplay
import wiki.ecohub.ecoquests.quests.service.QuestEffects
import wiki.ecohub.ecoquests.quests.service.QuestRules
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.TaskOption
import wiki.ecohub.ecoquests.tasks.service.TaskService
import wiki.ecohub.ecoquests.tasks.service.TaskTemplate
import io.mockk.every
import io.mockk.mockk
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import wiki.ecohub.core.registry.KRegistrable
import java.util.concurrent.CopyOnWriteArrayList

fun template(id: String = "mine"): TaskTemplate = TaskTemplate(
    id = id,
    description = "&fMine %xp%/%required-xp%",
    xpGainMethods = emptyList(),
    onComplete = null
)

fun category(id: String = "mining"): QuestCategory = QuestCategory(
    id = id,
    name = id.replaceFirstChar { it.uppercase() },
    gui = CategoryGui(showsInGui = true, position = null, item = mockk(), lore = emptyList()),
    effects = null
)

fun gui(
    isEnabled: Boolean = true,
    isAlways: Boolean = false,
    hidesLocked: Boolean = false,
    showsCompleted: Boolean = false
) = QuestGuiSettings(isEnabled, isAlways, hidesLocked, showsCompleted, position = null)

fun rules(
    pool: List<TaskOption> = options(template()),
    taskAmount: Int = pool.size,
    resetTime: Int = -1,
    schedule: QuestResetSchedule? = null,
    autoStarts: Boolean = false
) = QuestRules(
    announcesStart = false,
    autoStarts = autoStarts,
    resetTime = resetTime,
    resetSchedule = schedule,
    pool = pool,
    taskAmount = taskAmount
)

/** Every one of [tasks], each needing [xp]. */
fun options(vararg tasks: TaskTemplate, xp: String = "10"): List<TaskOption> = tasks.map { TaskOption(it, xp) }

fun quest(
    id: String = "miner",
    category: QuestCategory? = null,
    rules: QuestRules = rules(),
    gui: QuestGuiSettings = gui()
): Quest = Quest(
    id = id,
    category = category,
    display = QuestDisplay(
        name = id.replaceFirstChar { it.uppercase() },
        description = emptyList(),
        rewardMessages = emptyList(),
        gui = gui,
        look = mockk()
    ),
    rules = rules,
    effects = QuestEffects(rewards = null, start = null, startConditions = mockk()),
    keys = QuestKeys(
        started = StateKeys(mockk(), mockk(), mockk()),
        completed = StateKeys(mockk(), mockk(), mockk()),
        lastResetTime = mockk(),
        resetEpoch = mockk(),
        savedTasks = mockk()
    )
)

/** Records every event and cancels those [cancel] picks. */
class RecordingEvents(private val cancel: (Event) -> Boolean = { false }) : EventDispatcher {
    val fired = CopyOnWriteArrayList<Event>()

    override fun dispatch(event: Event): Boolean {
        fired += event

        if (cancel(event) && event is Cancellable) {
            event.isCancelled = true
        }

        return event !is Cancellable || !event.isCancelled
    }
}

/** A registry mock holding [values], found by ID. */
fun <T : KRegistrable> registryOf(vararg values: T): ConfigDrivenRegistry<T> = mockk {
    every { all() } returns values.toList()
    every { find(any()) } answers { values.firstOrNull { value -> value.id == firstArg<String?>() } }
    every { ids() } returns values.map { it.id }
}

fun questServiceOf(vararg quests: Quest): QuestService = QuestService(registryOf(*quests))

fun taskServiceOf(vararg tasks: TaskTemplate): TaskService = TaskService(registryOf(*tasks))
