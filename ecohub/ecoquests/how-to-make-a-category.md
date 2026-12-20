---
title: "How to Make a Category"
sidebar_position: 3
---

A **category** groups quests together so players can track progress across a set of related goals. When a player completes every quest in a category, the category runs its own effects. This page covers making one from scratch.

## Quick start

1. Open the `/categories/` folder and create a new file, e.g. `easy.yml`. The file name is the category ID.
2. Set the `name` and optionally configure `effects` to run on completion.
3. Add `category: <id>` to any quest you want grouped under this category.
4. Optionally set `gui.item`, and set `categories-gui.enabled` to true in `config.yml` to give `/quests` a category menu.
5. Run `/ecoquests reload`.

:::tip
`_example.yml` is included as a reference and is **never loaded**. You can organise category files into subfolders and they will still load.
:::

## Naming and IDs

The file name without `.yml` is the category ID. Quests join the category with `category: <id>`, and placeholders and `/quests <category>` use it too.

:::warning ID rules
IDs may only contain lowercase letters, numbers, and underscores (a-z, 0-9, _). No spaces, capitals, or hyphens, or the category will not load.
:::

## The structure of a category

| Part | What it controls |
| --- | --- |
| **Category info** | The display name |
| **GUI** | How the category shows in the category menu |
| **Effects** | What runs when a player completes every quest in it |

```yaml
# === Category info: what it is called ===
name: "Easy" # The display name.

# === GUI: how it shows in the category menu ===
gui:
  enabled: true # Optional. Whether the category shows in the category GUI. Defaults to true.
  item: lime_dye # Optional. The icon, read with the Item Lookup System. Defaults to book.
  started-item: writable_book # Optional. The icon once any quest in the category is started. Falls back to item.
  completed-item: enchanted_book # Optional. The icon once every quest in the category is completed. Falls back to item.
  lore: # Lines added to the top of the icon lore.
    - "&7Quests to get you started."
  position: # Optional. Pins the category to an exact slot instead of placing it automatically.
    row: 2
    column: 2

# === Effects: run when the category is completed ===
effects: [ ] # Run every time the category is completed, including after a reset.
```

### Category info

```yaml
name: "Easy"
```

To put a quest in the category, add one line to the quest config:

```yaml
category: easy # The category ID, the file name without .yml.
```

Leave the line out for quests that belong to no category. If the category ID does not match a loaded category, a warning is printed to the console and the quest behaves normally.

### GUI

Set `categories-gui.enabled` to true in `config.yml` to turn `/quests` into a menu of categories. Clicking a category opens a quests GUI with only that category's quests, and its back button returns to the category menu. Players can also open one category directly with `/quests <category>`, whether or not the category menu is enabled.

Quests with no category are listed behind the `categories-gui.uncategorised` button, which only shows when such quests exist. With no categories to show, `/quests` opens the list of every quest.

Each category's icon uses its `gui.item`, with `gui.lore` lines above the shared `categories-gui.category-icon` lore. Categories with `gui.enabled: false` are left out of the menu. `gui.position` must fall within `categories-gui.category-area` in `config.yml`. The quests GUI for a category uses the `gui` settings from `config.yml`, with `gui.category-title` as its title.

### Effects

`effects` run when the player completes every quest in the category. They run every time the category is completed, so if a resettable quest resets and the player completes it again, they run again.

:::danger Effects are their own system
Effects and conditions are configured by the shared libreforge system, not by EcoQuests:

- [Configuring an Effect](https://hub.auxilor.io/wiki/libreforge/configuring-an-effect)
- [Configuring an Effect Chain](https://hub.auxilor.io/wiki/libreforge/configuring-a-chain)
:::

## Internal placeholders

These work in `gui.lore` and in `categories-gui.category-icon` in `config.yml`. For PlaceholderAPI placeholders about categories, see [PlaceholderAPI](placeholderapi).

| Placeholder | What it returns |
| --- | --- |
| `%category%` | The category's display name |
| `%quests_completed%` | How many of its quests the player has completed |
| `%quests_active%` | How many of its quests the player has active |
| `%quests_total%` | How many quests the category has |

:::tip Troubleshooting
- **Category won't load?** Check the file name is lowercase letters, numbers, and underscores only, then run `/ecoquests reload`.
- **Quest not in the category?** Check its `category` line matches the file name. A wrong ID prints a warning in the console.
- **Category missing from the menu?** Set `categories-gui.enabled: true` in `config.yml`, and check the category does not have `gui.enabled: false`.
:::

<hr/>

## Where to go next

- **Build quests for your category:** [How to make a quest](how-to-make-a-quest) covers the `category` field and the full quest config.
- **Track progress:** [PlaceholderAPI](placeholderapi) lists all category placeholders.
- **Defaults:** the shipped categories live [here](https://github.com/Auxilor/EcoQuests/tree/master/eco-core/core-plugin/src/main/resources/categories).
