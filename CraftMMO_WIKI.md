# CraftMMO Server Wiki & Admin Guide

Welcome to the **CraftMMO** Wiki! This document covers everything you need to know to manage, configure, and play on the WynnCraft-style Folia server environment.

---

## 1. Core Mechanics & Gameplay

CraftMMO replaces standard vanilla Minecraft survival with an RPG experience. 

### 1.1 Classes & Spells
Players can choose one of 5 classes using `/mmo class <name>`. Each class has a specific weapon type and 4 unique spells triggered by Left/Right click combos.

| Class | Weapon Type | Spell 1 (L-R-L) | Spell 2 (R-L-R) | Spell 3 (R-R-R) | Spell 4 (R-L-L) |
|---|---|---|---|---|---|
| **Warrior** | Spear (Shovel) | Bash | Charge | Uppercut | War Scream |
| **Mage** | Wand (Stick/Rod) | Heal | Teleport | Meteor | Ice Snake |
| **Archer** | Bow | Arrow Storm | Escape | Bomb Arrow | Arrow Shield |
| **Assassin** | Dagger (Sword) | Spin Attack | Vanish | Multihit | Smoke Bomb |
| **Shaman** | Relik (Bone/Hoe) | Totem | Haul | Aura | Uproot |

**How to Cast Spells:**
Holding your class weapon, click the Left (L) or Right (R) mouse button. The combo must be completed within 2.5 seconds (default).

### 1.2 Leveling & Stats
Killing custom mobs grants MMO XP. When players level up, they receive **Skill Points** (default 2 per level) which can be spent using `/mmo skill <stat>`.

- **STR (Strength)**: Increases raw melee damage.
- **DEX (Dexterity)**: Increases critical hit chance/damage (planned).
- **INT (Intelligence)**: Reduces spell mana costs.
- **DEF (Defense)**: Reduces incoming damage.
- **AGI (Agility)**: Increases dodge chance (planned).

### 1.3 Currency (Emeralds)
The server uses a physical Emerald economy.
- **1 Emerald Block (EB)** = 64 Emeralds
- **1 Liquid Emerald (LE)** = 64 EB (4096 Emeralds)
- Mobs drop emeralds directly into the player's inventory.
- You can check your digital bank balance via `/mmo eco balance` (if deposited via MoonBank/NPCs).

---

## 2. Player Commands

| Command | Description |
|---|---|
| `/mmo help` | Show basic help menu. |
| `/mmo profile [player]` | View your (or another player's) level, stats, and class. |
| `/mmo class <name>` | Pick your class (WARRIOR, MAGE, ARCHER, ASSASSIN, SHAMAN). |
| `/mmo skill <stat> [amount]` | Spend skill points (e.g., `/mmo skill str 2`). |
| `/mmo skill reset` | Reset all spent skill points. |
| `/mmo eco balance` | Check your digital emerald balance. |

---

## 3. Admin Commands

Requires `craftmmo.admin` permission (or OP).

| Command | Description |
|---|---|
| `/mmo give <player> <itemId> [amount]` | Give a custom item by ID (e.g., `oak_spear`). |
| `/mmo mob spawn <id>` | Spawn a custom mob at your location (e.g., `goblin`). |
| `/mmo mob list` | Reminds admins that mobs are loaded from DB/YAML. |
| `/mmo region create <name> <minLv> <maxLv>` | Create a 32-block radius region around you. |
| `/mmo region info` | Show info about the region you are currently standing in. |
| `/mmo eco give/take/set <player> <amount>` | Manage a player's digital emerald balance. |
| `/mmo reload` | Reload `config.yml` **and** re-import YAML data (Items, Mobs, Regions). |

---

## 4. Configuring Data (Items, Mobs, Regions)

CraftMMO stores all gameplay data in a fast SQLite database (`plugins/CraftMMO/data.db`). However, **you do not need to edit the database directly.**

The plugin automatically imports human-friendly YAML files on startup and when you run `/mmo reload`.

### 4.1 Items (`plugins/CraftMMO/items.yml`)
Define custom weapons, armor, and accessories.
```yaml
items:
  flame_wand:
    name: "Flame Wand"
    type: WAND           # WAND, SPEAR, BOW, DAGGER, RELIK, HELMET, CHESTPLATE, LEGGINGS, BOOTS, ACCESSORY
    rarity: UNIQUE       # NORMAL, UNIQUE, RARE, LEGENDARY, FABLED, MYTHIC, SET
    material: BLAZE_ROD  # Vanilla material
    min-level: 12
    base:
      damage-min: 8      # Weapons use damage
      damage-max: 14
    requirements:
      int: 10            # Requires 10 Intelligence to equip
    identifications:
      SPELL_DAMAGE: [10, 18]  # Rolls between 10% and 18% bonus
      MANA_REGEN: [2, 4]
```

### 4.2 Mobs (`plugins/CraftMMO/mobs.yml`)
Define custom mobs that drop XP and Emeralds.
```yaml
mobs:
  goblin:
    name: "Goblin"
    entity-type: ZOMBIE  # Vanilla entity type
    level: 1
    health: 20
    damage: 3            # Flat damage dealt to players
    defense: 0           # Flat damage reduction
    xp-reward: 10
    emerald-reward: 2
    helmet: LEATHER_HELMET # Visual identifier
```

### 4.3 Regions (`plugins/CraftMMO/regions.yml`)
Define zones that show titles when players enter them.
```yaml
regions:
  emerald_forest:
    world: world
    min: { x: 200, y: 0, z: -300 }
    max: { x: 800, y: 256, z: 300 }
    min-level: 1
    max-level: 10
    title: "<green><bold>Emerald Forest</bold></green>"
    subtitle: "<gray>Lv. 1-10</gray>"
```

**Note:** After editing any of these files, run `/mmo reload` in-game or from the console to apply the changes instantly.

---

## 5. Technical Details

- **Database:** `plugins/CraftMMO/data.db` (SQLite via HikariCP pool).
- **Multi-Threading:** Built specifically for Folia. Entity spawning, region checks, and combat events run safely on Folia's Regionized Threading model.
- **Dependencies:** Uses Paper's `library-loader` to download SQLite JDBC and HikariCP at runtime (no shaded bloat).
- **Forwarding:** Fully compatible with Velocity modern forwarding (`online-mode=false` on backend, `velocity.toml` secret matched).
