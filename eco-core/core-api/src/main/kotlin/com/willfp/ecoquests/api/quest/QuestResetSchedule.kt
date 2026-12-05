package com.willfp.ecoquests.api.quest

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId

/** A quest's `reset-schedule`: it resets at [time] every day, week or month, in [zone]. */
data class QuestResetSchedule(
    val period: QuestResetPeriod,
    val time: LocalTime,
    /** The weekday of a weekly schedule; null otherwise. */
    val dayOfWeek: DayOfWeek?,
    /** The day of the month of a monthly schedule, from 1 to 31; null otherwise. */
    val dayOfMonth: Int?,
    val zone: ZoneId
)
