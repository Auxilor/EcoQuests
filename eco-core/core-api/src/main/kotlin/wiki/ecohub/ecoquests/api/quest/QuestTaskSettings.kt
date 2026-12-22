package wiki.ecohub.ecoquests.api.quest

/** The tasks a quest picks from. */
data class QuestTaskSettings(
    /** Every task the quest can pick from, in config order. */
    val pool: List<QuestTaskOption>,
    /** How many tasks from [pool] the quest uses at once. */
    val amount: Int
)
