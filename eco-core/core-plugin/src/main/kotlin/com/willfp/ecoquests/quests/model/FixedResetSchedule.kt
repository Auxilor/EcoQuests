package com.willfp.ecoquests.quests.model

import com.willfp.ecoquests.api.quest.QuestResetPeriod
import com.willfp.ecoquests.api.quest.QuestResetSchedule
import java.time.Instant
import java.time.YearMonth
import java.time.ZonedDateTime

/** The reset minutes of a schedule anchored to a wall-clock time rather than the last reset. */
class FixedResetSchedule(private val schedule: QuestResetSchedule) {
    fun previousResetMinute(now: Instant): Long {
        var candidate = candidateOnOrBefore(now.atZone(schedule.zone))

        if (candidate.toInstant().isAfter(now)) {
            candidate = candidate.previousPeriod()
        }

        return candidate.toEpochSecond() / SECONDS_PER_MINUTE
    }

    fun nextResetMinute(now: Instant): Long {
        var candidate = candidateOnOrBefore(now.atZone(schedule.zone))

        if (!candidate.toInstant().isAfter(now)) {
            candidate = candidate.nextPeriod()
        }

        return candidate.toEpochSecond() / SECONDS_PER_MINUTE
    }

    private fun candidateOnOrBefore(now: ZonedDateTime): ZonedDateTime {
        val date = when (schedule.period) {
            QuestResetPeriod.DAILY -> now.toLocalDate()
            QuestResetPeriod.WEEKLY -> {
                val daysSinceTarget =
                    (now.dayOfWeek.value - checkNotNull(schedule.dayOfWeek).value + DAYS_PER_WEEK) % DAYS_PER_WEEK
                now.toLocalDate().minusDays(daysSinceTarget.toLong())
            }
            QuestResetPeriod.MONTHLY -> YearMonth.from(now).atDay(
                checkNotNull(schedule.dayOfMonth).coerceAtMost(YearMonth.from(now).lengthOfMonth())
            )
        }

        return ZonedDateTime.of(date, schedule.time, schedule.zone)
    }

    private fun ZonedDateTime.previousPeriod(): ZonedDateTime = when (schedule.period) {
        QuestResetPeriod.DAILY -> minusDays(1)
        QuestResetPeriod.WEEKLY -> minusWeeks(1)
        QuestResetPeriod.MONTHLY -> inMonth(YearMonth.from(this).minusMonths(1))
    }

    private fun ZonedDateTime.nextPeriod(): ZonedDateTime = when (schedule.period) {
        QuestResetPeriod.DAILY -> plusDays(1)
        QuestResetPeriod.WEEKLY -> plusWeeks(1)
        QuestResetPeriod.MONTHLY -> inMonth(YearMonth.from(this).plusMonths(1))
    }

    private fun inMonth(month: YearMonth): ZonedDateTime = ZonedDateTime.of(
        month.atDay(checkNotNull(schedule.dayOfMonth).coerceAtMost(month.lengthOfMonth())),
        schedule.time,
        schedule.zone
    )

    private companion object {
        const val DAYS_PER_WEEK = 7
        const val SECONDS_PER_MINUTE = 60L
    }
}
