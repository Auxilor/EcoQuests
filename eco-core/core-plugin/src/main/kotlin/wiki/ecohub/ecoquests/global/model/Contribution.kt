package wiki.ecohub.ecoquests.global.model

import org.bukkit.entity.Player
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.rules.trigger.TriggerBlank
import wiki.ecohub.rules.trigger.TriggerData
import kotlin.math.round

private const val PERCENT = 100
private const val ROUNDING = 100

/** A player's part in a global quest or task: the [xp] they earned, and that as a [percent] of the goal. */
data class Contribution(val xp: Double, val percent: Double) {
    /**
     * A trigger for effects run on [player], with `%contribution%` and `%contribution_percent%`.
     * They have no thousands separators, so they work in expressions.
     */
    fun createTrigger(player: Player): DispatchedTrigger {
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

        /** [xp] as a part of [goal], or [NONE] when there is no goal. */
        fun fromGoal(xp: Double, goal: Double): Contribution =
            if (goal > 0) Contribution(xp, xp / goal * PERCENT) else NONE
    }
}

/** This number rounded to 2 decimals, without decimals when it is whole. */
fun Double.toPlainNumber(): Number {
    val rounded = round(this * ROUNDING) / ROUNDING

    return if (rounded % 1 == 0.0) rounded.toLong() else rounded
}
