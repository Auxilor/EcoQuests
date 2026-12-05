package com.willfp.ecoquests.quests.service

import com.willfp.ecoquests.api.quest.QuestResetSchedule

/** When a quest starts and resets, and which tasks it picks from. */
class QuestRules(
    val announcesStart: Boolean,
    val autoStarts: Boolean,
    val resetTime: Int,
    val resetSchedule: QuestResetSchedule?,
    val pool: List<TaskOption>,
    val taskAmount: Int
)
