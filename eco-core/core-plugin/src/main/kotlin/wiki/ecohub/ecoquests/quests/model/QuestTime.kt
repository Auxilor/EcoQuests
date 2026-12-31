package wiki.ecohub.ecoquests.quests.model

import java.time.Instant

private const val MILLIS_PER_MINUTE = 60_000L

/** The minute [instant] falls in, counted from the epoch, as quest times are stored. */
fun minuteOf(instant: Instant): Int = (instant.toEpochMilli() / MILLIS_PER_MINUTE).toInt()

/** Minutes left until a `reset-time` reset, [resetTime] minutes after [lastReset]. */
fun minutesUntilTimedReset(resetTime: Int, lastReset: Int, now: Int): Int =
    if (resetTime < 0) Int.MAX_VALUE else resetTime - now + lastReset
