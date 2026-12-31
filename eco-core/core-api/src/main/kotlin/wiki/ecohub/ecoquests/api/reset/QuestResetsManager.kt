package wiki.ecohub.ecoquests.api.reset

import wiki.ecohub.ecoquests.api.quest.Quest

/** Resetting quests for every player, on `reset-time`, `reset-schedule` or `/ecoquests reset`. */
interface QuestResetsManager {
    /** Minutes until [quest] next resets; [Int.MAX_VALUE] when it never resets. */
    fun getMinutesUntilReset(quest: Quest): Int

    /**
     * Resets [quest] for every player as `/ecoquests reset` does, and picks its tasks again. Fires
     * the quest reset event.
     *
     * @return False when [quest] is not resettable or no longer loaded.
     */
    fun reset(quest: Quest): Boolean
}
