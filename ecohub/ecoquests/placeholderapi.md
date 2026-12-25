---
title: "PlaceholderAPI"
sidebar_position: 4
---

EcoQuests exposes these placeholders for use anywhere PlaceholderAPI is supported, e.g. scoreboards, holograms, and chat. Swap `<quest>`, `<task>`, and `<category>` for the relevant IDs.

| Placeholder                                         | Description                                                 |
|-----------------------------------------------------| ----------------------------------------------------------- |
| `%ecoquests_quests_amount%`                         | The total amount of quests on the server                    |
| `%ecoquests_quests_completed%`                      | The amount of quests the player has completed               |
| `%ecoquests_quests_active%`                         | The amount of quests the player has active                  |
| `%ecoquests_quests_percent_completed%`              | The percentage of quests the player has completed           |
| `%ecoquests_quests_resettable_quests_completed%`    | The amount of resettable quests the player has completed    |
| `%ecoquests_quests_not_resettable_quests_completed%` | The amount of non-resettable quests the player has completed |
| `%ecoquests_recent_quest_name%`                     | The name of the quest the player has most recently started, or `no-recent-quest` from your language file with no active quests |
| `%ecoquests_quest_<quest>_name%`                    | The quest name                                              |
| `%ecoquests_quest_<quest>_description%`             | The quest description                                       |
| `%ecoquests_quest_<quest>_tasks%`                   | The amount of tasks in the quest                            |
| `%ecoquests_quest_<quest>_tasks_completed%`         | The amount of tasks the player has completed in the quest   |
| `%ecoquests_quest_<quest>_started%`                 | If the player has started the quest (true / false)          |
| `%ecoquests_quest_<quest>_completed%`               | If the player has completed the quest (true / false)        |
| `%ecoquests_quest_<quest>_contributed%`            | If the player has earned XP for the global quest since its last reset (true / false). Global quests only |
| `%ecoquests_quest_<quest>_contribution%`            | The XP the player has added to the global quest since its last reset. Global quests only |
| `%ecoquests_quest_<quest>_contribution_percent%`    | How much of the global quest the player has done, as a percentage. Global quests only |
| `%ecoquests_quest_<quest>_time_until_reset%`        | The amount of time until the quest resets                   |
| `%ecoquests_quest_<quest>_time_since_start%`        | The amount of time since the player has started the quest, empty if not started |
| `%ecoquests_quest_<quest>_time_since_completed%`    | The amount of time since the player has completed the quest, empty if not completed |
| `%ecoquests_quest_<quest>_time_since%`              | Time since start / completion / "Not Yet Started"           |
| `%ecoquests_<quest>_task_<task>_required_xp%`       | The XP required to complete the task                        |
| `%ecoquests_<quest>_task_<task>_xp%`                | The XP the player has for the task                          |
| `%ecoquests_<quest>_task_<task>_description%`       | The description of the task                                 |
| `%ecoquests_<quest>_task_<task>_completed%`         | If the player has completed the task (true / false)         |
| `%ecoquests_<quest>_task_<task>_contribution%`      | The XP the player has added to the task. Global quests only |
| `%ecoquests_<quest>_task_<task>_contribution_percent%` | How much of the task the player has done, as a percentage. Global quests only |

## Category placeholders

Swap `<category>` for the category ID (the file name without `.yml`).

| Placeholder | Description |
| --- | --- |
| `%ecoquests_category_<category>_name%` | The display name of the category |
| `%ecoquests_category_<category>_complete%` | Whether the player has completed the category (true / false) |
| `%ecoquests_category_<category>_quests_completed%` | How many quests in the category the player has completed |
| `%ecoquests_category_<category>_quests_remaining%` | How many quests in the category the player has not yet completed |

`_complete` is computed live and reflects the current state after any quest reset.

### Task-amount placeholders
These placeholders depend on the number of tasks in the quest; they return info on the active tasks.

The task number can be any number up to the quest's number of tasks, or its `task-amount` if that is higher. Example: with `task-amount: 1`, you would use `%ecoquests_quest_<quest>_task_1_required_xp%` to see XP required for the 1st task.

| Placeholder                                                               | Description                                                           |
|---------------------------------------------------------------------------|-----------------------------------------------------------------------|
| `%ecoquests_quest_<quest>_task_<task_number>_required_xp%`           | The XP required to complete the [numbered] active task                |
| `%ecoquests_quest_<quest>_task_<task_number>_xp%`                    | The XP the player has for the [numbered] active task                  |
| `%ecoquests_quest_<quest>_task_<task_number>_completed%`             | If the player has completed the [numbered] active task (true / false) |
| `%ecoquests_quest_<quest>_task_<task_number>_description%`           | The description of the [numbered] active task                         |
| `%ecoquests_quest_<quest>_task_<task_number>_completed_description%` | The description (including completion) of the [numbered] active task  |
| `%ecoquests_quest_<quest>_task_<task_number>_contribution%`          | The XP the player has added to the [numbered] active task. Global quests only |
| `%ecoquests_quest_<quest>_task_<task_number>_contribution_percent%`  | How much of the [numbered] active task the player has done, as a percentage. Global quests only |

<hr/>

## Where to go next

- **Use them in quests:** [How to make a quest](how-to-make-a-quest) shows where quest placeholders apply.
- **Category placeholders:** [How to make a category](how-to-make-a-category) covers category setup and the `_complete` placeholder.
- **Commands:** [Commands and permissions](commands-and-permissions) lists the in-game commands.