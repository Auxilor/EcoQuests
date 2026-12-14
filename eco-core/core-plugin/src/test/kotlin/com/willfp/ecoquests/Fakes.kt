package com.willfp.ecoquests

import com.willfp.ecoquests.api.quest.QuestGuiSettings
import com.willfp.ecoquests.api.quest.QuestResetSchedule
import com.willfp.ecoquests.categories.service.CategoryGui
import com.willfp.ecoquests.categories.service.QuestCategory
import com.willfp.ecoquests.core.event.EventDispatcher
import com.willfp.ecoquests.core.persistence.QuestKeys
import com.willfp.ecoquests.core.persistence.StateKeys
import com.willfp.ecoquests.core.registry.ConfigDrivenRegistry
import com.willfp.ecoquests.quests.service.Quest
import com.willfp.ecoquests.quests.service.QuestDisplay
import com.willfp.ecoquests.quests.service.QuestEffects
import com.willfp.ecoquests.quests.service.QuestRules
import com.willfp.ecoquests.quests.service.QuestService
import com.willfp.ecoquests.quests.service.TaskOption
import com.willfp.ecoquests.tasks.service.TaskService
import com.willfp.ecoquests.tasks.service.TaskTemplate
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

@Suppress("LongParameterList")
fun quest(
    id: String = "miner",
    category: QuestCategory? = null,
    pool: List<TaskTemplate> = listOf(template()),
    taskAmount: Int = pool.size,
    resetTime: Int = -1,
    schedule: QuestResetSchedule? = null,
    autoStarts: Boolean = false,
    gui: QuestGuiSettings = gui(),
    xp: String = "10"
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
    rules = QuestRules(
        announcesStart = false,
        autoStarts = autoStarts,
        resetTime = resetTime,
        resetSchedule = schedule,
        pool = pool.map { TaskOption(it, xp) },
        taskAmount = taskAmount
    ),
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
