package com.willfp.ecoquests.libreforge

import com.willfp.ecoquests.categories.service.CategoryService
import com.willfp.ecoquests.libreforge.conditions.ConditionHasCompletedCategory
import com.willfp.ecoquests.libreforge.conditions.ConditionHasCompletedQuest
import com.willfp.ecoquests.libreforge.conditions.ConditionHasCompletedTask
import com.willfp.ecoquests.libreforge.conditions.ConditionHasQuestActive
import com.willfp.ecoquests.libreforge.effects.EffectGainTaskXp
import com.willfp.ecoquests.libreforge.effects.EffectGiveTaskXp
import com.willfp.ecoquests.libreforge.effects.EffectQuestXpMultiplier
import com.willfp.ecoquests.libreforge.effects.EffectStartQuest
import com.willfp.ecoquests.libreforge.filters.FilterCategory
import com.willfp.ecoquests.libreforge.filters.FilterQuest
import com.willfp.ecoquests.libreforge.filters.FilterTask
import com.willfp.ecoquests.libreforge.triggers.TriggerCompleteCategory
import com.willfp.ecoquests.libreforge.triggers.TriggerCompleteQuest
import com.willfp.ecoquests.libreforge.triggers.TriggerCompleteTask
import com.willfp.ecoquests.libreforge.triggers.TriggerGainTaskXp
import com.willfp.ecoquests.libreforge.triggers.TriggerStartQuest
import com.willfp.ecoquests.quests.service.CategoryProgressService
import com.willfp.ecoquests.quests.service.ProgressService
import com.willfp.ecoquests.quests.service.QuestService
import com.willfp.ecoquests.quests.service.TaskProgressService
import com.willfp.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every libreforge node EcoQuests adds. */
class LibreforgeRegistrations(
    private val quests: QuestService,
    private val categories: CategoryService,
    private val progress: ProgressService,
    private val categoryProgress: CategoryProgressService,
    private val rotation: TaskRotationService,
    private val taskProgress: TaskProgressService
) {
    fun register() {
        Conditions.register(ConditionHasCompletedCategory(categories, categoryProgress))
        Conditions.register(ConditionHasCompletedQuest(quests, progress))
        Conditions.register(ConditionHasCompletedTask(quests, rotation, taskProgress))
        Conditions.register(ConditionHasQuestActive(quests, progress))
        Effects.register(EffectGainTaskXp(quests, rotation, taskProgress))
        Effects.register(EffectGiveTaskXp(quests, rotation, taskProgress))
        Effects.register(EffectQuestXpMultiplier(quests))
        Effects.register(EffectStartQuest(quests, progress))
        Filters.register(FilterCategory)
        Filters.register(FilterQuest)
        Filters.register(FilterTask)
        Triggers.register(TriggerCompleteCategory)
        Triggers.register(TriggerCompleteQuest)
        Triggers.register(TriggerCompleteTask)
        Triggers.register(TriggerGainTaskXp)
        Triggers.register(TriggerStartQuest)
    }
}
