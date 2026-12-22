# Aliran Tensura Additions

Addon for **[Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated)** on **Minecraft 1.21.1 (NeoForge)**.

## Features

- **Starter Challenge Race — The Adapter (4 Stages):** *The Adapter* -> *Evolved Adapter* -> *True Adapter* -> *Apex Adapter* with decreasing height (`1.55x` -> `1.00x`), low HP (`12` -> `100 HP`), Pure Adaptation restriction, and *Adaptive Pulse*.
- **5 Custom Skills across 3 Evolution Lines:**
  - **Adaptation Line:** *Adaptive Resistance* (Unique) -> *Lord of Adaptation* (Ultimate), featuring a 3D spinning Adaptation Wheel floating above the player's head on any race.
  - **Possession Line:** *Usurping Possession* (Unique) -> *Lord of Possession* (Ultimate)
  - **Command Line:** *Lord of Command* (Ultimate — fusion of *Commander* + *Spearhead*)
- **5 Craftable Curios Relics & Gateway Materials:** 4 high-risk/high-reward Relics plus the drawback-free fused *Crown of Gateways* (requires [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios)).
- **In-Game Progress & Advancements:** `/aliran progress [all|adaptation|possession|command|gateways|race]` command for Survival players + dedicated *Aliran Tensura Additions* Advancements tab.
- **Optional [Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki) Integration:** automatically injects descriptions (EN-US & PT-BR) and visual skill evolution trees when `foxablazeaqzl_wiki` is installed.
- **17 Built-In [Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity) Trials:** horde trials with scaled Unique finales, Tensura base boss trials, and optional [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses) trials, complete with configurable stat scaling, combat skills, thematic Resistances/Nullifications, and post-spawn HP/SHP/EP sync.
- **In-Game Config Screen:** full NeoForge configuration UI (`Mods -> Aliran Tensura Additions -> Config`) in English (`en_us`) and Brazilian Portuguese (`pt_br`).

## Documentation

- [Skills & Progression Guide (PT-BR)](docs/GUIA_SKILLS.md)
- [Changelog](docs/CHANGELOG.md)
- [CurseForge Description](docs/CURSEFORGE_DESCRIPTION.md)
- [Project Roadmap](docs/ROADMAP.md)

## Building from Source

This repository does not bundle third-party mod jars. To build locally with Java 21:

1. Place the required `compileOnly` jars for Minecraft 1.21.1 (NeoForge) into the `libs/` directory:
   - `tensura-neoforge-2.0.1.5.jar` (or compatible 2.0.1.x)
   - `manascore-*-neoforge-4.0.0.2.jar`
   - `architectury-13.0.12-neoforge.jar`
2. Run:
   ```bash
   gradle build
   ```
3. The compiled jar will be output to `build/libs/`.

## Credits

- **ManasMods** — *Tensura: Reincarnated*, *ManasCore*, and *Tensura: Not Enough Bosses*
- **TheIllusiveC4** — *Curios API*
- **Shadows_of_Fire** — *Gateways to Eternity*
- **AblazeAQZL** — *Tensura Skill Wiki*
- **Noilib** — *Tensura: Gateways* (MIT)
- **Zeefski** — *ZS Tensura Gateways* (MIT)
- **Madtrent** — *Tensura: Unique Monsters*
