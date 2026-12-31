---
title: "How to Make a Quest"
sidebar_position: 1
---

A **quest** is a goal made up of one or more **tasks**; when a player finishes every selected task, the quest completes and runs its **rewards**. Each quest is its own config file. This page covers making one from scratch.

## Quick start

1. Open the `/quests/` folder and copy `_example.yml` to a new file, e.g. `traveller.yml`. The file name is the quest ID.
2. Set the `name`, `description`, and `reset-time` for your quest.
3. Add one or more entries under `tasks`, each referencing a task ID and its `xp` requirement.
4. Configure the `rewards` to run when the quest completes.
5. Run `/ecoquests reload`, then open `/quests` and confirm your quest shows up in the book.

:::tip
`_example.yml` is included as a reference and is **never loaded**, so copy or rename it to make a real quest. You can also organise quests into subfolders inside `quests/`, and they'll still load.
:::

## Naming and IDs

The file name without `.yml` is the quest ID; it's what you use in commands and placeholders. Items referenced anywhere in the file (e.g. the GUI icon) use the [Item Lookup System](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system).

:::warning ID rules
IDs may only contain lowercase letters, numbers, and underscores (a-z, 0-9, _). No spaces, capitals, or hyphens, or the quest will not load.
:::

## The structure of a quest

| Part | What it controls |
| --- | --- |
| **Quest info** | The name, description, and reset timer |
| **Category** | The optional category this quest belongs to |
| **Global quest** | Optional, makes the whole server work on the quest together |
| **Tasks** | The goals players complete and their XP requirements |
| **Rewards** | What the player gets when the quest completes |
| **Quest start** | When and how the quest begins |
| **Gain XP display** | Optional progress messages for this quest's tasks |
| **GUI** | How the quest appears in the `/quests` menu |

```yaml
# === Quest info: name, description, reset ===
name: "Traveller" # Shown in the GUI and the %quest% placeholder.
description: "&7Stretch your legs! Walk around The Nether and find new places to explore." # A single line, or a list of lines.
reset-time: -1 # Minutes between resets; -1 disables. 1 day: 1440, 1 week: 10080, 1 month: 43200.
# Optional fixed schedule; takes priority over reset-time
# reset-schedule:
#   type: weekly # daily, weekly, or monthly
#   time: "06:00" # 24-hour HH:mm
#   day: monday # Weekly: weekday name. Monthly: day of month from 1 to 31
#   timezone: "Europe/London" # Optional; defaults to the server timezone

# === Category: optional grouping ===
category: easy # The ID of a category file in /categories/. Omit if not using categories.

# === Global quest: the whole server works together ===
global: false # Optional. If true, all players share the progress.

# === Tasks: the goals and their XP requirements ===
tasks:
  - task: move # A task ID from the /tasks/ folder.
    xp: 1000 # XP needed on this task. Use 1 for a single-action task.
task-amount: -1 # How many of the above tasks to pick (resettable quests); -1 uses all.

# === Rewards: what the player gets on completion ===
reward-messages: # Lines shown by the %rewards% placeholder in icons and messages.
  - " &8» &r&f+2 %ecoskills_defense_name%"
rewards: # Effects run when the quest completes.
  - id: give_item
    args:
      items:
        - emerald 5

# === Quest start: when and how the quest begins ===
announce-start: false # Tell the player when the quest auto-starts.
start-effects: [] # Effects run when the quest starts.
start-conditions: # Conditions that auto-start the quest when met.
  - id: in_world
    args:
      world: world_nether
auto-start: true # Start automatically when conditions are met. If false, only /ecoquests start works.

# === Gain XP display: optional progress messages for this quest's tasks ===
gain-xp:
  boss-bar:
    enabled: true

# === GUI: how the quest appears in /quests ===
gui:
  enabled: true # Show this quest in the GUI.
  always: false # Show even when not started.
  hide-locked: false # With always, hide until start-conditions are met.
  show-completed: false # Keep this quest in its slot after completion.
  item:
    default: paper # GUI icon, read via the Item Lookup System.
    started: writable_book # Optional. GUI icon once started, falls back to default.
    completed: enchanted_book # Optional. GUI icon once completed, falls back to default.
    locked: gray_dye # Optional. GUI icon while start-conditions are not met, falls back to default.
  # name: "&e%quest%" # Optional. Icon name, overrides quests.icon.name in config.yml.

  # Optional. Pins this quest to an exact slot instead of auto-placing it.
  # Coordinates are absolute menu coordinates, checked against gui.quest-area.
  # position:
  #   page: 1
  #   row: 2
  #   column: 2
```

### Quest info

The basic identity of the quest and how often it resets.

```yaml
name: "Traveller" # Shown in the GUI and the %quest% placeholder.
description: "&7Stretch your legs! Walk around The Nether and find new places to explore." # A single line, or a list of lines.
reset-time: -1 # Minutes between resets; -1 disables. 1 day: 1440, 1 week: 10080, 1 month: 43200.
```

For resets anchored to a specific clock time, add `reset-schedule`. It takes priority over
`reset-time`, which remains available for interval-based and existing quest configs.

```yaml
# Every day at 06:00 in the server's timezone.
reset-schedule:
  type: daily
  time: "06:00"
```

```yaml
# Every Monday at 06:00 London time.
reset-schedule:
  type: weekly
  day: monday
  time: "06:00"
  timezone: "Europe/London"
```

```yaml
# On the first day of every month at 06:00 UTC.
reset-schedule:
  type: monthly
  day: 1
  time: "06:00"
  timezone: "UTC"
```

Times use the 24-hour `HH:mm` format. `timezone` accepts an
[IANA TZ database timezone](https://en.wikipedia.org/wiki/List_of_tz_database_time_zones)
and defaults to the server's timezone when omitted. Using a named timezone keeps the
configured local time consistent through daylight-saving changes. For monthly schedules,
`day` accepts 1 through 31; if a month is shorter, the reset occurs on that month's final day.

### Category

Assign the quest to a category so it counts toward category completion. The value must match a file name (without `.yml`) in the `/categories/` folder.

```yaml
category: easy # Omit this line if the quest does not belong to a category.
```

See [How to make a category](how-to-make-a-category) for the full category setup.

### Global quest

Set `global` to true for a quest that the whole server works on together. Every player's XP goes towards the same tasks, and everyone who earned any of it gets the rewards when the tasks are done.

```yaml
global: true # Leave out or set to false for a normal quest.
```

- **No start needed:** global quests are always running, so `auto-start`, `announce-start` and `start-effects` do nothing. They can't be started or cancelled, and don't count towards `max-active-quests`.
- **Start-conditions:** a player only earns XP for the quest while they meet its `start-conditions`.
- **Offline players:** a player who is offline when the quest completes gets the rewards when they next join, even if the quest has reset since then.
- **Task effects:** a task's `on-complete` effects run for the player who finishes the task. If players on different servers finish it together, they can take a few seconds and run for one of those players.
- **Resets:** `reset-time`, `reset-schedule` and `/ecoquests reset` clear the shared progress. For a quest that never resets, use `/ecoquests resetplayer all <quest>`.
- **Several servers:** servers on the same eco database share the progress, which can take a few seconds to show on the others. Set `use-local-storage` to true in [config.yml](plugin-config) to keep it separate.

Use `%contribution%` and `%contribution_percent%` to show or reward each player's own part. They work in the quest's `description`, `reward-messages` and `rewards`, in the messages in `config.yml`, and in a task's `description` and `on-complete`. In a task they count that task only.

```yaml
rewards:
  - id: give_money # Everyone who took part gets 100, plus 10 for each XP they added.
    args:
      amount: 100 + %contribution% * 10
```

XP over the goal isn't counted, so the contributions to a quest never add up to more than 100%.

:::warning XP requirements
The XP requirement is the same for everyone, so it can't use player placeholders such as `%ecoskills_combat%`. It is worked out once, and again after each reset.
:::

### Tasks

The list of tasks the player must complete, each with the XP needed to finish it.

```yaml
# XP requirements accept placeholder math, e.g. %ecoskills_combat% * 100, or random(min,max).
tasks:
  - task: move # A task ID from the /tasks/ folder.
    xp: 1000 # Use 1 when the task is a single action.

# For resettable quests, how many of the above tasks to select; -1 uses all.
task-amount: -1
```

### Rewards

What the player receives when every task is done.

```yaml
reward-messages: # Lines shown by the %rewards% placeholder in icons and messages.
  - " &8» &r&f+2 %ecoskills_defense_name%"
rewards: # Effects run when the quest completes.
  - id: give_item
    args:
      items:
        - emerald 5
```

:::danger Effects are their own system
`rewards`, `start-effects`, and `start-conditions` all run on the effect and condition system, which is shared across every eco plugin and documented separately.

- [Configuring an Effect](https://hub.auxilor.io/wiki/libreforge/configuring-an-effect)
- [Configuring an Effect Chain](https://hub.auxilor.io/wiki/libreforge/configuring-a-chain)
:::

### Quest start

Controls when the quest begins and what happens at that moment.

```yaml
announce-start: false # Tell the player when the quest auto-starts.
start-effects: [] # Effects run the moment the quest starts.
start-conditions: # When all are met, the quest auto-starts (if auto-start is true).
  - id: in_world
    args:
      world: world_nether
# If gui.always is true, unmet start-conditions show as not-met lines on the GUI icon.
auto-start: true # If false, the quest can only be started with /ecoquests start.
```

### Gain XP display

Overrides the `tasks.gain-xp` messages in [config.yml](plugin-config) for every task in this quest, key by key. A task's own `gain-xp` section wins over this one. See [How to make a task](how-to-make-a-task) for the parts and placeholders.

```yaml
gain-xp: # Optional.
  boss-bar:
    enabled: true
```

### GUI

How the quest is displayed in the `/quests` book.

```yaml
gui:
  enabled: true # Show this quest in the GUI.
  always: false # Show even when the player hasn't started it.
  hide-locked: false # With always, hide the quest until its start-conditions are met.
  show-completed: false # Keep this quest in its slot after completion.
  item:
    default: paper # GUI icon, read via the Item Lookup System.
    started: writable_book # Optional. GUI icon once started, falls back to default.
    completed: enchanted_book # Optional. GUI icon once completed, falls back to default.
    locked: gray_dye # Optional. GUI icon while start-conditions are not met, falls back to default.
  # name: "&e%quest%" # Optional. Icon name, overrides quests.icon.name in config.yml.

  # Optional. Pins this quest to an exact slot instead of auto-placing it.
  # Coordinates are absolute menu coordinates, checked against gui.quest-area.
  # position:
  #   page: 1
  #   row: 2
  #   column: 2
```

`item.started` and `item.completed` change the icon as the player moves through the quest. Leave either out to keep `item.default` for that state, or set `item` to one lookup string for every state. The completed icon shows in the completed-quests GUI, and in the main GUI with `show-completed`.

`name` sets the icon name for this quest, with the same placeholders as `quests.icon.name` in `config.yml`, which it overrides. Set one `name`, or `name.default`, `name.started`, `name.completed` and `name.locked` per state (a missing state uses `name.default`). Leave it out to use `quests.icon.name`.

The older `started-item`, `completed-item` and `locked-item` keys still work.

`item.locked` shows while the player has not started the quest and does not meet its start-conditions, for example later quests in a chain shown with `always` and `hide-locked: false`. Leave it out to keep `item.default`.

Use `hide-locked` for quest chains: give each later quest a `has_completed_quest` start condition on the one before it, and set `always` and `hide-locked` to true. Each chain then shows only the quest the player can start next.

```yaml
gui:
  enabled: true
  always: true
  hide-locked: true
  item: cobblestone

start-conditions:
  - id: has_completed_quest
    args:
      quest: cobblestone_miner1
```

## Internal placeholders

These work in the quest icon lore and quest messages in `config.yml` and the language file.

| Placeholder | What it returns |
| --- | --- |
| `%quest%` | The quest's name |
| `%category%` | The quest's category name, or the `no-category` text from your language file |
| `%description%` | The quest's description, one line per description line |
| `%rewards%` | The quest's reward messages, one per line |
| `%tasks%` | The quest's tasks with their progress, one per line |
| `%time_until_reset%` | The time until the quest resets |
| `%time_since%` | The time since the player completed the quest |
| `%contribution%` | The XP the player has added to the global quest, or 0 for a normal quest |
| `%contribution_percent%` | How much of the global quest the player has done, as a percentage |

:::tip Troubleshooting
- **Quest not loading?** Check the file name is lowercase letters, numbers, and underscores only, and that it isn't prefixed with `_`.
- **Quest missing from the GUI?** Set `gui.enabled` to true, and `gui.always` to true if you want it visible before it's started.
- **Quest not where I put it?** Check the server console at reload: an invalid or colliding `gui.position` logs a warning and falls back to automatic placement.
- **Quest never auto-starts?** Confirm `auto-start` is true and the player actually meets every entry under `start-conditions`.
:::

<hr/>

## Where to go next

- **Build the goals:** [How to make a task](how-to-make-a-task) covers the tasks a quest references.
- **Group quests:** [How to make a category](how-to-make-a-category) covers grouping quests and rewarding category completion.
- **Defaults:** the shipped quest configs are [here](https://github.com/Auxilor/EcoQuests/tree/master/eco-core/core-plugin/src/main/resources/quests).
