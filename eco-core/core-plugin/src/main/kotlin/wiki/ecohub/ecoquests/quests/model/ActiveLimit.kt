package wiki.ecohub.ecoquests.quests.model

/** `max-active-quests` and its permissions: -1 means no limit. */
const val NO_LIMIT = -1

/** If a player with [active] quests can start no more under [max]. */
fun hasReachedLimit(max: Int, active: Int): Boolean = max != NO_LIMIT && active >= max
