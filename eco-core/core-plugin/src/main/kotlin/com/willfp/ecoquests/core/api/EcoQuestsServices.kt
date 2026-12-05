package com.willfp.ecoquests.core.api

import com.willfp.ecoquests.api.EcoQuestsApi
import com.willfp.ecoquests.api.category.QuestCategoriesManager
import com.willfp.ecoquests.api.quest.QuestsManager
import com.willfp.ecoquests.api.task.TasksManager

/** The [EcoQuestsApi] registered with Bukkit's services manager. */
class EcoQuestsServices(
    override val quests: QuestsManager,
    override val categories: QuestCategoriesManager,
    override val tasks: TasksManager
) : EcoQuestsApi
