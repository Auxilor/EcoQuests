package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.condition.ConditionList

/** A quest's compiled `rewards`, `start-effects` and `start-conditions`. */
class QuestEffects(
    val rewards: Chain?,
    val start: Chain?,
    val startConditions: ConditionList
)
