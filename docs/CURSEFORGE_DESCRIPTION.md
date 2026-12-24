# Aliran Tensura Additions — CurseForge Description

**Summary (CurseForge short description):**
Tensura: Reincarnated addon (1.21.1 NeoForge) adding The Adapter race, 3D Adaptation Wheel, 7 Unique/Ultimate Skills across 4 lines, 6 Curios Relics rendered in 3D, 18 scaled Gateways with wave loot, /aliran progress, and Advancements.

---

## English (for CurseForge)

# Aliran Tensura Additions

Addon for **[Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated)** on **Minecraft 1.21.1 ([NeoForge](https://neoforged.net/))**. Adds a 4-stage pure-adaptation challenge race, 7 Unique and Ultimate Skills across 4 evolution lines, a floating 3D Adaptation Wheel, 6 craftable **[Curios API](https://www.curseforge.com/minecraft/mc-mods/curios)** Relics rendered in 3D on players, 18 built-in **[Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity)** trials with wave loot and scaling, live in-game progress tracking, a dedicated Advancements tab, optional **[Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki)** integration, and a full in-game config menu.

Supports English (`en_us`) and Brazilian Portuguese (`pt_br`).

## Starter Challenge Race: The Adapter

Selectable directly on Tensura's Reincarnation screen (`tensura_ali_addon:adapter` -> `evolved_adapter` -> `true_adapter` -> `apex_adapter`):

- **Pure Adaptation Identity:** Starts with *Adaptive Resistance* as an intrinsic skill and blocks learning, toggling, or activating any other Unique or Ultimate Skill outside the Adaptation line (Common, Intrinsic, Extra, Resistances, Nullifications, Magic, and Battlewill remain unrestricted; configurable).
- **Towering-to-Compact Body & Fragile HP:** Begins tall (`1.55x` scale) with low HP (`12 HP`) and gradually condenses toward human height (`1.35x` -> `1.15x` -> `1.00x`) with low tier-relative HP (`18` -> `40` -> `100 HP`), relying on resistances, nullifications, and adaptation rather than raw health.
- **Racial Scaling & Active Ability:** Accelerates adaptation (`-10%` / `-15%` / `-22%` / `-30%` hits), adds extra damage mitigation while adapting, passive HP/SHP regeneration at Stages 3–4, flight and spiritual/divine tags at Stage 4, and the **Adaptive Pulse** active ability (cleanses debuffs, grants Resistance, and heals).

## Skills (4 Evolution Lines — 7 Skills)

### Adaptation Line (with 3D Adaptation Wheel)
- **3D Adaptation Wheel:** Rendered automatically above any player using *Adaptive Resistance* or *Lord of Adaptation* (on any race) as well as *The Adapter* race. Visually upgrades across 4 tiers and physically rotates (`+45°` / `+90°` / `+180°`) synced in multiplayer whenever you adapt.
- **Adaptive Resistance (Unique)**
  - Obtained by default through Reincarnation (added to Tensura's starting Unique Skill pool) or by choosing *The Adapter* starter race. Optional Survival awakening triggers can be re-enabled in config.
  - Passively unlocks real Tensura Resistances after enduring repeated hits or status effects (`60` hits, `80`-tick cooldown per type, `300 MP` per step, `-5%` damage on adapting hits). Cannot evolve into Nullifications.
- **Lord of Adaptation (Ultimate)**
  - Requires mastered *Adaptive Resistance*, True Demon Lord or True Hero Awakening, `1,000,000 EP`, and `12` real Tensura Resistances.
  - Unlocks Resistances (`25` hits) and evolves them into real Nullifications (`65` hits, `1,000 MP` per step), reduces adapting hit damage by `15%`, heals `2%` max HP on completion, and adds *Adaptation Surge* (`100,000 MP`, `300s` cooldown — instantly evolves 1 Resistance into a Nullification).

### Possession Line
- **Usurping Possession (Unique)**
  - Requires mastered *Possession*, mastered *Absorb and Dissolve*, Demon Lord Seed or Hero Egg, `200,000 EP`, and specific mob/extra skills (*Sage*, *Paralysing Breath*, *Poisonous Breath* by default).
  - Follows base Possession targeting rules while permanently absorbing non-Unique, non-Resistance, non-Ultimate skills from possessed targets. Leftover bodies are permanent by default (configurable).
- **Lord of Possession (Ultimate)**
  - Requires mastered *Usurping Possession*, True Demon Lord or True Hero Awakening, `1,000,000 EP`, `10` skills absorbed with the Unique, and *Body Double*.
  - Expands possession to most living and spiritual beings, including bosses, adds a direct possession mode, and permanently absorbs all target skills except Resistances and Ultimate Skills.

### Command Line
- **Lord of Command (Ultimate)**
  - Fuses mastered *Commander* + unlocked *Spearhead* (*Spearhead* mastery not required) once Awakened as True Demon Lord or True Hero with `1,000,000 EP`.
  - Grants personal buffs (`2.5x` chant speed, Thought Acceleration, `+2` resistance degradation, `+15%` melee/projectile dodge, `+60%` dodge negation), a `35`-block *Spearhead + Inspiration* aura, formation/targeting commands, *Thought Domination*, fallen subordinate skill inheritance, and *Sovereign Rally* (`50,000 MP`, `90s` cooldown, `15%` heal, debuff cleanse, and temporary army buffs).

### Space & Shadow Line
- **Shadow Sovereign (Unique)**
  - Requires mastered *Shadow Motion*, mastered *Spatial Motion*, unlocked *Black Flame*, Demon Lord Seed or Hero Egg, and `350,000 EP` (replaces *Shadow Motion* and *Spatial Motion*; keeps *Black Flame*).
  - Separates **Shadow Walk (Hold)** (no air drain / no light-level restriction) from **Shadow Step** (teleport behind target, `18` blocks), adds toggleable *Shadow Veil* (Night Vision + speed & dodge stronger in darkness) and **Shadow Ambush** (`+35%` damage on the first attack within `3s` after leaving Shadow Step).
  - Army-focused **Shadow Storage** stores subordinates, allies, humans, and summons within `15` blocks; full `ISpatialMovement` support (`+4` Warp Points, Warp & Portal, Dimensional Travel when mastered, `24`-block Spatial Blink).
- **Lord of Shadows (Ultimate)**
  - Requires mastered *Shadow Sovereign*, mastered *Spatial Domination*, Awakening (True Demon Lord or True Hero), and `1,500,000 EP` (keeps *Spatial Domination*).
  - Adds **Shadow Army** (`40`-block area recall; Sneak+Press to deploy your entire stored army in formation) and passive **Shadow Rest** healing (`2.5%` Max HP/SHP every `2s`) for subordinates inside `Shadow Storage`.
  - Upgrades *Abyssal Ambush* (`+60%` damage + Blindness/Slowness II), `32`-block Shadow Step, `48`-block Spatial Blink (`72` mastered), and near-instant Spatial Dominion (`+8` Warp Points, Dimensional Travel unlocked, `5`-tick charge / `0` mastered, `3s` cooldown, `50%` MP cost).

## Curios Relics & 3D Visuals

All 6 Relics are crafted from exclusive Gateway materials (*Adaptive Essence*, *Usurper Fragment*, *Sovereign Crest*, *Raw Magicule Crystal*, *Umbral Shard*, and *Heart of Gateways*), automatically register their Curios slots (`head`, `necklace`, `back`, `ring`, `charm` x2), render in **3D on the player model** (synced in multiplayer), and respect Curios's per-slot visibility toggle button without disabling effects:

- **Adaptation Charm (`charm`):** `-10%` adaptation hits | Drawback: `+100%` incoming damage taken.
- **Usurper's Seal (`ring`):** removes HP/SHP weakening requirement on Possession and adds `+4` blocks range | Drawback: `+50%` Possession MP cost.
- **Sovereign's Insignia (`necklace`):** `+15` blocks Command aura, `-25%` Rally cooldown, `+15%` Chant Speed | Drawback: `-35%` personal Attack Damage and `+35%` Rally MP cost.
- **Condensed Magicule Core (`charm`):** `+25%` Max Magicule & Aura, `+50%` Regen | Drawback: `-50%` Max Health.
- **Umbral Cloak (`back`):** `+8` blocks Shadow Storage/Army radius, `-15%` Shadow/Warp MP cost, `-20%` Warp cooldown, `+10%` Shadow Ambush damage (`+1s` window), `+35%` Shadow Rest healing | Drawback: `+20%` damage taken under direct sunlight and `-15%` personal Armor.
- **Crown of Gateways (`head` — Final Fused Relic):** crafted by fusing all **5** Relics + *Heart of Gateways* + 3x *Pure Magisteel Block*. Combines milder versions of all 5 bonuses plus Armor and Toughness with **zero drawbacks**.

## In-Game Progress, Advancements & Skill Wiki

- **`/aliran progress [all|adaptation|possession|command|shadow|gateways|race]`:** available to any Survival player (no OP required). Prints a live color-coded checklist matching your active config.
- **Advancements Tab:** dedicated *Aliran Tensura Additions* advancement tree with 12 Advancements covering all 4 skill lines, Relics, Gateways, and *The Adapter* race (vanilla XP only, synced automatically on login and unlock).
- **[Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki) Support (`foxablazeaqzl_wiki`):** injects full descriptions (EN-US & PT-BR) for all 7 custom skills and 6 connected evolution trees.

## Built-In Gateways to Eternity Trials

If **[Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity)** is installed, this mod adds **18** Tensura trials under the `tensura_ali_addon:` namespace without overriding vanilla gateways or other packs:

- **Horde Trials (with scaled Unique finales):** Goblin Patrol, Orc Raiders, Forest Hunt, Spider Swarm, Barghest Pack, **Direwolf Pack** (finale: **Tempest Star Wolf**), Lizardman Warband, Creature Horde, and Venomous Nest.
- **Tensura Boss & Faction Trials:** Slime Surge, Dwargon's Retaliation, Orc Disaster, Otherworlder Gauntlet, Elemental Sanctum, and Hinata's Judgment.
- **Endgame Trials (loaded only when [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses) is installed):** Carrion's Hunt, Rimuru's Challenge, and Queen of Nightmares (Luminous).

All 18 gateways feature configurable stat/EP scaling, combat skills, thematic Tensura Resistances/Nullifications, progressive wave loot (`1`–`3` rolls per wave), **4 rolls** of tiered treasure caches + **2 rolls** of thematic Tensura structure chests on every final wave, and guaranteed Relic Material drops. When **[Tensura: Unique Monsters](https://www.curseforge.com/minecraft/mc-mods/tensura-unique-monsters)** is installed, Unique finales also receive `tr_unique_monsters:unique_marker`.

*Note: Remove standalone `Tensura-Gateways` or `ZS-Tensura-Gateways` datapacks to avoid duplicate gateways.*

## Configuration

Every threshold, cooldown, MP cost, EP requirement, skill list, relic modifier, visual toggle (`renderAdapterWheel`, `renderEquippedRelics`), and gateway multiplier can be customized in-game via **Mods -> Aliran Tensura Additions -> Config** (or `config/tensura_ali_addon-common.toml`).

## Dependencies

**Required:**
- Minecraft 1.21.1 / [NeoForge](https://neoforged.net/) 21.1+
- [Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated) (2.0.1.0+)
- [ManasCore](https://www.curseforge.com/minecraft/mc-mods/manascore) (4.0.0.0+)
- [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) (NeoForge 1.21.1)

**Optional:**
- [Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity) (5.1.0+) — enables all 18 built-in gateway trials, wave loot, scaling, and relic material drops
- [Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki) (`foxablazeaqzl_wiki`) — displays custom skill descriptions and evolution trees in-game
- [Tensura: Unique Monsters](https://www.curseforge.com/minecraft/mc-mods/tensura-unique-monsters) (1.0.2+) — enables Unique monster marking on horde finales
- [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses) (`tensura_neb`) — enables the Carrion, Rimuru, and Luminous gateways

## Credits

- **ManasMods** — authors of [Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated), [ManasCore](https://www.curseforge.com/minecraft/mc-mods/manascore), and [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses).
- **TheIllusiveC4** — author of [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios).
- **Shadows_of_Fire** — author of [Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity).
- **AblazeAQZL** — author of [Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki).
- **Noilib** — author of [Tensura: Gateways](https://www.curseforge.com/minecraft/data-packs/tensura-gateways) (MIT License), base for the boss trials and gear sets.
- **Zeefski** — author of [ZS Tensura Gateways](https://www.curseforge.com/minecraft/data-packs/zs-tensura-gateways) (MIT License), inspiration for the horde trials, Unique monster finales, and Slime Surge recipe balance.
- **Madtrent** — author of [Tensura: Unique Monsters](https://www.curseforge.com/minecraft/mc-mods/tensura-unique-monsters).

This is an independent addon and is not affiliated with ManasMods. No third-party mod jars are bundled.

---

## Português (opcional)

# Aliran Tensura Additions

Addon para **[Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated)** no **Minecraft 1.21.1 ([NeoForge](https://neoforged.net/))**. Adiciona a raça inicial de desafio **O Adaptador** (4 estágios), **Roleta 3D de Adaptação**, **7 novas Unique e Ultimate Skills** em 4 linhas evolutivas, **6 Relíquias do [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios)** com modelos 3D no jogador, **18 portais do [Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity)** com loots por onda e escalonamento, `/aliran progress`, 12 Conquistas, integração opcional com o **[Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki)** e config completa dentro do jogo (`en_us` e `pt_br`).

### Conteúdo
- **Raça Inicial — O Adaptador (4 estágios):** começa alto (`1.55x`) com pouca vida (`12 HP`) e encolhe até altura humana (`1.00x`, `100 HP`) conforme evolui; nasce com *Resistência Adaptativa*, bloqueia outras Unique/Ultimate Skills, acelera a adaptação e libera *Pulso Adaptativo*.
- **Linha da Adaptação + Roleta 3D:** *Resistência Adaptativa* (obtida via Reencarnação ou raça *O Adaptador* por padrão; gatilhos naturais opcionais na config) -> *Senhor da Adaptação* (exige Maestria + Despertar + `1M EP` + `12` Resistências). Qualquer jogador com a linha ativa recebe a **Roleta 3D dourada** acima da cabeça, que gira ao adaptar (sincronizada no multiplayer).
- **Linha da Possessão:** *Possessão Usurpadora* -> *Senhor da Possessão*, com absorção permanente de skills, modo Direto e corpos deixados permanentes por padrão.
- **Linha do Comando:** *Senhor do Comando* (fusão de *Commander* dominada + *Spearhead* + Despertar + `1M EP`), com aura de `35` blocos, buffs pessoais, comandos, herança de subordinados e *Chamado Soberano*.
- **Linha de Espaço e Sombras:** *Soberano das Sombras* (*Shadow Motion* + *Spatial Motion* dominadas + *Black Flame* + Seed/Egg + `350k EP`) -> *Senhor das Sombras* (*Soberano* + *Spatial Domination* dominadas + Despertar + `1.5M EP`), com *Caminhada Sombria* (sem sufocar/sem trava de luz), *Passo das Sombras*, *Emboscada das Sombras*, *Armazenamento Sombrio* para exército, *Exército em Área* (recolher/desdobrar + cura passiva na sombra) e `ISpatialMovement` completo.
- **6 Relíquias Curios com Visual 3D:** *Amuleto da Adaptação*, *Selo do Usurpador*, *Insígnia do Soberano*, *Núcleo de Magicule Concentrado*, *Manto Umbral* (5 relíquias risco/recompensa) + *Coroa dos Portais* (funde todas as 5 sem colaterais). Renderizam em 3D no jogador e respeitam o botão de ocultar visual por slot do Curios.
- **18 Portais do Gateways to Eternity:** 9 Hordas com finais Unique (incluindo *Alcateia de Direwolves* com chefe **Tempest Star Wolf**), 6 portais do Tensura base e 3 portais endgame (`tensura_neb`), com loots progressivos por onda, **4 rolls** de tesouro + **2 rolls** de baú temático na onda final e drops de materiais das Relíquias.
- **Progresso, Conquistas e Wiki:** `/aliran progress` (sem OP), aba com 12 Advancements, suporte opcional ao *Tensura Skill Wiki* e config completa em **Mods -> Aliran Tensura Additions -> Config**.

### Dependências e Créditos
- **Obrigatórias:** [Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated) e [ManasCore](https://www.curseforge.com/minecraft/mc-mods/manascore) (ManasMods), [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) (TheIllusiveC4), [NeoForge](https://neoforged.net/) 1.21.1.
- **Opcionais:** [Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity) (Shadows_of_Fire), [Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki) (AblazeAQZL), [Tensura: Unique Monsters](https://www.curseforge.com/minecraft/mc-mods/tensura-unique-monsters) (Madtrent), [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses) (ManasMods).
- **Créditos dos portais (MIT):** Baseado em [Tensura: Gateways](https://www.curseforge.com/minecraft/data-packs/tensura-gateways) (Noilib) e [ZS Tensura Gateways](https://www.curseforge.com/minecraft/data-packs/zs-tensura-gateways) (Zeefski).
