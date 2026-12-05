package com.willfp.ecoquests.quests.integration

import com.willfp.ecoquests.core.lifecycle.Tickable
import com.willfp.ecoquests.quests.service.QuestService
import com.willfp.ecoquests.quests.service.ResetService

/** Resets each quest whose schedule or timer is due, every second. */
class ResetTick(
    private val quests: QuestService,
    private val resets: ResetService
) : Tickable {
    override val tickInterval: Long = TICKS_PER_SECOND

    override fun tick() {
        for (quest in quests.getQuests()) {
            resets.resetIfNeeded(quest)
        }
    }

    private companion object {
        const val TICKS_PER_SECOND = 20L
    }
}
