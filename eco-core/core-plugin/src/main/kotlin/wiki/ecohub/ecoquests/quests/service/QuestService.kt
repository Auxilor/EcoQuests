package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.api.quest.Quest as QuestApi
import wiki.ecohub.ecoquests.api.quest.QuestsManager
import wiki.ecohub.ecoquests.core.registry.ConfigDrivenRegistry

/** The loaded quests. */
class QuestService(private val registry: ConfigDrivenRegistry<Quest>) : QuestsManager {
    override fun getQuests(): List<Quest> = registry.all().toList()

    override fun getQuest(id: String): Quest? = registry.find(id)

    /** The loaded quest behind an API [quest]; null once a reload removed it. */
    fun loaded(quest: QuestApi): Quest? = registry.find(quest.id)

    /** Every quest ID, sorted. */
    fun ids(): Collection<String> = registry.ids()
}
