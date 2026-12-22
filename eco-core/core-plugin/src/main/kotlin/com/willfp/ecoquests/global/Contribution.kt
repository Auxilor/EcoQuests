package com.willfp.ecoquests.global

import com.willfp.libreforge.NamedValue
import com.willfp.libreforge.toDispatcher
import com.willfp.libreforge.triggers.DispatchedTrigger
import com.willfp.libreforge.triggers.TriggerData
import com.willfp.libreforge.triggers.impl.TriggerBlank
import org.bukkit.entity.Player
import kotlin.math.round

private const val PERCENT = 100
private const val ROUNDING = 100

/**
 * A player's part in a global quest or task.
 */
data class Contribution(
    /**
     * The XP the player earned towards the goal.
     */
    val xp: Double,

    /**
     * How much of the goal that is, from 0 to 100.
     */
    val percent: Double
) {
    /**
     * Create a trigger for effects run on [player], with `%contribution%` and
     * `%contribution_percent%`. They have no thousands separators, so they work in expressions.
     */
    internal fun createTrigger(player: Player): DispatchedTrigger {
        val dispatcher = player.toDispatcher()

        return DispatchedTrigger(
            dispatcher = dispatcher,
            trigger = TriggerBlank,
            data = TriggerData(dispatcher = dispatcher, player = player)
        ).apply {
            addPlaceholder(NamedValue(identifier = "contribution", value = xp.toPlainNumber()))
            addPlaceholder(NamedValue(identifier = "contribution_percent", value = percent.toPlainNumber()))
        }
    }

    companion object {
        val NONE = Contribution(xp = 0.0, percent = 0.0)

        internal fun fromGoal(xp: Double, goal: Double): Contribution =
            if (goal > 0) Contribution(xp, xp / goal * PERCENT) else NONE
    }
}

internal fun Double.toPlainNumber(): Number {
    val rounded = round(this * ROUNDING) / ROUNDING

    return if (rounded % 1 == 0.0) rounded.toLong() else rounded
}
