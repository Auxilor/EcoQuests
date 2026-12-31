package wiki.ecohub.ecoquests.core.persistence

import wiki.ecohub.data.PersistentDataKey

/** A player's start and completion of one quest, and the server's reset state for it. */
class QuestKeys(
    val started: StateKeys,
    val completed: StateKeys,
    /** Server: the minute the quest last reset. */
    val lastResetTime: PersistentDataKey<Int>,
    /** Server: bumped on every reset; progress from an older epoch is stale. */
    val resetEpoch: PersistentDataKey<Int>,
    /** Server: the tasks in use, as `<task>:<xp expression>`. */
    val savedTasks: PersistentDataKey<List<String>>,
    /** The keys of a global quest; null for every other quest. */
    val global: GlobalQuestKeys? = null
)
