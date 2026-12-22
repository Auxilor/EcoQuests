package wiki.ecohub.ecoquests.quests.service

/** The three stores quest progress is kept in. */
class QuestStores(
    val progress: QuestProgressStore = QuestProgressStore(),
    val tasks: TaskProgressStore = TaskProgressStore(),
    val server: QuestServerStore = QuestServerStore()
)
