package com.willfp.ecoquests.util

import kotlin.random.Random

fun <T> Collection<T>.randomlyPick(amount: Int, random: Random = Random): List<T> {
    val list = this.toMutableList()
    val picked = mutableListOf<T>()

    repeat(amount.coerceAtMost(list.size)) {
        val index = random.nextInt(list.size)
        picked.add(list[index])
        list.removeAt(index)
    }

    return picked
}

/**
 * Add random elements from the [pool] until there are [amount], skipping those whose [key] is already present.
 */
internal fun <T> List<T>.fillFrom(pool: List<T>, amount: Int, key: (T) -> Any): List<T> {
    val presentKeys = map(key)

    return this + pool.filter { key(it) !in presentKeys }.randomlyPick(amount - size)
}
