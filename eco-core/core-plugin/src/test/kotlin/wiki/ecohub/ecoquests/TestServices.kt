package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.quests.service.LimitService
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestTaskFactory
import wiki.ecohub.ecoquests.quests.service.ResetService
import wiki.ecohub.ecoquests.quests.service.StartService
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.ecoquests.quests.service.VisibilityService
import io.mockk.mockk
import org.bukkit.entity.Player
import wiki.ecohub.rules.counter.Accumulator
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Logger

val NOW: Instant = Instant.parse("2026-12-05T12:00:00Z")

/** Every quest service wired over [FakeStores], as the plugin wires them. */
class TestServices(
    vararg questList: Quest,
    val events: RecordingEvents = RecordingEvents()
) {
    val clock = MutableClock()
    val fake = FakeStores()
    val completions = CopyOnWriteArrayList<Quest>()
    var conditionsMet = true
    var max = -1

    val quests = questServiceOf(*questList)
    val tasks = taskServiceOf(
        *questList.flatMap { quest -> quest.rules.pool.map { it.template } }.distinct().toTypedArray()
    )
    val rotation = TaskRotationService(
        server = fake.stores.server,
        tasks = tasks,
        factory = QuestTaskFactory(fake.keys),
        accumulatorFor = { mockk<Accumulator>() },
        logger = Logger.getAnonymousLogger()
    )
    val progress = ProgressService(quests, fake.stores, rotation, events, clock) { _, quest -> completions += quest }
    val taskProgress = TaskProgressService(
        store = fake.stores.tasks,
        progress = progress,
        events = events,
        evaluate = { _, expression -> expression.toDouble() },
        logger = Logger.getAnonymousLogger()
    )
    val resets = ResetService(fake.stores.server, rotation, events, clock)
    val limits = LimitService({ max }) { progress.activeQuests(it).size }
    val start = StartService(quests, progress, limits) { _, _ -> conditionsMet }
    val visibility = VisibilityService(quests, progress, start)

    val player: Player = mockk(relaxed = true)

    init {
        rotation.load(quests.getQuests())
    }
}

/** A clock tests move by hand. */
class MutableClock(var now: Instant = NOW) : Clock() {
    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this

    override fun instant(): Instant = now
}
