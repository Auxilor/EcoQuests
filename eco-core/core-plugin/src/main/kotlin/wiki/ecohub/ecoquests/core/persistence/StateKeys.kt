package wiki.ecohub.ecoquests.core.persistence

import wiki.ecohub.data.PersistentDataKey

/** One quest state a player reaches: if they have, the minute they did, and the reset epoch it was in. */
class StateKeys(
    val flag: PersistentDataKey<Boolean>,
    val time: PersistentDataKey<Int>,
    val epoch: PersistentDataKey<Int>
)
