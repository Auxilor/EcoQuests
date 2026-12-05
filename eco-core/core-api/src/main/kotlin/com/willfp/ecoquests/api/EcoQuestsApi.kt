package com.willfp.ecoquests.api

import com.willfp.ecoquests.api.category.QuestCategoriesManager
import com.willfp.ecoquests.api.quest.QuestsManager
import com.willfp.ecoquests.api.task.TasksManager
import org.bukkit.Bukkit

interface EcoQuestsApi {
    /** Every quest. */
    val quests: QuestsManager

    /** Every quest category. */
    val categories: QuestCategoriesManager

    /** Every task template quests pick their tasks from. */
    val tasks: TasksManager

    companion object {
        @JvmStatic
        fun get(): EcoQuestsApi =
            Bukkit.getServicesManager().load(EcoQuestsApi::class.java) ?: error("EcoQuests is not enabled")
    }
}
