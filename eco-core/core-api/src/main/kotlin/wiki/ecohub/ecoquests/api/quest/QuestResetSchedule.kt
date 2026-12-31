package wiki.ecohub.ecoquests.api.quest

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId

/** A quest's `reset-schedule`: it resets at [time] every day, week or month, in [zone]. */
data class QuestResetSchedule(
    /** How often the schedule repeats. */
    val period: QuestResetPeriod,
    /** The time of day of the reset. */
    val time: LocalTime,
    /** The weekday of a weekly schedule; null otherwise. */
    val dayOfWeek: DayOfWeek?,
    /** The day of the month of a monthly schedule, from 1 to 31; null otherwise. */
    val dayOfMonth: Int?,
    /** The time zone the schedule is in. */
    val zone: ZoneId
)
