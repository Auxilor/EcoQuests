package wiki.ecohub.ecoquests.core.api

import wiki.ecohub.ecoquests.api.EcoQuestsApi
import wiki.ecohub.ecoquests.api.category.QuestCategoriesManager
import wiki.ecohub.ecoquests.api.limit.QuestLimitsManager
import wiki.ecohub.ecoquests.api.menu.QuestMenusManager
import wiki.ecohub.ecoquests.api.progress.CategoryProgressManager
import wiki.ecohub.ecoquests.api.progress.QuestProgressManager
import wiki.ecohub.ecoquests.api.progress.TaskProgressManager
import wiki.ecohub.ecoquests.api.quest.QuestsManager
import wiki.ecohub.ecoquests.api.reset.QuestResetsManager
import wiki.ecohub.ecoquests.api.task.TasksManager

/** The API, as registered with the services manager. */
class EcoQuestsServices(
    private val content: Content,
    private val players: Players,
    override val menus: QuestMenusManager
) : EcoQuestsApi {
    /** The loaded quests, categories and tasks. */
    class Content(
        val quests: QuestsManager,
        val categories: QuestCategoriesManager,
        val tasks: TasksManager
    )

    /** What players have done, and what limits them. */
    class Players(
        val progress: QuestProgressManager,
        val taskProgress: TaskProgressManager,
        val categoryProgress: CategoryProgressManager,
        val resets: QuestResetsManager,
        val limits: QuestLimitsManager
    )

    override val quests: QuestsManager
        get() = content.quests

    override val categories: QuestCategoriesManager
        get() = content.categories

    override val tasks: TasksManager
        get() = content.tasks

    override val progress: QuestProgressManager
        get() = players.progress

    override val taskProgress: TaskProgressManager
        get() = players.taskProgress

    override val categoryProgress: CategoryProgressManager
        get() = players.categoryProgress

    override val resets: QuestResetsManager
        get() = players.resets

    override val limits: QuestLimitsManager
        get() = players.limits
}
