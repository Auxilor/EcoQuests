package com.willfp.ecoquests.api.event

import com.willfp.ecoquests.api.quest.Quest

/** An event about one quest. */
interface QuestEvent {
    /** The quest. */
    val quest: Quest
}
