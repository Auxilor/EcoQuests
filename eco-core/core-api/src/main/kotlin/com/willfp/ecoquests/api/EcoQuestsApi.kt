package com.willfp.ecoquests.api

import com.willfp.ecoquests.api.category.QuestCategoriesManager
import com.willfp.ecoquests.api.limit.QuestLimitsManager
import com.willfp.ecoquests.api.menu.QuestMenusManager
import com.willfp.ecoquests.api.progress.CategoryProgressManager
import com.willfp.ecoquests.api.progress.QuestProgressManager
import com.willfp.ecoquests.api.progress.TaskProgressManager
import com.willfp.ecoquests.api.quest.QuestsManager
import com.willfp.ecoquests.api.reset.QuestResetsManager
import com.willfp.ecoquests.api.task.TasksManager
import org.bukkit.Bukkit

/**
 * Entry point to the EcoQuests API.
 *
 * Registered with the Bukkit services manager while the plugin is enabled.
 */
interface EcoQuestsApi {
    /** Every quest. */
    val quests: QuestsManager

    /** Every quest category. */
    val categories: QuestCategoriesManager

    /** Every task template quests pick their tasks from. */
    val tasks: TasksManager

    /** Players' start and completion of quests: `/ecoquests start`, `/quests cancel` and `/ecoquests resetplayer`. */
    val progress: QuestProgressManager

    /** Players' XP in quest tasks: `/ecoquests addexp`. */
    val taskProgress: TaskProgressManager

    /** Players' progress through each category. */
    val categoryProgress: CategoryProgressManager

    /** Resetting quests for every player: `/ecoquests reset`. */
    val resets: QuestResetsManager

    /** Each player's active quest limit. */
    val limits: QuestLimitsManager

    /** Opening the quest menus: `/quests`. */
    val menus: QuestMenusManager

    /** Static access to the registered API. */
    companion object {
        /**
         * Get the registered API.
         *
         * @return The API.
         * @throws IllegalStateException If EcoQuests is not enabled.
         */
        @JvmStatic
        fun get(): EcoQuestsApi =
            Bukkit.getServicesManager().load(EcoQuestsApi::class.java) ?: error("EcoQuests is not enabled")
    }
}
