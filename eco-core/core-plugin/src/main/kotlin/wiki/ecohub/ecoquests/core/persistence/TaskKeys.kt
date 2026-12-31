package wiki.ecohub.ecoquests.core.persistence

import wiki.ecohub.data.PersistentDataKey

/** A player's XP in one task of one quest. */
class TaskKeys(
    val xp: PersistentDataKey<Double>,
    /** The XP needed, worked out from [xpExpression] the first time it is read. */
    val xpRequired: PersistentDataKey<Double>,
    val xpExpression: PersistentDataKey<String>,
    val hasCompleted: PersistentDataKey<Boolean>,
    /** The quest reset epoch the progress is from, or -1 for progress saved before epochs were kept. */
    val epoch: PersistentDataKey<Int>
)
