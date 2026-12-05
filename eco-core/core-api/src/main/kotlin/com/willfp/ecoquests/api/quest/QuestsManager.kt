package com.willfp.ecoquests.api.quest

interface QuestsManager {
    /** Every quest, sorted by ID. */
    fun getQuests(): List<Quest>

    fun getQuest(id: String): Quest?
}
