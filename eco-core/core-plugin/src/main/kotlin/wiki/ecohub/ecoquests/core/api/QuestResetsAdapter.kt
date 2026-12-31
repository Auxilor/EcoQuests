package wiki.ecohub.ecoquests.core.api

import wiki.ecohub.ecoquests.api.quest.Quest
import wiki.ecohub.ecoquests.api.reset.QuestResetsManager
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.ResetService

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
