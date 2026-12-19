package wiki.ecohub.ecoquests.quests.service

import wiki.ecohub.ecoquests.api.quest.Quest as QuestApi
import wiki.ecohub.ecoquests.api.quest.QuestGuiSettings
import wiki.ecohub.ecoquests.api.quest.QuestResetSchedule
import wiki.ecohub.ecoquests.api.quest.QuestResetSettings
import wiki.ecohub.ecoquests.api.quest.QuestTaskOption
import wiki.ecohub.ecoquests.api.quest.QuestTaskSettings
import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.core.persistence.QuestKeys
import wiki.ecohub.core.registry.KRegistrable
import java.util.Objects

/** One loaded quest config. */
class Quest(
    override val id: String,
    val category: QuestCategory?,
    val display: QuestDisplay,
    val rules: QuestRules,
    val effects: QuestEffects,
    val keys: QuestKeys
) : QuestApi, KRegistrable {
    override val name: String
        get() = display.name

    override val categoryId: String?
        get() = category?.id

    override val description: List<String>
        get() = display.description

    override val rewardMessages: List<String>
        get() = display.rewardMessages

    override val announcesStart: Boolean
        get() = rules.announcesStart

    override val autoStarts: Boolean
        get() = rules.autoStarts

    val isResettable: Boolean
        get() = rules.resetSchedule != null || rules.resetTime >= 0

    val resetTime: Int
        get() = rules.resetTime

    val resetSchedule: QuestResetSchedule?
        get() = rules.resetSchedule

    val taskAmount: Int
        get() = rules.taskAmount

    override val reset: QuestResetSettings
        get() = QuestResetSettings(time = rules.resetTime, schedule = rules.resetSchedule)

    override val tasks: QuestTaskSettings
        get() = QuestTaskSettings(
            pool = rules.pool.map { QuestTaskOption(taskId = it.template.id, xpExpression = it.xpExpression) },
            amount = rules.taskAmount
        )

    override val gui: QuestGuiSettings
        get() = display.gui

    override fun equals(other: Any?): Boolean = other is Quest && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)
}
