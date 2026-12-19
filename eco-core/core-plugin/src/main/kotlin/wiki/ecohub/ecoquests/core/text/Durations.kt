package wiki.ecohub.ecoquests.core.text

import wiki.ecohub.ui.text.DurationUnit
import wiki.ecohub.ui.text.formatCompactDuration

private const val SECONDS_PER_MINUTE = 60L

private val QUEST_UNITS = listOf(DurationUnit.MONTH, DurationUnit.DAY, DurationUnit.HOUR, DurationUnit.MINUTE)

/** Formats minutes as months, days, hours and minutes, such as `1mo 3h 5m`. */
fun formatDuration(minutes: Int): String = if (minutes < 0) {
    "Invalid Duration"
} else {
    formatCompactDuration(minutes * SECONDS_PER_MINUTE, QUEST_UNITS, skipZeroUnits = true)
}
