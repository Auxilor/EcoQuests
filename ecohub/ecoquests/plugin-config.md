---
title: "Plugin Config"
sidebar_position: 6
---

This is the main `config.yml` for EcoQuests, found at `/plugins/EcoQuests/config.yml`. It controls global behaviour: the quest book GUI, the completed-quests GUI, and the messages, titles, and sounds shown when a quest starts or completes. Edit it, then run `/ecoquests reload` to apply your changes.

:::warning
Changing `use-local-storage` switches where player data is stored. Restart the server after changing it; a reload alone will not migrate or refresh data.
:::

## Default config.yml

```yaml
#
# EcoQuests
# by Auxilor
#

# Even if eco is set up to use a database, you can
# force EcoQuests to save to local storage to disable
# cross-server sync.
use-local-storage: false

# Worlds that EcoQuests should be disabled in
disabled-in-worlds: []

scan-interval: 20 # How often to scan for quests auto-starting (in ticks)

# The default maximum number of active quests a player can have at once.
# -1 means unlimited.
# Override per-player or per-group with ecoquests.quests.max.<number> permission.
max-active-quests: -1

gui:
  title: "Quest Book (Page %page%/%max_page%)"


  # If true, players can left-click a quest icon in this GUI to start that quest.
  click-to-start: true

  # The title of the GUI when it shows one category's quests (/quests <category>).
  # %category% is the name of the category.
  category-title: "%category% Quests (Page %page%/%max_page%)"

  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.

    materials:
      - gray_stained_glass_pane
      - black_stained_glass_pane
    pattern:
      - "111101111"
      - "100000001"
      - "100000001"
      - "100000001"
      - "100000001"
      - "111111111"

  quest-info:
    enabled: true # If false, the quest-info book (and access to the completed-quests GUI) is hidden
    item: writable_book
    name: "&fQuest Book"
    lore:
      - ""
      - "&7Quests Completed: &f%ecoquests_quests_completed%"
      - "&7Quests Active: &f%ecoquests_quests_active%"
      - ""
      - "&eClick to view past quests!"

    location:
      row: 1
      column: 5
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  quest-area:
    top-left:
      row: 2
      column: 2
    bottom-right:
      row: 5
      column: 8

  prev-page:
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fPrevious Page"
      inactive: "&7Previous Page"
    location:
      row: 6
      column: 4
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  next-page:
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fNext Page"
      inactive: "&7Next Page"
    location:
      row: 6
      column: 6
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  page-change-sound:
    enabled: true
    sound: ui.button.click
    pitch: 1.0
    volume: 1.0

  close:
    item: barrier
    name: "&cClose"
    location:
      row: 6
      column: 5
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  # The button that goes back to the category GUI. Only shown in a category's quests GUI
  # when categories-gui is enabled.
  back:
    item: arrow
    name: "&fBack"
    location:
      row: 6
      column: 1
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

# The GUI that lists quest categories. When enabled, /quests opens this GUI first,
# and clicking a category opens the quests in that category. With no categories to
# show, /quests opens the list of every quest instead.
categories-gui:
  enabled: false

  title: "Quest Categories"


  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.

    materials:
      - gray_stained_glass_pane
      - black_stained_glass_pane
    pattern:
      - "111101111"
      - "100000001"
      - "100000001"
      - "100000001"
      - "100000001"
      - "111101111"

  # The area that category icons are placed in. Categories with gui.position set
  # go to that slot, the rest fill the free slots in alphabetical order of their ID.
  category-area:
    top-left:
      row: 2
      column: 2
    bottom-right:
      row: 5
      column: 8

  # The icon of each category. The item is set per category, in the category's gui.item.
  # %category% is the name of the category, %quests_completed%, %quests_active% and
  # %quests_total% count the quests in the category.
  category-icon:
    name: "&e%category%"
    lore:
      - ""
      - "&7Completed: &f%quests_completed%&7/&f%quests_total%"
      - "&7Active: &f%quests_active%"
      - ""
      - "&eClick to view quests!"

  quest-info:
    enabled: true
    item: writable_book
    name: "&fQuest Book"
    lore:
      - ""
      - "&7Quests Completed: &f%ecoquests_quests_completed%"
      - "&7Quests Active: &f%ecoquests_quests_active%"
      - ""
      - "&eClick to view past quests!"
    location:
      row: 1
      column: 5
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  close:
    item: barrier
    name: "&cClose"
    location:
      row: 6
      column: 5
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  # The button that opens the quests with no category. Shown only when such quests exist,
  # unless enabled is set here.
  uncategorised:
    item: chest
    name: "&eOther Quests"
    lore:
      - ""
      - "&eClick to view quests!"
    category-name: "Other" # Replaces %category% in gui.category-title
    location:
      row: 6
      column: 9
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

completed-gui:
  title: "Completed Quests (Page %page%/%max_page%)"


  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.

    materials:
      - gray_stained_glass_pane
      - black_stained_glass_pane
    pattern:
      - "111111111"
      - "100000001"
      - "100000001"
      - "100000001"
      - "100000001"
      - "011111111"

  quest-area:
    top-left:
      row: 2
      column: 2
    bottom-right:
      row: 5
      column: 8

  prev-page:
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fPrevious Page"
      inactive: "&7Previous Page"
    location:
      row: 6
      column: 4
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  next-page:
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fNext Page"
      inactive: "&7Next Page"
    location:
      row: 6
      column: 6
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  page-change-sound:
    enabled: true
    sound: ui.button.click
    pitch: 1.0
    volume: 1.0

  back:
    item: arrow
    name: "&fBack"
    location:
      row: 6
      column: 1
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

tasks:
  # The line to show when a task is completed
  completed: "&a&l✔ &r&f%description%"
    # The line to show when a task is not completed
  not-completed: "&c&l❌ &r&f%description%"

  # Ways to tell the player when they gain XP in a task. Every part is off by default.
  # A quest or a task can override any key in its own gain-xp section. The task wins.
  # Players can turn these off for themselves with /quests toggleprogress.
  # Placeholders: %quest%, %task%, %xp%, %required_xp%, %gained_xp%, %percentage_progress%.
  gain-xp:
    message:
      enabled: false # Send a chat message.
      message:
        - "&fProgress in &e%quest%&f: %task% &e+%gained_xp%"
    action-bar:
      enabled: false # Show an action bar.
      message: "&e%quest% &8| &f%task% &8| &e+%gained_xp%"
    title:
      enabled: false # Show an on-screen title.
      fade-in: 0.1 # Seconds.
      stay: 1 # Seconds.
      fade-out: 0.4 # Seconds.
      title: ""
      subtitle: "&f%task% &e+%gained_xp%"
    boss-bar:
      enabled: false # Show a boss bar filled to the task progress.
      format: "&e%quest% &8| &f%task%"
      color: yellow # A Bukkit BarColor.
      style: solid # A Bukkit BarStyle.
      duration: 2500 # Milliseconds the bar stays after the last XP gain.
    sound:
      enabled: false # Play the sound.
      sound: entity_experience_orb_pickup # Sound to play.
      pitch: 2 # Between 0.5 and 2.
      volume: 0.1 # Volume.
      category: player # Sound category.

quests:
  icon:
    name: "&e%quest%" # The name of the icon
    line-wrap: 32 # Lore line-wrapping
    lore:
      - "%description%"
      - ""
      - "&fTasks:"
      - " %tasks%"
      - ""
      - "&fRewards:"
      - " %rewards%"
      - ""
      - "%time_since%"

    # Lore lines appended to the icon when the quest is currently startable
    # (not started, not completed, start-conditions met, click-to-start enabled).
    # Set to [] to disable the hint.
    click-to-start-lore:
      - ""
      - "&eClick to start!"

  complete:
    message:
      enabled: true
      message:
        - "&f"
        - " &#eacda3&lQUEST COMPLETE: &f%quest%"
        - "&f"
        - " &#eacda3&lREWARDS:"
        - "%rewards%"
        - "&f"
    title:
      enabled: true

      # Durations are in seconds
      fade-in: 0.5
      stay: 4
      fade-out: 0.5

      title: "&#eacda3&lQuest Complete!"
      subtitle: "&f%quest%"
    sound:
      # If a sound should be played
      enabled: true
      # The sound that should be played
      sound: ui_toast_challenge_complete
      # Pitch between 0.5 and 2
      pitch: 1.5
      # The volume
      volume: 1.0
      # The category
      category: player

  start:
    message:
      enabled: true
      message:
        - "&f"
        - " &#eacda3&lNEW QUEST: &f%quest%"
        - "&f"
        - " &#eacda3&lREWARDS:"
        - "%rewards%"
        - "&f"
    title:
      enabled: false

      # Durations are in seconds
      fade-in: 0.5
      stay: 4
      fade-out: 0.5

      title: "&#eacda3&lNew Quest!"
      subtitle: "&f%quest%"
    sound:
      # If a sound should be played
      enabled: true
      # The sound that should be played
      sound: entity_player_levelup
      # Pitch between 0.5 and 2
      pitch: 1.9
      # The volume
      volume: 1.0
      # The category
      category: player
```

<hr/>

## Where to go next

- **Make a quest:** [How to make a quest](how-to-make-a-quest) covers the per-quest config files.
- **GUI item references:** the `item` fields use the [Item Lookup System](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system).
- **Custom GUI slots:** read the [custom GUI slots how-to](https://hub.auxilor.io/wiki/eco/pages).

