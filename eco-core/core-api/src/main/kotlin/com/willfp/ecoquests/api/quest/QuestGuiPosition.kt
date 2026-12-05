package com.willfp.ecoquests.api.quest

/** A fixed place in the quests menu, in menu coordinates. */
data class QuestGuiPosition(
    val page: Int,
    val row: Int,
    val column: Int
)
