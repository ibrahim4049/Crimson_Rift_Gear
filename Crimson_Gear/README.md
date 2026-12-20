# ✦ CrimsonGear

Ultra-lightweight custom ability & lore engine for **Crimson Rift** (`crimsonrift.enderman.cloud`, Paper 1.21.11, Java 21, 1736 MB RAM on FreeMcServer). Built exclusively for **Lucky Crate** (`CrazyCrates`) and **`/blackmarket`** (`DeluxeMenus`) items.

## Features
- **Zero-Bloat PDC Engine:** Uses Paper's native `PersistentDataContainer` (zero external JAR dependencies, zero database overhead).
- **6 Built-in Abilities:** `blood_leech`, `ember_dash`, `void_strike`, `rift_ward`, `gilded_greed`, and live `soul_counter` lore tracking.
- **World Safe:** Automatically disabled in `lobby` and `bedwars` (`settings.disabled-worlds` in `config.yml`).
- **Crimson Rift Branding:** `#FF1E42` / `#FF6B35` / `#FFB800` / `#38D399` Small Caps & `✦`/`✧` stars.

## Commands
| Command | Alias | Permission | Description |
| :--- | :---: | :---: | :--- |
| `/crimsongear give <player> <preset> [amount]` | `/cg` | `crimsongear.admin` | Give a preset item from `items.yml` |
| `/crimsongear attach <ability>` | `/cg` | `crimsongear.admin` | Attach an ability to your held item |
| `/crimsongear list` | `/cg` | `crimsongear.admin` | List all presets & ability IDs |
| `/crimsongear reload` | `/cg` | `crimsongear.admin` | Reload `config.yml` & `items.yml` |

## Integration Snippets

**CrazyCrates (`plugins/CrazyCrates/crates/Lucky.yml`):**
```yaml
Commands:
  - 'crimsongear give %player% crimson_fang 1'
```

**DeluxeMenus (`plugins/DeluxeMenus/gui_menus/blackmarket.yml`):**
```yaml
left_click_commands:
  - '[console] crimsongear give %player_name% void_reaper 1'
```

## GitHub Actions Auto-Build
1. Upload the extracted files **directly to the repo root** (make sure `.github/workflows/build.yml` is in the root, or create it via **Actions → set up a workflow yourself**).
2. Wait for the green tick ✅ in **Actions → Build CrimsonGear JAR**.
3. Download **`CrimsonGear-1.0.0`** from **Artifacts**, unzip it, and place `CrimsonGear-1.0.0.jar` inside FreeMcServer's `plugins/` folder.
