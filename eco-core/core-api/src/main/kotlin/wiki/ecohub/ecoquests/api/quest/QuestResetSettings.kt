package wiki.ecohub.ecoquests.api.quest

/** When a quest resets for everyone. */
data class QuestResetSettings(
    /** `reset-time`: minutes between resets; -1 when it never resets on a timer. */
    val time: Int,
    /** `reset-schedule`: the wall-clock reset, overriding [time]; null when not set or invalid. */
    val schedule: QuestResetSchedule?
) {
    /** If the quest resets, on [time] or on [schedule]. */
    val isResettable: Boolean
        get() = schedule != null || time >= 0
}
