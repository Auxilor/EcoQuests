package com.willfp.ecoquests.quests.service

import com.willfp.ecoquests.api.quest.QuestGuiSettings
import wiki.ecohub.config.Config

/** How a quest is named, described and shown in the menus. */
class QuestDisplay(
    val name: String,
    val description: List<String>,
    val rewardMessages: List<String>,
    val gui: QuestGuiSettings,
    val look: QuestGuiLook,
    val gainXp: Config? = null
)
