package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.api.quest.QuestResetPeriod
import wiki.ecohub.ecoquests.quests.model.FixedResetSchedule
import wiki.ecohub.ecoquests.quests.model.QuestGuiState
import wiki.ecohub.ecoquests.quests.model.SavedTask
import wiki.ecohub.ecoquests.quests.model.hasReachedLimit
import wiki.ecohub.ecoquests.quests.model.isInPool
import wiki.ecohub.ecoquests.quests.model.minuteOf
import wiki.ecohub.ecoquests.quests.model.minutesUntilTimedReset
import wiki.ecohub.ecoquests.quests.model.parseResetSchedule
import wiki.ecohub.ecoquests.quests.model.randomlyPick
import wiki.ecohub.ecoquests.quests.model.taskAmountOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

class QuestModelTest {
    private fun minute(text: String): Long = Instant.parse(text).epochSecond / 60

    private fun schedule(type: String, time: String, day: String? = null, zone: String? = "UTC") =
        parseResetSchedule(type = type, time = time, day = day, timezone = zone)

    @Test
    fun `daily resets at time`() {
        val schedule = FixedResetSchedule(schedule(type = "daily", time = "06:00"))

        assertEquals(minute("2026-12-05T06:00:00Z"), schedule.previousResetMinute(NOW))
        assertEquals(minute("2026-12-06T06:00:00Z"), schedule.nextResetMinute(NOW))
    }

    @Test
    fun `weekly resets on day`() {
        val schedule = FixedResetSchedule(schedule(type = "weekly", time = "00:00", day = "monday"))

        assertEquals(minute("2026-11-30T00:00:00Z"), schedule.previousResetMinute(NOW))
        assertEquals(minute("2026-12-07T00:00:00Z"), schedule.nextResetMinute(NOW))
    }

    @Test
    fun `monthly clamps to month end`() {
        val schedule = FixedResetSchedule(schedule(type = "monthly", time = "00:00", day = "31"))
        val now = Instant.parse("2027-02-15T00:00:00Z")

        assertEquals(minute("2027-01-31T00:00:00Z"), schedule.previousResetMinute(now))
        assertEquals(minute("2027-02-28T00:00:00Z"), schedule.nextResetMinute(now))
    }

    @Test
    fun `schedule at now is previous`() {
        val schedule = FixedResetSchedule(schedule(type = "daily", time = "12:00"))

        assertEquals(minute("2026-12-05T12:00:00Z"), schedule.previousResetMinute(NOW))
        assertEquals(minute("2026-12-06T12:00:00Z"), schedule.nextResetMinute(NOW))
    }

    @Test
    fun `parser reads every value`() {
        val schedule = schedule(type = " Weekly ", time = "7:30", day = "FRIDAY", zone = "Europe/London")

        assertEquals(QuestResetPeriod.WEEKLY, schedule.period)
        assertEquals(LocalTime.of(7, 30), schedule.time)
        assertEquals(DayOfWeek.FRIDAY, schedule.dayOfWeek)
        assertNull(schedule.dayOfMonth)
        assertEquals("Europe/London", schedule.zone.id)
    }

    @Test
    fun `parser names wrong values`() {
        assertThrows<IllegalArgumentException> { schedule(type = "yearly", time = "00:00", zone = null) }
        assertThrows<IllegalArgumentException> { schedule(type = "daily", time = "25:00", zone = null) }
        assertThrows<IllegalArgumentException> { schedule(type = "weekly", time = "00:00", zone = null) }
        assertThrows<IllegalArgumentException> { schedule(type = "monthly", time = "00:00", day = "32", zone = null) }
        assertThrows<IllegalArgumentException> { schedule(type = "daily", time = "00:00", zone = "Mars/Base") }
    }

    @Test
    fun `parser zone defaults`() {
        assertEquals(ZoneId.systemDefault(), schedule(type = "daily", time = "00:00", zone = " ").zone)
    }

    @Test
    fun `task amount of pool`() {
        assertEquals(4, taskAmountOf(configured = -1, poolSize = 4))
        assertEquals(2, taskAmountOf(configured = 2, poolSize = 4))
        assertEquals(4, taskAmountOf(configured = 9, poolSize = 4))
    }

    @Test
    fun `random pick is distinct`() {
        val picked = (1..10).toList().randomlyPick(4)

        assertEquals(4, picked.toSet().size)
        assertEquals(3, listOf(1, 2, 3).randomlyPick(5).size)
    }

    @Test
    fun `saved task round trips`() {
        val saved = SavedTask(taskId = "mine", xpExpression = "10 * %level%")

        assertEquals(saved, SavedTask.parse(saved.serialize()))
        assertEquals(SavedTask(taskId = "a", xpExpression = "b:c"), SavedTask.parse("a:b:c"))
        assertNull(SavedTask.parse("broken"))
    }

    @Test
    fun `saved tasks must be in pool`() {
        val pool = listOf(SavedTask(taskId = "a", xpExpression = "1"), SavedTask(taskId = "b", xpExpression = "2"))

        assertTrue(isInPool(saved = listOf(SavedTask(taskId = "b", xpExpression = "2")), pool = pool, amount = 1))
        assertFalse(isInPool(saved = listOf(SavedTask(taskId = "b", xpExpression = "3")), pool = pool, amount = 1))
        assertFalse(isInPool(saved = listOf(SavedTask(taskId = "a", xpExpression = "1")), pool = pool, amount = 2))
    }

    @Test
    fun `gui state prefers completed`() {
        assertEquals(QuestGuiState.DEFAULT, QuestGuiState.from(started = false, completed = false))
        assertEquals(QuestGuiState.STARTED, QuestGuiState.from(started = true, completed = false))
        assertEquals(QuestGuiState.COMPLETED, QuestGuiState.from(started = true, completed = true))
    }

    @Test
    fun `timed reset counts down`() {
        assertEquals(Int.MAX_VALUE, minutesUntilTimedReset(resetTime = -1, lastReset = 0, now = 100))
        assertEquals(40, minutesUntilTimedReset(resetTime = 60, lastReset = 80, now = 100))
        assertEquals(minute("2026-12-05T12:00:00Z").toInt(), minuteOf(NOW))
    }

    @Test
    fun `limit of -1 is none`() {
        assertFalse(hasReachedLimit(max = -1, active = 100))
        assertTrue(hasReachedLimit(max = 2, active = 2))
        assertFalse(hasReachedLimit(max = 2, active = 1))
    }
}
