package wiki.ecohub.ecoquests.api.quest

/** How often a `reset-schedule` repeats. */
enum class QuestResetPeriod {
    /** Every day. */
    DAILY,
    /** Every week, on a weekday. */
    WEEKLY,
    /** Every month, on a day of the month. */
    MONTHLY
}
