package wiki.ecohub.ecoquests.commands

import wiki.ecohub.ecoquests.categories.service.CategoryService
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.ResetService
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.ecoquests.quests.ui.menu.QuestNavigation
import wiki.ecohub.ecoquests.tasks.service.TaskService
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
