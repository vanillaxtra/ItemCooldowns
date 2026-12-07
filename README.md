# ItemCooldowns

![Version](https://img.shields.io/badge/version-3.0.2-blue.svg)
![Platform](https://img.shields.io/badge/Paper-1.21.11-purple.svg)
![Modrinth](https://img.shields.io/modrinth/dt/itemcooldowns?style=flat&logo=modrinth&label=Downloads&color=00AF5C)

Per-item cooldowns for **PvP, survival, and minigame servers** configured in-game with a GUI, as **rules**.

# 📋 Rule list & GUI

Every cooldown is a **rule**: one timer per item, smart matching, and optional filters (potion type, custom model data, item model, durability, custom name, enchantments).

* **Left-click** a rule → open the rule editor
* **Right-click** a rule → enable or disable (disabled rules will not apply)

![Rule list and GUI](https://raw.githubusercontent.com/vanillaxtra/ItemCooldowns/refs/heads/master/assets/rule-list-gui.png)![Enable and disable rules](https://raw.githubusercontent.com/vanillaxtra/ItemCooldowns/refs/heads/master/assets/rule-enable-disable.png)

---

## 🎯 Match filters

The bottom row of the rule editor has one toggle per filter. A toggle only appears when the item in the middle slot has that property. Turning a filter **on** makes the rule apply only to items that match exactly. Turning it **off** makes the rule apply to any of that item.

| Toggle | Icon | On | Off | Starts |
|--------|------|----|-----|--------|
| Potion | Potion | This potion only | Any potion in this bottle | On |
| Custom model data | Item frame | This custom model only | Every item of this type | On |
| Item model | Glow item frame | This item model only | Ignore item model | On |
| Durability | Anvil | This durability only | Any durability | **Off** |
| Name | Name tag | This name only | Any name | On |
| Enchantments | Enchanted book | These enchantments only | Any enchantments | **Off** |

Durability and enchantments start off because they change while the item is used. A durability-only rule stops matching after the item takes one point of damage, so only turn it on for items that never get damaged.

When several rules match one item, the one with the most filters wins. For example, a rule for a sword named "Blade of Dusk" beats a rule for every diamond sword.

---

# ⏱️ Edit cooldown time

* **Left-click** +1s · **Right-click** −1s
* **Shift + left-click** +5s · **Shift + right-click** −5s
* Drop a specific item in the center slot, or use a preset / group rule
* **Auto-saves** when you leave the editor (no save button)

![Edit cooldown duration](https://raw.githubusercontent.com/vanillaxtra/ItemCooldowns/refs/heads/master/assets/rule-editor-time.png)

---

# 📦 Presets

One-click presets to add common rules which i think are quite commonly needed:

Ender pearl, trident, wind charge, mace, chorus fruit, firework rocket, golden apple, enchanted golden apple, totem of undying, plus grouped **Spear**, **Turtle Master** (10s), and **Instant Health** (5s).

![Presets menu](https://raw.githubusercontent.com/vanillaxtra/ItemCooldowns/refs/heads/master/assets/presets.png)

---

# ⚔️ Combat & Showcase

Cooldowns apply on **real use** which i have tried to capture (if im missing any join the discord or open an issue on github):

| Item / action | When the timer starts |
|---------------|------------------------|
| **Mace** | Melee hit (attack) |
| **Wind charge** | Throw / use |
| **Trident** | Throw or **riptide** |
| **Totem of Undying** | On resurrection |
| **Spear** | **Lunge** only full charge lunge |
| Potions, pearls, bows, shield, elytra firework & everything else | Use / Interact event |

### Totem

![Totem cooldown](https://raw.githubusercontent.com/vanillaxtra/ItemCooldowns/refs/heads/master/assets/totem-cooldown.png )

### Trident (throw & riptide)

![Trident and riptide cooldown](https://raw.githubusercontent.com/vanillaxtra/ItemCooldowns/refs/heads/master/assets/trident-riptide-cooldown.png)

### Spear lunge

Grouped spear rules share one timer across all tiers. Includes protection against attribute-swap abuse around lunges.

![Spear lunge cooldown](https://raw.githubusercontent.com/vanillaxtra/ItemCooldowns/refs/heads/master/assets/spear-lunge-cooldown.png )

### Mace & wind charge

![Mace and wind charge cooldown](https://raw.githubusercontent.com/vanillaxtra/ItemCooldowns/refs/heads/master/assets/mace-wind-charge-cooldown.png )


---


## Commands

| Command | Permission | Description |
|---------|------------|-------------|
| `/itemcooldowns` | `itemcooldowns.admin` | Open the cooldown GUI |
| `/itemcooldowns reload` | `itemcooldowns.admin` | Reload config and messages |
| `/setcooldown <item> <seconds>` | `itemcooldowns.set` | Add or update a material-wide rule |
| `/getcooldown <item>` | `itemcooldowns.get` | Show configured time for a material |
| `/resetcooldown <item\|all>` | `itemcooldowns.reset` | Remove rule(s) from config |

No command aliases. Namespaced `itemcooldowns:*` suggestions are hidden from the client list.

---

## Permissions

| Permission | Default | Description |
|------------|---------|-------------|
| `itemcooldowns.admin` | OP | GUI and reload |
| `itemcooldowns.set` | OP | `/setcooldown` |
| `itemcooldowns.get` | OP | `/getcooldown` |
| `itemcooldowns.reset` | OP | `/resetcooldown` |
| `itemcooldowns.update.notify` | OP | Update message when joining |
| `itemcooldowns.bypass` | Nobody | Skip **every** cooldown |
| `itemcooldowns.bypass.<item>` | Nobody | Skip one cooldown, e.g. `itemcooldowns.bypass.ender_pearl` |

`<item>` is the lowercase item ID (`ender_pearl`, `mace`, `wind_charge`, `trident`...). Grouped rules use the group name: `spear`, `turtle_master`, `instant_health`.
Bypass permissions are **off for OPs** by default, so you still get cooldowns while testing as an operator. They work with any permissions plugin.

---

## LuckPerms

LuckPerms is optional. With it installed you can give each rank its own cooldown using LuckPerms **meta**, without touching `config.yml`. Without it, the bypass permissions above still work.

| Meta key | Value | Effect |
|----------|-------|--------|
| `itemcooldowns.<item>` | whole seconds | Replaces the rule's time for this item |
| `itemcooldowns.<item>.left` / `.right` / `.lunge` | whole seconds | Replaces only that click (checked before the plain key) |
| `itemcooldowns.multiplier` | decimal | Multiplies every cooldown, after the overrides (`0.5` = half) |

```text
# VIPs: 5s ender pearls instead of the normal time
/lp group vip meta set itemcooldowns.ender_pearl 5

# MVPs: every cooldown is half as long
/lp group mvp meta set itemcooldowns.multiplier 0.5

# Spear lunge is 3s for builders
/lp group builder meta set itemcooldowns.spear.lunge 3

# No pearl cooldown at all for staff
/lp group staff permission set itemcooldowns.bypass.ender_pearl true

# Only in the arena world: 20s pearls
/lp group default meta set itemcooldowns.ender_pearl 20 world=arena
```

- Only items that already have a rule get a cooldown. Meta changes how long a cooldown lasts but doesn't create new ones.
- A value of `0` turns that cooldown off for the rank, the same as bypassing it.
- If a player is in several groups, LuckPerms picks the meta value using group weight. Contexts such as `world=` and `server=` work as usual.
- Changes apply on the next use, with no reload. A cooldown that is already running keeps its old end time.

---

## Configuration

| File | Purpose |
|------|---------|
| `plugins/ItemCooldowns/config.yml` | Rule list (`rules:`), schema version |
| `plugins/ItemCooldowns/messages.yml` | GUI and command text (auto-updated by version) |

Rules are saved from the GUI; you can also edit YAML by hand. Use `/itemcooldowns reload` after manual edits.

Optional keys on a rule (leave a key out to match any value):

```yaml
rules:
  '0':
    material: DIAMOND_SWORD
    left: 5
    right: 0
    custom-model-data: 7
    item-model: minecraft:diamond_sword
    damage: 500                     # damage taken, 0 = full durability
    name: <red>Blade of Dusk        # custom name as MiniMessage
    enchantments: minecraft:sharpness:5,minecraft:unbreaking:3   # exact set; "" = no enchantments
```

---

## Contact

![Discord](https://img.shields.io/badge/Contact-Discord-5865F2?logo=discord&logoColor=white)
![GitHub Issues](https://img.shields.io/badge/Issues-GitHub-green?logo=github)

---

## Statistics

[![bStats: servers using InstantBrew](https://bstats.org/signatures/bukkit/itemcooldown3.svg)](https://bstats.org/plugin/bukkit/itemcooldown3/35441)

---
