# CraftMMO

A WynnCraft-style MMORPG plugin for **Folia 1.21.11** (Paper-compatible). Built from scratch in Java 21, designed for native Folia regionised threading and a SQLite-backed persistent world.

> Part of the [CraftEnterprise](https://github.com/PopsukKlinmonta) Velocity + Folia server stack.

---

## Features

| Subsystem | Status | Notes |
|---|---|---|
| 5 MMO Classes | Done | Warrior · Mage · Archer · Assassin · Shaman |
| Spell Combo System | Done | 4 spells per class (L-R-L, R-L-R, R-R-R, R-L-L) |
| Custom Items | Done | Weapons, armor, accessories with rolled identifications |
| Item Rarity Tiers | Done | Normal · Unique · Rare · Legendary · Fabled · Mythic · Set |
| Custom Mobs | Done | Custom HP/damage/defense, XP & emerald drops |
| Region System | Done | Cuboid regions with title/subtitle on entry |
| Emerald Currency | Done | Physical (EM/EB) + digital bank balance |
| Skill Points | Done | STR · DEX · INT · DEF · AGI |
| YAML → SQLite Import | Done | Edit `items.yml` / `mobs.yml` / `regions.yml`, run `/mmo reload` |
| Quest System | Planned | |
| Dungeons | Planned | |

---

## Requirements

- **Server:** Folia 1.21.11 or any Paper 1.21.11 fork
- **Java:** 21 or newer (tested on Java 25)
- **Network:** First boot needs internet to fetch SQLite-JDBC + HikariCP via Paper's `library-loader` (~3 MB)

---

## Installation

1. Drop `CraftMMO.jar` into your server's `plugins/` folder.
2. Start the server. The plugin auto-creates `plugins/CraftMMO/` containing default `items.yml`, `mobs.yml`, `regions.yml`, `config.yml` and `data.db` (SQLite).
3. In-game:
   ```
   /mmo class WARRIOR
   /mmo mob spawn goblin
   ```

---

## Building from source

```bash
mvn -DskipTests package
```

The output JAR will be at `target/CraftMMO-0.1.0.jar`.

> **Important:** Do not relocate the `org.sqlite` package in Maven Shade. The SQLite JDBC driver bundles a JNI native library that breaks if relocated. We use Paper's `libraries:` entry in `plugin.yml` for runtime loading instead.

---

## Configuration

All gameplay data lives in human-friendly YAML files under `plugins/CraftMMO/`:

| File | Purpose |
|---|---|
| `config.yml` | XP curve, mana costs, combo timing, region toggles, currency conversion |
| `items.yml` | Item templates (weapons, armor, accessories) with rolled identifications |
| `mobs.yml` | Mob templates with HP, damage, XP/emerald rewards |
| `regions.yml` | Cuboid regions with titles shown on player entry |

Edit these files freely, then run `/mmo reload` in-game (no restart needed). The plugin upserts changes into SQLite while preserving player progress.

See **[CraftMMO_WIKI.md](CraftMMO_WIKI.md)** for the full admin guide, command reference, and YAML field documentation.

---

## Commands

### Player
| Command | Description |
|---|---|
| `/mmo profile [player]` | View profile, level, stats, class |
| `/mmo class <name>` | Pick your class |
| `/mmo skill <stat> [amount]` | Spend skill points (str/dex/int/def/agi/reset) |
| `/mmo eco balance` | Check digital emerald balance |

### Admin (`craftmmo.admin`)
| Command | Description |
|---|---|
| `/mmo give <player> <itemId> [amount]` | Give a custom item |
| `/mmo mob spawn <id>` | Spawn a custom mob |
| `/mmo region create <name> <minLv> <maxLv>` | Create a 32-block radius region around you |
| `/mmo region info` | Inspect the region you stand in |
| `/mmo eco give/take/set <player> <amount>` | Manage emerald balances |
| `/mmo reload` | Re-import YAML and reload all in-memory registries |

---

## Architecture

```
com.craftenterprise.mmo
├── CraftMMOPlugin           ← entry point, wires services
├── core                     ← ServiceRegistry, FoliaScheduler, Messages
├── storage                  ← Database (SQLite + Hikari), Schema, YamlImporter, dao
├── profile                  ← PlayerProfile, ProfileManager, ExpManager
├── currency                 ← EmeraldEconomy
├── region                   ← Region, RegionManager
├── item                     ← ItemEnums, ItemTemplate, ItemFactory, LoreRenderer, ItemRegistry
├── classes                  ← MmoClass + 5 impls (Warrior, Mage, Archer, Assassin, Shaman)
│   └── SpellCaster          ← combo input handler
├── mob                      ← MobTemplate, MobManager
└── command                  ← MmoCommand (root /mmo + tab-completer)
```

Threading model: every entity-touching write goes through `FoliaScheduler` so the plugin runs cleanly on Folia's regionised tick threads.

---

## License

MIT — feel free to fork and adapt for your own server.
