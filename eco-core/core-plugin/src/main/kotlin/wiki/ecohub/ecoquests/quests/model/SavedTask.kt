package wiki.ecohub.ecoquests.quests.model

/** One task in use, as saved on the server: `<task>:<xp expression>`. */
data class SavedTask(
    val taskId: String,
    val xpExpression: String
) {
    fun serialize(): String = "$taskId:$xpExpression"

    companion object {
        /** Null when [serialized] has no `:`. */
        fun parse(serialized: String): SavedTask? {
            val split = serialized.split(":", limit = 2)

            return if (split.size == 2) SavedTask(taskId = split[0], xpExpression = split[1]) else null
        }
    }
}

/** If [saved] is exactly [amount] tasks, each still in the quest's [pool]. */
fun isInPool(saved: List<SavedTask>, pool: List<SavedTask>, amount: Int): Boolean =
    saved.size == amount && saved.all { it in pool }
