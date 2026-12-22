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
use-local-storage: false

# Worlds that EcoQuests should be disabled in.
disabled-in-worlds: []

scan-interval: 20 # How often to scan for quests auto-starting (in ticks).

# The default maximum number of active quests a player can have at once.
# -1 means unlimited.
# Override per-player or per-group with ecoquests.quests.max.<number> permission.
max-active-quests: -1

gui:
  title: "Quest Book (Page %page%/%max_page%)" # Title of the /quests GUI. Supports %page% and %max_page% placeholders.


  # If true, players can left-click a quest icon in this GUI to start that quest.
  click-to-start: true

  # The title of the GUI when it shows one category's quests (/quests <category>).
  # %category% is the name of the category.
  category-title: "%category% Quests (Page %page%/%max_page%)"

  mask:
    # Each pattern line is one GUI row and must be 9 long; the row count
    # must match rows above. 0 is empty, 1 is the first material, 2 the
    # second, and so on, up to 9.
    materials: # Materials referenced by number in the pattern.
      - gray_stained_glass_pane
      - black_stained_glass_pane
    pattern: # One string per row, 9 characters each.
      - "111101111"
      - "100000001"
      - "100000001"
      - "100000001"
      - "100000001"
      - "111111111"

  quest-info: # The book icon summarising the player's quest progress.
    enabled: true # If false, hides this icon (and access to the completed-quests GUI).
    item: writable_book # Icon material.
    name: "&fQuest Book" # Icon display name.
    lore: # Icon lore. Supports placeholders.
      - ""
      - "&7Quests Completed: &f%ecoquests_quests_completed%"
      - "&7Quests Active: &f%ecoquests_quests_active%"
      - ""
      - "&eClick to view past quests!"

    location: # Slot for this icon (1-indexed).
      row: 1
      column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  quest-area: # Rectangle of slots that quest icons fill.
    top-left:
      row: 2
      column: 2
    bottom-right:
      row: 5
      column: 8

  prev-page: # Previous-page button.
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fPrevious Page"
      inactive: "&7Previous Page"
    location:
      row: 6
      column: 4
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  next-page: # Next-page button.
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fNext Page"
      inactive: "&7Next Page"
    location:
      row: 6
      column: 6
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  page-change-sound:
    enabled: true
    sound: ui.button.click
    pitch: 1.0
    volume: 1.0

  close: # Close button.
    item: barrier
    name: "&cClose"
    location:
      row: 6
      column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  # The button that goes back to the category GUI. Only shown in a category's quests GUI
  # when categories-gui is enabled.
  back:
    item: arrow
    name: "&fBack"
    location:
      row: 6
      column: 1
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages
  custom-slots: [ ]

# The GUI that lists quest categories. When enabled, /quests opens this GUI first,
# and clicking a category opens the quests in that category. With no categories to
# show, /quests opens the list of every quest instead.
categories-gui:
  enabled: false

  title: "Quest Categories"

  mask: # Same format as gui.mask.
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

  quest-info: # Same format as gui.quest-info.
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

  close: # Close button.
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
    category-name: "Other" # Replaces %category% in gui.category-title.
    location:
      row: 6
      column: 9
    locations: [ ] # Optional list of row/column slots; if set, the button shows in each of them instead of row/column

  # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages
  custom-slots: [ ]

completed-gui: # The GUI listing quests the player has finished.
  title: "Completed Quests (Page %page%/%max_page%)" # Title of the completed-quests GUI. Supports %page% and %max_page% placeholders.

  # Fills empty slots. Same materials-and-pattern rules as above.
  mask:
    materials: # Materials referenced by number in the pattern.
      - gray_stained_glass_pane
      - black_stained_glass_pane
    pattern: # One string per row, 9 characters each.
      - "111111111"
      - "100000001"
      - "100000001"
      - "100000001"
      - "100000001"
      - "011111111"

  quest-area: # Rectangle of slots that completed-quest icons fill.
    top-left:
      row: 2
      column: 2
    bottom-right:
      row: 5
      column: 8

  prev-page: # Previous-page button.
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fPrevious Page"
      inactive: "&7Previous Page"
    location:
      row: 6
      column: 4
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  next-page: # Next-page button.
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fNext Page"
      inactive: "&7Next Page"
    location:
      row: 6
      column: 6
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  page-change-sound:
    enabled: true
    sound: ui.button.click
    pitch: 1.0
    volume: 1.0

  back: # Button returning to the main quest book.
    item: arrow
    name: "&fBack"
    location:
      row: 6
      column: 1
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  # Custom GUI slots. See here for a how-to: https://hub.auxilor.io/wiki/eco/pages
  custom-slots: [ ]

tasks: # How a task line renders inside a quest icon.
  completed: "&a&l✔ &r&f%description%" # Line shown when a task is done.
  not-completed: "&c&l❌ &r&f%description%" # Line shown when a task is not done.

  # Ways to tell the player when they gain XP in a task. Every part is off by default.
  # A quest can override any key here in its own gain-xp section, and a task in its own
  # gain-xp section. The task's setting wins over the quest's.
  # Players can turn these off for themselves with /quests toggleprogress.
  # Placeholders:
  # %quest% - The name of the quest
  # %task% - The description of the task
  # %xp% - The XP the player has in the task
  # %required_xp% - The XP required to complete the task
  # %gained_xp% - The XP gained since the last 3 second pause in gains
  # %percentage_progress% - The progress through the task, as a percentage
  gain-xp:
    message:
      enabled: false
      message:
        - "&fProgress in &e%quest%&f: %task% &e+%gained_xp%"
    action-bar:
      enabled: false
      message: "&e%quest% &8| &f%task% &8| &e+%gained_xp%"
    title:
      enabled: false

      # Durations are in seconds
      fade-in: 0.1
      stay: 1
      fade-out: 0.4

      title: ""
      subtitle: "&f%task% &e+%gained_xp%"
    boss-bar:
      enabled: false
      format: "&e%quest% &8| &f%task%"
      # The color of the boss bar (from https://hub.spigotmc.org/javadocs/spigot/org/bukkit/boss/BarColor.html)
      color: yellow
      # The style of the boss bar (from https://hub.spigotmc.org/javadocs/spigot/org/bukkit/boss/BarStyle.html)
      style: solid
      # How long the boss bar should last after the last XP gain (in milliseconds)
      duration: 2500
    sound:
      # If a sound should be played
      enabled: false
      # The sound that should be played
      sound: entity_experience_orb_pickup
      # Pitch between 0.5 and 2
      pitch: 2
      # The volume
      volume: 0.1
      # The category
      category: player

quests:
  icon: # How each quest renders in the GUI.
    name: "&e%quest%" # The name of the icon.
    line-wrap: 32 # Wrap lore lines at this character width.
    # Available placeholders: %quest%, %category%, %description%, %tasks%, %rewards%,
    # %time_since%, %time_until_reset%
    # %category% returns the category display name, or an empty string if the quest has no category.
    # %tasks% and %rewards% expand into multiple lines; all others are single-line.
    lore: # Icon lore. Supports quest placeholders.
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

  complete: # What the player sees and hears when a quest completes.
    message:
      enabled: true # Send the chat message.
      message:
        - "&f"
        - " &#eacda3&lQUEST COMPLETE: &f%quest%"
        - "&f"
        - " &#eacda3&lREWARDS:"
        - "%rewards%"
        - "&f"
    title:
      enabled: true # Show the on-screen title.
      fade-in: 0.5 # Seconds.
      stay: 4 # Seconds.
      fade-out: 0.5 # Seconds.

      title: "&#eacda3&lQuest Complete!"
      subtitle: "&f%quest%"
    sound:
      enabled: true # Play the sound.
      sound: ui_toast_challenge_complete # Sound to play.
      pitch: 1.5 # Between 0.5 and 2.
      volume: 1.0 # Volume.
      category: player # Sound category.

  start: # What the player sees and hears when a quest starts.
    message:
      enabled: true # Send the chat message.
      message:
        - "&f"
        - " &#eacda3&lNEW QUEST: &f%quest%"
        - "&f"
        - " &#eacda3&lREWARDS:"
        - "%rewards%"
        - "&f"
    title:
      enabled: false # Show the on-screen title.
      fade-in: 0.5 # Seconds.
      stay: 4 # Seconds.
      fade-out: 0.5 # Seconds.

      title: "&#eacda3&lNew Quest!"
      subtitle: "&f%quest%"
    sound:
      enabled: true # Play the sound.
      sound: entity_player_levelup # Sound to play.
      pitch: 1.9 # Between 0.5 and 2.
      volume: 1.0 # Volume.
      category: player # Sound category.
```

<hr/>

## Where to go next

- **Make a quest:** [How to make a quest](how-to-make-a-quest) covers the per-quest config files.
- **GUI item references:** the `item` fields use the [Item Lookup System](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system).
- **Custom GUI slots:** read the [custom GUI slots how-to](https://hub.auxilor.io/wiki/eco/pages).

