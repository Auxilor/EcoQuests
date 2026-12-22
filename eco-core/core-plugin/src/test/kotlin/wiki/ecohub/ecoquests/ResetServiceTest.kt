package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.quests.model.minuteOf
import wiki.ecohub.ecoquests.quests.model.parseResetSchedule
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.time.Duration

@ExtendWith(MainThread::class)
class ResetServiceTest {
    @Test
    fun `timer reset when due`() {
        val daily = quest(rules = rules(resetTime = 60))
        val services = TestServices(daily)
        services.fake.lastResets[daily.keys] = minuteOf(NOW) - 30

        services.resets.resetIfNeeded(daily)
        assertEquals(30, services.resets.minutesUntilReset(daily))
        assertEquals(null, services.fake.serverEpochs[daily.keys])

        services.clock.now = NOW.plus(Duration.ofMinutes(30))
        services.resets.resetIfNeeded(daily)

        assertEquals(1, services.fake.serverEpochs[daily.keys])
        assertEquals(minuteOf(services.clock.now), services.fake.lastResets[daily.keys])
    }

    @Test
    fun `no timer never resets`() {
        val forever = quest()
        val services = TestServices(forever)

        services.resets.resetIfNeeded(forever)

        assertEquals(Int.MAX_VALUE, services.resets.minutesUntilReset(forever))
        assertEquals(null, services.fake.serverEpochs[forever.keys])
    }

    @Test
    fun `schedule resets once a period`() {
        val schedule = parseResetSchedule(type = "daily", time = "06:00", day = null, timezone = "UTC")
        val daily = quest(rules = rules(schedule = schedule))
        val services = TestServices(daily)

        services.resets.resetIfNeeded(daily)
        services.resets.resetIfNeeded(daily)

        assertEquals(1, services.fake.serverEpochs[daily.keys])
        assertEquals(18 * 60, services.resets.minutesUntilReset(daily))
    }

    @Test
    fun `reset picks tasks again`() {
        val pool = listOf(template("a"), template("b"))
        val rotating = quest(rules = rules(pool = options(*pool.toTypedArray()), taskAmount = 1, resetTime = 60))
        val services = TestServices(rotating)
        services.fake.saved.clear()

        services.resets.reset(rotating)

        assertEquals(1, services.fake.saved[rotating.keys]?.size)
    }
}
