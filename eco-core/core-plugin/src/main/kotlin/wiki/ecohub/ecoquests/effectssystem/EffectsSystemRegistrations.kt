package wiki.ecohub.ecoquests.effectssystem

import wiki.ecohub.ecoquests.categories.service.CategoryService
import wiki.ecohub.ecoquests.effectssystem.conditions.ConditionHasCompletedCategory
import wiki.ecohub.ecoquests.effectssystem.conditions.ConditionHasCompletedQuest
import wiki.ecohub.ecoquests.effectssystem.conditions.ConditionHasCompletedTask
import wiki.ecohub.ecoquests.effectssystem.conditions.ConditionHasQuestActive
import wiki.ecohub.ecoquests.effectssystem.effects.EffectGainTaskXp
import wiki.ecohub.ecoquests.effectssystem.effects.EffectGiveTaskXp
import wiki.ecohub.ecoquests.effectssystem.effects.EffectQuestXpMultiplier
import wiki.ecohub.ecoquests.effectssystem.effects.EffectStartQuest
import wiki.ecohub.ecoquests.effectssystem.filters.FilterCategory
import wiki.ecohub.ecoquests.effectssystem.filters.FilterQuest
import wiki.ecohub.ecoquests.effectssystem.filters.FilterTask
import wiki.ecohub.ecoquests.effectssystem.triggers.TriggerCompleteCategory
import wiki.ecohub.ecoquests.effectssystem.triggers.TriggerCompleteQuest
import wiki.ecohub.ecoquests.effectssystem.triggers.TriggerCompleteTask
import wiki.ecohub.ecoquests.effectssystem.triggers.TriggerGainTaskXp
import wiki.ecohub.ecoquests.effectssystem.triggers.TriggerStartQuest
import wiki.ecohub.ecoquests.quests.service.CategoryProgressService
import wiki.ecohub.ecoquests.quests.service.ProgressService
import wiki.ecohub.ecoquests.quests.service.QuestService
import wiki.ecohub.ecoquests.quests.service.TaskProgressService
import wiki.ecohub.ecoquests.quests.service.TaskRotationService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every effects system node EcoQuests adds. */
class EffectsSystemRegistrations(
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
