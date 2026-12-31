package wiki.ecohub.ecoquests.quests.model

import kotlin.random.Random

/** [amount] distinct elements picked with [random], in the order picked. */
fun <T> Collection<T>.randomlyPick(amount: Int, random: Random = Random): List<T> =
    shuffled(random).take(amount.coerceAtMost(size))

/** Adds random elements from [pool] until there are [amount], skipping those whose [key] is already present. */
fun <T> List<T>.fillFrom(pool: List<T>, amount: Int, key: (T) -> Any): List<T> {
    val presentKeys = map(key).toSet()

    return this + pool.filter { key(it) !in presentKeys }.randomlyPick((amount - size).coerceAtLeast(0))
}

/** How many tasks a quest uses: all of [poolSize] when [configured] is negative, else at most [poolSize]. */
fun taskAmountOf(configured: Int, poolSize: Int): Int =
    if (configured < 0) poolSize else configured.coerceAtMost(poolSize)
