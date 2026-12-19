package wiki.ecohub.ecoquests.quests.model

/** [amount] distinct elements picked at random, in the order picked. */
fun <T> Collection<T>.randomlyPick(amount: Int): List<T> = shuffled().take(amount.coerceAtMost(size))

/** How many tasks a quest uses: all of [poolSize] when [configured] is negative, else at most [poolSize]. */
fun taskAmountOf(configured: Int, poolSize: Int): Int =
    if (configured < 0) poolSize else configured.coerceAtMost(poolSize)
