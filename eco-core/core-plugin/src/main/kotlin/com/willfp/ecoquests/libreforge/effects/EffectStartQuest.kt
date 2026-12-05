package com.willfp.ecoquests.libreforge.effects

import com.willfp.ecoquests.quests.service.ProgressService
import com.willfp.ecoquests.quests.service.QuestService
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectStartQuest(
    private val quests: QuestService,
    private val progress: ProgressService
) : Effect<NoCompileData>("start_quest") {
    override val description = "Starts the specified quest for the player, as if they had accepted it."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Has no effect if the player has already started the quest."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            "quest",
            "You must specify the quest!",
            description = "The ID of the quest to start.",
            type = ArgType.STRING,
            example = "mining_master"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val quest = quests.getQuest(config.getString("quest"))
        quest?.let { progress.start(player, it) }

        return quest != null
    }
}
