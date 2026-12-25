package wiki.ecohub.ecoquests.global.model

import kotlin.math.min

private const val SEPARATOR = ":"
private const val GOAL_PARTS = 3
private const val MAX_SAVED_EPOCHS = 10
private const val ROUNDING_TOLERANCE = 1e-6

/** If [xp] reaches [required], allowing for rounding in summed XP. No XP never reaches a goal above 0. */
fun isReached(xp: Double, required: Double): Boolean =
    xp >= required - ROUNDING_TOLERANCE * min(a = required, b = 1.0)

/**
 * XP earned towards a global quest in one reset epoch, saved as a single value so that the
 * amount can never be read with the wrong epoch.
 */
data class GlobalXp(val epoch: Int, val amount: Double) {
    fun serialize(): String = "$epoch$SEPARATOR$amount"

    companion object {
        /** Null when [value] is not a saved amount. */
        fun parse(value: String): GlobalXp? {
            val epoch = value.substringBefore(SEPARATOR).toIntOrNull()
            val amount = value.substringAfter(SEPARATOR).toDoubleOrNull()

            return if (epoch == null || amount == null) null else GlobalXp(epoch, amount)
        }

        /** The amount in [value] if it belongs to [epoch], or 0. */
        fun amountIn(epoch: Int, value: String): Double =
            parse(value)?.takeIf { it.epoch == epoch }?.amount ?: 0.0
    }
}

/**
 * This list of saved XP with the entry for the epoch of [xp] replaced. Only the newest epochs are
 * kept, because an epoch that reset before it was finished never pays out.
 */
fun List<String>.withXp(xp: GlobalXp): List<String> =
    (withoutEpoch(xp.epoch) + xp.serialize()).takeLast(MAX_SAVED_EPOCHS)

/** This list of saved XP without the entry for [epoch]. */
fun List<String>.withoutEpoch(epoch: Int): List<String> = filter { GlobalXp.parse(it)?.epoch != epoch }

/**
 * A reset epoch and the tasks picked for it, saved as a single value so that another server can
 * never see the new epoch with the old tasks.
 */
data class GlobalRound(val epoch: Int, val tasks: List<String>) {
    fun serialize(): List<String> = listOf(epoch.toString()) + tasks

    companion object {
        /** Null when [value] is not a saved round. */
        fun parse(value: List<String>): GlobalRound? =
            value.firstOrNull()?.toIntOrNull()?.let { GlobalRound(epoch = it, tasks = value.drop(1)) }
    }
}

/** The XP a global task requires in one reset epoch, with the expression it came from. */
data class GlobalGoal(
    val epoch: Int,
    val amount: Double,
    val expression: String
) {
    fun serialize(): String = listOf(epoch, amount, expression).joinToString(SEPARATOR)

    companion object {
        /** Null when [value] is not a saved goal. */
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
