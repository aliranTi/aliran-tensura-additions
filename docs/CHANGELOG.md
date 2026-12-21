# Changelog — Aliran Tensura Additions

## v1.3.1 — Gateway Difficulty Overhaul & Resistances (English — for CurseForge)

### Added & Changed — Gateways to Eternity Scaling

- **Guaranteed Gateway Mob Scaling (`Gateways: Difficulty & Resistances` config section):**
  - **Common Gateway Waves:** progressively scale Max Health (+40%/wave), Attack Damage (+25%/wave), Magicule/Aura/SHP (+35%/wave), Armor (+3/wave), Toughness, and Knockback Resistance. Wave 2+ mobs receive `Strength`, `Pain Resistance`, and a thematic resistance; Wave 3+ mobs also gain `Steel Strength`, `Physical Attack Resistance`, and `Abnormal Condition Resistance`.
  - **Unique-Monster Finales (`ali_gateway_unique`):** guaranteed Unique boss stats (default 5x HP, 3x Attack, 4x Magicule/Aura/SHP, +14 Armor, +8 Toughness, +65% Knockback Resistance, +15% Speed, and golden `Unique <Mob>` display name when unnamed), combat skills (`Steel Strength`, `Strengthen Body`, `Self-Regeneration`), `Pain Nullification`, `Physical/Abnormal/Magic Resistance`, and a thematic Nullification (`Poison`, `Pierce`, `Thermal Fluctuation`, or `Corrosion`).
  - **Mid/Late Gateway Waves & Bosses:** support waves scale per wave (+25% HP, +15% Attack, +25% EP); bosses receive configurable multipliers (default 2.2x HP, 1.6x Attack, 2.0x EP/SHP, +10 Armor, +6 Toughness), `Ultraspeed Regeneration`, `Pain Nullification`, `Abnormal Condition Nullification`, `Physical/Magic/Spiritual Attack Resistance`, and thematic Nullifications.
- **Post-Spawn Vitals & EP Refill:** all Gateway mobs refill `Health`, `Spiritual Health`, `Magicule`, `Aura`, and stored `EP` to 100% of their scaled maxima 1 tick after spawning.
- **Config & Localization:** added 22 new in-game config options under `Gateways: Difficulty & Resistances` with full EN-US and PT-BR translations.

---

## v1.3.1 — Escalonamento dos Gateways e Resistências (Português)

### Adicionado e Alterado — Dificuldade dos Gateways

- **Escalonamento Garantido nos 17 Gateways (nova aba `Gateways: Dificuldade e Resistências` na Config in-game):**
  - **Ondas Comuns:** escalam por onda (+40% HP, +25% Ataque, +35% EP/SHP e +3 Armadura por onda). Onda 2+ recebe `Strength`, `Pain Resistance` e resistência temática; Onda 3+ recebe também `Steel Strength`, `Physical Attack Resistance` e `Abnormal Condition Resistance`.
  - **Finais "Unique" (`ali_gateway_unique`):** atributos reais de Monstro Único garantidos (padrão 5x Vida, 3x Ataque, 4x Magicule/Aura/SHP, +14 Armadura, +8 Tenacidade, +65% Resistência a Knockback, +15% Velocidade e nome dourado `Unique <Mob>`), skills de combate (`Steel Strength`, `Strengthen Body`, `Self-Regeneration`), `Pain Nullification`, resistências Física/Anormal/Mágica e nulificação temática (`Poison`, `Pierce`, `Thermal Fluctuation` ou `Corrosion`).
  - **Gateways Mid-Late e Chefes:** ondas de suporte escalam por onda (+25% HP, +15% Ataque, +25% EP); chefes recebem 2.2x Vida, 1.6x Ataque, 2x EP/SHP, +10 Armadura, +6 Tenacidade, `Ultraspeed Regeneration`, `Pain Nullification`, `Abnormal Condition Nullification`, resistências Física/Mágica/Espiritual e nulificações temáticas.
- **Preenchimento Pós-Spawn:** todos os mobs dos Gateways preenchem `Health`, `Spiritual Health`, `Magicule`, `Aura` e `EP` para 100% dos novos máximos 1 tick após o spawn.
- **Config e Tradução:** 22 novas opções configuráveis dentro do jogo em EN-US e PT-BR.

---

## v1.3.0 — In-Game Progress, Advancements & Tensura Skill Wiki Integration (English — for CurseForge)

### Added — Progress Tracking & Advancements

- **In-Game Progress Command (`/aliran progress [all|adaptation|possession|command]`):**
  - Available to all Survival players (permission level 0, no OP required).
  - Displays live color-coded checklists in chat matching your current `AliAddonConfig` settings: natural trigger counters and active adaptation progress for the Adaptation line, full Unique and Ultimate evolution requirements for the Possession line (including EP, absorbed skills count, and required Extra skills), and mastery/unlock progress for the Command line.
- **Dedicated Advancements Tab (`Aliran Tensura Additions`):**
  - Added 6 progression Advancements covering all 5 custom skills (*Adaptive Instinct*, *Sovereign of Adaptation*, *Vessel Usurper*, *Lord of All Vessels*, *Supreme Commander*, plus root tab).
  - Grants vanilla XP only (does not alter Tensura EP or skill mastery balance).
  - Automatically synchronizes on player login and skill unlock so existing worlds receive earned milestones cleanly.

### Added — Optional Tensura Skill Wiki Compatibility

- **Native Client Integration with `Tensura Skill Wiki` (`foxablazeaqzl_wiki`):**
  - Loads automatically when `foxablazeaqzl_wiki` is installed (remains 100% optional with zero hard dependency).
  - Injects full skill descriptions for all 5 custom skills (localized in EN-US and PT-BR) without overwriting any of the wiki's existing entries.
  - Registers all 4 evolution trees in the wiki's visual evolution panel, connecting vanilla `Possession`, `Absorb & Dissolve`, `Commander`, and `Spearhead` directly to the addon's Unique and Ultimate evolutions.

### Added — Localization

- Added complete EN-US and PT-BR translations for `/aliran progress`, all 6 Advancements, and all Tensura Skill Wiki skill and evolution entries.

---

## v1.3.0 — Progresso In-Game, Conquistas e Integração com Tensura Skill Wiki (Português)

### Adicionado — Progresso e Conquistas

- **Comando `/aliran progress [all|adaptation|possession|command]`:**
  - Disponível para qualquer jogador no Sobrevivência (nível 0, sem precisar de OP).
  - Exibe checklists coloridos em tempo real no chat seguindo exatamente a `AliAddonConfig`: contadores dos 4 gatilhos naturais e adaptações em andamento na linha da Adaptação, requisitos completos da Unique e Ultimate na linha da Possessão (incluindo EP, skills absorvidas e skills extras exigidas) e progresso de maestria/desbloqueio na linha do Comando.
- **Aba Própria de Conquistas (`Aliran Tensura Additions`):**
  - 6 Advancements cobrindo as 5 skills do mod (*Instinto Adaptativo*, *Soberano da Adaptação*, *Usurpador de Corpos*, *Senhor dos Receptáculos*, *Comandante Supremo* e raiz).
  - Recompensa apenas em XP vanilla (sem mexer no balanceamento de EP ou maestria do Tensura).
  - Sincronização automática no login e no desbloqueio de skills (compatível com mundos já existentes).

### Adicionado — Compatibilidade Opcional com Tensura Skill Wiki

- **Integração Nativa no Cliente com `Tensura Skill Wiki` (`foxablazeaqzl_wiki`):**
  - Ativada automaticamente quando `foxablazeaqzl_wiki` estiver instalado (dependência 100% opcional).
  - Registra descrições detalhadas das 5 skills do mod (em EN-US e PT-BR) sem sobrescrever as entradas originais do wiki.
  - Conecta todas as 4 rotas na árvore visual de evoluções do wiki, ligando `Possession`, `Absorb & Dissolve`, `Commander` e `Spearhead` às evoluções Unique e Ultimate do addon.

### Adicionado — Tradução

- Tradução completa em EN-US e PT-BR para o comando `/aliran progress`, os 6 Advancements e todas as entradas do Tensura Skill Wiki.

---

## v1.2.0 — Initial Public Release (English — for CurseForge)

Initial public release of **Aliran Tensura Additions** for Minecraft 1.21.1 (NeoForge) and Tensura: Reincarnated 2.0.1.5+.

### Added — Custom Skills

- **Adaptive Resistance** (`tensura_ali_addon:adaptive_resistance`, Unique Skill)
  - Unlocks naturally in Survival via 4 configurable gameplay triggers: unlocking 3 Tensura resistances, surviving 5 distinct damage categories, surviving 3 near-death hits (<= 20% HP), or being afflicted by 3 simultaneous harmful status effects.
  - While toggled ON, passively adapts to incoming damage and status effects to unlock real Tensura Resistances (25 hits per resistance, 40-tick cooldown per type, 15% damage reduction on adapting hits).
  - Does not evolve resistances into nullifications (nullifications are exclusive to Lord of Adaptation).
  - Modes: *Adaptation Status* and *Evolve: Lord of Adaptation*.

- **Lord of Adaptation** (`tensura_ali_addon:lord_of_adaptation`, Ultimate Skill)
  - Evolves from *Adaptive Resistance* via mastery (100/100) and/or Awakening as True Demon Lord / True Hero (configurable; auto-evolves on Awakening if mastered).
  - Unlocks real Tensura Resistances faster (8 hits) and continues evolving unlocked Resistances into Nullifications (20 additional hits).
  - Mitigates adapting hits by 35% and heals 5% max HP on every completed Resistance or Nullification.
  - Modes: *Adaptation Status* and *Adaptation Surge* (10,000 MP, 60s cooldown — instantly evolves in-progress resistances into Nullifications).

- **Usurping Possession** (`tensura_ali_addon:usurping_possession`, Unique Skill)
  - Pre-evolution of *Lord of Possession*. Unlocks automatically with mastered *Possession*, mastered *Absorb and Dissolve*, Demon Lord Seed or Hero Egg, 200,000+ EP, and unlocked *Sage*, *Paralysing Breath*, and *Poisonous Breath* (all requirements configurable).
  - Follows base Possession targeting rules (range 8 blocks, 1,000 MP on foreign vessels, free to return to your own OriginalBody clone) while permanently absorbing all non-Unique, non-Resistance, and non-Ultimate skills from possessed targets.
  - Modes: *Usurping Possession* and *Evolve: Lord of Possession* (displays a progress checklist in chat when requirements are still missing).

- **Lord of Possession** (`tensura_ali_addon:lord_of_possession`, Ultimate Skill)
  - Evolves from mastered *Usurping Possession* after Awakening as True Demon Lord or True Hero, with 1,000,000+ EP, 10+ permanently absorbed skills, and *Body Double* unlocked (all configurable).
  - Expanded targeting (15 blocks, 50% HP / 50% SHP / 100% EP thresholds, higher copied stat caps): bypasses `no_possession` and `spiritual` entity tags to possess most living and spiritual beings, including bosses, and pierces Spiritual Attack Resistance (and Spiritual Attack Nullification at a reduced threshold).
  - Permanently absorbs all unlocked target skills—including Unique Skills—excluding only Resistances/Nullifications and Ultimate Skills.
  - Modes: *Spiritual Possession* (two-step flow) and *Direct Possession* (leaves your OriginalBody and possesses the target in a single click).

- **Lord of Command** (`tensura_ali_addon:lord_of_command`, Ultimate Skill)
  - Automatic fusion of mastered *Commander* + unlocked *Spearhead* (*Spearhead* mastery is not required).
  - Toggleable self-buffs: 3.0x chant speed, Thought Acceleration, +2.0 Resistance Degradation, +20% Melee Dodge, +20% Projectile Dodge, and +75% Dodge Negation.
  - Radiates a combined 45-block *Spearhead + Inspiration* aura to allies and subordinates (Level II unmastered, Level III mastered).
  - Upgraded *Fallen Subordinate Skill Inheritance* (45-block range, properly awards mastery to the owner).
  - Modes: *Formation Command* (cycles all subordinates between Stay / Follow / Wander / Meat Shield; Sneak+Press runs directed movement), *Targeting Command*, *Thought Domination*, and *Sovereign Rally* (10,000 MP, 30s cooldown — heals 30% max HP, cleanses harmful effects, and grants temporary Spearhead, Inspiration, Absorption, Strength, and Speed to self and nearby allies).

### Added — Built-In Gateways to Eternity Integration (Optional)

- Added **17 custom Tensura gateways**, recipes, and **15 gear sets** under the `tensura_ali_addon:` namespace using `neoforge:conditions` (`mod_loaded: "gateways"`), without blocking or overwriting any vanilla Gateways to Eternity portals or other datapacks:
  - **8 Horde Trials with Unique finales:** Goblin Patrol, Orc Raiders, Forest Hunt, Spider Swarm, Barghest Pack, Lizardman Warband, Creature Horde, and Venomous Nest (Giant Ants, Evil Centipedes, and Tempest Serpents).
  - **6 Base Tensura Trials:** Slime Surge (high-cost Supermassive Slime trial), Dwargon's Retaliation, Orc Disaster, Otherworlder Gauntlet, Elemental Sanctum (Undine -> Sylphide -> War Gnome -> Ifrit -> Akash), and Hinata's Judgment.
  - **3 Endgame Boss Trials (auto-enabled with `tensura_neb`):** Carrion's Hunt, Rimuru's Challenge, and Queen of Nightmares (Luminous).
- Added native event-based integration with **Tensura: Unique Monsters** (`tr_unique_monsters:unique_marker` applied on spawn without tick-loop functions).

### Added — Config, Localization & Polish

- Registered NeoForge's native in-game **Config Screen** (`Mods -> Aliran Tensura Additions -> Config`) with full localization for all sections and options.
- Added complete translations for **English (`en_us`)** and **Brazilian Portuguese (`pt_br`)**.
- Added custom 32x32 skill icons for all 5 skills and a 512x512 square mod cover (`logo.png`).

---

## v1.2.0 — Primeira Versão Pública (Português)

Lançamento inicial do **Aliran Tensura Additions** para Minecraft 1.21.1 (NeoForge) e Tensura: Reincarnated 2.0.1.5+.

### Adicionado — Skills Customizadas

- **Resistência Adaptativa** (`tensura_ali_addon:adaptive_resistance`, Unique Skill)
  - Desperta naturalmente no Sobrevivência por 4 gatilhos configuráveis: desbloquear 3 resistências reais, sobreviver a 5 categorias distintas de dano, sobreviver 3 vezes com <= 20% de vida ou sofrer 3 debuffs simultâneos.
  - Desbloqueia passivamente Resistências reais do Tensura (25 golpes por resistência, cooldown de 40 ticks por tipo, 15% de redução no golpe que adapta). Não evolui para Nulificações.
  - Modos: *Status da Adaptação* e *Evoluir: Senhor da Adaptação*.

- **Senhor da Adaptação** (`tensura_ali_addon:lord_of_adaptation`, Ultimate Skill)
  - Evolução da *Resistência Adaptativa* por maestria e/ou Despertar como True Demon Lord / True Hero.
  - Desbloqueia Resistências mais rápido (8 golpes), evolui Resistências para Nulificações (20 golpes adicionais), reduz dano ao adaptar em 35%, cura 5% da vida máxima ao concluir adaptações e adiciona o modo *Surto de Adaptação* (10.000 MP, 60s de recarga).

- **Possessão Usurpadora** (`tensura_ali_addon:usurping_possession`, Unique Skill)
  - Pré-evolução de *Senhor da Possessão*. Requisitos padrão: *Possession* masterizada, *Absorb and Dissolve* masterizada, Demon Lord Seed ou Hero Egg, 200.000 EP e as skills *Sage*, *Paralysing Breath* e *Poisonous Breath* (todos configuráveis).
  - Segue as regras da Possession base, mas absorve permanentemente skills não-Unique, não-Resistências e não-Ultimate do alvo.
  - Modos: *Possessão Usurpadora* e *Evoluir: Senhor da Possessão* (exibe checklist de progresso no chat).

- **Senhor da Possessão** (`tensura_ali_addon:lord_of_possession`, Ultimate Skill)
  - Evolução da *Possessão Usurpadora* masterizada após Despertar como True Demon Lord ou True Hero, com 1.000.000 EP, 10 skills absorvidas na Unique e *Body Double* (tudo configurável).
  - Alcance e limiares ampliados (15 blocos, 50% HP / 50% SHP / 100% EP), ignora `no_possession` e `spiritual` (possui chefes e seres espirituais) e absorve permanentemente todas as skills do alvo (incluindo Unique Skills), exceto Resistências e Ultimate Skills.
  - Modos: *Possessão Espiritual* e *Possessão Direta*.

- **Senhor do Comando** (`tensura_ali_addon:lord_of_command`, Ultimate Skill)
  - Fusão automática de *Commander* masterizada + *Spearhead* desbloqueada (*Spearhead* não exige maestria).
  - Buffs pessoais no toggle: 3.0x velocidade de encantamento, Aceleração de Pensamento, +2.0 Degradação de Resistência, +20% Esquiva Física/Projétil e +75% Negação de Esquiva.
  - Aura combinada de *Spearhead + Inspiração* em 45 blocos (nível II -> III), herança de subordinados caídos em 45 blocos e 4 modos: *Comando de Formação*, *Comando de Alvo*, *Dominação de Pensamento* e *Chamado Soberano*.

### Adicionado — Integração com Gateways to Eternity (Opcional)

- **17 portais balanceados**, receitas e **15 gear sets** no namespace `tensura_ali_addon:` (sem quebrar outros portais):
  - **8 Hordas com Monstro Único:** Patrulha Goblin, Incursão Orc, Caçada da Floresta, Enxame de Aranhas, Matilha de Barghest, Bando Lizardman, Horda da Floresta e Ninho Venenoso.
  - **6 Desafios do Tensura Base:** Maré de Slimes (receita balanceada), Retaliação de Dwargon, Desastre Orc, Desafio dos Outromundanos, Santuário Elemental e Julgamento de Hinata.
  - **3 Chefes Endgame (`tensura_neb`):** Caçada de Carrion, Desafio de Rimuru e Rainha dos Pesadelos (Luminous).
- Marcação nativa de monstros Unique via evento (`tr_unique_monsters:unique_marker`), sem loops de `mcfunction`.

### Adicionado — Configuração e Tradução

- Tela de configuração integrada no jogo (**Mods -> Aliran Tensura Additions -> Config**).
- Tradução completa em **Inglês (`en_us`)** e **Português (`pt_br`)**.
- Ícones 32x32 para todas as 5 skills e capa quadrada `512x512` (`logo.png`).
