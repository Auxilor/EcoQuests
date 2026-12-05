package com.willfp.ecoquests.quests.integration

import com.willfp.ecoquests.quests.service.ProgressService
import com.willfp.ecoquests.quests.service.QuestTask
import com.willfp.ecoquests.quests.service.TaskProgressService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.counter.Accumulator

/** Feeds a task's XP gain methods into its XP, while its quest is active and the world is enabled. */
class TaskAccumulators(
    private val plugin: EcoPlugin,
    private val progress: ProgressService,
    private val taskProgress: TaskProgressService
) {
    fun accumulatorFor(task: QuestTask): Accumulator = object : Accumulator {
        override fun accept(player: Player, count: Double) {
            if (progress.isActive(player, task.quest) && !plugin.isDisabledIn(player.world)) {
                taskProgress.gainExperience(player, task, count)
            }
        }
    }
}
