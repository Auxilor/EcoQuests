package com.willfp.ecoquests.libreforge.effects

import com.willfp.ecoquests.api.event.PlayerTaskExpGainEvent
import com.willfp.ecoquests.quests.service.Quest
import com.willfp.ecoquests.quests.service.QuestService
import org.bukkit.event.EventHandler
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
