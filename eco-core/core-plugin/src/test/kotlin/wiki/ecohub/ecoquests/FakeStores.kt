package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.core.persistence.LEGACY_TASK_EPOCH
import wiki.ecohub.ecoquests.core.persistence.QuestDataKeys
import wiki.ecohub.ecoquests.core.persistence.QuestKeys
import wiki.ecohub.ecoquests.core.persistence.StateKeys
import wiki.ecohub.ecoquests.core.persistence.TaskKeys
import wiki.ecohub.ecoquests.quests.service.QuestProgressStore
import wiki.ecohub.ecoquests.quests.service.QuestServerStore
import wiki.ecohub.ecoquests.quests.service.QuestStores
import wiki.ecohub.ecoquests.quests.service.TaskProgressStore
import io.mockk.every
import io.mockk.mockk
import java.util.concurrent.ConcurrentHashMap

/** Quest stores mocked over maps, holding one player's progress and the server's state. */
class FakeStores {
    val reached = ConcurrentHashMap<StateKeys, Boolean>()
    val epochs = ConcurrentHashMap<StateKeys, Int>()
    val times = ConcurrentHashMap<StateKeys, Int>()

    val xp = ConcurrentHashMap<TaskKeys, Double>()
    val required = ConcurrentHashMap<TaskKeys, Double>()
    val expressions = ConcurrentHashMap<TaskKeys, String>()
    val completed = ConcurrentHashMap<TaskKeys, Boolean>()
    val taskEpochs = ConcurrentHashMap<TaskKeys, Int>()

    val serverEpochs = ConcurrentHashMap<QuestKeys, Int>()
    val lastResets = ConcurrentHashMap<QuestKeys, Int>()
    val saved = ConcurrentHashMap<QuestKeys, List<String>>()

    private val progress: QuestProgressStore = mockk {
        every { reached(any(), any()) } answers { reached[secondArg()] == true }
        every { epochOf(any(), any()) } answers { epochs[secondArg()] ?: 0 }
        every { timeOf(any(), any()) } answers { times[secondArg()] ?: Int.MAX_VALUE }
        every { mark(any(), any(), any(), any()) } answers {
            reached[secondArg()] = true
            times[secondArg()] = thirdArg()
            epochs[secondArg()] = arg(3)
        }
        every { clear(any(), any()) } answers { reached[secondArg()] = false }
    }

    private val tasks: TaskProgressStore = mockk {
        every { xpOf(any(), any()) } answers { xp[secondArg()] ?: 0.0 }
        every { setXp(any(), any(), any()) } answers { xp[secondArg()] = thirdArg() }
        every { required(any(), any()) } answers { required[secondArg()] ?: 0.0 }
        every { expression(any(), any()) } answers { expressions[secondArg()].orEmpty() }
        every { setRequirement(any(), any(), any(), any()) } answers {
            required[secondArg()] = thirdArg()
            expressions[secondArg()] = arg(3)
        }
        every { isCompleted(any(), any()) } answers { completed[secondArg()] == true }
        every { markCompleted(any(), any()) } answers { completed[secondArg()] = true }
        every { epochOf(any(), any()) } answers { taskEpochs[secondArg()] ?: LEGACY_TASK_EPOCH }
        every { setEpoch(any(), any(), any()) } answers { taskEpochs[secondArg()] = thirdArg() }
        every { reset(any(), any()) } answers {
            for (keys in secondArg<List<TaskKeys>>()) {
                xp[keys] = 0.0
                required[keys] = 0.0
                expressions[keys] = ""
                completed[keys] = false
            }
        }
    }

    private val server: QuestServerStore = mockk {
        every { lastResetTime(any()) } answers { lastResets[firstArg()] ?: 0 }
        every { epoch(any()) } answers { serverEpochs[firstArg()] ?: 0 }
        every { storedEpoch(any()) } answers { serverEpochs[firstArg()] ?: 0 }
        every { markReset(any(), any()) } answers {
            lastResets[firstArg()] = secondArg()
            serverEpochs[firstArg()] = (serverEpochs[firstArg()] ?: 0) + 1
        }
        every { savedTasks(any()) } answers { saved[firstArg()].orEmpty() }
        every { saveTasks(any(), any()) } answers { saved[firstArg()] = secondArg() }
    }

    val stores = QuestStores(progress, tasks, server)

    private val taskKeys = ConcurrentHashMap<String, TaskKeys>()

    /** Data keys whose task keys are one object per quest and task. */
    val keys: QuestDataKeys = mockk {
        every { forTask(any(), any()) } answers {
            taskKeys.computeIfAbsent("${firstArg<String>()}:${secondArg<String>()}") {
                TaskKeys(mockk(), mockk(), mockk(), mockk(), mockk())
            }
        }
    }
}
