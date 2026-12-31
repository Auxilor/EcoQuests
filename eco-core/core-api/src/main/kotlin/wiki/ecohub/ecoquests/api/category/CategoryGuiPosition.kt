package wiki.ecohub.ecoquests.api.category

/** A fixed place in the categories menu, in menu coordinates. */
data class CategoryGuiPosition(
    /** The row, from 1. */
    val row: Int,
    /** The column, from 1. */
    val column: Int
)
