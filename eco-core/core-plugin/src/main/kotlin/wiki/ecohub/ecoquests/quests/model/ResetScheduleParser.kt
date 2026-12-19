package wiki.ecohub.ecoquests.quests.model

import wiki.ecohub.ecoquests.api.quest.QuestResetPeriod
import wiki.ecohub.ecoquests.api.quest.QuestResetSchedule
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val timeFormatter = DateTimeFormatter.ofPattern("H:mm")

private const val LAST_DAY_OF_MONTH = 31

/**
 * Reads a `reset-schedule` section's values.
 *
 * @throws IllegalArgumentException naming the value that is wrong.
 */
fun parseResetSchedule(type: String, time: String, day: String?, timezone: String?): QuestResetSchedule {
    val period = runCatching { QuestResetPeriod.valueOf(type.trim().uppercase(Locale.ROOT)) }
        .getOrElse { throw IllegalArgumentException("type must be 'daily', 'weekly', or 'monthly'") }

    val parsedTime = try {
        LocalTime.parse(time.trim(), timeFormatter)
    } catch (_: DateTimeParseException) {
        throw IllegalArgumentException("time must use the 24-hour HH:mm format")
    }

    return QuestResetSchedule(
        period = period,
        time = parsedTime,
        dayOfWeek = if (period == QuestResetPeriod.WEEKLY) weekday(day) else null,
        dayOfMonth = if (period == QuestResetPeriod.MONTHLY) dayOfMonth(day) else null,
        zone = zone(timezone)
    )
}

private fun weekday(day: String?): DayOfWeek {
    val configuredDay = requireNotNull(day?.takeIf { it.isNotBlank() }) { "weekly schedules require a day" }

    return runCatching { DayOfWeek.valueOf(configuredDay.trim().uppercase(Locale.ROOT)) }
        .getOrElse { throw IllegalArgumentException("day must be a weekday name, such as 'monday'") }
}

private fun dayOfMonth(day: String?): Int {
    val configuredDay = requireNotNull(day?.takeIf { it.isNotBlank() }) { "monthly schedules require a day" }

    return requireNotNull(configuredDay.toIntOrNull()?.takeIf { it in 1..LAST_DAY_OF_MONTH }) {
        "day must be a number from 1 to 31 for monthly schedules"
    }
}

private fun zone(timezone: String?): ZoneId {
    val configured = timezone?.takeIf { it.isNotBlank() } ?: return ZoneId.systemDefault()

    return runCatching { ZoneId.of(configured.trim()) }
        .getOrElse { throw IllegalArgumentException("timezone must be a valid IANA timezone, such as 'Europe/London'") }
}
