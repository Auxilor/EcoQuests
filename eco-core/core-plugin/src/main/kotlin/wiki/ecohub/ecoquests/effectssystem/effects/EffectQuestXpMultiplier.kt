package wiki.ecohub.ecoquests.effectssystem.effects

import org.bukkit.event.EventHandler
import wiki.ecohub.ecoquests.api.event.PlayerTaskExpGainEvent
import wiki.ecohub.ecoquests.quests.service.Quest
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect

class EffectQuestXpMultiplier(
    private val quests: QuestService
) : MultiMultiplierEffect<Quest>("quest_xp_multiplier") {
    override val key = "quests"

    override fun getElement(key: String): Quest? = quests.getQuest(key)

    override fun getAllElements(): Collection<Quest> = quests.getQuests()

    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerTaskExpGainEvent) {
        val quest = quests.loaded(event.quest) ?: return

        event.amount *= getMultiplier(event.player.toDispatcher(), quest)
    }
}
