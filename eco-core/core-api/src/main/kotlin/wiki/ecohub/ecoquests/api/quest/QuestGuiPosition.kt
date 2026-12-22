package wiki.ecohub.ecoquests.api.quest

/** A fixed place in the quests menu, in menu coordinates. */
data class QuestGuiPosition(
    /** The page, from 1. */
    val page: Int,
    /** The row, from 1. */
    val row: Int,
    /** The column, from 1. */
    val column: Int
)
