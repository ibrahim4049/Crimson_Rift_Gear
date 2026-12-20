<div align="center">

# ✦ ᴄʀɪᴍꜱᴏɴ ɢᴇᴀʀ ✦

<a href="https://crimson-rift.vercel.app/">
  <img src="https://readme-typing-svg.demolab.com?font=JetBrains+Mono&weight=700&size=20&duration=2800&pause=900&color=FF1E42&center=true&vCenter=true&width=680&lines=Custom+Abilities+%26+Lore+for+Crimson+Rift;Lucky+Crate+%E2%80%A2+Black+Market+Exclusives;Paper+1.21.11+%E2%80%A2+Java+21+%E2%80%A2+Zero-Bloat+PDC+Engine" alt="Typing SVG" />
</a>

<br />

<p>
  <a href="https://github.com/ibrahim4049/Crimson_Rift_Gear/actions/workflows/build.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/ibrahim4049/Crimson_Rift_Gear/build.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=BUILD&color=FF1E42" alt="Build Status" />
  </a>
  <a href="https://github.com/ibrahim4049/Crimson_Rift_Gear/releases">
    <img src="https://img.shields.io/github/v/release/ibrahim4049/Crimson_Rift_Gear?style=for-the-badge&label=RELEASE&color=FF6B35" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Paper-1.21.11-FFB800?style=for-the-badge&logo=minecraft&logoColor=white" alt="Paper 1.21.11" />
  <img src="https://img.shields.io/badge/Java-21-38D399?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Engine-Native_PDC-1E1E2E?style=for-the-badge&logo=shield&logoColor=FF1E42" alt="Native PDC" />
</p>

<p>
  <a href="#features">Features</a> &nbsp;•&nbsp;
  <a href="#preset-gear">Presets</a> &nbsp;•&nbsp;
  <a href="#ability-flow">Flow</a> &nbsp;•&nbsp;
  <a href="#commands--permissions">Commands</a> &nbsp;•&nbsp;
  <a href="#integrations">Integrations</a> &nbsp;•&nbsp;
  <a href="#build--install">Build & Install</a>
</p>

</div>

---

## Features

Built exclusively for **Crimson Rift** (`crimsonrift.enderman.cloud`) — giving **Lucky Crate** and **`/blackmarket`** gear true custom combat abilities with zero library bloat.

| | Feature | What It Does |
| :---: | :--- | :--- |
| **⚔** | **6 Built-in Abilities** | `blood_leech`, `ember_dash`, `void_strike`, `rift_ward`, `gilded_greed`, and live `soul_counter` kill tracking. |
| **⚡** | **Zero-Dependency PDC** | Uses Paper's native `PersistentDataContainer` — no database, no shaded libraries, zero TPS overhead. |
| **🌍** | **World Safe** | Automatically disabled in `lobby` and `bedwars` (`settings.disabled-worlds` in `config.yml`). |
| **🔧** | **Attach to Any Item** | Upgrade existing swords, axes, armor, or tools in-game with `/cg attach <ability>`. |
| **🎨** | **Crimson Rift Styling** | Native Adventure `&#RRGGBB` hex colors, Small Caps, and `✦`/`✧` rarity lore built in. |

![Crimson](https://img.shields.io/badge/Crimson-%23FF1E42-FF1E42?style=flat-square)
![Ember](https://img.shields.io/badge/Ember-%23FF6B35-FF6B35?style=flat-square)
![Gold](https://img.shields.io/badge/Gold-%23FFB800-FFB800?style=flat-square)
![Emerald](https://img.shields.io/badge/Emerald-%2338D399-38D399?style=flat-square)
![Slate](https://img.shields.io/badge/Slate-%23A0A0B0-A0A0B0?style=flat-square)

---

## Preset Gear

| Preset ID | Tier | Item | Ability | Source |
| :--- | :---: | :--- | :--- | :---: |
| `crimson_fang` | **MYTHIC** | Netherite Sword | `blood_leech` (+1.0❤ heal, 4s CD) + `soul_counter` | Lucky Crate |
| `ember_blade` | **EPIC** | Diamond Sword | `ember_dash` (right-click lunge, 5s CD) + `soul_counter` | Black Market |
| `void_reaper` | **MYTHIC** | Netherite Axe | `void_strike` (+4.0 burst DMG, 6s CD) + `soul_counter` | Black Market |
| `rift_aegis` | **EPIC** | Netherite Chestplate | `rift_ward` (Absorption & Resistance, 12s CD) | Lucky Crate |
| `gilded_pickaxe` | **RARE** | Netherite Pickaxe | `gilded_greed` (Speed & Haste on kill, 8s CD) + `soul_counter` | Lucky Crate |

---

## Ability Flow

```mermaid
flowchart LR
    classDef obsidian fill:#151520,stroke:#FF1E42,stroke-width:2px,color:#FFFFFF
    classDef ember fill:#231418,stroke:#FF6B35,stroke-width:2px,color:#FFE4D6
    classDef ok fill:#0E261E,stroke:#38D399,stroke-width:2px,color:#D1FAE5
    classDef stop fill:#2B0F16,stroke:#FF1E42,stroke-width:2px,color:#FFC2CD

    A([Combat / Right-Click / Kill]):::obsidian --> B{Disabled World?}:::obsidian
    B -- Yes --> X[Skip in Lobby / BedWars]:::stop
    B -- No --> C{Read PDC Tag}:::obsidian
    C -- None --> Y[Normal Vanilla Behavior]:::obsidian
    C -- Tagged --> D{Chance & Cooldown OK?}:::ember
    D -- No --> Z[Actionbar Cooldown]:::stop
    D -- Yes --> E([Trigger Ability + FX]):::ok
    E --> F([Update Soul Counter Lore]):::ok
```

---

## Commands & Permissions

| Command | Alias | Permission | Action |
| :--- | :---: | :---: | :--- |
| `/crimsongear give <player> <preset> [amount]` | `/cg` | `crimsongear.admin` | Give a preset item from `items.yml` |
| `/crimsongear attach <ability>` | `/cg` | `crimsongear.admin` | Attach an ability to your held item |
| `/crimsongear list` | `/cg` | `crimsongear.admin` | List all presets & ability IDs |
| `/crimsongear reload` | `/cg` | `crimsongear.admin` | Reload `config.yml` & `items.yml` |
| *Triggering abilities* | — | `crimsongear.use` | Enabled by default for all players |

---

## Integrations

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

---

## Build & Install

### Option A — Automated GitHub Actions Build *(Recommended)*

1. Push repository files directly to `main` (ensure `.github/workflows/build.yml` is at the repo root).
2. Open **Actions → Build CrimsonGear JAR** *(runs automatically on push)*.
3. Download **`CrimsonGear-1.0.0`** from **Artifacts**, unzip it, and upload `CrimsonGear-1.0.0.jar` to FreeMcServer's `plugins/` folder.
4. Restart the server — `config.yml` and `items.yml` generate automatically.

To publish a permanent **GitHub Release** with the `.jar` attached:

```bash
git tag v1.0.0 && git push origin v1.0.0
```

### Option B — Build Locally (Java 21 + Maven)

```bash
git clone https://github.com/ibrahim4049/Crimson_Rift_Gear.git
cd Crimson_Rift_Gear
mvn -B clean package
# Output: target/CrimsonGear-1.0.0.jar
```

---

## Configuration

<details>
<summary><b>Click to view repository structure (5 Java classes)</b></summary>

```text
Crimson_Rift_Gear/
├── .github/workflows/build.yml          # Auto Maven build + GitHub Release
├── src/main/java/cloud/enderman/crimsonrift/gear/
│   ├── CrimsonGear.java                 # Main plugin lifecycle & world checks
│   ├── GearManager.java                 # PDC tagging, preset builder & soul counter
│   ├── AbilityListener.java             # Combat, dash, ward & kill event handlers
│   ├── GearCommands.java                # /crimsongear give/attach/list/reload + tabs
│   └── ColorUtil.java                   # Adventure &#RRGGBB hex serializer
├── src/main/resources/
│   ├── config.yml                       # Cooldowns, chances & disabled worlds
│   ├── items.yml                        # Lucky Crate & Black Market presets
│   └── plugin.yml                       # Paper 1.21 manifest
├── .gitignore
└── pom.xml                              # Java 21 + Paper API Maven config
```

</details>

<details>
<summary><b>Click to view default <code>config.yml</code> highlights</b></summary>

```yaml
settings:
  disabled-worlds:
    - "lobby"
    - "bedwars"

abilities:
  blood_leech:
    cooldown-seconds: 4
    heal-amount: 2.0
    trigger-chance: 0.45
  ember_dash:
    cooldown-seconds: 5
    power: 1.35
    upward-boost: 0.38
  void_strike:
    cooldown-seconds: 6
    bonus-damage: 4.0
    trigger-chance: 0.35
```

</details>

---

<div align="center">

### ✦ Play on Crimson Rift ✦

<a href="https://crimson-rift.vercel.app/">
  <img src="https://img.shields.io/badge/WEB_STORE-crimson--rift.vercel.app-FF1E42?style=for-the-badge" alt="Web Store" />
</a>
&nbsp;
<img src="https://img.shields.io/badge/SERVER_IP-crimsonrift.enderman.cloud-1E1E2E?style=for-the-badge" alt="Server IP" />

<br />

<sub>Built with #FF1E42 obsidian-crimson energy • Paper 1.21.11 • Java 21</sub>

</div>
