# Aliran Tensura Additions — CurseForge Description

**Summary (CurseForge short description):**
Addon for Tensura: Reincarnated (1.21.1 NeoForge) adding The Adapter starter challenge race (with 3D spinning Adaptation Wheel), 5 Unique/Ultimate Skills, 5 craftable Curios Relics, 17 scaled Gateways trials, /aliran progress, Advancements, and optional Tensura Skill Wiki support.

---

## English (for CurseForge)

# Aliran Tensura Additions

Addon for **[Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated)** on **Minecraft 1.21.1 ([NeoForge](https://neoforged.net/))**. Adds three skill evolution lines (5 skills total), 17 built-in **[Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity)** trials with configurable wave/Unique/boss scaling and resistances, live in-game progress tracking, a dedicated Advancements tab, optional **[Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki)** integration, and a full in-game config menu.

Supports English (`en_us`) and Brazilian Portuguese (`pt_br`).

## Skills

### Adaptation Line
- **Adaptive Resistance (Unique)**
  - Unlocks in Survival through natural gameplay triggers: unlocking 3 Tensura resistances, surviving 5 distinct damage types, surviving 3 near-death hits, or having 3 harmful status effects at once.
  - Passively unlocks real Tensura resistances after taking repeated hits of that type. Does not evolve resistances into nullifications.
- **Lord of Adaptation (Ultimate)**
  - Evolves from Adaptive Resistance via mastery and/or Awakening (True Demon Lord or True Hero).
  - Faster resistance unlocking, evolves resistances into nullifications, reduces damage on adapting hits, heals on completed adaptations, and adds the *Adaptation Surge* active mode.

### Possession Line
- **Usurping Possession (Unique)**
  - Requires mastered *Possession*, mastered *Absorb and Dissolve*, Demon Lord Seed or Hero Egg, 200,000 EP, and specific mob/extra skills (*Sage*, *Paralysing Breath*, *Poisonous Breath* by default).
  - Works like base Possession, but permanently keeps absorbed non-Unique, non-Resistance, non-Ultimate skills from possessed targets.
- **Lord of Possession (Ultimate)**
  - Requires mastered *Usurping Possession*, True Demon Lord or True Hero Awakening, 1,000,000 EP, 10 skills absorbed with the Unique, and *Body Double* (all configurable).
  - Expands possession to most living and spiritual mobs, including bosses, adds a direct possession mode, and permanently absorbs all target skills except Resistances and Ultimate Skills.

### Command Line
- **Lord of Command (Ultimate)**
  - Unlocks automatically by having mastered *Commander* and unlocked *Spearhead* (*Spearhead* mastery is not required).
  - Combines both skills into one: upgraded personal buffs (chant speed, Thought Acceleration, resistance degradation, dodge, dodge negation), wider *Spearhead + Inspiration* aura, formation and targeting commands, *Thought Domination*, longer-range fallen subordinate skill inheritance, and *Sovereign Rally* (heal, debuff cleanse, and temporary army buffs).

## In-Game Progress, Advancements & Skill Wiki

- **`/aliran progress [all|adaptation|possession|command]`:** available to any Survival player (no OP required). Prints a color-coded checklist in chat showing live trigger counters, active adaptation progress, EP/skill requirements, and next evolution goals based on your active config.
- **Advancements Tab:** adds a dedicated *Aliran Tensura Additions* advancement tree covering all 5 custom skills (vanilla XP only, synced automatically on login and unlock).
- **[Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki) Support (`foxablazeaqzl_wiki`):** when installed, all 5 custom skills appear with full descriptions (EN-US & PT-BR) and connected visual evolution trees linking vanilla *Possession*, *Absorb & Dissolve*, *Commander*, and *Spearhead* to the addon's evolutions.

## Built-In Gateways to Eternity Trials

If **[Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity)** is installed, this mod adds 17 Tensura trials under the `tensura_ali_addon:` namespace. It does not filter or replace vanilla gateways or gateways from other packs.

- **Horde Trials (with scaled Unique finales):** Goblin Patrol, Orc Raiders, Forest Hunt, Spider Swarm, Barghest Pack, Lizardman Warband, Creature Horde, and Venomous Nest (Giant Ants, Evil Centipedes, and Tempest Serpents).
- **Tensura Boss & Faction Trials:** Slime Surge (high-cost Supermassive Slime trial), Dwargon's Retaliation, Orc Disaster, Otherworlder Gauntlet, Elemental Sanctum (Undine, Sylphide, War Gnome, Ifrit, Akash), and Hinata's Judgment.
- **Endgame Trials (loaded only when [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses) is installed):** Carrion's Hunt, Rimuru's Challenge, and Queen of Nightmares (Luminous).

All 17 gateways feature guaranteed configurable scaling (HP, Attack, Armor, Toughness, Knockback Resistance, Spiritual Health, Magicule, Aura, and synced EP), combat/regeneration skills, and thematic Tensura Resistances and Nullifications—making common waves, Unique finales, and bosses genuinely dangerous. If **[Tensura: Unique Monsters](https://www.curseforge.com/minecraft/mc-mods/tensura-unique-monsters)** is installed, Unique finales also automatically receive `tr_unique_monsters:unique_marker` on spawn.

*Note: Remove `Tensura-Gateways` or `ZS-Tensura-Gateways` if you had them installed as separate datapacks to avoid duplicate gateways.*

## Configuration

All skill thresholds, cooldowns, MP costs, EP requirements, required skill lists, and gateway difficulty/resistance multipliers can be changed in-game via **Mods -> Aliran Tensura Additions -> Config** (or in `config/tensura_ali_addon-common.toml`).

## Dependencies

**Required:**
- Minecraft 1.21.1 / [NeoForge](https://neoforged.net/) 21.1+
- [Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated) (2.0.1.0+)
- [ManasCore](https://www.curseforge.com/minecraft/mc-mods/manascore) (4.0.0.0+)
- [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) (NeoForge 1.21.1)

**Optional:**
- [Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity) (5.1.0+) — enables all 17 built-in gateway trials, scaling, and relic material drops
- [Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki) (`foxablazeaqzl_wiki`) — displays custom skill descriptions and evolution trees in-game
- [Tensura: Unique Monsters](https://www.curseforge.com/minecraft/mc-mods/tensura-unique-monsters) (1.0.2+) — enables Unique monster marking on horde finales
- [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses) (`tensura_neb`) — enables the Carrion, Rimuru, and Luminous gateways

## Credits

- **ManasMods** — authors of [Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated), [ManasCore](https://www.curseforge.com/minecraft/mc-mods/manascore), and [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses).
- **TheIllusiveC4** — author of [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios).
- **Shadows_of_Fire** — author of [Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity).
- **AblazeAQZL** — author of [Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki).
- **Noilib** — author of [Tensura: Gateways](https://www.curseforge.com/minecraft/data-packs/tensura-gateways), whose MIT-licensed gateway structures and gear sets served as the base for the boss trials.
- **Zeefski** — author of [ZS Tensura Gateways](https://www.curseforge.com/minecraft/data-packs/zs-tensura-gateways) (MIT License), inspiration for the horde trials, Unique monster finales, and Slime Surge recipe balance.
- **Madtrent** — author of [Tensura: Unique Monsters](https://www.curseforge.com/minecraft/mc-mods/tensura-unique-monsters).

This is an independent addon and is not affiliated with ManasMods. No third-party mod jars are bundled.

---

## Português (opcional)

# Aliran Tensura Additions

Addon para **[Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated)** no **Minecraft 1.21.1 ([NeoForge](https://neoforged.net/))**. Adiciona 5 novas Unique e Ultimate Skills, 17 portais próprios para o **[Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity)** com escalonamento de atributos e resistências, acompanhamento de progresso no chat (`/aliran progress`), aba de Conquistas, integração opcional com o **[Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki)** e configuração completa dentro do jogo (`en_us` e `pt_br`).

### Conteúdo
- **Linha da Adaptação:** *Resistência Adaptativa* (Unique, desperta por gatilhos naturais e libera apenas Resistências) -> *Senhor da Adaptação* (Ultimate, evolui Resistências para Nulificações, cura ao concluir e libera *Surto de Adaptação*).
- **Linha da Possessão:** *Possessão Usurpadora* (Unique, absorve permanentemente skills não-Unique e não-Resistências) -> *Senhor da Possessão* (Ultimate, possui quase qualquer ser incluindo chefes, com modo Direto e absorção permanente de até Unique Skills).
- **Linha do Comando:** *Senhor do Comando* (Ultimate, fusão de *Commander* masterizada + *Spearhead* sem exigir maestria em Spearhead, juntando os buffs pessoais, aura de *Spearhead + Inspiração*, comandos, herança de subordinados e *Chamado Soberano*).
- **Progresso, Conquistas e Skill Wiki:** comando `/aliran progress` (sem OP) com checklist ao vivo, aba de 6 Advancements do mod e suporte opcional ao [Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki) (`foxablazeaqzl_wiki`) com descrições e árvores visuais de evolução em PT-BR e EN-US.
- **17 Portais do Gateways to Eternity:** Hordas com finais Unique, *Ninho Venenoso*, *Santuário Elemental*, chefes do Tensura base e chefes do [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses) sob o namespace `tensura_ali_addon:`, sem conflito com outros portais, com escalonamento configurável de HP/Ataque/Armadura/EP, skills de combate e Resistências/Nulificações temáticas garantidas.
- **Config no jogo:** **Mods -> Aliran Tensura Additions -> Config**.

### Dependências e Créditos
- **Obrigatórias:** [Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated) e [ManasCore](https://www.curseforge.com/minecraft/mc-mods/manascore) (ManasMods), [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) (TheIllusiveC4), [NeoForge](https://neoforged.net/) 1.21.1.
- **Opcionais:** [Gateways to Eternity](https://www.curseforge.com/minecraft/mc-mods/gateways-to-eternity) (Shadows_of_Fire), [Tensura Skill Wiki](https://www.curseforge.com/minecraft/mc-mods/tensura-skill-wiki) (AblazeAQZL), [Tensura: Unique Monsters](https://www.curseforge.com/minecraft/mc-mods/tensura-unique-monsters) (Madtrent), [Tensura: Not Enough Bosses](https://www.curseforge.com/minecraft/mc-mods/tensura-not-enough-bosses) (ManasMods).
- **Créditos dos portais (MIT):** Baseado em [Tensura: Gateways](https://www.curseforge.com/minecraft/data-packs/tensura-gateways) (Noilib) e [ZS Tensura Gateways](https://www.curseforge.com/minecraft/data-packs/zs-tensura-gateways) (Zeefski).
