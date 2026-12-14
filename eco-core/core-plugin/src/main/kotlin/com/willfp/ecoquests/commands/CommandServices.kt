package com.willfp.ecoquests.commands

import com.willfp.ecoquests.categories.service.CategoryService
import com.willfp.ecoquests.quests.service.ProgressService
import com.willfp.ecoquests.quests.service.QuestService
import com.willfp.ecoquests.quests.service.ResetService
import com.willfp.ecoquests.quests.service.TaskProgressService
import com.willfp.ecoquests.quests.service.TaskRotationService
import com.willfp.ecoquests.quests.ui.menu.QuestNavigation
import com.willfp.ecoquests.tasks.service.TaskService
import wiki.ecohub.game.entity.player.PlayerToggle

/** What the commands read and change. */
class CommandServices(
    val quests: QuestService,
    val tasks: TaskService,
    val categories: CategoryService,
    val progress: ProgressService,
    val taskState: TaskStateServices,
    val players: PlayerCommandServices
)

/** Which tasks a quest has right now, and each player's progress in them. */
class TaskStateServices(
    val rotation: TaskRotationService,
    val taskProgress: TaskProgressService
)

/** What the per-player commands use: resets, the menus to refresh after one, and the progress message toggle. */
class PlayerCommandServices(
    val resets: ResetService,
    val navigation: QuestNavigation,
    val progressToggle: PlayerToggle
)
