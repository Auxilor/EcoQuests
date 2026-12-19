package wiki.ecohub.ecoquests.api.event

import wiki.ecohub.ecoquests.api.quest.Quest

/** An event about one quest. */
interface QuestEvent {
    /** The quest. */
    val quest: Quest
}
