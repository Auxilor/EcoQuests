package com.willfp.ecoquests.core.api

import com.willfp.ecoquests.api.quest.Quest
import com.willfp.ecoquests.api.reset.QuestResetsManager
import com.willfp.ecoquests.quests.service.QuestService
import com.willfp.ecoquests.quests.service.ResetService

/** [QuestResetsManager] over the loaded quests. */
class QuestResetsAdapter(
    private val quests: QuestService,
    private val resets: ResetService
) : QuestResetsManager {
    override fun getMinutesUntilReset(quest: Quest): Int =
        quests.loaded(quest)?.let { resets.minutesUntilReset(it) } ?: Int.MAX_VALUE

    override fun reset(quest: Quest): Boolean {
        val resettable = quests.loaded(quest)?.takeIf { it.isResettable }

        resettable?.let { resets.reset(it) }

        return resettable != null
    }
}
