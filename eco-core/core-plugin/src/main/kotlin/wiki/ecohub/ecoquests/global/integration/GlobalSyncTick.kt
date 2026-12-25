package wiki.ecohub.ecoquests.global.integration

import wiki.ecohub.ecoquests.core.lifecycle.Tickable
import wiki.ecohub.ecoquests.global.service.GlobalSync
import wiki.ecohub.ecoquests.quests.service.QuestService

/** Fetches the global quest progress of other servers every 5 seconds. */
class GlobalSyncTick(
    private val quests: QuestService,
    private val sync: GlobalSync
) : Tickable {
    override val tickInterval: Long = REFRESH_TICKS

    override val isAsync: Boolean = true

    override fun tick() {
        sync.refresh(quests.getQuests())
    }

    private companion object {
        const val REFRESH_TICKS = 100L
    }
}
