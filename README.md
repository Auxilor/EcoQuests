<div align="center">

# EcoQuests

**Quests made of tasks, with rewards, categories and resets.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoQuests?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecoquests)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoQuests/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoQuests/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/19455?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoQuests/19455)
[![Players](https://img.shields.io/bstats/players/19455?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoQuests/19455)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecoquests) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Quests from tasks.** Build each quest from reusable tasks that track any eco trigger.
- **Resets.** Make a quest daily, weekly, monthly or any other cycle.
- **Categories.** Group quests and reward players who finish them all.
- **Global quests.** The whole server works towards one goal together.
- **Cross-server.** Works on BungeeCord and Velocity networks with a shared database.

## Buy

| | |
| --- | --- |
| **EcoQuests** | [EcoHub](https://ecohub.wiki/resources/ecoquests), [SpigotMC](https://www.spigotmc.org/resources/111920/), [BuiltByBit](https://builtbybit.com/resources/30986/) or [VoxelShop](https://polymart.org/resource/4600) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoQuests and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecoquests) covers everything. Good places to start:

- [How to Make a Quest](ecohub/ecoquests/how-to-make-a-quest.md)
- [How to Make a Task](ecohub/ecoquests/how-to-make-a-task.md)
- [How to Make a Category](ecohub/ecoquests/how-to-make-a-category.md)
- [PlaceholderAPI](ecohub/ecoquests/placeholderapi.md)
- [Commands and Permissions](ecohub/ecoquests/commands-and-permissions.md)
- [Plugin Config](ecohub/ecoquests/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoQuests
cd EcoQuests
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoQuests:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoQuests is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
