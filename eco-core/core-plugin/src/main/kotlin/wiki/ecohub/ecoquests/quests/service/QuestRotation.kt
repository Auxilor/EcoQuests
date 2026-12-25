package wiki.ecohub.ecoquests.quests.service

/** A quest's whole task pool and the tasks from it in use now. */
class QuestRotation(
    val quest: Quest,
    val pool: List<QuestTask>,
    val current: List<QuestTask>
) {
    fun copyWith(picked: List<QuestTask>) = QuestRotation(quest = quest, pool = pool, current = picked)
}
