package com.willfp.ecoquests.global

private const val SEPARATOR = ":"
private const val GOAL_PARTS = 3

/**
 * XP earned towards a global task in one reset epoch, saved as a single value so that the
 * amount can never be read with the wrong epoch.
 */
internal data class GlobalXp(val epoch: Int, val amount: Double) {
    fun serialize(): String = "$epoch$SEPARATOR$amount"

    companion object {
        fun parse(value: String): GlobalXp? {
            val epoch = value.substringBefore(SEPARATOR).toIntOrNull()
            val amount = value.substringAfter(SEPARATOR).toDoubleOrNull()

            return if (epoch == null || amount == null) null else GlobalXp(epoch, amount)
        }

        /**
         * The amount in [value] if it belongs to [epoch], or 0.
         */
        fun amountIn(epoch: Int, value: String): Double =
            parse(value)?.takeIf { it.epoch == epoch }?.amount ?: 0.0
    }
}

/**
 * The XP a global task requires in one reset epoch, with the expression it came from.
 */
internal data class GlobalGoal(val epoch: Int, val amount: Double, val expression: String) {
    fun serialize(): String = listOf(epoch, amount, expression).joinToString(SEPARATOR)

    companion object {
        fun parse(value: String): GlobalGoal? {
            val parts = value.split(SEPARATOR, limit = GOAL_PARTS)
            val epoch = parts.first().toIntOrNull()
            val amount = parts.getOrNull(1)?.toDoubleOrNull()

            return if (epoch == null || amount == null || parts.size != GOAL_PARTS) {
                null
            } else {
                GlobalGoal(epoch, amount, parts.last())
            }
        }
    }
}
