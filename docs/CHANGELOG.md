# Changelog — Aliran Tensura Additions

## v2.0.1 — Living Arsenal Multi-Form (Delivery 1: Hybrid Radial Menu, Bonebreaker & Rib Aegis) (English — for CurseForge)

### Added

- **Hybrid Living Arsenal Radial Menu (`LivingArsenalRadialScreen` — `Shifting Flesh` Mode 0):**
  - Pressing `Shifting Flesh` Mode 0 (*Living Arsenal*) now opens a native `TRIANGLE_STRIP` circular radial menu (zero Mixins, zero extra dependencies) styled in Chimera oxblood and bone ivory.
  - **Hybrid Controls:** Quick-tap the skill key to open and left-click a form (or center **Retract** button); hold the skill key (`>= 180ms`), aim at a slice, and release to morph instantly mid-combat.
  - **Flesh-Sacrifice In-Hand Morphing:** Manifesting from an empty hand uses the standard `35%` Max MP cost; morphing directly between Living Weapons already in hand costs **`0 MP`** and **`5%` of current HP** (non-lethal, always leaves `>= 1` HP, `2s` cooldown) while preserving **exact remaining durability %, `paidMp`/Tensura EP, and shared `weaponKills`/Tier**.
- **New 3D Living Greatsword — `Bonebreaker` (`chimeric_greatsword`):**
  - Unlocked at **Stage 2 + `Titan Carapace`**. Colossal two-handed Darkin-inspired double-edged flesh-and-bone greatsword (146 Per-Face UV cubes, 5 evolutionary visual tiers, pulsing living heart/eye, `0.40s` draw/morph animation, **Better Combat `claymore`** preset, `isFoil = false`).
  - Redistributes the Living Weapon DPS into heavy impact: **`1.38x`** Katana attack damage, heavy attack speed (`0.85 -> 1.15`), extended reach (`+0.45 -> +1.50` T2–T5), knockback (`+0.4 -> +1.2`), and stronger `Physical Resistance Degradation` (`+0.5 -> +2.0` T2–T5).
  - **Heavy Sweep & Bonebreaker Crush:** Charged swings (`>= 90%`) cleave nearby foes in a `3.2`-block, `130°` frontal arc for `65%` damage; full-charged (`>= 95%`) or critical hits deal `+15%` bonus Crush damage and inflict *Slowness II* + *Weakness I* (`2s`).
- **New 3D Living Offhand Shield — `Rib Aegis` (`chimeric_shield` — `Shifting Flesh` Mode 3):**
  - Unlocked at **Stage 2 + (`Titan Carapace` OR `Slime Elasticity`)**. Manifests/retracts directly in **Offhand** (`25%` Max MP, up to `50%` durability-scaled refund, real durability & native EP) without unequipping your main-hand weapon; stays safely equipped in Offhand when morphing to two-handed weapons (`Bonebreaker`) while temporarily pausing blocking until switching back to a one-handed weapon.
  - **Perfect Parry (`0.4s` window, `2s` cooldown):** Reflection triggers **exclusively on a Perfect Parry** — zero shield durability loss, **`0.35s` 3D articulated Bone Spike Burst** animation (`RibAegisParryPayload`), reflects **`65% -> 115%`** of blocked damage (scaling by Stage/Tier), knocks back and briefly stuns the attacker (*Slowness IV + Weakness II* for `1.5s`), and restores **`+2%` Max MP & AP** (with anti-spam parry cooldown).
- **Unified `64×128` Living Arsenal Material Atlas (`chimera_arsenal_geo.png`):** Consolidated all 4 3D Chimera weapons & tools (`Flesh Razor`, `Bonebreaker`, `Rib Aegis`, and `Chimeric Claw`) onto a single shared `64×128` Per-Face UV atlas with `13` distinct organic materials (striated muscle, weathered & polished bone, scarred dark chitin, calcified obsidian-bone, blood-tipped talons, braided tendons, living eye iris, pale cartilage, and emissive crimson/gold veins), removing 4 redundant textures and ready for Delivery 2 weapons.
- **Config, Compendium, Network & Tests:** Upgraded `ShiftingFleshSkill` to **4 Modes**, bumped network protocol to `"15"`, added 5 Living Arsenal / Rib Aegis config keys in `AliAddonConfig`, updated `Aliran's Compendium` (`03_shifting_flesh.json` EN & PT-BR), and added JUnit 5 unit tests covering unlock rules, radial geometry, non-lethal HP morph sacrifice, Bonebreaker scaling, and Rib Aegis parry math/animation.

---

## v2.0.1 — Arsenal Vivo Multi-Formato (Entrega 1: Menu Radial Híbrido, Quebra-Ossos e Égide de Costelas) (Português)

### Adicionado

- **Menu Radial Híbrido do Arsenal Vivo (`LivingArsenalRadialScreen` — `Carne Mutável` Modo 0):**
  - Pressionar o Modo 0 (*Arsenal Vivo*) de `Carne Mutável` abre um menu radial circular nativo (sem Mixins nem dependências extras) na paleta sangue-seco e osso da Quimera.
  - **Controles Híbridos:** toque rápido na tecla da skill abre o menu para clique esquerdo (ou **Recolher** no centro); segurar a tecla (`>= 180ms`), mirar na fatia e soltar morfa a arma na hora durante o combate.
  - **Metamorfose por Sacrifício de Carne:** manifestar do zero mantém o custo de `35%` Max MP; morfar entre Armas Vivas já na mão custa **`0 MP`** e **`5%` da vida atual (HP)** (não-letal, preserva `>= 1` HP, recarga de `2s`), mantendo **exatamente a mesma % de durabilidade, EP e abates/Tiers compartilhados**.
- **Nova Espada Grande Viva 3D — `Quebra-Ossos` (`Bonebreaker` / `chimeric_greatsword`):**
  - Desbloqueada no **Estágio 2 + `Carapaça Titânica`**. Espada grande colossal de 2 mãos inspirada em estética Darkin de carne e osso (146 cubos 100% Per-Face UV, 5 Tiers visuais evolutivos, núcleo/olho pulsante, animação de saque/metamorfose `0.40s`, preset **Better Combat `claymore`**, sem glint).
  - **`1.38x`** o dano da Katana, velocidade pesada (`0.85 -> 1.15`), alcance (`+0.45 -> +1.50` T2–T5), repulsão (`+0.4 -> +1.2`) e `Degradação de Resistência Física` ampliada (`+0.5 -> +2.0` T2–T5).
  - **Sweep Pesado e Esmagamento:** golpes carregados (`>= 90%`) varrem inimigos num cone frontal de `3.2` blocos / `130°` causando `65%` do dano; golpes cheios (`>= 95%`) ou críticos causam `+15%` de dano bônus + *Lentidão II* e *Fraqueza I* (`2s`).
- **Novo Escudo de Carne 3D — `Égide de Costelas` (`Rib Aegis` / `chimeric_shield` — `Carne Mutável` Modo 3):**
  - Desbloqueada no **Estágio 2 + (`Carapaça Titânica` OU `Elasticidade de Slime`)**. Manifesta/recolhe direto na **Mão Secundária (Offhand)** (`25%` Max MP, reembolso de até `50%` por durabilidade, EP nativo) sem remover a arma principal; permanece equipada ao trocar para armas de 2 mãos (`Quebra-Ossos`), apenas pausando o bloqueio até voltar para arma de 1 mão.
  - **Parry Perfeito (janela de `0.4s`, recarga de `2s`):** a reflexão de espinhos dispara **exclusivamente no Parry Perfeito** — zero gasto de durabilidade no escudo, animação 3D de **Explosão de Espinhos Ósseos** (`0.35s`), reflete **`65% -> 115%`** do dano bloqueado (por Estágio/Tier), repele e atordoa (*Lentidão IV + Fraqueza II* por `1.5s`) e restaura **`+2%` Max MP e AP** (com recarga anti-spam).
- **Atlas Unificado `64×128` do Arsenal Vivo (`chimera_arsenal_geo.png`):** unificados os 4 modelos 3D da Quimera (`Navalha de Carne`, `Quebra-Ossos`, `Égide de Costelas` e `Garra Escavadora`) em um único atlas `64×128` 100% Per-Face UV com `13` materiais orgânicos distintos (músculo estriado, osso marfim/polido, quitina cicatrizada, osso negro calcificado, garras/espinhos ensanguentados, tendão trançado, olho/íris viva, cartilagem pálida e veias emissivas), eliminando 4 texturas redundantes e já pronto para a Entrega 2.
- **Config, Compêndio, Rede e Testes:** `Carne Mutável` atualizada para **4 Modos**, protocolo de rede `"15"`, 5 novas opções em `AliAddonConfig`, entrada `03_shifting_flesh.json` atualizada no *Compêndio de Aliran* (EN/PT-BR) e novos testes JUnit 5 cobrindo desbloqueios, geometria do radial, sacrifício de HP, fórmulas da `Quebra-Ossos` e Parry da `Égide de Costelas`.

---

## v2.0.0.1 — Sodium / Iris / GeckoLib 4.9.x 3D Model UV Hotfix (English — for CurseForge)

### Fixed

- **3D Living Arsenal & Ornament UV Speckle/Static under Sodium + Iris + ImmediatelyFast + GeckoLib 4.9.x:** Converted all `435` sub-pixel and standard cubes across all `7` GeckoLib `.geo.json` models (`Flesh Razor`, `Living Carapace`, `Chimera Bone Exoskeleton`, `Adapter Wheel`, `Astral-Adapter Wheel`, `Astral Halo`, and `Construct Core`) from integer-truncated Bedrock Box-UV to inset **Per-Face UV** (`+2..4` texels away from atlas swatch boundaries with guaranteed non-zero `uv_size`), completely eliminating red-and-white static noise on thin blade edges, chestplate V-ribs, sternum, and shin bevels.
- **Automated Regression Guard:** Added `geckoLibModelsAvoidSubPixelBoxUvAndZeroAreaFaces` JUnit 5 validation to prevent sub-1px Box-UV seam artifacts in future 3D models.

---

## v2.0.0.1 — Hotfix de UV 3D para Sodium / Iris / GeckoLib 4.9.x (Português)

### Corrigido

- **Ruído/Chiado de Textura em Modelos 3D com Sodium + Iris + ImmediatelyFast + GeckoLib 4.9.x:** convertidos todos os `435` cubos dos `7` modelos GeckoLib `.geo.json` (`Navalha de Carne`, `Carapaça Viva`, `Exoesqueleto Ósseo da Quimera`, `Roleta do Adaptador`, `Roleta Astral-Adaptativa`, `Halo Astral` e `Núcleo do Construto`) de Box-UV para **Per-Face UV** com margem interna segura (`+2..4` pixels longe das divisas de cor do atlas e `uv_size` sempre não-nulo), eliminando o pontilhado vermelho-e-branco no fio da lâmina, costelas em V, esterno e laterais das caneleiras.
- **Trava Automatizada de Regressão:** adicionado o teste `geckoLibModelsAvoidSubPixelBoxUvAndZeroAreaFaces` no JUnit 5 para barrar Box-UV sub-pixel em futuros modelos 3D.

---

## v2.0.0 — The Spiritual Chimera, 3D Living Arsenal, Chimeric Predator & Complete Aliran's Compendium (English — for CurseForge)

Major release introducing the **Spiritual Chimera** starter/ritual race line, **3D GeckoLib Living Arsenal & Bone Exoskeleton**, **Chimeric Predation & Mimicry**, the **20th Gateway**, and the complete **6-category bilingual Patchouli Compendium**.

### New Starter & Ritual Race — Spiritual Chimera (5-Stage Branching Tree, 7 Races)

- **Zero-to-God 5-Stage Diamond Progression (`Difficulty.EXTREME`):**
  - **Stage 1 — `Lesser Chimera`:** Brutal start (`8 HP`, `0` Armor, `-25%` base melee damage, `0%` natural HP/MP regen, `Alignment.DEFAULT` requiring air & food).
  - **Stage 2 — `Greater Chimera`:** Unlocks a **3-way branch evolution** (`Feral Chimera` 3A / `Umbral Chimera` 3B / `Arcane Chimera` 3C) ascending to `Alignment.CHAOS` (opening both *True Demon Lord* and *True Hero* paths).
  - **Stage 4 — `Apex Chimera` & Stage 5 — `Absolute Being`:** Convergence retaining your Stage 3 branch heritage, restoring `50% -> 100%` passive regen, Divine flight, and up to `5` Genome Slots / `4` active Fusions.
- **Zero-Jump Continuous HP Curve (`8 -> 1,000+ HP`) & Racial Milestones:**
  - Base `MAX_HEALTH` stays unified at `8 HP` across all 7 Chimera races — 100% of HP growth flows smoothly from **25-kill milestones** gated by stage (`75 -> 32 HP`, `250 -> 116 HP`, `650 -> 372 HP`, `1,500 -> 984 HP`, crossing **`1,000 HP`** at 1,525 kills in Stage 5 with uncapped gentle logarithmic growth past `2,000` kills).
  - Complementary **Boss (`1/3/5/10/20`)**, **Trait (`4/8/12/16`)**, and **Mimicry (`5/15/30/50`)** milestones with live announcements and GUI summaries.
- **Ritual of the Chimera Core (`ChimeraCoreItem`) & 20th Gateway (`Chimera Trial`):**
  - New 4-wave predatory **`Chimera Trial`** Gateway dropping **`Chimeric Marrow`** (also a bonus drop in *Creature Horde* and *Venom Nest*).
  - Craft **`Chimera Core`** (`Gateway Heart + 4x Chimeric Marrow + 4x Bone`), charge `5/5` by slaying 1 creature from each of **5 non-overlapping data-driven domains** (**Sky, Depths, Nether, Shadows, Spiritual**), and hold right-click for a **Hardcore-safe** Totem-style full-screen activation + *Marionette Heart* ritual burst: mutates Non-Chimeras preserving up to `40 HP`, grants Reincarnation Chimeras a permanent 1x **`2x HP`** blessing, or grants extra trait progress & kills.

### Predatory Sustain, Genomes, Fusions, Predation & Mimicry

- **Intrinsic Skill — `Chimeric Synthesis` (3 Modes):**
  - *Mode 1 — `Devour Essence`:* Executes weakened prey (`<= 25%` HP) with `2x` trait progress, or consumes data-driven raw meats, monster drops, and Gateway essences (`9` datapack Item Tags).
  - *Mode 2 — `Chimeric Surge`:* Area siphon pulse + `+25%` Genome/Fusion Overclock for `10s`.
  - *Mode 3 — `Chimeric Predation`:* Short-range black `PredatorMistProjectile` cone executing `<= 25%` HP prey with progressive MP/AP recovery and triggering `Mimic Cell`.
- **16 Absorbable Traits + 6 Automatic Fusions + 7 Selectable `[R]` Actives:**
  - **5 Permanent Mobility Traits** (instant combat ON/OFF toggles): *Aquatic Fins*, *Winged Membrane* (3-tier flight: Stage 1 Glide -> Stages 2–3 native **Elytra flight** -> Stages 4–5 **Free Flight**), *Predator Sinew*, *Nocturnal Eyes*, and *Thermal Hide*.
  - **11 Equippable Genome Traits** (`6` Biological + `4` dual-effect Addon Race Echoes + **`Mimic Cell`** for `60–120s` native ManasCore temporary skill borrowing honoring `#tensura:no_plundering` / `SKILL_PLUNDER`).
  - **6 Automatic Fusions** (hidden as `???` until **both** component traits are unlocked) with **Shared-Genome Slot Discount** (`-1` Genome Slot per hub trait shared by `2+` active Fusions).
  - **Dedicated 3-Tab Chimera GUI (`Shift + R` / `/aliran chimera`):** Scrollable Genome & Fusions manager (`10s` out-of-combat swap lock), Mobility & `[R]` Active selector, and **Mimicry Manager** (live timers, `[PIN]` protection, `[X]` discard, and 12-skill LRU Sample Library re-manifestable with MP).
- **Two-Step Predator Evolution & Exclusive Unique Skill — `Chimeric Predator`:**
  - Awaken native `Predator` at Stage 3+ and optionally evolve into **`Chimeric Predator`** at Stage 4+ (safely migrating Predator's Stomach):
    - *Mode 0 — `Supreme Predation`:* Channeled black cone (`onHeld` up to `8s`, stops on release, `4s` cooldown), `10`-tick cadence, `<= 30%` (`35%` mastered) execution, permanent eligible skill absorption, `3x` trait progress, conservative progressive MP/AP recovery, and direct item routing into *Chimeric Stomach*.
    - *Mode 1 — `Essence Usurpation`:* Temporarily mimics up to `2` skills (including Unique, never Ultimate) from living foes + drains MP.
    - *Mode 2 — `Chimeric Stomach`:* Native `ISpatialStorage` (`81` slots / `256` stack).
    - *Mode 3 — `Genomic Feast`:* Area drain + `+35%` Overclock (`12s`) + `+30s` mimicked skill extension, plus passive `-20%` *Shifting Flesh* MP cost & `+1` simultaneous mimicry cap.

### 3D Living Arsenal (`Shifting Flesh`), 3D Exoskeleton & Visual Polish

- **Intrinsic Skill — `Shifting Flesh` (3 Modes, Real Durability & Native Tensura Item EP):**
  - Scales durability and native `TensuraDataComponents.EP` from invested Magicules (`35%` Max MP weapon/claw, `15%`/piece armor, `-25%` mastered, up to `50%` durability-scaled manual retract refund) with zero enchantment glint (`isFoil = false`) and soulbound anti-dupe protection.
  - **`Flesh Razor` (3D Animated GeckoLib Living Katana):** `SwordItem` with vanilla green weapon tooltips, optional **Better Combat** `katana` preset, `5` visible evolutionary Tiers (`0/50/200/500/1200` kills, capped by Stage) growing into an Apex Odachi with pulsing guard heart, emissive veins, `0.40s` draw sprout animation, and conservative MP/AP recovery on kills.
  - **`Living Carapace` (3D GeckoLib 4-Piece Armor):** Inspired structurally by Tensura's *Body Armor* in organic flesh and ivory bone — open-face crimson M-crown with bone-tipped sideburns and twin swept horns, pectoral/V-rib plates, pauldron-only arms (zero clipping with the 3D Claw), hip-tassets, raptor-claw boots, `0.45s` cascading equip growth, `0.38s` reverse retraction ghost animation (`CarapaceRetractRenderLayer`), and non-overlay defenses (`Magic Resistance`, `% Max Health`, `SHP Regen`, `Max Aura`, `Auto Melee Dodge`).
  - **`Chimeric Claw` (3D Gauntlet + Shield Blocking):** 4-in-1 tool (`Pick + Axe + Shovel + Hoe`, stage-scaled harvest `Stone -> Netherite`), optional Better Combat `claw` preset, native **`ItemAbilities.SHIELD_BLOCK`** (`UseAnim.BLOCK`) with compact smooth first-person forearm guard pose (main hand & offhand paired with `Flesh Razor`), and geometrically mirrored left-hand 3D model (`chimeric_claw_3d_left.json`) eliminating offhand backface culling artifacts.
- **3D Bone Exoskeleton & Folding Dynamic Wings (`ChimeraOrnamentRenderLayer`):**
  - Evolving dorsal spine, 5-pair curved ribcage with central anatomical sternum, shoulder bone spurs, branch-tinted bio-veins, and articulated bat-fan wings with `64x64` veined crimson membrane that **smoothly fold sleekly against the back while grounded** and unfurl automatically when flying or Elytra-gliding (toggleable in `Shift + R` and Config, synced in multiplayer).

### Complete 6-Category Aliran's Compendium (Optional Patchouli Guide), GUI & Integrations

- **Complete Bilingual `Aliran's Compendium` (`en_us` & `pt_br` — `39` files per language, `78` total):**
  - Craftable with `Book + Bone`, accessible via `/aliran guide [item]`, or via the new **1-click Compendium bookmark button** in both `AliranProgressScreen` (`K`) and `ChimeraGenomeScreen` (`Shift + R`).
  - Covers the entire mod in **6 top-level categories** (**Overview, Races [incl. 9-entry Spiritual Chimera chapter], Skills, Relics & Materials, Gateways, Extra Mechanics**) with **38 verified clickable internal cross-links** per locale and live `patchouli:crafting` recipes.
- **HUD, Advancements, Wiki & JEI:** Added dynamic HUD pills (*Chimeric Surge* & `[R]` Active cooldown), `3` Chimera Advancements (`chimera_origin`, `chimeric_predator`, `absolute_being`), `Tensura Skill Wiki` entries & evolution routes, JEI info pages for `Chimeric Marrow` / `Chimera Core` / `Chimera Trial`, and full `AliAddonConfig` customization.

---

## v2.0.0 — A Quimera Espiritual, Arsenal Vivo 3D, Predador Quimérico e Compêndio Completo de Aliran (Português)

Grande atualização de lançamento trazendo a linhagem completa da **Quimera Espiritual** (inicial e por ritual), **Arsenal Vivo e Exoesqueleto Ósseo 3D em GeckoLib**, **Predação Quimérica e Mimetismo**, o **20º Gateway** e o **Compêndio Oficial de Aliran em 6 categorias (Patchouli)**.

### Nova Raça Inicial e de Ritual — Quimera Espiritual (Árvore Ramificada de 5 Estágios, 7 Raças)

- **Progressão Zero-to-God em 5 Estágios (`Difficulty.EXTREME`):**
  - **Estágio 1 — `Quimera Menor`:** início brutal (`8 HP`, `0` Armadura, `-25%` dano físico, `0%` regen passiva de HP/MP, `Alignment.DEFAULT` exigindo ar e comida).
  - **Estágio 2 — `Quimera Maior`:** abre **3 vertentes evolutivas** (`Quimera Bestial` 3A / `Quimera Umbral` 3B / `Quimera Arcana` 3C) ascendendo para `Alignment.CHAOS` (liberando *True Demon Lord* e *True Hero*).
  - **Estágio 4 — `Quimera Ápice` e Estágio 5 — `Ser Absoluto`:** convergência herdando o bônus da vertente 3, restaurando `50% -> 100%` da regen passiva, voo Divino e até `5` Slots de Genoma / `4` Fusões ativas.
- **Curva Contínua de HP Sem Saltos (`8 -> 1.000+ HP`) e Metas Raciais:**
  - Base `MAX_HEALTH` unificada em `8 HP` nos 7 estágios (zero salto artificial ao evoluir) — todo crescimento de vida vem de **metas a cada 25 abates** travadas por estágio (`75 -> 32 HP`, `250 -> 116 HP`, `650 -> 372 HP`, `1.500 -> 984 HP`, cruzando **`1.000 HP`** em 1.525 abates no Estágio 5, com crescimento logarítmico suave sem teto após `2.000` kills).
  - Metas complementares de **Chefes (`1/3/5/10/20`)**, **Traços (`4/8/12/16`)** e **Mimetizações (`5/15/30/50`)** com anúncios e resumo na GUI.
- **Ritual do Núcleo Quimérico (`ChimeraCoreItem`) e 20º Gateway (`Provão Quimérico`):**
  - Novo Gateway predatório de 4 ondas **`Provão Quimérico`** dropando **`Medula Quimérica`** (também drop bônus em *Horda de Criaturas* e *Ninho Venenoso*).
  - Crafte o **`Núcleo Quimérico`** (`Coração de Portal + 4x Medula Quimérica + 4x Osso`), carregue `5/5` abatendo 1 criatura de cada um dos **5 domínios disjuntos e data-driven** (**Céus, Profundezas, Submundo, Sombras, Espiritual**) e segure o botão direito para o ritual **100% seguro no Hardcore** com animação de Totem na tela + explosão estilo *Marionette Heart*: muta Não-Quimeras preservando até `40 HP`, concede às Quimeras de Reencarnação a bênção permanente de **`2x HP`** (1x) e núcleos extras dão progresso em traços bloqueados + abates.

### Sustentação Predatória, Genomas, Fusões, Predação e Mimetismo

- **Skill Intrínseca — `Síntese Quimérica` (3 Modos):**
  - *Modo 1 — `Devorar Essência`:* executa presas enfraquecidas (`<= 25%` HP) com `2x` progresso de traços, ou consome carnes cruas, drops de monstros e essências de Gateways (`9` Item Tags data-driven).
  - *Modo 2 — `Surto Quimérico`:* pulso de sifão em área + `+25%` Overclock em Genomas/Fusões por `10s`.
  - *Modo 3 — `Predação Quimérica`:* cone preto nativo `PredatorMistProjectile` executando alvos `<= 25%` HP com recuperação progressiva de MP/AP e acionando a `Célula Mimética`.
- **16 Traços Absorvíveis + 6 Fusões Automáticas + 7 Ativas do `[R]`:**
  - **5 Traços Permanentes de Mobilidade** (toggles instantâneos mesmo em combate): *Barbatanas Aquáticas*, *Membrana Alada* (3 níveis: Est. 1 Planagem -> Est. 2–3 **Voo de Elytra nativo** -> Est. 4–5 **Voo Livre**), *Tendões de Predador*, *Olhos Noturnos* e *Couro Térmico*.
  - **11 Traços de Genoma Equipáveis** (`6` Biológicos + `4` Ecos duplos das raças do addon + **`Célula Mimética`** para empréstimo temporário de skills via ManasCore por `60–120s`, respeitando `#tensura:no_plundering` / `SKILL_PLUNDER`).
  - **6 Fusões Automáticas** (ocultas como `???` até desbloquear **ambos** os traços componentes) com **Desconto de Slot Compartilhado** (`-1` Slot de Genoma por traço hub compartilhado por `2+` Fusões ativas).
  - **GUI Exclusiva da Quimera em 3 Abas (`Shift + R` / `/aliran chimera`):** Genomas e Fusões com rolagem (trava `10s` fora de combate), Mobilidades e seletor do `[R]`, e **Gerenciador de Mimetismo** (timers ao vivo, `[PIN]` anti-sobrescrita, `[X]` descarte e Biblioteca LRU de 12 amostras re-manifestáveis com MP).
- **Progressão de `Predator` em 2 Etapas e Unique Exclusiva — `Predador Quimérico`:**
  - Desperte o `Predator` nativo no Estágio 3+ e converta opcionalmente em **`Predador Quimérico`** no Estágio 4+ (migrando todos os itens do Estômago):
    - *Modo 0 — `Predação Suprema`:* cone preto canalizado (`onHeld` até `8s`, para ao soltar, cooldown `4s`), cadência de `10` ticks, execução `<= 30%` (`35%` dominada), absorção permanente de skills elegíveis, `3x` progresso de traços, recuperação progressiva de MP/AP e envio direto de drops/itens ao *Estômago Quimérico*.
    - *Modo 1 — `Usurpação de Essência`:* mimetiza até `2` skills (incluindo Unique, nunca Ultimate) de alvos vivos + drena MP.
    - *Modo 2 — `Estômago Quimérico`:* `ISpatialStorage` nativo (`81` slots / pilha `256`).
    - *Modo 3 — `Banquete Genômico`:* dreno em área + `+35%` Overclock (`12s`) + `+30s` nas skills mimetizadas, além de `-20%` custo MP na *Carne Mutável* e `+1` limite simultâneo de mimetismo.

### Arsenal Vivo 3D (`Carne Mutável`), Exoesqueleto 3D e Polimento Visual

- **Skill Intrínseca — `Carne Mutável` (3 Modos, Durabilidade Real e EP Nativo do Tensura):**
  - Durabilidade real e `TensuraDataComponents.EP` derivados dos Magicules investidos (`35%` Max MP arma/garra, `15%`/peça armadura, `-25%` dominada, reembolso de até `50%` proporcional à durabilidade ao recolher), sem glint (`isFoil = false`) e com proteção soulbound anti-dupe.
  - **`Navalha de Carne` (`Flesh Razor` — Katana Viva 3D Animada em GeckoLib):** `SwordItem` com tooltips verdes nativas, preset opcional **Better Combat** `katana`, `5` Tiers visuais evolutivos (`0/50/200/500/1200` abates travados pelo Estágio) até *Odachi* com coração pulsante, veias emissivas, animação de saque `0,40s` e recuperação progressiva de MP/AP em abates.
  - **`Carapaça Viva` (Armadura 3D GeckoLib de 4 Peças):** inspirada na *Body Armor* do Tensura em carne e osso — coroa em M aberta com costeletas ósseas e chifres curvos, placas peitorais/costelas em V, braços só com ombreiras (encaixe limpo com a Garra 3D), *hip-tassets*, botas com garras, crescimento em cascata ao equipar (`0,45s`), retração reversa ao desequipar (`0,38s`, `CarapaceRetractRenderLayer`) e defesas sem overlay na skin (`Resistência Mágica`, `% Vida Máx.`, `Regen de SHP`, `Max Aura`, `Esquiva Melee`).
  - **`Garra Escavadora` (`Chimeric Claw` — Manopla 3D + Bloqueio de Escudo):** ferramenta 4-em-1 (`Pic+Mach+Pá+Enxada`, nível `Pedra -> Netherita` por Estágio), preset opcional Better Combat `claw`, **bloqueio de escudo nativo (`ItemAbilities.SHIELD_BLOCK`)** com pose compacta de guarda em 1ª pessoa (mão principal e offhand em dupla com a `Navalha de Carne`) e modelo 3D espelhado para a mão esquerda (`chimeric_claw_3d_left.json`) sem faces invertidas.
- **Exoesqueleto Ósseo 3D e Asas Retráteis (`ChimeraOrnamentRenderLayer`):**
  - Coluna dorsal, 5 pares de costelas curvas com esterno central, esporas nos ombros, veios coloridos por vertente e asas em leque `64x64` que **se dobram suavemente nas costas quando no chão** e se abrem ao voar ou planar com Elytra (toggle em `Shift + R` e na Config, sincronizado no multiplayer).

### Compêndio Completo de Aliran em 6 Categorias (Patchouli Opcional), GUI e Integrações

- **Compêndio Oficial Bilíngue (`en_us` e `pt_br` — `39` arquivos por idioma, `78` no total):**
  - Craftável com `Livro + Osso`, acessível via `/aliran guide [item]` ou pelo novo **botão lateral de 1 clique** na `AliranProgressScreen` (`K`) e na `ChimeraGenomeScreen` (`Shift + R`).
  - Cobre todo o mod em **6 categorias principais** (**Visão Geral, Raças [incl. 9 entradas da Quimera Espiritual], Skills, Relíquias e Materiais, Gateways e Mecânicas Extras**) com **38 links internos clicáveis** validados por idioma e receitas `patchouli:crafting` ao vivo.
- **HUD, Conquistas, Wiki e JEI:** pílulas dinâmicas na HUD (*Surto Quimérico* e recarga do `[R]`), `3` conquistas da Quimera (`chimera_origin`, `chimeric_predator`, `absolute_being`), entradas e rotas na `Tensura Skill Wiki`, páginas de info no JEI para `Medula Quimérica` / `Núcleo Quimérico` / `Provão Quimérico` e configuração completa em `AliAddonConfig`.

---

> **Histórico das Entregas Intermediárias (Ciclo Beta da v2.0.0)** — preservado abaixo para referência técnica completa.

## v2.0.5.1 — Complete 6-Category Aliran's Compendium (Patchouli Guide), Claw Shield & Wing Polish (English — for CurseForge)

### Added

- **Complete Bilingual Patchouli Compendium (`aliran_guide` — EN-US & PT-BR):** Expanded the official in-game guidebook from 2 starter categories to all **6 complete top-level categories** (`39` JSON files per language, `78` total, strictly validated for 1:1 parity, zero page auto-shrink overflow, and live crafting recipe references):
  1. **Overview:** Welcome, crafting (`Book + Bone`), keybinds, player commands, and all optional mod integrations (`Curios`, `JEI/EMI`, `Patchouli`, `Tensura Skill Wiki`, `Better Combat`, `Gateways`, `NEB`, `Apothic Attributes`).
  2. **Races:** Complete guides for **The Adapter**, **Construct of Magicule**, **Shadowborn**, and **Astral Kin**, plus the **Spiritual Chimera** subcategory (all 9 deep chapters, with *Shifting Flesh* updated for `Flesh Razor` & 3D gear).
  3. **Skills:** All **6 Racial Intrinsic Skills** and all **5 Unique/Ultimate Skill Lines** (*Adaptation*, *Possession*, *Command*, *Space & Shadows*, and *Forge & Artifice / Lord of Artifice*'s 6 modes).
  4. **Relics & Materials:** All **8 Gateway Materials** with exact drop sources, plus live `patchouli:crafting` recipes, bonuses, drawbacks, and tier exclusivity for all **6 Basic Relics**, **2 Intermediate Reliquaries**, and the **Crown of Gateways**.
  5. **Gateways:** Global Advancement/Chain Lock system and all **20 Gateways to Eternity** (10 Horde/Themed, 7 Boss/Faction, and 3 Endgame `tensura_neb` trials).
  6. **Extra Mechanics:** Progress GUI (`K`) & Dynamic HUD Overlay, 3D GeckoLib Ornaments & Armor/Weapon Animations, Better Combat presets, Advancements, Admin commands, and `AliAddonConfig`.
- **1-Click Compendium Button in Mod GUIs:** Added a dedicated Patchouli book bookmark button beside the top-right frame of both `AliranProgressScreen` (`K` — opens main entry) and `ChimeraGenomeScreen` (`Shift + R` — opens the Spiritual Chimera chapter directly) when Patchouli is loaded, plus clickable internal cross-links (`$(l:...)`) throughout all 6 categories.
- **Chimeric Claw Shield Blocking, Mirrored Offhand Model & First-Person Guard Pose:** `Chimeric Claw` now supports `ItemAbilities.SHIELD_BLOCK` (`UseAnim.BLOCK`) when holding right-click with a smooth compact first-person forearm guard pose (`IClientItemExtensions.applyForgeHandTransform`, working symmetrically in main hand & offhand paired with `Flesh Razor`) and a geometrically mirrored left-hand 3D model (`chimeric_claw_3d_left.json`, positive scale) eliminating offhand backface culling.
- **Folding Chimera Back Wings (`ChimeraOrnamentRenderLayer`):** Chimera 3D wings now fold sleekly against the back while grounded/walking and smoothly unfurl when flying, Elytra-gliding, or dropping from heights.

---

## v2.0.5.1 — Compêndio Completo de Aliran em 6 Categorias (Patchouli), Escudo na Garra e Asas Retráteis (Português)

### Adicionado

- **Compêndio Oficial Completo em EN-US e PT-BR (`aliran_guide`):** expandido o guia in-game para cobrir todo o mod em **6 categorias principais** (`39` arquivos por idioma, `78` no total, validados automaticamente com paridade 1:1, limite anti-encolhimento de texto e checagem de receitas reais):
  1. **Visão Geral:** boas-vindas, receita (`Livro + Osso`), atalhos, comandos e integrações opcionais (`Curios`, `JEI/EMI`, `Patchouli`, `Tensura Skill Wiki`, `Better Combat`, `Gateways`, `NEB`, `Apothic Attributes`).
  2. **Raças:** guias completos de **O Adaptador**, **Construto de Magicule**, **Nascido das Sombras** e **Descendente Astral**, mais a subcategoria **Quimera Espiritual** (todos os 9 capítulos, com *Carne Mutável* atualizada para `Navalha de Carne` e gear 3D).
  3. **Skills:** todas as **6 Skills Intrínsecas Raciais** e todas as **5 Linhas Unique/Ultimate** (*Adaptação*, *Possessão*, *Comando*, *Espaço e Sombras* e *Forja / Senhor da Forja* com os 6 modos).
  4. **Relíquias e Materiais:** os **8 Materiais de Portais** com fontes de drop + receitas `patchouli:crafting`, bônus, drawbacks e exclusividade de tier para as **6 Relíquias Base**, **2 Relíquias Intermediárias** e a **Coroa dos Portais**.
  5. **Gateways:** sistema global de trava por conquistas/cadeia e todos os **20 Portais** (10 de Horda/Temáticos, 7 de Chefes/Facções e 3 Endgame `tensura_neb`).
  6. **Mecânicas Extras:** GUI de Progresso (`K`), HUD Dinâmico, Ornamentos e Animações 3D GeckoLib, Better Combat, Conquistas, comandos Admin e `AliAddonConfig`.
- **Botão de 1 Clique nas GUIs e Links Internos no Compêndio:** adicionado botão lateral com o ícone real do *Compêndio de Aliran* na `AliranProgressScreen` (`K` — abre a entrada principal) e na `ChimeraGenomeScreen` (`Shift + R` — abre direto no capítulo da Quimera Espiritual), além de **links internos clicáveis** conectando raças, skills, relíquias, gateways e mecânicas entre as 6 categorias.
- **Bloqueio de Escudo, Offhand Espelhada e Guarda em 1ª Pessoa na `Chimeric Claw`:** a Garra Escavadora agora suporta `ItemAbilities.SHIELD_BLOCK` (`UseAnim.BLOCK`) ao segurar o botão direito com pose compacta de guarda em 1ª pessoa (`applyForgeHandTransform`, simétrica na mão principal e na offhand com a `Navalha de Carne`) e modelo 3D espelhado para a mão esquerda (`chimeric_claw_3d_left.json`) corrigindo o backface culling na offhand.
- **Asas 3D da Quimera Recolhidas nas Costas:** as asas orgânicas 3D agora ficam dobradas suavemente nas costas quando o jogador não está voando e se abrem com transição suave ao voar, planar com Elytra ou cair de grandes alturas.

---

## v2.0.5 — 3D Living Carapace Armor, 3D Chimeric Claw & Animated 3D Flesh Razor (English — for CurseForge)

### Added

- **3D Living Carapace Armor (GeckoLib 4.7.5):** Full 4-piece 3D `GeoArmorRenderer` model (`chimeric_carapace.geo.json`, `128x128` seamless striated oxblood muscle & weathered ivory bone texture) structurally inspired by Tensura's *Body Armor* in organic flesh-and-bone — featuring an open-face crimson **M-crown with bone-tipped sideburns** and swept twin curved horns, sculpted pectoral shields, V-chevron abdominal ribs, 5-vertebrae dorsal spine, **pauldron-only arms** (leaving forearms bare for zero clipping with the 3D Claw), 3-tier overlapping outer bone hip-tassets, and raptor-claw boots.
- **Cascading Equip & Unequip Armor Animations:** Equipping any Living Carapace piece (via *Shifting Flesh* or inventory) plays a `0.45s` 3-phase organic growth cascade (muscle -> bone plates -> horns/crests/claws) with subtle living breathing idle; unequipping triggers a `0.38s` reverse retraction ghost pass (`CarapaceRetractRenderLayer`) shrinking horns, plates, and muscle smoothly back into the player's body with zero inventory lag, visible in both singleplayer and multiplayer.
- **3D Chimeric Claw (`neoforge:separate_transforms`):** Full forearm gauntlet 3D model (`chimeric_claw_3d.json`, `64x64`) with striated muscle sleeve, 3 ivory bone ribs, 3 swept razor dorsal fins, bone knuckle plate, and 3 long curved blood-tipped talons + thumb dewclaw in 1st/3rd person, while keeping a crisp `32x32` sprite in GUI/ground/fixed perspectives.
- **3D Animated `Flesh Razor` (Living Katana, GeckoLib 4.7.5):** Hyper-organic 3D living katana (`chimeric_katana.geo.json`, `64x64`) with sinuous tendon-wrapped grip, sleek continuous razor bone edge, curved rib handguard, sweeping curved dorsal ribs, pulsing living guard heart, and emissive arterial veins that visibly evolve across **Tiers 1–5** (growing from Raw Flesh Razor into an extended Apex Odachi with molten crimson-gold fullbright veins at Tier 5), with a `0.40s` cascading organic sprout animation on draw, subtle heartbeat idle, and clean `32x32` GUI icon.
- **Unified Format Naming:** Standardized the Living Katana to a single format name (`Flesh Razor` / `Navalha de Carne`) with Evolutionary Tier (`1/5`–`5/5`) displayed cleanly on the tooltip, paving the way for future multi-form weapons (`Bonebreaker`, `Spine Lance`, `Rib Reaper`, `Tendon Bow`).
- **Clean Skin & Glint Polish:** Disabled enchantment glint on symbiotic Chimera gear (`Chimeric Claw`, `Flesh Razor`, and `Living Carapace` — `isFoil = false` regardless of Tier/enchantments, while keeping the charged shimmer on `Chimera Core`), and replaced `Living Carapace`'s visual-overlay `Magic/Physical Barrier` attributes with non-overlay defenses (`+0.5..2.5 Magic Resistance` on Crown, `+6..18% Max Health` and `+0.5..2.5 SHP Regeneration` on Cuirass).

---

## v2.0.5 — Armadura 3D Carapaça Viva, Garra 3D e Navalha de Carne 3D Animada (Português)

### Adicionado

- **Armadura 3D Carapaça Viva (GeckoLib 4.7.5):** modelo 3D completo de 4 peças via `GeoArmorRenderer` (`chimeric_carapace.geo.json`, textura `128x128` em músculo estriado carmesim e osso marfim) inspirado estruturalmente na *Body Armor* do Tensura em carne e osso — com **elmo aberto de coroa em M + costeletas com pontas de osso** e chifres curvos, placas peitorais, costelas abdominais em V, coluna vertebral nas costas, **braços apenas com ombreiras** (antebraços livres para encaixe sem sobreposição com a Garra 3D), 3 camadas de *hip-tassets* ósseos nas coxas e botas com garras.
- **Animações de Equipar e Desequipar em Cascata:** equipar qualquer peça da Carapaça Viva dispara uma manifestação orgânica em 3 fases (`0,45s`: músculo -> placas ósseas -> chifres/cristas/garras) + respiração sutil em idle; desequipar dispara uma retração visual inversa (`0,38s`, via `CarapaceRetractRenderLayer`) recolhendo a carapaça de volta para dentro do corpo sem travar o inventário, visível também no multiplayer.
- **Garra Escavadora 3D (`neoforge:separate_transforms`):** modelo 3D de manopla de antebraço (`chimeric_claw_3d.json`, `64x64`) com manga muscular, 3 costelas de osso, 3 barbatanas dorsais afiadas, placa nos nós dos dedos e 3 garras longas curvas + polegar em 1ª/3ª pessoa, mantendo o ícone `32x32` limpo no inventário.
- **`Navalha de Carne` (`Flesh Razor`) 3D Animada (GeckoLib 4.7.5):** katana viva hiper-orgânica (`chimeric_katana.geo.json`, `64x64`) com cabo muscular de tendões cruzados, fio cortante limpo de osso, guarda de costela curva, costelas dorsais em arco, coração orgânico pulsante e veias arteriais fullbright evoluindo visualmente nos **Tiers 1 a 5** (até *Odachi* com veias carmesim-douradas no Tier 5), com animação de saque em cascata (`0,40s`), pulsação viva em idle e ícone `32x32` no inventário.
- **Nome Único por Formato:** padronização do nome da Katana Viva para **`Navalha de Carne`** (`Flesh Razor`), mantendo o Tier Evolutivo (`1/5`–`5/5`) na tooltip e preparando a base para os futuros formatos do arsenal (`Bonebreaker`, `Spine Lance`, `Rib Reaper` e `Tendon Bow`).
- **Skin Limpa e Sem Glint no Armamento Simbiótico:** removido o glint do armamento da Quimera (`Chimeric Claw`, `Navalha de Carne` e `Carapaça Viva` — `isFoil = false` independente de Tier/encantamentos, mantendo o brilho no `Núcleo Quimérico` carregado) e substituídas as barreiras visuais da `Carapaça Viva` por defesas sem overlay na skin (`+0.5..2.5 Resistência Mágica` na Coroa; `+6..18% Vida Máx.` e `+0.5..2.5 Regen de SHP` no Peitoral).

---

## v2.0.4.1 — Chimera Core 5-Domain Ritual, Totem Activation, Hardcore Safety & 3D Wing/Predation Fixes (English — for CurseForge)

### Added

- **5 Non-Overlapping Ecological/Spiritual Domains on `Chimera Core`:** Replaced generic 5-species charging with 5 strictly disjoint, data-driven creature domains (`#tensura_ali_addon:chimera_core_sky`, `_aquatic`, `_nether`, `_shadow`, `_spiritual`) — **Sky, Depths (Aquatic), Nether, Shadows, and Spiritual** — with a live `[+]` / `[ ]` checklist tooltip.
- **Totem-Style Screen Activation & Marionette Heart Ritual Burst:** Completing the Chimera Core ritual now triggers Minecraft's full-screen spinning Totem activation animation (`ChimeraCoreEffectPayload` -> `GameRenderer.displayItemActivation`) with the enchanted-shimmering Chimera Core, paired with `TOTEM_USE`, `WARDEN_HEARTBEAT`, `EXPLOSION_EMITTER`, `SOLAR_FLASH`, and crimson spore particles.

### Fixed & Polished

- **Hardcore-Safe Chimera Core Ritual:** Removed the lethal `ENERGY_DRAIN` recoil hit (which could zero out `Lesser Chimera`'s `10 SHP` and kill players on mutation) and restored full `SHP` after mutating.
- **Supreme Predation Channeling (`Chimeric Predator` Mode 0):** Kept `PredatorMistProjectile` in its continuous loop (`life = 60`, `life - age >= 29`) so the black cone remains visible for the entire `8s` channel, tuned pulse cadence to a Predator-like `10` ticks (`0.5s`), and routed all slain mob drops (`LivingDropsEvent`) plus loose cone items directly into `Chimeric Stomach`.
- **3D Bone Exoskeleton & Fan Wings (`chimera_ornament.geo.json`):** Rebuilt wings into articulated bat/dragon fan wings with a `64x64` alpha-cutout veined crimson membrane, expanded the ribcage to **5 pairs of curved ribs + central anatomical sternum**, and fixed GeckoLib's X-axis negation sign in bone/wing rotations and UVs.
- **Chimeric Marrow Sprite:** Redesigned `chimeric_marrow.png` into an organic fibrous vertebra-and-tendon `16x16` sprite.

---

## v2.0.4.1 — Ritual dos 5 Domínios, Animação de Totem, Segurança Hardcore e Ajustes nas Asas 3D / Predação (Português)

### Adicionado

- **5 Domínios Sem Sobreposição no `Núcleo Quimérico`:** substituído o carregamento genérico por 5 domínios disjuntos e data-driven (`#tensura_ali_addon:chimera_core_*`) — **Céus, Profundezas, Submundo, Sombras e Espiritual** — com checklist ao vivo `[+]` / `[ ]` na tooltip.
- **Animação de Totem na Tela e Efeito *Marionette Heart*:** concluir o ritual agora dispara a animação nativa de Totem girando na tela com o *Núcleo Quimérico* brilhando (`ChimeraCoreEffectPayload`), junto de `TOTEM_USE`, `WARDEN_HEARTBEAT`, `EXPLOSION_EMITTER`, `SOLAR_FLASH` e esporos carmesim.

### Corrigido e Polido

- **Segurança Total no Hardcore:** removido o dano de `ENERGY_DRAIN` no ritual (que podia zerar os `10 SHP` da *Quimera Menor* e matar o jogador na mutação) e garantida restauração completa do `SHP`.
- **Predação Suprema Canalizada:** cone preto agora permanece visível em loop durante os `8s` (`life = 60`), cadência ajustada para `10` ticks (`0,5s`, estilo *Predator*) e drops de mobs abatidos + itens soltos no cone enviados diretamente ao *Estômago Quimérico*.
- **Exoesqueleto Ósseo 3D e Asas em Leque:** asas reconstruídas em leque com membrana carmesim recortada `64x64`, caixa torácica ampliada para **5 pares de costelas + esterno central** e corrigidos os sinais de rotação/UV no GeckoLib.
- **Medula Quimérica:** novo sprite `16x16` orgânico de vértebra com fibras musculares e tendões.

---

## v2.0.4 — Chimera Core Ritual, Chimera Trial Gateway, Zero-Jump Continuous HP Curve (1,000+ HP), 3D Bone Exoskeleton, Better Combat & Channeled Supreme Predation (English — for CurseForge)

### Added

- **Channeled `Supreme Predation` (`Chimeric Predator` Mode 0):**
  - Reworked into a Gluttony-style sustained black cone channel (`onHeld` up to **`8s` / `160` ticks**, stops immediately when releasing the keybind with smooth cone retraction and applies a **`4s` cooldown**), pulsing magic damage, `<= 30%` (`35%` mastered) execution, permanent skill absorption, `3x` trait progress, and progressive MP/AP recovery without ever duplicating vanilla mist damage or breaking blocks.
- **Zero-Jump Continuous HP Curve (`8 -> 1,000+ HP`) & Chimera Racial Milestones:**
  - Unified base `MAX_HEALTH` across all 7 Chimera races to **`8 HP`** so evolving never produces artificial HP jumps.
  - 100% of HP growth flows smoothly from **25-kill milestones** capped by stage kill gates (`75 -> 32 HP`, `250 -> 116 HP`, `650 -> 372 HP`, `1,500 -> 984 HP`, crossing **`1,000 HP` at 1,525 kills** in Stage 5 with uncapped gentle logarithmic growth past `2,000` kills).
  - Added complementary **Boss (`1/3/5/10/20`)**, **Trait (`4/8/12/16`)**, and **Mimicry (`5/15/30/50`)** milestones, live chat announcements, header summary tooltip in `Shift + R`, `/aliran progress race` summary, and `chimeraMilestonesEnabled` config toggle.
- **New Gateway Material (`Chimeric Marrow` / `chimeric_marrow`) & 20th Gateway (`Chimera Trial` / `chimera_trial`):**
  - Added the 4-wave predatory `Chimera Trial` Gateway (locked by `tensura:a_rank` + `creature_horde`), dropping `Chimeric Marrow` (also added as a bonus drop in `creature_horde` and `venom_nest`) with crafting recipe, JEI info, and full tracker/advancement lock integration.
- **Ritual of the Chimera Core (`ChimeraCoreItem` / `chimera_core`):**
  - Crafted empty (`0/5`) from `1x Gateway Heart + 4x Chimeric Marrow + 4x Bone` and charged in inventory by slaying 1 creature from each of **5 non-overlapping domains** (`Sky`, `Depths/Aquatic`, `Nether`, `Shadows`, and `Spiritual` — data-driven via `#tensura_ali_addon:chimera_core_*` entity tags with live checklist tooltip).
  - Holding right-click at `5/5` triggers a Hardcore-safe Totem-style full-screen item animation + Marionette Heart burst: **Non-Chimeras** mutate into `Lesser Chimera` keeping their previous Max HP (up to `40 HP`); **Reincarnation-origin Chimeras** unlock a 1x permanent **`2x HP`** multiplier; extra Cores grant `+1` progress to all locked traits and `+10` kills.
- **Evolving 3D Bone Exoskeleton & Dynamic Wings (GeckoLib 4.7.5 — `ChimeraOrnamentRenderLayer`):**
  - Ivory white bone dorsal spine (Stages 1–2), curved exoskeleton ribcage (Stages 3–5), shoulder bone spurs (Stages 4–5), branch-tinted bio-veins, and articulated **organic 3D wings** shown only when `Winged Membrane` is `ON`.
  - Toggleable per-player directly in the `Shift + R` GUI header (`3D: ON/OFF`) and globally via `renderChimeraOrnament` in Config, with multiplayer sync (`ChimeraVisualSyncPayload`, protocol `"14"`).
- **Better Combat Support, Native `SwordItem` & Green Weapon Tooltips:**
  - `ChimericBladeItem` now extends `SwordItem` (`#minecraft:swords`, `#c:tools/melee_weapon`), Living Blade & Excavator Claw use native `Item.BASE_ATTACK_DAMAGE_ID` / `Item.BASE_ATTACK_SPEED_ID` for vanilla green weapon tooltips, and optional Better Combat presets (`bettercombat:katana` / `bettercombat:claw`) were added.
- **3 Chimera Advancements & Patchouli Entry 9:** Added `chimera_origin`, `chimeric_predator`, and `absolute_being` advancements plus bilingual Entry 9 (*Ritual & Milestones*) and updated Entry 8 in `Aliran's Compendium`.

---

## v2.0.4 — Ritual do Núcleo Quimérico, Provão Quimérico, Curva Contínua de HP (1.000+ HP), Exoesqueleto Ósseo 3D, Better Combat e Predação Suprema Canalizada (Português)

### Adicionado

- **Predação Suprema Canalizada (`Predador Quimérico` — Modo 0):**
  - Canalização contínua estilo `Gluttony` (`onHeld` até **`8s` / `160` ticks**, interrompe imediatamente ao soltar a keybind com retração suave do cone preto e aplica **cooldown de `4s`**), aplicando pulsos de dano mágico, execução `<= 30%` (`35%` dominada), absorção permanente de skills, `3x` progresso de traços e recuperação progressiva de MP/AP sem dano duplicado ou quebra de blocos.
- **Curva Contínua de HP Sem Saltos (`8 -> 1.000+ HP`) e Metas da Raça Quimera:**
  - Base `MAX_HEALTH` unificada em **`8 HP`** nos 7 estágios da Quimera (zero salto ao evoluir).
  - Crescimento contínuo a cada `25` abates travado por Estágio (`75 -> 32 HP`, `250 -> 116 HP`, `650 -> 372 HP`, `1.500 -> 984 HP`, cruzando **`1.000 HP` em `1.525` abates** no Estágio 5 e continuando crescendo sem teto com retorno logarítmico suave após `2.000` kills).
  - Metas complementares de **Chefes (`1/3/5/10/20`)**, **Traços (`4/8/12/16`)** e **Mimetizações (`5/15/30/50`)**, anúncios no chat, tooltip de resumo no `Shift + R`, resumo no `/aliran progress race` e toggle `chimeraMilestonesEnabled` na Config.
- **Novo Material (`Medula Quimérica` / `chimeric_marrow`) e 20º Gateway (`Provão Quimérico` / `chimera_trial`):**
  - Novo Gateway temático de 4 ondas predatórias dropando `Medula Quimérica` (também drop bônus em *Horda de Criaturas* e *Ninho Venenoso*), com receita da pérola, info JEI e integração completa no rastreador e travas.
- **Ritual do Núcleo Quimérico (`ChimeraCoreItem` / `chimera_core`):**
  - Craftado vazio (`0/5`) com `1x Coração de Portal + 4x Medula Quimérica + 4x Osso` e carregado no inventário abatendo 1 criatura de cada um dos **5 domínios sem sobreposição** (`Céus`, `Profundezas`, `Submundo`, `Sombras` e `Espiritual` — data-driven via tags `#tensura_ali_addon:chimera_core_*` e checklist ao vivo na tooltip).
  - Segurar botão direito com `5/5` dispara a animação estilo Totem na tela + efeito *Marionette Heart* (100% seguro no Hardcore): **Não-Quimeras** mutam em `Quimera Menor` preservando o HP anterior (até `40 HP`); **Quimeras de Reencarnação** ativam 1x o bônus permanente de **`2x HP`**; núcleos extras concedem `+1` progresso em traços bloqueados e `+10` abates.
- **Exoesqueleto Ósseo 3D e Asas Dinâmicas (GeckoLib 4.7.5 — `ChimeraOrnamentRenderLayer`):**
  - Coluna dorsal branca (Est. 1–2), costelas curvas estilo exoesqueleto (Est. 3–5), esporas nos ombros (Est. 4–5), veios coloridos por vertente e **asas orgânicas 3D** visíveis apenas com *Membrana Alada* `ON`.
  - Toggle individual direto no cabeçalho do `Shift + R` (`3D: ON/OFF`) e global na Config (`renderChimeraOrnament`), com sincronização multiplayer (`ChimeraVisualSyncPayload`, protocolo `"14"`).
- **Suporte Better Combat, `SwordItem` e Tooltips Verdes:**
  - `ChimericBladeItem` agora estende `SwordItem` (`#minecraft:swords`, `#c:tools/melee_weapon`), Lâmina Viva e Garra Escavadora exibem dano/velocidade em verde nativo e presets opcionais do Better Combat (`bettercombat:katana` / `bettercombat:claw`) foram incluídos.
- **3 Conquistas da Quimera e Entrada 9 no Patchouli:** adicionadas `chimera_origin`, `chimeric_predator` e `absolute_being` + entrada bilíngue 9 (*Ritual e Metas*) e atualização da Entrada 8 no *Compêndio de Aliran*.

---

## v2.0.3.1 — Chimeric Predation, Mimic Cell & Exclusive Unique Skill: Chimeric Predator (English — for CurseForge)

### Added

- **11th Genome Trait — `Mimic Cell` (`mimic_cell`, total 16 Chimera traits):**
  - Unlocks through hybrid progression (`6` absorptions; `2x` on Devour/Predation): slaying/devouring any Tensura skill-bearing mob (or Slimes, Vampires, Daemons, Otherworlders, and Bosses) **OR** devouring Gateway `Usurper Fragments` via the new data-driven tag `#tensura_ali_addon:chimera_echo_mimic`.
  - While equipped in a Genome Slot, `Devour Essence` and `Chimeric Predation` temporarily borrow **1–2 eligible skills** (`Common`, `Intrinsic`, `Extra`, `Resistance`) for **`60–120s`** using ManasCore's native temporary skill timer (`removeTime`), strictly honoring `#tensura:no_plundering`, `#tensura:no_skill_plunder`, `TensuraSkillEvents.SKILL_PLUNDER`, and never copying Ultimates.
- **New Mode 3 on `Chimeric Synthesis` — `Chimeric Predation`:**
  - Short-range one-press predation cone (`4.5–6.5` blocks) with Tensura's predation audio, executing weakened targets (`<= 25%` HP) with `2x` trait progress, HP/MP recovery, and triggering `Mimic Cell` temporary borrowing.
- **Two-Step Predator Progression for the Spiritual Chimera:**
  - **Step 1 — Native `Predator` Awakening:** Reaching Stage 3+, mastering `Chimeric Synthesis` (100%), unlocking `Mimic Cell`, completing `10` temporary mimicries, and holding `150,000 EP` awakens Tensura's native Unique Skill **`Predator`** while keeping `Chimeric Synthesis` intact.
  - **Step 2 (Optional) — Exclusive Unique Skill `Chimeric Predator` (`tensura_ali_addon:chimeric_predator`):** Voluntarily convertible via the new button inside `Shift + R` (`ChimeraGenomeScreen`) or `/aliran chimera evolve_predator` at Stage 4+ with mastered `Predator` & `Chimeric Synthesis`, `850,000 EP`, `20` mimicries, and `1` active Fusion (safely migrates every item from Predator's Stomach before replacing native `Predator`, letting players choose between vanilla `Predator -> Gluttony -> Beelzebuth` or the exclusive Chimera Unique).
  - **4 Active Modes + Passive Synergy:**
    1. *Supreme Predation:* wide cone (`7–10` blocks), `<= 30%` HP (`35%` mastered) execute, permanent absorption of eligible non-Unique/non-Ultimate skills, and `3x` Chimera trait progress.
    2. *Essence Usurpation:* temporarily mimics up to `2` skills (including Unique, never Ultimate) from a living target for `90–150s` + drains target Magicules without needing a kill.
    3. *Chimeric Stomach:* native `ISpatialStorage` (`81` slots / `256` max stack, configurable).
    4. *Genomic Feast:* area drain + **`+35%` Genome/Fusion Overclock for `12s`** + extends all active mimicked temporary skills by **`+30s`**.
    5. *Passive Synergy:* `-20%` MP cost on `Shifting Flesh` manifestations + `+1` max simultaneous temporary mimicked skills.
- **Mimicry Manager (Tab 3 in `Shift + R` — `ChimeraGenomeScreen`):**
  - Displays all currently active temporary mimicked skills with live countdown timers, **`[PIN]`** protection against auto-overwrite when predating new prey, and instant **`[X]`** discard.
  - Persists an LRU **Sample Library** (up to `12` recent copied skills, configurable) allowing out-of-combat re-manifestation by spending `15% Max MP` (floor `150 MP`, `-20%` with `Chimeric Predator`), with mouse-wheel scrolling and per-sample delete.
- **Native Black Predator Mist Cone & Conservative Progressive MP/AP Recovery:**
  - `Chimeric Predation` and `Supreme Predation` spawn Tensura's authentic 3D black `PredatorMistProjectile` cone visual without cluttering the action bar with hit/kill counts.
  - Predation executions and Living Blade kills now recover **both MP and AP** progressively across Stages/Tiers 1–5 (`0.50% -> 1.10%` of player Max MP/AP + `4% -> 8%` per pool of victim EP weight, capped at `10%` per kill; `15%` cap on `Supreme Predation`).
- **Scrollable Genome Grid & Updated Integrations:** Added mouse-wheel scrolling + compact scrollbar to `ChimeraGenomeScreen` (scales cleanly to 11+ Genome traits), bumped network protocol to `"13"`, registered `Chimeric Synthesis`, `Shifting Flesh`, and `Chimeric Predator` in `TensuraSkillWikiCompat` (including sequential evolution routes), added live progress tracking to `/aliran progress` and `AliranProgressScreen`, and added bilingual Entry 8 (*Predation & Mimicry*) to the Patchouli `Aliran's Compendium`.

### Changed

- **Strict Fusion Discovery (`???`):** Automatic Fusions inside `ChimeraGenomeScreen` now remain hidden as `???` until **BOTH** component Genome traits have been unlocked (previously revealed after unlocking only 1).

---

## v2.0.3.1 — Predação Quimérica, Célula Mimética e Skill Única Exclusiva: Predador Quimérico (Português)

### Adicionado

- **11º Traço de Genoma — `Célula Mimética` (`mimic_cell`, total de 16 traços):**
  - Desbloqueio híbrido (`6` absorções; `2x` no Devorar/Predação): abater/devorar qualquer mob portador de skills do Tensura (ou Slimes, Vampiros, Daemons, Outromundanos e Chefes) **OU** devorar `Fragmentos do Usurpador` pela nova tag data-driven `#tensura_ali_addon:chimera_echo_mimic`.
  - Equipada no Genoma, faz `Devorar Essência` e `Predação Quimérica` copiarem temporariamente **1–2 skills elegíveis** (`Common`, `Intrinsic`, `Extra`, `Resistências`) por **`60–120s`** usando o timer nativo de skills temporárias do ManasCore (`removeTime`), respeitando `#tensura:no_plundering`, `#tensura:no_skill_plunder`, `TensuraSkillEvents.SKILL_PLUNDER` e nunca copiando Ultimates.
- **Novo Modo 3 em `Síntese Quimérica` — `Predação Quimérica`:** cone curto de 1 clique (`4,5–6,5` blocos) com áudio de predação do Tensura, executando alvos enfraquecidos (`<= 25%` HP) com `2x` progresso de traços e disparando a `Célula Mimética`.
- **Progressão de `Predator` em 2 Etapas:**
  - **Etapa 1 — Despertar `Predator` nativo:** no Estágio 3+ com `Síntese Quimérica` 100%, `Célula Mimética` desbloqueada, `10` mimetizações e `150.000 EP`, desperta a Unique nativa **`Predator`** mantendo `Síntese Quimérica`.
  - **Etapa 2 (Opcional) — Unique Exclusiva `Predador Quimérico`:** conversão voluntária via botão no `Shift + R` ou `/aliran chimera evolve_predator` (Estágio 4+, `Predator` e `Síntese Quimérica` 100%, `850.000 EP`, `20` mimetizações e `1` Fusão ativa), migrando com segurança todos os itens do Estômago do `Predator` nativo.
  - **4 Modos + Sinergia Passiva:** *Predação Suprema* (cone amplo, absorção permanente e `3x` traços), *Usurpação de Essência* (mimetiza até 2 skills incluindo Unique de alvos vivos + drena MP), *Estômago Quimérico* (`81` slots / pilha `256`) e *Banquete Genômico* (`+35%` Overclock de Genoma por `12s` + estende skills mimetizadas em `+30s`), além de passivamente conceder `-20%` custo de MP em `Carne Mutável` e `+1` limite simultâneo de mimetismo.
- **Gerenciador de Mimetismo (Nova Aba 3 `Mimetismo` no `Shift + R`):**
  - Exibe as skills temporárias mimetizadas ativas com contagem regressiva ao vivo, botão **`[PIN]`** para proteger contra sobrescrita ao predar e botão **`[X]`** para descartar imediatamente.
  - Salva automaticamente uma **Biblioteca de Amostras** (até `12` skills recentes, configurável) para re-manifestar fora de combate gastando `15% Max MP` (mínimo `150 MP`, `-20%` com `Predador Quimérico`), com rolagem e exclusão individual.
- **Cone Preto Nativo do `Predator` e Recuperação Percentual Progressiva de MP e AP:**
  - `Predação Quimérica` e `Predação Suprema` utilizam o cone 3D preto nativo do Tensura (`PredatorMistProjectile`) sem mensagens de contagem de dano/mortos.
  - Predações e abates com a Lâmina Viva agora recuperam **MP e AP** em curva conservadora progressiva por Estágio/Tier 1–5 (`0,50% -> 1,10%` do Max MP/AP + `4% -> 8%` por barra do EP do mob, teto de `10%` por abate; `15%` na `Predação Suprema`).
- **Scroll no Grid de Genomas e Integrações:** rolagem suave com barra lateral na `ChimeraGenomeScreen`, protocolo de rede `"13"`, entrada completa na `Tensura Skill Wiki`, checklist em `/aliran progress` / `AliranProgressScreen` e nova entrada bilíngue (*Predação e Mimetismo*) no Compêndio do Patchouli.

### Alterado

- **Descoberta Estrita de Fusões (`???`):** todas as Fusões Automáticas na GUI de Genoma agora permanecem ocultas como `???` até o jogador desbloquear **AMBOS** os dois traços componentes.

---

## v2.0.3 — Aliran's Compendium (Optional Patchouli In-Game Guide — Spiritual Chimera Complete Chapter) (English — for CurseForge)

### Added

- **Optional In-Game Guidebook — `Aliran's Compendium` (`tensura_ali_addon:aliran_guide` via Patchouli 1.21.1):**
  - 100% optional integration (`neoforge.mods.toml` optional dependency + `neoforge:mod_loaded` conditional recipe + zero-hard-dependency reflection bridge in `PatchouliCompat.java` — never crashes when Patchouli is absent).
  - Craftable from Day 1 with **`Book + Bone`** (`aliran_guide_book.json`), listed in the mod's creative tab (`tensura_ali_addon:main`), and accessible anytime via **`/aliran guide`** (opens the book directly) or **`/aliran guide item`** (grants a copy).
  - Modular category structure (`overview` + `spiritual_chimera`) ready to expand with future chapters for other starter races, Ultimate Skill lines, Gateways, and Relics.
  - **100% Bilingual Parity (`en_us` and `pt_br` — 20 book JSON files):** inaugurates with the complete **7-entry Spiritual Chimera manual**, fully synchronized with `v2.0.2.1`:
    1. *Lineage & 5-Stage Tree* (zero-to-god start, `DEFAULT -> CHAOS` alignment, exact EP/trait/kill/fusion requirements, Stage 3 branches & inherited heritage).
    2. *Predatory Sustain & Synthesis* (0%/50%/100% passive regen lock, Siphon, Lethal Harvest, Devour Essence execution + exact fuel allow-list, Chimeric Surge `+25%` overclock).
    3. *Shifting Flesh* (3 modes, `0/50/200/500/1200` stage-capped Tiers, diversified Tensura piece attributes, `35%`/`15%`-per-piece proportional MP cost, `-25%` mastery discount, and `50%` anti-exploit manual retract refund).
    4. *5 Permanent Mobility Traits* (source mobs, instant combat toggles, and 3-tier `Winged Membrane` progression: Glide -> Stages 2–3 native Elytra flight -> Stages 4–5 Free Flight).
    5. *10 Equippable Genome Traits* (6 biological traits with source mobs + 4 dual-effect Addon Race Echoes with Gateway Essence Devour recipes).
    6. *6 Automatic Fusions & Shared-Genome Slot Discount* (discovery rule, `0/1/2/2/4` caps, `-1` slot discount per shared hub trait, and all 6 recipes/effects).
    7. *7 Racial Actives `[R]`, GUI & HUD* (`R` / `Shift + R` controls, all 7 actives with unlock traits/MP/CD, and dynamic HUD pills).
- **Automated Schema Validation:** Added JUnit 5 validation ensuring `book.json`, the conditional crafting recipe, and full `en_us`/`pt_br` Patchouli category & entry JSON parity remain valid and emoji-free.

### Fixed

- **Spiritual Chimera Elytra Flight Trigger (Stages 2–3):** Fixed an issue where pressing Jump from the ground triggered Elytra flight on the initial jump tick; now requires the player to already be airborne on the previous tick (matching vanilla Elytra double-jump / airborne activation).
- **Living Blade Tooltip & Stage-Capped Kill Damage:** Fixed swapped `(kills, stage)` arguments in the stage-capped tooltip and capped effective kill-damage scaling to each Stage's kill cap (`50 / 200 / 500 / 1200 / unlimited`).
- **Shifting Flesh Real Durability & Native Tensura Item EP:** Replaced `Unbreakable` on Living Blade, Living Carapace, and Excavator Claw with real scaling durability (tied to Stage, Tier, and invested Magicules) and native `TensuraDataComponents.EP / MAX_EP / EP_DURABILITY` derived 1:1 from the Magicules spent on manifestation. Manual retraction MP refund now scales proportionally with remaining durability.
- **Data-Driven `Devour Essence` Item Tags:** Replaced the hardcoded Devour Essence allow-list with 9 datapack-extensible Item Tags (`#tensura_ali_addon:chimera_devourable`, 4 reward tiers, and 4 Race Echo tags) automatically integrating `#c:foods/raw_meat`, `#c:foods/raw_fish`, `#c:slime_balls`, `#tensura:raw_monster_consumables`, `#tensura:monster_leathers`, `#tensura:evolution_essences`, `#tensura:elemental_cores`, and Tensura monster drops.

---

## v2.0.3 — Compêndio de Aliran (Guia In-Game Opcional via Patchouli — Capítulo Completo da Quimera Espiritual) (Português)

### Adicionado

- **Guia Oficial In-Game Opcional — `Compêndio de Aliran` (`tensura_ali_addon:aliran_guide` via Patchouli 1.21.1):**
  - Integração 100% opcional (dependência opcional em `neoforge.mods.toml`, receita condicional `neoforge:mod_loaded` e ponte por reflection em `PatchouliCompat.java` — zero crash se o Patchouli não estiver instalado).
  - Craftável desde o Dia 1 com **`Livro + Osso`** (`aliran_guide_book.json`), listado na aba criativa do mod e acessível via **`/aliran guide`** (abre o livro diretamente) ou **`/aliran guide item`** (entrega uma cópia).
  - Arquitetura modular em categorias (`overview` + `spiritual_chimera`) pronta para receber futuramente capítulos das demais raças, skills, Gateways e relíquias.
  - **Paridade Completa `en_us` e `pt_br` (20 arquivos JSON):** estreia com o manual completo da **Quimera Espiritual em 7 entradas**, sincronizado com todos os números da `v2.0.2.1` (árvore de 5 estágios/3 vertentes, sustentação predatória e *Devorar Essência*, *Carne Mutável* com atributos do Tensura e custos/reembolso de MP, os 5 traços de mobilidade + Voo de Elytra, os 10 traços de genoma + 4 Ecos Raciais, as 6 Fusões + desconto de slot compartilhado e as 7 ativas do `R` + HUD).
- **Validação Automatizada:** novos testes JUnit 5 validando `book.json`, a receita condicional e a paridade integral dos JSONs `en_us`/`pt_br` do Patchouli.

### Corrigido

- **Ativação do Voo de Elytra da Quimera (Estágios 2–3):** corrigido o problema em que o primeiro pulo no chão ativava a Elytra imediatamente; agora exige estar no ar desde o tick anterior (idêntico ao segundo pulo no ar da Elytra vanilla).
- **Tooltip da Lâmina Viva e Limite de Dano por Abates no Estágio:** corrigida a ordem dos argumentos no aviso de Tier travado e limitado o bônus de dano por abates ao teto do Estágio atual (`50 / 200 / 500 / 1200 / ilimitado`).
- **Durabilidade Real e EP Nativo do Tensura na Carne Mutável:** substituído `Unbreakable` na Lâmina Viva, Carapaça Viva e Garra Escavadora por durabilidade real escalando com Estágio, Tier e Magicules investidos, além de `TensuraDataComponents.EP / MAX_EP / EP_DURABILITY` calculado 1:1 a partir dos Magicules gastos na manifestação (com reembolso de MP ao recolher proporcional à durabilidade restante).
- **Tags Data-Driven no `Devorar Essência`:** substituída a lista fixa em código por 9 Item Tags customizáveis por datapack (`#tensura_ali_addon:chimera_devourable`, 4 tiers de recompensa e 4 tags de Ecos Raciais) integrando nativamente `#c:foods/raw_meat`, `#c:foods/raw_fish`, `#c:slime_balls`, `#tensura:raw_monster_consumables`, `#tensura:monster_leathers`, `#tensura:evolution_essences`, `#tensura:elemental_cores` e drops de monstros do Tensura.

---

## v2.0.2.1 — Spiritual Chimera Rebalance: Shifting Flesh, Evolution Curve, Elytra Flight & Shared-Genome Fusion Discount (English — for CurseForge)

### Changed

- **Shifting Flesh (`Carne Mutável`) Rebalance & Diversified Tensura Attributes:**
  - Raised Living Blade kill tier milestones to **`0 / 50 / 200 / 500 / 1200`** and capped effective evolutionary tier to your current Chimera Stage (`min(killTier, stage)`), preserving surplus kills until you evolve.
  - Bound Living Excavator Claw harvest tier strictly to Chimera Stage (`1 = Stone, 2 = Iron, 3 = Diamond, 4+ = Netherite`) and added **`BLOCK_INTERACTION_RANGE`** (`+0.5 -> +2.0`).
  - Contained raw blade damage cap (`+32.0` default) and Living Carapace total armor (`6.5 -> 22.0`) while giving every piece a distinct Tensura identity:
    - *Living Blade:* `ENTITY_INTERACTION_RANGE` (`+0.3..1.2`), `DODGE_NEGATE_CHANCE` (`+5%..25%`), and `PHYSICAL_RESIST_DEGRADATION` (`+0.5..1.5` at Tiers 3–5).
    - *Living Carapace Crown:* `MAX_SPIRITUAL_HEALTH` (`+20..120`) + `MAGIC_BARRIER` (`+1.0..5.0`).
    - *Living Carapace Cuirass:* `PHYSICAL_BARRIER` (`+1.5..7.0`) + Armor Toughness + Knockback Resistance.
    - *Living Carapace Greaves:* `MAX_AURA` (`+3%..12%`) + `MOVEMENT_SPEED` (`+2%..8%`).
    - *Living Carapace Treads:* `AUTO_MELEE_DODGE_CHANCE` (`+2%..8%`) + `SAFE_FALL_DISTANCE` (`+1.5..5.0`).
  - Added heavy proportional Magicule manifest costs (**`35%`** Max MP for Blade/Claw, **`15%`** Max MP per Carapace piece = `60%` full set; **`-25%`** when *Shifting Flesh* is `100%` mastered) with anti-exploit **`50%`** MP refund on manual retraction (`0%` on death/drop) and net-cost in-hand Blade <-> Claw morphing.
- **Spiritual Chimera Evolution Line Rebalance:**
  - Lowered EP hurdles and significantly increased kill requirements to match real gameplay progression:
    - Stage 2 (*Greater*): `25k EP`, `3` traits, `75` kills.
    - Stage 3 (*Feral / Umbral / Arcane*): `150k EP`, `6` traits, `250` kills + branch skill & trait.
    - Stage 4 (*Apex*): `850k EP`, Awakening, `10` traits, `1` available Fusion, `650` kills.
    - Stage 5 (*Absolute Being*): `2.5M EP`, Awakening, **ALL `15/15` traits & genomes unlocked**, `2` available Fusions, `1,500` kills.
- **3-Tier `Winged Membrane` Flight Progression:**
  - Stage 1: smooth slow-fall glide -> **Stages 2–3: native Elytra flight** (works with any armor or no chestplate, supports fireworks) -> **Stages 4–5: full Winged Flight (`mayfly`)**.
- **Shared-Genome Fusion Slot Discount:**
  - Each equipped Genome trait participating simultaneously in **`2+` active Fusions** grants **`-1` Genome Slot used** (stacks per distinct shared hub trait; Stage 3 max Fusions raised to `2` so hybrid combos shine earlier). Unequipping a shared hub trait safely auto-trims excess trailing traits with a clear notification, and `ChimeraGenomeScreen` dynamically displays the discount and all equipped slots.

---

## v2.0.2.1 — Rebalanceamento da Quimera Espiritual: Carne Mutável, Evoluções, Voo de Elytra e Desconto de Fusões (Português)

### Alterado

- **Rebalanceamento da `Carne Mutável` e Atributos Diversificados do Tensura:**
  - Marcos de abates dos Tiers elevados para **`0 / 50 / 200 / 500 / 1200`** com trava de Tier efetivo ao Estágio da Quimera (`min(killTier, estagio)`), preservando os abates acumulados para o próximo estágio.
  - Nível de mineração da *Garra Escavadora* travado ao Estágio (`1=Pedra, 2=Ferro, 3=Diamante, 4+=Netherita`) + alcance de bloco (`+0.5 -> +2.0`).
  - Dano bruto da *Lâmina Viva* contido (`+32.0` teto padrão) e Armadura total da *Carapaça Viva* ajustada (`6.5 -> 22.0`), compensados por atributos nativos do Tensura por peça (*Degradação Física*, *Nega Esquiva*, *Alcance de Entidade*, *Vida Espiritual*, *Barreira Mágica*, *Barreira Física*, *Max Aura*, *Velocidade*, *Esquiva Melee* e *Queda Segura*).
  - Custo proporcional alto de Magicule para manifestar (**`35%`** Max MP Lâmina/Garra, **`15%`** por peça na Carapaça = `60%` completa; **`-25%`** ao dominar *Carne Mutável*) com reembolso anti-exploit de **`50%`** ao recolher manualmente (`0%` em morte/drop) e metamorfose Lâmina <-> Garra pagando apenas a diferença.
- **Rebalanceamento da Linha de Evolução da Quimera Espiritual:**
  - Est. 2 (*Maior*): `25k EP`, `3` traços, `75` abates | Est. 3 (*Bestial/Umbral/Arcana*): `150k EP`, `6` traços, `250` abates + skill/traço da vertente | Est. 4 (*Ápice*): `850k EP`, Awakening, `10` traços, `1` fusão, `650` abates | Est. 5 (*Ser Absoluto*): `2.5M EP`, Awakening, **TODOS os `15/15` traços e genomas desbloqueados**, `2` fusões, `1.500` abates.
- **Progressão em 3 Níveis da `Membrana Alada`:**
  - Est. 1: planagem suave -> **Est. 2–3: Voo de Elytra real** (funciona com qualquer armadura ou sem peitoral, com fogos de artifício) -> **Est. 4–5: Voo Livre (`mayfly`)**.
- **Desconto de Slot para Fusões com Genoma Compartilhado:**
  - Cada traço de Genoma participando de **`2+` Fusões ativas** economiza **`-1` Slot de Genoma** (acumulável por traço compartilhado; Estágio 3 atualizado para até `2` fusões simultâneas), com auto-remoção segura de traço excedente ao remover o hub central e exibição dinâmica na `ChimeraGenomeScreen`.

---

## v2.0.2 — Spiritual Chimera (Part 3: Chimera Genome GUI, 10 Genome Traits, 6 Automatic Fusions & HUD) (English — for CurseForge)

### Added

- **Dedicated Chimera Genome GUI (`ChimeraGenomeScreen`, 2 Tabs — opened via `Shift + R`, `/aliran chimera`, or the quick `Genome` button in `AliranProgressScreen`):**
  - **Tab 1 — `Genome & Fusions`:** Manage active **Genome Slots (`1..5` by Stage)** with an out-of-combat swap lock (`10s` default, configurable via `genomeSwapCombatLockSeconds`), inspect absorption progress on all **10 equippable Genome Traits**, and track all **6 Automatic Fusions** (hidden as `???` until at least 1 component trait is unlocked).
  - **Tab 2 — `Mobility & R Active`:** Instant ON/OFF toggles for all **5 Permanent Mobility Traits** (even in combat) and free switching between all **7 `R` Racial Actives** whenever the current `R` active is off cooldown.
- **Full Runtime Implementation of All 10 Genome Traits (+25% Overclock during Chimeric Surge):**
  - **6 Biological Traits:** *Titan Carapace* (Armor, Toughness, Knockback Resistance, physical mitigation), *Venomous Fangs* (toxic/corrosive hits + bonus damage vs afflicted), *Vampiric Hunger* (amplified HP/SHP Siphon & Lethal Harvest), *Arcane Core* (Max Magicule, Chant Speed, reduced magic costs), *Dragonic Might* (Attack Damage, Max Aura, boss bonus), and *Slime Elasticity* (blunt/physical softening + projectile deflection).
  - **4 Dual-Effect Addon Race Echoes:** *Adaptive Echo* (adaptation hit reduction + mitigation), *Magisteel Echo* (Armor/SHP + Forge/Artifice MP & CD reduction), *Umbral Echo* (natural dodge + Shadow/Possession MP & CD reduction), and *Astral Echo* (Magicule & Chant Speed scaling under open skies).
- **Full Runtime Implementation of All 6 Automatic Fusion Synergies (`0 / 1 / 1 / 2 / 3` active cap by Stage):**
  - *Eclipse Resonance* (Umbral + Astral), *Predatory Evolution* (Adaptive + Vampiric), *Living Fortress* (Titan + Magisteel), *Calamity Sovereign* (Dragonic + Arcane), *Abyssal Stalker* (Umbral + Venomous), and *Fluid Nullifier* (Slime + Adaptive).
- **Dynamic HUD & Progress GUI Integration:**
  - Added two dynamic HUD pills to `AliranHudOverlay` (**Chimeric Surge** countdown bar and **`R` Active Cooldown** pill), individually toggleable in `[hud_and_gui]` (`hudShowChimeraSurge`, `hudShowChimeraActiveCd`).
  - Integrated Spiritual Chimera into `AliranProgressScreen` (5-stage race card, live evolution checklist, and quick `Genome` shortcut) and added `/aliran chimera`.
  - Bumped network protocol to `"11"` with authoritative C2S `ChimeraActionPayload` and live client timer sync.

---

## v2.0.2 — Quimera Espiritual (Entrega 3: GUI de Genoma, 10 Traços de Genoma, 6 Fusões Automáticas e HUD) (Português)

### Adicionado

- **GUI Dedicada do Genoma Quimérico (`ChimeraGenomeScreen`, 2 Abas — aberta por `Shift + R`, `/aliran chimera` ou pelo botão `Genoma` na `AliranProgressScreen`):**
  - **Aba 1 — `Genoma & Fusões`:** gerenciamento dos **Slots de Genoma (`1..5` por Estágio)** com trava fora de combate (`10s` padrão, configurável em `genomeSwapCombatLockSeconds`), progresso de absorção dos **10 Traços de Genoma** e painel das **6 Fusões Automáticas** (ocultas como `???` até desbloquear ao menos 1 traço componente).
  - **Aba 2 — `Mobilidade & R`:** botões instantâneos ON/OFF para os **5 Traços de Mobilidade** (mesmo em combate) e troca livre das **7 Habilidades Ativas do `R`** sempre que não estiverem em recarga.
- **Implementação Completa dos 10 Traços de Genoma (+25% em Overclock durante Surto Quimérico):**
  - **6 Traços Biológicos:** *Carapaça Titânica*, *Presas Peçonhentas*, *Fome Vampírica*, *Núcleo Arcano*, *Vigor Dracônico* e *Elasticidade de Slime*.
  - **4 Ecos Duplos das Raças do Addon:** *Eco Adaptativo*, *Eco de Magisteel*, *Eco Umbral* e *Eco Astral* (efeito próprio + sinergia direta com a linha de skills correspondente).
- **Implementação Completa das 6 Fusões Automáticas (`0 / 1 / 1 / 2 / 3` simultâneas por Estágio):**
  - *Ressonância do Eclipse*, *Evolução Predatória*, *Fortaleza Viva*, *Soberano da Calamidade*, *Predador Abissal* e *Anulador Fluido*.
- **HUD Dinâmica & Integração na GUI de Progresso:**
  - Dois novos indicadores dinâmicos no `AliranHudOverlay` (**Surto Quimérico** e **Recarga da Ativa do `R`**), configuráveis em `[hud_and_gui]` (`hudShowChimeraSurge`, `hudShowChimeraActiveCd`).
  - Cartão da Quimera Espiritual (`5` estágios), checklist vivo de evolução e atalho `Genoma` na `AliranProgressScreen`, além do comando `/aliran chimera` e protocolo de rede `"11"` com pacote C2S `ChimeraActionPayload`.

---

## v2.0.1 — Spiritual Chimera (Part 2: Shifting Flesh — Living Blade, Carapace & Claw) (English — for CurseForge)

### Added

- **New Intrinsic Skill — `Shifting Flesh` (`shifting_flesh`, 3 Modes — Tensura `Body Armor` pattern):**
  - Automatically granted to all 7 Spiritual Chimera stages (and retroactively synced onto existing `v2.0.0` Chimera worlds upon login).
  - **Mode 1 — `Living Blade` (`chimeric_blade`):** Manifests/retracts a soulbound bio-organic blade in the main hand (morphs seamlessly from/to Living Excavator Claw). Evolves across **5 Tiers** based on `weaponKills` (*Raw Bone Edge -> Symbiotic Claws -> Voracious Blade -> Abyssal Scythe -> Absolute Armament*), scaling live Attack Damage, Attack Speed, visual foil shimmer, and extra Predatory HP Siphon (`+3%` per tier, configurable).
  - **Mode 2 — `Living Carapace` (`chimeric_carapace_*`, 4-piece Armor):** Manifests anatomical striated-muscle armor (with an open-face crimson crown-helm preserving player skin faces) into empty armor slots without overwriting worn gear (or retracts all worn carapace pieces on reuse). Armor, Armor Toughness, and Knockback Resistance scale dynamically with Chimera Stage + Living Blade Tier.
  - **Mode 3 — `Excavator Claw` (`chimeric_claw`):** Living multi-tool claw combining Pickaxe, Axe, Shovel, and Hoe (including log stripping, path flattening, and Shift+Use tilling), automatically scaling harvest tier (*Stone -> Iron -> Diamond -> Netherite*) and mining speed with Stage + Weapon Tier.
- **Anti-Dupe & Soulbound Protection:** Symbiotic items are unbreakable, owner-bound, vanish cleanly if dropped or on player death, and auto-refresh live `ItemAttributeModifiers` on kills and stage evolutions.
- **Art, Config & Tests:** Bio-organic dark-oxblood & antique-bone `32x32` Tensura-framed `shifting_flesh` & `chimeric_synthesis` icons, `32x32` Living Blade & Living Excavator Claw sprites, 4 `16x16` Living Carapace armor sprites, `64x32` Living Carapace `layer_1`/`layer_2` open-face armor textures, `[chimera_race]` weapon scaling config entries, and expanded JUnit 5 scaling tests.

---

## v2.0.1 — Quimera Espiritual (Entrega 2: Carne Mutável — Lâmina Viva, Carapaça e Garra) (Português)

### Adicionado

- **Nova Skill Intrínseca — `Carne Mutável` (`shifting_flesh`, 3 Modos no padrão `Body Armor`):**
  - Concedida automaticamente a todos os 7 estágios da Quimera Espiritual (incluindo mundos já criados na `v2.0.0` ao fazer login).
  - **Modo 1 — `Lâmina Viva` (`chimeric_blade`):** manifesta/recolhe a lâmina biomórfica vinculada na mão principal (com metamorfose direta entre Lâmina Viva e Garra Escavadora). Evolui em **5 Tiers** conforme os abates (*Osso Bruto -> Garras Simbióticas -> Lâmina Voraz -> Foice Abissal -> Armamento Absoluto*), escalando Dano, Velocidade de Ataque, brilho e Sifão Predatório extra (`+3%` por tier, configurável).
  - **Modo 2 — `Carapaça Viva` (`chimeric_carapace_*`, Armadura de 4 peças):** equipa armadura anatômica de músculo estriado (com coroa-elmo aberta que preserva o rosto da skin) nos slots vazios sem sobrescrever peças existentes (ou recolhe todas as peças da carapaça ao reusar), escalando Armadura, Tenacidade e Resistência a Recuo com Estágio + Tier da Arma.
  - **Modo 3 — `Garra Escavadora` (`chimeric_claw`):** garra multiuso viva (Picareta + Machado + Pá + Enxada, incluindo descascar troncos, aplainar caminhos e `Shift + Usar` para arar), evoluindo nível de mineração (*Pedra -> Ferro -> Diamante -> Netherita*) e velocidade automaticamente.
- **Proteção Anti-Dupe & Vínculo de Alma:** itens simbióticos são inquebráveis, vinculados ao dono, dissipam-se ao serem soltos ou na morte do jogador e atualizam atributos ao vivo a cada abate/evolução.
- **Arte, Config e Testes:** ícones `32x32` orgânicos de sangue-seco e osso envelhecido (padrão bronze do Tensura) para `shifting_flesh` e `chimeric_synthesis`, sprites `32x32` da Lâmina Viva e da Garra Escavadora, 4 sprites `16x16` da Carapaça Viva, texturas de armadura `64x32` com elmo aberto (`layer_1` e `layer_2`), opções de balanceamento em `[chimera_race]` e testes unitários de escalonamento.

---

## v2.0.0-beta.1 — Spiritual Chimera (Part 1: Branching Lineage, Predatory Sustain & Mobility Traits) (English — for CurseForge)

### Added

- **New Starter Race Line — `Spiritual Chimera` (`Difficulty.EXTREME`, 5-Stage Branching Diamond Tree — 7 Races):**
  - **Stage 1 — `Lesser Chimera`:** Zero-to-god start (`8 HP`, `0` Armor, `-25%` base attack damage, `0%` vanilla natural HP regen, `0%` passive Magicule regen, `Alignment.DEFAULT` requiring air & food).
  - **Stage 2 — `Greater Chimera`:** Opens a **3-way branching evolution** directly on Tensura's `EvolutionScreen`:
    - **Stage 3A — `Feral Chimera`:** Melee power, heightened predatory siphon, and Adaptation affinity.
    - **Stage 3B — `Umbral Chimera`:** Speed, natural dodge, and Shadow/Possession affinity.
    - **Stage 3C — `Arcane Chimera`:** Reinforced carapace, high Magicules, chant speed, and Forge/Arcane affinity.
  - **Progressive Alignment (`DEFAULT` -> `CHAOS`):** Stages 1–2 start mortal (`needAir = true`, making Aquatic breathing meaningful) and ascend to `Alignment.CHAOS` at Stage 3+, unlocking both *True Demon Lord* and *True Hero* awakening paths.
  - **Stage 4 — `Apex Chimera`:** Awakened convergence retaining your Stage 3 branch heritage and restoring `50%` passive HP/MP regen.
  - **Stage 5 — `Absolute Being`:** Post-Awakening Divine Chaos pinnacle with `100%` passive regen + peak siphon, Divine flight, and up to 5 Genome Slots / 3 Fusions.
- **Predatory Sustain & Intrinsic Skill — `Chimeric Synthesis` (`chimeric_synthesis`):**
  - **Predatory Siphon & Lethal Harvest:** Recover HP and Magicules by landing hits and slaying enemies instead of relying on passive regen.
  - **Mode 1 (`Devour Essence`):** Execute weakened prey (`<= 25%` HP) for heavy HP/MP recovery and 2x trait progress, or consume raw meat / monster drops / Gateway essences out of combat.
  - **Mode 2 (`Chimeric Surge`):** Area siphon pulse draining nearby enemies and overclocking Chimera traits for 10s.
- **5 Permanent Mobility & Utility Traits (unlocked by absorbing matching creatures):**
  - *Aquatic Fins* (underwater breathing, swift swim, underwater mining, +15% water combat), *Winged Membrane* (air glide in Stages 1–2, true Winged Flight in Stage 3+), *Predator Sinew* (jump, safe fall, step height, speed), *Nocturnal Eyes* (flicker-free Night Vision + darkness attack bonus), and *Thermal Hide* (-35% Fire/Freezing damage).
- **Mutable Racial Ability Foundation (`R` / `Shift + R`):**
  - Pressing Tensura's native Racial Ability key (`R`) fires the selected Chimera active ability (*Predatory Lunge* by default, plus 6 unlockable trait actives ready for the upcoming `v2.0.2` Genome GUI on `Shift + R`).
- **Persistence, Network, Commands & Config:**
  - Persistent `ModAttachments.CHIMERA_DATA` (`copyOnDeath`), `ChimeraDataSyncPayload` (network protocol bumped to `"10"`), `/aliran progress race` Chimera checklist, `/aliran admin unlock_reqs chimera_race`, `/aliran admin chimera <unlock_all_traits|set_kills|select_active>`, and `[chimera_race]` config section.

---

## v2.0.0-beta.1 — Quimera Espiritual (Entrega 1: Árvore Ramificada, Sustentação Predatória e Mobilidade) (Português)

### Adicionado

- **Nova Raça Inicial — `Quimera Espiritual` (`Difficulty.EXTREME`, Árvore Ramificada de 5 Estágios — 7 Raças):**
  - **Estágio 1 — `Quimera Menor`:** início brutal zero-to-god (`8 HP`, `0` Armadura, `-25%` dano base, `0%` regen passiva de HP/Magicule, `Alignment.DEFAULT` exigindo ar e comida).
  - **Estágio 2 — `Quimera Maior`:** abre **3 vertentes na tela de evolução do Tensura**: `Quimera Bestial` (3A), `Quimera Umbral` (3B) e `Quimera Arcana` (3C), ascendendo para `Alignment.CHAOS` (liberando tanto *True Demon Lord* quanto *True Hero*).
  - **Estágio 4 — `Quimera Ápice`:** convergência despertada mantendo o bônus herdado da vertente 3 e restaurando `50%` da regen passiva.
  - **Estágio 5 — `Ser Absoluto`:** ápice Divino do Caos pós-Despertar com `100%` regen passiva + sifão máximo, voo Divino e capacidade máxima de Genoma/Fusões.
- **Sustentação Predatória e Skill Intrínseca — `Síntese Quimérica`:**
  - Recuperação ativa de HP e Magicule via **Sifão Predatório** (golpes), **Colheita Letal** (abates), **Devorar Essência** (execução em alvos `<= 25%` HP ou consumo de carne/drops/essências fora de combate) e **Surto Quimérico** (dreno em área + overclock de 10s).
- **5 Traços Permanentes de Mobilidade/Utilidade:** *Barbatanas Aquáticas* (respiração subaquática, nado rápido, mineração e combate na água), *Membrana Alada* (planagem nos Estágios 1–2, voo real no Estágio 3+), *Tendões de Predador*, *Olhos Noturnos* e *Couro Térmico*.
- **Base da Keybind Racial (`R` / `Shift + R`):** tecla `R` dispara a habilidade ativa selecionada (*Investida Predatória* padrão + 6 ativas desbloqueáveis); `Shift + R` sincroniza o status da Quimera (GUI completa chega na `v2.0.2`).
- **Persistência, Comandos e Config:** `ChimeraData` persistente (`copyOnDeath`), sync S2C (protocolo `"10"`), `/aliran progress race`, `/aliran admin chimera ...` e seção `[chimera_race]` em `AliAddonConfig`.

---

## v1.10.3 — Performance, Dead-Code Cleanup & Bugfix Pass (English — for CurseForge)

### Performance & Efficiency

- **Hot-Path Server TPS Optimizations:**
  - **Adaptation Effect Filtering:** `ResistanceAdaptationHelper` now skips beneficial `MobEffect`s immediately and uses a lazy `Map<Holder<MobEffect>, List<ResistSkill>>` cache instead of running 22+ reflective calls per effect refresh (eliminating 440+ reflective invocations/sec during *Shadow Walk*).
  - **Single-Pass Relic Queries:** Refactored `RelicEffectHandler` to evaluate all 9 relics via a single `CuriosCompat.scanEquippedRelicMask(...)` bitmask scan per hit, XP orb, or skill cast (replacing up to 11–12 Curios scans per call), cached the optional Apothic `experience_gained` attribute lookup, and reduced inventory advancement scans to a single pass every 40 ticks only while relic advancements remain locked.
  - **Artifice & Adaptation Scans:** `ArtificeEvolutionHelper` now caches the eligible enchantment pool and only polls mastery while the Researcher Enchanting Menu is open and mastery is `< 100%`; `AdaptationTriggerHandler` reuses cached `ResistSkill` instances and early-skips already-completed triggers; `PossessionEvolutionHelper` caches configured skill lists; `CelestialSealSkill` uses a single enclosing AABB query + ray clip instead of up to 69 world entity queries per cast.
  - **Shadow & Race Tick Throttling:** `ShadowEvolutionHelper.healStoredShadowArmy` inspects read-only NBT before copying full entity tags (zero deep copies for healthy subordinates); `ShadowbornRaceHandler` throttles attribute syncs to every 10 ticks (with instant sync on *Umbral Domain* activation); `ConstructRaceHandler` skips `RaceAPI` lookups on dry land between sync ticks; `Shadow Step`, `Night Vision`, `Spearhead`, and `Inspiration` only re-apply when missing or low duration.
  - **Gateway & HUD Network Efficiency:** `GatewayAdvancementLockHandler` fast-paths pearl checks directly through `GatewaysTypedBridge` (zero registry lookup on non-pearls), filters `AdvancementEarnEvent` strictly to tracked Tensura lock advancements (eliminating recipe-unlock packet bursts), and skips registering optional Gateway listeners when Gateways to Eternity is absent; `HudStatusSyncHandler` compares exact state snapshots + timer endpoint drift instead of sending 2 packets/sec while timers count down smoothly on the client.
- **Client FPS & Rendering Optimizations:**
  - **Progress GUI & HUD Caching:** `AliranProgressScreen` now caches static icons, relic `ItemStack`s, and dynamic view-model snapshots refreshed every 10 ticks (eliminating 369 inventory slot scans/frame and O(N²) string clipping); `AliranHudOverlay` performs zero allocations when idle and caches rendered pills until HUD state changes; `RacialOrnamentAnimatable` precomputes GeckoLib model/animation `ResourceLocation`s once.
  - **Wiki Compat Fast-Path:** `TensuraSkillWikiCompat` caches reflective handles, checks `FoxSkillEvolutionData.revision()` + marker route presence in O(1), re-injects right after `FoxWikiScreen.init()` resets evolution data (`ScreenEvent.Init.Post`), and isolates description vs. skill-tree injection errors.

### Fixed

- **Deferred Awakening Auto-Evolution:** Deferred `Adaptive Resistance` awakening evolution by 1 tick (matching all other skill lines) so `RaceHelper.awakening` finishes applying the post-awakening EP multiplier and checks event cancellation first.
- **3D Ornament Animations & Multiplayer Cleanup:** Fixed `ConstructCoreRenderLayer` and `AstralHaloRenderLayer` spinning backward during pulse decay and fixed multiplayer GeckoLib clock thrashing by using a monotonic level clock; added `EntityLeaveLevelEvent` cleanup for 3D ornament caches and removed the 60-second eviction that hid ornaments on idle nearby players.
- **Skill & Race Correctness Fixes:**
  - `LordOfCommandSkill.onToggleOn` now always re-applies `CHANT_SPEED` cleanly after death/respawn.
  - `LordOfPossessionSkill` Direct Possession now verifies `POSSESSION_EVENT` before leaving the player's body so a cancelled event never strands the player in Spiritual Form.
  - `ShadowbornRaceHandler` shadow-smoke footsteps now use `ServerPlayer.getKnownMovement()` (fixing invisible walking footsteps).
  - `AbstractAdapterRace` no longer forces manually toggled-off Adaptation skills back ON at login, and Adapter advancements now grant even when `adapterEnforcePureRestriction` is disabled.
  - `/aliran progress race` and the Progress GUI race detail card now check `EnergyHelper.getBaseMaxEP(...)` matching Tensura's actual race evolution requirements; fixed `showArtificeProgress` label when `Researcher` satisfies the alternate config path; fixed `tryManualEvolveToUltimate` displaying actual *Adaptive Pulse* mastery; added Creative MP bypass to `ResistanceAdaptationHelper`; `ArtificeEvolutionHelper` now consumes MP only after `addEnchantments` succeeds.
  - Holding a locked Gate Pearl no longer blocks opening interactive blocks (chests, furnaces, crafting tables).
  - `CuriosTypedBridge.unequipConflictingIntermediates` now scans all Curios slots instead of only `"belt"`/`"bracelet"`.
  - **Race Metadata, Overhead Astral Halo & Fused Astral-Adaptation Wheel:** Set the entire *Adapter* lineage to `Difficulty.EXTREME`; updated both *Adapter* and *Shadowborn* lineages to `Alignment.MAJIN`; increased passive *Night Vision* (*Shadowborn* & *Shadow Veil*) to `20s` refreshed at `12s` so it never drops to Minecraft's `10s` blink threshold; shortened all 16 custom race descriptions (`en_us` & `pt_br`) to read cleanly inside Tensura's Reincarnation screen; repositioned the *Astral Kin* 3D Constellation Halo horizontally above the head, anchored overhead ornaments to full head rotation, and added a dedicated fused 3D **Astral-Adaptation Wheel** (`astral_adapter_wheel.geo.json`) with orbiting celestial light beams when an *Astral Kin* also has *Adaptive Resistance* / *Lord of Adaptation*.
  - **PvP Player Possession & Curios Relic Visuals:** Added a configurable check (`requireTargetPlayerPossessionSkill`, default `true`) verifying whether a target player owns any Possession skill/magic (*Possession*, *Possession Magic*, *Usurping Possession*, or *Lord of Possession*) before allowing PvP possession under Tensura's 2-of-3 HP/SHP/EP + Spiritual Resistance rules (fixing the strict `<` Usurper's Seal bug and adding clear failure feedback); enlarged all 9 Curios 3D relic models so they sit cleanly outside Minecraft's 2nd player skin layers (`hat`, `jacket`, `sleeves`).

### Removed / Refactored

- Removed ~500 lines of dead non-Curios relic rendering & network sync code (`RelicsRenderLayer`, `RelicVisualSyncPayload`, `RelicVisualClientState` cache, and unreachable `!isCuriosLoaded()` listeners) now that Curios is a required dependency; moved shared relic bitmasks into `RelicBitmasks` and bumped network payload protocol to `"9"`.
- Hardened `CloneEntity` reflection in `PossessionEvolutionHelper` (thread-safe volatile initialization + explicit warning logs instead of silent `Throwable` catches) and removed dead reflection/NBT fallbacks in `GatewayAdvancementLockHandler`.
- Extracted shared `AttributeModifierHelper` (removing 4 duplicate `syncModifier` / `isUnderDirectSunlight` copies) and cleaned up `PENDING_CHECKS` sets on `PlayerLoggedOutEvent`.

---

## v1.10.3 — Otimização, Limpeza de Código Morto e Correções (Português)

### Performance e Eficiência

- **Otimizações de TPS no Servidor:**
  - **Filtro de Efeitos da Adaptação:** `ResistanceAdaptationHelper` agora ignora efeitos benéficos imediatamente e usa um cache `Map<Holder<MobEffect>, List<ResistSkill>>` (eliminando 440+ chamadas de reflection/s durante *Shadow Walk*).
  - **Scan Único de Relíquias:** `RelicEffectHandler` agora usa 1 único scan de bitmask do Curios por hit, orb de XP ou cast (em vez de até 11–12 scans), cacheia o atributo opcional do Apothic e reduz a verificação de conquistas de inventário para 1 passe a cada 40 ticks somente enquanto faltar alguma conquista.
  - **Artifice, Gatilhos e Raios:** `ArtificeEvolutionHelper` cacheia o pool de encantamentos e só consulta maestria enquanto o menu de encantamento estiver aberto e abaixo de 100%; `AdaptationTriggerHandler` reutiliza instâncias cacheadas e pula gatilhos já concluídos; `PossessionEvolutionHelper` cacheia skills configuradas; `CelestialSealSkill` faz 1 única consulta AABB + ray-clip por cast em vez de até 69 consultas no mundo.
  - **Sombras e Raças:** `healStoredShadowArmy` lê NBT somente-leitura antes de copiar subordinados já com HP/SHP cheios; `ShadowbornRaceHandler` sincroniza modificadores a cada 10 ticks (com sync imediato ao ativar *Umbral Domain*); `ConstructRaceHandler` evita consultar `RaceAPI` em terra firme; efeitos de duração (`Shadow Step`, `Night Vision`, `Spearhead`, `Inspiration`) só reaplicam quando ausentes ou perto de expirar.
  - **Gateways e Rede:** `GatewayAdvancementLockHandler` evita lookup de registro em cliques/tooltips comuns, filtra `AdvancementEarnEvent` apenas para conquistas rastreadas (eliminando rajadas de pacotes em receitas) e não registra listeners opcionais sem Gateways instalado; `HudStatusSyncHandler` usa snapshot exato em vez de enviar 2 pacotes/s durante contagem regressiva.
- **Otimizações de FPS no Cliente:**
  - `AliranProgressScreen` cacheia ícones, `ItemStack`s e snapshots a cada 10 ticks (eliminando 369 checagens de inventário por frame e recorte O(N²)); `AliranHudOverlay` faz zero alocações quando ocioso; `RacialOrnamentAnimatable` pré-calcula os `ResourceLocation`s uma vez; `TensuraSkillWikiCompat` cacheia reflection e valida revisão em O(1).

### Corrigido

- Evolução automática de *Adaptive Resistance* no Despertar adiada em 1 tick para respeitar o multiplicador de EP do despertar e cancelamentos de evento.
- Corrigida rotação reversa nos pulsos 3D do *Construct Core* / *Astral Halo* e conflito de relógio GeckoLib no multiplayer; adicionada limpeza em `EntityLeaveLevelEvent` sem expulsar jogadores visíveis após 60s.
- `LordOfCommandSkill` agora reaplica `CHANT_SPEED` corretamente após morte/respawn; *Direct Possession* só sai do corpo após validar `POSSESSION_EVENT`; partículas de passos do Shadowborn corrigidas com `getKnownMovement()`; login do Adapter não religa mais skills desligadas manualmente e concede conquistas mesmo sem `adapterEnforcePureRestriction`; `/aliran progress race` e a GUI agora usam `EnergyHelper.getBaseMaxEP` (igual à evolução real do Tensura); segurar pérola bloqueada não impede mais abrir baús/mesas; `unequipConflictingIntermediates` agora cobre todos os slots do Curios.
- **Polimento de Raças, Visão Noturna e Halo Astral Fundido:** Toda a linha *Adaptador* agora usa dificuldade `EXTREME`; as linhagens *Adaptador* e *Nascido das Sombras* agora têm alinhamento `MAJIN`; a *Visão Noturna* passiva (*Nascido das Sombras* e *Véu Sombrio*) foi ajustada para `20s` recarregando em `12s` para não piscar nos `10s`; todas as 16 descrições de raças (`en_us` e `pt_br`) foram encurtadas para melhor leitura na tela de Reencarnação; o Halo 3D do *Astral Kin* foi reposicionado horizontalmente acima da cabeça, os ornamentos de cabeça agora acompanham toda a rotação da cabeça e foi criada uma **Roleta Astral com feixes celestiais em órbita** (`astral_adapter_wheel.geo.json`) quando um *Astral Kin* também possui *Resistência Adaptativa* / *Senhor da Adaptação*.
- **Possessão em Jogadores e Visuais das Relíquias:** Adicionada verificação configurável (`requireTargetPlayerPossessionSkill`, padrão `true`) que checa se o jogador alvo possui alguma skill/magia de Possessão (*Possession*, *Possession Magic*, *Usurping Possession* ou *Lord of Possession*) e aplica as regras de PvP do Tensura (2 de 3 condições de HP/SHP/EP + Resistência/Nulificação Espiritual, corrigindo o bug do `<` estrito com o Selo do Usurpador e exibindo feedback claro); todos os 9 modelos 3D das relíquias no Curios foram ampliados para ficar acima da segunda camada da skin (`hat`, `jacket`, `sleeves`).

### Removido e Refatorado

- Removidas ~500 linhas de código morto de renderização/rede sem Curios (`RelicsRenderLayer`, `RelicVisualSyncPayload`, cache `RelicVisualClientState` e listeners `!isCuriosLoaded()`); bitmasks movidos para `RelicBitmasks` e protocolo de rede atualizado para `"9"`.
- Corrigida a inicialização concorrente e o tratamento de erros da reflection de `CloneEntity` em `PossessionEvolutionHelper` e removidos fallbacks mortos em `GatewayAdvancementLockHandler`; extraído `AttributeModifierHelper` compartilhado e adicionada limpeza de `PENDING_CHECKS` no logout.

---

## v1.10.2 — Reincarnation Race Menu Visibility & Full Race Info Fix (English — for CurseForge)

### Fixed

- **Custom Starter Races & Skill Persisted in Tensura's Reincarnation Menu:**
  - Fixed `ReincarnationRaceInjector` only mutating `ReincarnationConfig` in memory without calling `config.save()`. Because `ManasCoreConfig` reloads `config/tensura/reincarnation_config.toml` from disk on every `PlayerJoin` before syncing configs to clients (`SyncConfigToClientPayload`), all 4 custom starter races (*The Adapter*, *Magisteel Automaton*, *Shadowkin*, *Astral Kin*) and *Adaptive Resistance* (`startingSkills`) were being wiped out as soon as a player joined a world.
  - Also added all 4 custom starter races to Tensura's random reincarnation race pools (`randomRaces`, `reincarnationRandomRaces`, `reincarnationRandomRacesMastered`) so the Random Race option can roll them too.
- **Full Info Box & Scale Preview in Tensura's `ReincarnationScreen`:**
  - Migrated all 4 custom race lines from `TensuraRace` to `DefaultRace` (with a lightweight `StaticRaceDisplayConfig` adapter) so Tensura's Reincarnation screen renders Difficulty, Min/Max Aura & Magicule, Intrinsic Skills, full Race Descriptions, and accurate model preview scaling instead of leaving the info panel blank.

---

## v1.10.2 — Correção das Raças no Menu de Reencarnação do Tensura (Português)

### Corrigido

- **Raças Iniciais e Skill Persistidas no Menu de Reencarnação do Tensura:**
  - Corrigido o `ReincarnationRaceInjector`, que antes alterava `ReincarnationConfig` apenas em memória sem chamar `config.save()`. Como o `ManasCoreConfig` recarrega `config/tensura/reincarnation_config.toml` do disco a cada entrada no mundo (`PlayerJoin`) antes de sincronizar as configs para os clientes (`SyncConfigToClientPayload`), as 4 raças iniciais (*The Adapter*, *Magisteel Automaton*, *Shadowkin*, *Astral Kin*) e *Adaptive Resistance* (`startingSkills`) eram apagadas no instante em que o jogador entrava no mundo.
  - As 4 raças iniciais também foram incluídas nas listas de raça aleatória (`randomRaces`, `reincarnationRandomRaces`, `reincarnationRandomRacesMastered`) para poderem cair na opção Aleatória do menu.
- **Painel de Informações Completo e Escala na `ReincarnationScreen`:**
  - Migradas as 4 linhas de raças de `TensuraRace` para `DefaultRace` (com adaptador leve `StaticRaceDisplayConfig`), garantindo que a tela de Reencarnação do Tensura exiba Dificuldade, Aura/Magícula Mín-Máx, Skills Intrínsecas, Descrição completa da raça e a escala correta na prévia do personagem em vez de deixar o painel em branco.

---

## v1.10.1 — Clickable GUI Requirement Checklists, Sequential Wiki Skill Trees & Polish (English — for CurseForge)

### Added

- **Interactive Clickable Requirement Checklists in `AliranProgressScreen`:**
  - All 5 Skill Line rows (*Adaptation*, *Possession*, *Command*, *Space & Shadow*, *Forge & Creation*) and the Race Card (for custom starter races) on Tab 1 are now clickable!
  - Clicking opens an in-window detail panel with a live green/red (`✔` / `✘`) checklist matching `/aliran progress` (mastery, EP, Awakening / Seed-Egg, Resistances/Nullifications, absorbed skills, survival triggers, and configured prerequisite skills), a live completion progress bar, mouse-wheel scrolling, and a `← Back` button (or `ESC` to return).

### Fixed & Improved

- **Progress GUI Rendering Layer Order:** Fixed MC 1.21.1 menu blur rendering over `AliranProgressScreen` by calling `super.render(...)` before drawing the window.
- **GeckoLib 3D Adapter Wheel Rotation:** Fixed `main_wheel` accumulating rotation every frame instead of setting the absolute spin angle (`setRotY`), restoring stationary Stage 1 click-steps (`+45°`) and gentle Stage 2–4 idle drift.
- **Complete Sequential Skill Trees in `Tensura Skill Wiki`:** Added `Researcher -> Godly Craftsman` to complete the 3-step Forge tree (`Researcher -> Godly Craftsman -> Lord of Artifice`), enabled outgoing Skill Tree buttons on prerequisite skills (*Black Flame*, *Spatial Domination*, *Body Double*), and ensured Skill Tree routes persist across language changes and resource reloads.

---

## v1.10.1 — Checklist Clicável de Requisitos na GUI, Skill Trees Sequenciais no Wiki e Polimento (Português)

### Adicionado

- **Checklist Interativo de Requisitos na `AliranProgressScreen`:**
  - Todas as 5 linhas de skills (*Adaptação*, *Possessão*, *Comando*, *Espaço e Sombras*, *Forja e Criação*) e o card da Raça (para raças iniciais do addon) na Aba 1 agora são clicáveis!
  - Clicar abre um painel interno com checklist ao vivo (`✔` verde / `✘` vermelho) igual ao `/aliran progress` (maestria, EP, Despertar / Seed-Egg, Resistências/Nulificações, skills absorvidas, gatilhos de sobrevivência e skills configuradas), barra de progresso, rolagem pelo scroll e botão `← Voltar` (ou `ESC` para voltar).

### Corrigido e Melhorado

- **Ordem do Desfoque na GUI de Progresso:** Corrigido o desfoque de menu do Minecraft 1.21.1 que renderizava por cima da `AliranProgressScreen`.
- **Rotação da Roleta 3D (GeckoLib):** Corrigido o acúmulo por frame no osso `main_wheel`, restaurando o giro exato de `+45°` ao adaptar no Estágio 1 e o giro suave nos Estágios 2–4.
- **Skill Trees Sequenciais Completas no `Tensura Skill Wiki`:** Conectada a cadeia completa de 3 passos da Forja (`Researcher -> Godly Craftsman -> Lord of Artifice`), liberadas as saídas de árvore nas skills pré-requisito (*Black Flame*, *Spatial Domination*, *Body Double*) e garantida persistência após troca de idioma ou recarga de recursos.

---

## v1.10.0 — Tensura-Style Visual Overhaul, 2-Tab Progress GUI & Dynamic HUD (English — for CurseForge)

### Changed — Tensura-Native Visual Overhaul

- **12 Redesigned Square Skill Icons (`32x32`):**
  - Rebuilt all 4 Intrinsic, 3 Unique, and 5 Ultimate skill icons on Tensura: Reincarnated's exact `32x32` chamfered square frame geometry so they fit natively inside Tensura's square skill slots:
    - **Intrinsic (4):** Warm bronze frame (`#9C6031`) matching Tensura's native Intrinsics (*Adaptive Pulse*, *Core Overload*, *Umbral Domain*, *Celestial Seal*).
    - **Unique (3):** Teal-jade frame (`#11727A`) matching Tensura's native Uniques (*Adaptive Resistance*, *Usurping Possession*, *Shadow Sovereign*).
    - **Ultimate (5):** Distinct crimson-gold frame (`#B8860B`) with ruby corner studs (*Lord of Adaptation*, *Lord of Possession*, *Lord of Command*, *Lord of Shadows*, *Lord of Artifice*).
- **16 Redesigned Item Sprites (`16x16`) + Animated High-Tier Relics:**
  - Redrew all 9 Relics and 7 Gateway materials using soft colored outlines and Tensura-aligned metallic/crystalline shading.
  - Added smooth 4-frame `.png.mcmeta` shimmer animations for *Eclipse Reliquary*, *Sovereign Forge Reliquary*, and *Crown of Gateways*.
- **Refined 3D Entity Textures & Native API Renderers (Curios `ICurioRenderer` + GeckoLib 4.7.5):**
  - Migrated all 9 Relic 3D visualizers to Curios's official `ICurioRenderer` (`CuriosRelicRenderers` + typed `CuriosTypedBridge`, zero reflection), letting Curios handle multiplayer visual sync, the per-slot hide toggle, and `Accessories / CCLayer` rendering natively.
  - Migrated the 3 floating racial 3D ornaments (*Adapter Wheel*, *Construct Core*, and *Astral Constellation Halo*) to Blockbench-compatible **GeckoLib 4.7.5** `.geo.json` + `.animation.json` models rendered via `RacialOrnamentGeoRenderer` (already required by Tensura, zero extra dependency).
  - Updated `adaptation_wheel.png` and `relics_3d.png` with brushed metallic bevels, obsidian-indigo cloth folds, faceted crystal highlights, and amethyst-gold trim.
- **Typed `Gateways to Eternity` Bridge & Optional JEI/EMI Info Pages:**
  - Replaced reflective Gateways inspection with a typed optional bridge (`GatewaysTypedBridge` using `GateEvent.Completed`, `GatewayRegistry.INSTANCE.getKey`, and `GatePearlItem.getGate`).
  - Added optional `@JeiPlugin` (`AliJeiPlugin`, also auto-loaded by EMI) providing in-game Info Pages for all 7 Gateway materials (drop sources), all 9 Relics (tier exclusivity, bonuses, drawbacks), and all 19 Gateway Pearls (required advancements & prerequisite Gateways).

### Added — Tensura-Style Progress GUI & Dynamic Real-Time HUD

- **Custom 2-Tab Progress GUI (`AliranProgressScreen`):**
  - Styled directly after Tensura's gunmetal & abyssal-navy windows (`textures/gui/progress_gui.png`) with emerald progress bars:
    - **Tab 1 — Race & Skills:** Shows current race/stage, EP, Resistance/Nullification counts, next evolution EP bar, and all 5 skill lines with their new square icons, mastery bars, and requirement tooltips.
    - **Tab 2 — Gateways & Relics:** Displays completion progress (`X/16` or `X/19`), scrollable Gateway list (`✔` completed / `○` unlocked / `✘` locked with live requirement tooltips), and a `3x3` Relic showcase rendering live animated sprites.
  - **3 Ways to Open:** Configurable keybind (default `K`), non-Mixin quick-access button injected into Tensura's `MainScreen` (`ScreenEvent.Init.Post`), or `/aliran gui` (`/aliran gui gateways` / `/aliran gui relics`).
- **Compact Dynamic HUD Overlay (`AliranHudOverlay`):**
  - Positioned above the hotbar by default (configurable to `ABOVE_HOTBAR`, `TOP_LEFT`, or `TOP_RIGHT`) and draws zero clutter when idle.
  - Displays active pills for **Umbral Domain** (stage + countdown), **Shadow Ambush** strike window, **Racial Environmental State** (*Direct Sunlight* / *Starlight* / *Underground*), and **Adaptation Progress** (latest Resistance/Nullification adapting + hits bar), synchronized via lightweight change-only `HudStatusSyncPayload`.
  - Full `[hud_and_gui]` config section and EN-US / PT-BR localization.

---

## v1.10.0 — Repaginação Visual Estilo Tensura, GUI de Progresso e HUD Dinâmica (Português)

### Alterado — Repaginação Visual Nativa ao Tensura

- **12 Ícones Quadrados de Skills (`32x32`):**
  - Todos os 12 ícones foram redesenhados com a moldura quadrada chanfrada exata do Tensura (`32x32`), encaixando nativamente nos slots quadrados de skills:
    - **Intrínsecas (4):** borda bronze `#9C6031` (*Pulso Adaptativo*, *Sobrecarga do Núcleo*, *Domínio da Penumbra*, *Selo Celestial*).
    - **Unique (3):** borda teal `#11727A` (*Resistência Adaptativa*, *Possessão Usurpadora*, *Soberano das Sombras*).
    - **Ultimate (5):** borda dourado-carmesim `#B8860B` com cantos rubi (*Senhor da Adaptação*, *Senhor da Possessão*, *Senhor do Comando*, *Senhor das Sombras*, *Senhor do Artífice*).
- **16 Sprites de Itens (`16x16`) + Animação `.mcmeta`:**
  - Todas as 9 Relíquias e 7 materiais redesenhados com contornos coloridos suaves e sombreamento metálico/cristalino alinhado ao Tensura.
  - Adicionado brilho animado `.png.mcmeta` (4 frames) no *Relicário do Eclipse*, *Relicário da Forja Soberana* e na *Coroa dos Portais*.
- **Renderizadores Nativos (`ICurioRenderer` + GeckoLib 4.7.5) e Texturas 3D Refinadas:**
  - Os 9 visuais 3D de Relíquias agora usam o `ICurioRenderer` oficial do Curios (`CuriosRelicRenderers` + `CuriosTypedBridge` tipado sem reflexão), delegando sync multiplayer, botão de visibilidade e compatibilidade com `Accessories / CCLayer` diretamente à API.
  - Os 3 ornamentos raciais 3D (*Roleta Adaptativa*, *Núcleo do Construto* e *Auréola Astral*) foram migrados para modelos `.geo.json` + `.animation.json` do **GeckoLib 4.7.5** (editáveis no Blockbench, já exigido pelo Tensura).
  - Atualizadas `adaptation_wheel.png` e `relics_3d.png` com acabamento metálico escovado, tecido índigo-obsidiana e gemas facetadas.
- **Ponte Tipada para `Gateways to Eternity` e Plugin Opcional de JEI / EMI:**
  - Substituímos a reflexão de Gateways pela ponte tipada opcional (`GatewaysTypedBridge` com `GateEvent.Completed`, `GatewayRegistry.INSTANCE.getKey` e `GatePearlItem.getGate`).
  - Adicionado `@JeiPlugin` opcional (`AliJeiPlugin`, carregado também pelo EMI) com páginas de informação para todos os 7 materiais de Gateway (fontes de drop), 9 Relíquias (regras de tier, bônus e drawbacks) e 19 Pérolas de Gateway (conquistas e pré-requisitos).

### Adicionado — GUI de Progresso (2 Abas) e Overlay/HUD Dinâmico

- **Nova GUI de Progresso (`AliranProgressScreen`):**
  - Janela própria no estilo grafite e azul-abissal do Tensura (`textures/gui/progress_gui.png`) com barras verde-esmeralda:
    - **Aba 1 — Raça & Skills:** raça/estágio atual, EP, contagem de Resistências/Nulificações, barra da próxima evolução e as 5 linhas de skills com os novos ícones quadrados, maestria e tooltips de requisitos.
    - **Aba 2 — Gateways & Relíquias:** contador `X/16` (ou `X/19`), lista rolável de Gateways (`✔` concluído / `○` liberado / `✘` travado com tooltips dos requisitos faltantes) e vitrine `3x3` das Relíquias com sprites animados ao vivo.
  - **3 Formas de Abrir:** tecla configurável (padrão `K`), botão rápido sem Mixin injetado no menu principal do Tensura (`ScreenEvent`) ou `/aliran gui`.
- **Overlay / HUD Dinâmico (`AliranHudOverlay`):**
  - Compacto acima da hotbar por padrão (configurável em `ABOVE_HOTBAR`, `TOP_LEFT` ou `TOP_RIGHT`), invisível quando nada está ativo.
  - Exibe pílulas em tempo real para **Domínio da Penumbra**, janela de **Emboscada das Sombras**, **Estado Ambiental Racial** (*Sol Direto* / *Luz Estelar* / *Subsolo*) e **Progresso de Adaptação** (última resistência em progresso + hits/barra), com configuração completa em `[hud_and_gui]` e tradução EN-US / PT-BR.

---

## v1.9.4 — Modpack Compatibility & API Hardening (English — for CurseForge)

### Changed — Native API Alignment & Performance

- **Shadowborn Dodge Migrated to Native Tensura Attributes:**
  - Replaced manual `LivingIncomingDamageEvent` RNG dodge cancellation with transient `TensuraAttributes.AUTO_MELEE_DODGE_CHANCE` and `AUTO_PROJECTILE_DODGE_CHANCE` modifiers (0–100 scale, capped at 65%, halved under direct sunlight at Stages 1–3, boosted inside *Umbral Domain*).
  - Eliminates double-rolling with *Shadow Sovereign* / *Lord of Shadows* and *Apothic Attributes*, surfaces dodge values in Tensura stat screens, and properly respects bosses/skills with `DODGE_NEGATE_CHANCE` (e.g., *Commander*, *Lord of Command*, Hinata).
- **Single-Pass Curios & Accessories/CCLayer Relic Scan:**
  - Reworked `CuriosCompat` to scan all Curios slots in a single pass (`scanRelics`) returning both equipped and visibility bitmasks at once (up to 9x fewer reflective inventory lookups per sync tick, preventing TPS drops on Curios/Accessories bridges), with bounds-safe `getRenders()` checks.
- **First-Person Camera Guards & Client Cache Cleanup:**
  - Added `ClientRenderCompat.isLocalFirstPersonBodyView(...)` to hide head/neck/back 3D layers (*Crown of Gateways*, *Umbral Cloak*, *Adaptation Wheel*, *Construct Core*, *Astral Halo*) during live first-person gameplay so **First-Person Model** / **Real Camera** never clip, while keeping arm/hand/waist relics and inventory paperdoll previews intact.
  - Cleared `RelicVisualClientState` and `AdapterWheelClientState` on `ClientPlayerNetworkEvent.LoggingOut`.

### Added — Optional Modpack Integrations & Config Toggles

- **Native Gateways to Eternity `GateEvent.Completed` Hook:**
  - `GatewayCompletionTracker` now binds `dev.shadowsoffire.gateways.event.GateEvent$Completed` via reflection when `gateways` is loaded (zero hard dependency), guaranteeing completion credit even when modpack mob-capture or despawn tools end a final wave, while keeping the finale-tag death listener as an idempotent fallback.
- **Optional Apothic Attributes XP Integration:**
  - When `apothic_attributes` is loaded, Relic XP bonuses (*Forge Gauntlets*, *Sovereign Forge Reliquary*, *Crown of Gateways*) are applied natively via `apothic_attributes:experience_gained` instead of stacking multiplicatively in `PlayerXpEvent.XpChange`.
- **Modpack Author & Survival Mod Toggles (`ali_addon-common.toml`):**
  - `[general].injectCustomRacesIntoReincarnation` (default `true`): Master toggle backed by a centralized `ReincarnationRaceInjector` so pack makers can manage `reincarnation.toml` manually if desired.
  - `[construct_race].constructAllowFoodBuffs` (default `false`): Lets Construct players keep hunger immunity without zeroing saturation or blocking buff foods from **Farmer's Delight**, **Diet**, or **Spice of Life**; default *Core Maintenance* clamp is now also throttled to 10-tick intervals to reduce **AppleSkin** HUD churn.
  - `[shadowborn_race].shadowbornNightVisionEnabled` (default `true`): Allows disabling passive Night Vision for shader/gamma setups.
  - `[gateways].gatewayScalingUseBaseOperation` (default `false`): Switches Gateway HP/ATK/EP multipliers from `ADD_MULTIPLIED_TOTAL` to `ADD_MULTIPLIED_BASE` to prevent exponential boss scaling alongside **Champions**, **L2Hostility**, or **Auto Leveling**.

---

## v1.9.4 — Compatibilidade com Modpacks Grandes e Hardening de APIs (Português)

### Alterado — Alinhamento com APIs Nativas e Otimização

- **Esquiva do Nascido das Sombras Migrada para Atributos Nativos do Tensura:**
  - Substituímos o cancelamento manual por RNG em `LivingIncomingDamageEvent` pelos atributos nativos `TensuraAttributes.AUTO_MELEE_DODGE_CHANCE` e `AUTO_PROJECTILE_DODGE_CHANCE` (escala 0–100, teto de 65%, metade sob sol direto nos Estágios 1–3, bônus no *Domínio da Penumbra*).
  - Elimina *double-roll* com *Soberano/Senhor das Sombras* e *Apothic Attributes*, exibe a esquiva nos status do Tensura e passa a respeitar `DODGE_NEGATE_CHANCE` de bosses e skills (*Commander*, *Lord of Command*, Hinata).
- **Varredura Única de Relíquias no `CuriosCompat` (Curios + Accessories/CCLayer):**
  - O `CuriosCompat` agora faz uma única leitura de inventário (`scanRelics`) retornando simultaneamente os bitmasks de equipadas e visíveis (até 9x menos chamadas reflexivas por ciclo, evitando queda de TPS em bridges de *Accessories/Curios*), com checagem segura de limites em `getRenders()`.
- **Proteção de Câmera em 1ª Pessoa e Limpeza de Caches:**
  - Adicionado `ClientRenderCompat.isLocalFirstPersonBodyView(...)` para ocultar ornamentos de cabeça/pescoço/costas (*Coroa dos Portais*, *Capa Umbral*, *Roleta Adaptativa*, *Núcleo do Construto* e *Auréola Astral*) em 1ª pessoa ao vivo com mods como **First-Person Model** e **Real Camera**, preservando braços/mãos/cintura e a prévia completa no inventário.
  - Adicionada limpeza de `RelicVisualClientState` e `AdapterWheelClientState` no logout do cliente.

### Adicionado — Integrações Opcionais e Toggles para Modpacks

- **Hook Nativo `GateEvent.Completed` do Gateways to Eternity:**
  - `GatewayCompletionTracker` agora escuta `dev.shadowsoffire.gateways.event.GateEvent$Completed` via reflexão quando `gateways` está instalado (sem dependência obrigatória), garantindo o registro de conclusão mesmo com mods que capturam/despawnam mobs no final da wave, mantendo o fallback por tag de morte idempotente.
- **Integração Opcional de XP com Apothic Attributes:**
  - Quando `apothic_attributes` está instalado, o bônus de XP das Relíquias é aplicado nativamente no atributo `apothic_attributes:experience_gained`, evitando empilhamento multiplicativo indesejado com `PlayerXpEvent.XpChange`.
- **Novos Toggles para Criadores de Modpack (`ali_addon-common.toml`):**
  - `[general].injectCustomRacesIntoReincarnation` (`true`): Toggle mestre centralizado via `ReincarnationRaceInjector` para quem gerencia `reincarnation.toml` manualmente.
  - `[construct_race].constructAllowFoodBuffs` (`false`): Permite ao Construto consumir comidas com buff de **Farmer's Delight**, **Diet** e **Spice of Life** sem zerar saturação; o clamp padrão do *Core Maintenance* também foi espaçado para cada 10 ticks para evitar flicker no **AppleSkin**.
  - `[shadowborn_race].shadowbornNightVisionEnabled` (`true`): Permite desligar a Visão Noturna passiva para quem usa shaders/gamma.
  - `[gateways].gatewayScalingUseBaseOperation` (`false`): Alterna multiplicadores de Gateway para `ADD_MULTIPLIED_BASE`, evitando escalonamento exponencial com **Champions**, **L2Hostility** ou **Auto Leveling**.

---

## v1.9.3 — New Starter Race: Astral Kin, Celestial Seal Skill & 3D Constellation Halo (English — for CurseForge)

### Added — Astral Kin Race Line (4 Evolution Stages — Pure Magic Glass Cannon)

- **Selectable Starter Race (`Astral Kin -> Starborn -> Astral Sage -> Celestial Sovereign`):**
  - Automatically added to Tensura's Reincarnation starting races (`[astral_race].addAstralToStartingRaces`), keeping `1.00x` human height with a subtle floating **3D Constellation Halo** rotating behind the shoulders (multiplayer-synced and toggleable via `[astral_race].renderAstralHalo`).
  - **Stage 1 — Astral Kin:** Pure magic focus with `+25%` Max Magicule, `+0.40` Magicule Regen, `+35%` Chant Speed, `-8%` Magic Cost, and intrinsic *Magic Sense*.
  - **Stage 2 — Starborn** (`45,000 EP` + mastered *Celestial Seal* + `3 Resistances`): Grants intrinsic *Thought Acceleration*, `+40%` Max Magicule, `+0.75` Regen, `+60%` Chant Speed, `-14%` Magic Cost.
  - **Stage 3 — Astral Sage** (`280,000 EP` + mastered *Thought Acceleration* + `6 Resistances`): Overcomes melee physical vulnerability, halves underground penalty, grants intrinsic *Magic Resistance*, `+60%` Max Magicule, `+1.20` Regen, `+95%` Chant Speed, `-20%` Magic Cost.
  - **Stage 4 — Celestial Sovereign** (`1,500,000 EP` + Awakening + *Magic Resistance/Nullification* + `9 Resistances`): Awakened Spiritual/Divine form with flight, sheds underground sky dependency, grants *Chant Annulment* & *Magic Nullification*, passive SHP recovery under open sky, `+85%` Max Magicule, `+1.80` Regen, `+140%` Chant Speed, and `-28%` Magic Cost.
- **New Intrinsic Skill — `Celestial Seal` (`tensura_ali_addon:celestial_seal`):**
  - Equippable in any Tensura skill slot (native HUD cooldown `18s`, Mastery `0 -> 100`, `-20%` MP/CD when mastered).
  - Fires a piercing astral beam (`28–46` blocks) dealing magic damage scaled by `Max Magicule`, marking all pierced targets with **Glowing** and **Magic Vulnerability** (`+20% / +28% / +36% / +45%` incoming magic damage for `10–16s`). Required mastered to evolve into *Starborn*.
- **Three Balanced Trade-offs & Starlight Bonus:**
  - **Fragile Glass Cannon Body:** Low base HP (`14 / 20 / 38 / 85`), low Armor (`0 / 2 / 5 / 8`), and `-25%` to `-10%` melee physical damage.
  - **Sky / Starlight Dependency:** Gains `+15%` Chant Speed & `+0.30` Magicule Regen under open night sky, but suffers `-25%` Chant Speed & `-0.35` Regen when enclosed underground at Stages 1–2 (halved at Stage 3, removed at Stage 4).
  - **Melee Physical Vulnerability:** Takes `+20%` direct melee physical damage at Stages 1–2 until *Physical Attack Resistance/Nullification* is acquired or evolved to Stage 3.
- **Full Integration:**
  - Added `/aliran progress race` & `all` support, `/aliran admin unlock_reqs astral_race`, `/aliran admin skill grant celestial_seal`, 2 new Advancements (`Child of the Stars`, `Celestial Sovereign`), `Tensura Skill Wiki` entry, Tensura race tags, and full EN-US / PT-BR localization & config.

---

## v1.9.3 — Nova Raça Inicial: Descendente Astral, Selo Celestial e Halo 3D (Português)

### Adicionado — Linhagem Racial Descendente Astral (4 Estágios — Magia Pura Glass Cannon)

- **Raça Inicial Selecionável (`Descendente Astral -> Nascido das Estrelas -> Sábio Astral -> Soberano Celestial`):**
  - Adicionada automaticamente à lista de raças iniciais da Reencarnação do Tensura (`[astral_race].addAstralToStartingRaces`), mantendo altura `1.00x` com um **Halo/Constelação 3D sutil** girando atrás dos ombros (sincronizado no multiplayer e ocultável em `[astral_race].renderAstralHalo`).
  - **Estágio 1 — Descendente Astral:** Foco puro em magia com `+25%` Magicule Máximo, `+0.40` Regen de Magicule, `+35%` Velocidade de Encantamento, `-8%` custo de magias e *Magic Sense* intrínseca.
  - **Estágio 2 — Nascido das Estrelas** (`45.000 EP` + *Selo Celestial* dominado + `3 Resistências`): Concede *Thought Acceleration* intrínseca, `+40%` Max Magicule, `+0.75` Regen, `+60%` Chant Speed e `-14%` custo de magias.
  - **Estágio 3 — Sábio Astral** (`280.000 EP` + *Thought Acceleration* dominada + `6 Resistências`): Supera vulnerabilidade física corpo a corpo, corta penalidade de subsolo pela metade, concede *Magic Resistance* intrínseca, `+60%` Max Magicule, `+1.20` Regen, `+95%` Chant Speed e `-20%` custo de magias.
  - **Estágio 4 — Soberano Celestial** (`1.500.000 EP` + Despertar + *Magic Resistance/Nullification* + `9 Resistências`): Forma Espiritual/Divina com voo, elimina penalidade de subsolo, recebe *Chant Annulment* e *Magic Nullification*, recuperação passiva de SHP sob céu aberto, `+85%` Max Magicule, `+1.80` Regen, `+140%` Chant Speed e `-28%` custo de magias.
- **Nova Skill Intrínseca — `Selo Celestial` (`tensura_ali_addon:celestial_seal`):**
  - Equipável nos slots normais do Tensura (cooldown nativo `18s`, Maestria `0 -> 100`, `-20%` MP/recarga ao dominar).
  - Dispara um feixe astral perfurante (`28–46` blocos) com dano mágico escalado com `Magicule Máximo`, marcando alvos atingidos com **Brilho** e **Vulnerabilidade Mágica** (`+20% / +28% / +36% / +45%` dano mágico recebido por `10–16s`). Exigida dominada para evoluir para *Nascido das Estrelas*.
- **Três Contrapesos e Bônus Estelar:**
  - **Físico Frágil (Glass Cannon):** Vida máxima baixa (`14 / 20 / 38 / 85`), pouca Armadura (`0 / 2 / 5 / 8`) e `-25%` a `-10%` dano físico corpo a corpo.
  - **Dependência de Céu/Estrelas:** Ganha `+15%` Chant Speed e `+0.30` Regen sob céu noturno aberto, mas perde `-25%` Chant Speed e `-0.35` Regen em subsolo fechado nos Estágios 1–2 (metade no 3, imune no 4).
  - **Vulnerabilidade Física Corpo a Corpo:** Recebe `+20%` dano físico corpo a corpo nos Estágios 1–2 até obter *Physical Attack Resistance/Nullification* ou evoluir ao Estágio 3.
- **Integração Completa:**
  - Suporte em `/aliran progress race` e `all`, `/aliran admin unlock_reqs astral_race`, `/aliran admin skill grant celestial_seal`, 2 novas conquistas (`Filho das Estrelas`, `Soberano Celestial`), entrada no `Tensura Skill Wiki`, tags raciais do Tensura e tradução/configuração completa em EN-US e PT-BR.

---

## v1.9.2 — New Starter Race: Shadowborn & Intrinsic Skill Umbral Domain (English — for CurseForge)

### Added — Shadowborn Race Line (4 Evolution Stages)

- **Selectable Starter Race (`Shadowkin -> Phantom Stalker -> Umbral Lord -> Abyssal Sovereign`):**
  - Automatically added to Tensura's Reincarnation starting races (`[shadowborn_race].addShadowbornToStartingRaces`), scaling from slender `0.90x` height up to `1.00x` with subtle shadow-smoke footstep particles in darkness (no extra 3D body layer).
  - **Stage 1 — Shadowkin:** `+15%` speed, `8%` natural evasion, passive Night Vision, *Darkness Attack Resistance*, `-10%` Space & Shadow MP/Warp CD, `+10%` Shadow Ambush bonus.
  - **Stage 2 — Phantom Stalker** (`40,000 EP` + mastered *Umbral Domain* + `3 Resistances`): Grants intrinsic *Shadow Motion*, `+20%` speed, `12%` evasion, `-16%` Shadow MP/CD, `+15%` Ambush.
  - **Stage 3 — Umbral Lord** (`250,000 EP` + mastered *Shadow Motion* or Shadow Sovereign/Lord + `6 Resistances`): Overcomes Holy/Fire vulnerability, halves Sunlight penalties, grants intrinsic *Spatial Motion*, `+26%` speed, `16%` evasion, `-22%` Shadow MP/CD, `+20%` Ambush.
  - **Stage 4 — Abyssal Sovereign** (`1,500,000 EP` + Awakening + mastered *Spatial Motion* or Shadow Sovereign/Lord + `9 Resistances`): Awakened Spiritual/Divine form with flight, completely immune to Sunlight Photosensitivity, *Darkness Attack Nullification*, *Magic Sense*, passive SHP recovery in darkness, `+32%` speed, `22%` evasion, `-30%` Shadow MP/CD, and `+25%` Ambush.
- **New Intrinsic Skill — `Umbral Domain` (`tensura_ali_addon:umbral_domain`):**
  - Equippable in any Tensura skill slot (native HUD cooldown, Mastery `0 -> 100`, `-20%` MP/CD when mastered, `-15%` MP with *Shadow Sovereign* / *Lord of Shadows*).
  - Unleashes a darkness aura (`8–14` blocks, `8–14s`) that blinds & slows nearby foes, cancels direct sunlight penalties while active, and grants bonus evasion (`+10%–24%`) and attack damage (`+15%–40%`). Required mastered to evolve into *Phantom Stalker*.
- **Three Distinct Trade-offs:**
  - **Fragile Ethereal Body:** Lower base HP (`16 / 22 / 44 / 95`) and Armor (`0 / 2 / 5 / 9`).
  - **Sunlight Photosensitivity:** Under direct daytime sun (outside *Umbral Domain*), takes `+20%` damage, `-10%` speed, and half evasion at Stages 1–2 (halved at Stage 3, immune at Stage 4).
  - **Holy & Fire Vulnerability:** `+25%` incoming Holy/Light and Fire/Heat damage at Stages 1–2 until resisted or evolved to Stage 3.
- **Full Integration:**
  - Added `/aliran progress race` & `all` support, `/aliran admin unlock_reqs shadowborn_race`, `/aliran admin skill grant umbral_domain`, 2 new Advancements (`Child of the Umbra`, `Abyssal Sovereign`), `Tensura Skill Wiki` entry, Tensura race tags, and full EN-US / PT-BR localization & config.

---

## v1.9.2 — Nova Raça Inicial: Nascido das Sombras e Skill Intrínseca Domínio da Penumbra (Português)

### Adicionado — Linhagem Racial Nascido das Sombras (4 Estágios de Evolução)

- **Raça Inicial Selecionável (`Nascido das Sombras -> Espreitador Fantasma -> Senhor Umbral -> Soberano Abissal`):**
  - Adicionada automaticamente à lista de raças iniciais da Reencarnação do Tensura (`[shadowborn_race].addShadowbornToStartingRaces`), evoluindo de `0.90x` até `1.00x` de altura com partículas sutis de fumaça/sombra no escuro (sem camada 3D extra).
  - **Estágio 1 — Nascido das Sombras:** `+15%` velocidade, `8%` esquiva natural, Visão Noturna passiva, *Darkness Attack Resistance*, `-10%` MP/CD em Espaço e Sombras e `+10%` dano de Emboscada.
  - **Estágio 2 — Espreitador Fantasma** (`40.000 EP` + *Domínio da Penumbra* dominado + `3 Resistências`): Concede *Shadow Motion* intrínseca, `+20%` velocidade, `12%` esquiva, `-16%` MP/CD e `+15%` Emboscada.
  - **Estágio 3 — Senhor Umbral** (`250.000 EP` + *Shadow Motion* dominada ou Soberano/Senhor das Sombras + `6 Resistências`): Supera a vulnerabilidade a Sagrado/Fogo, corta Fotossensibilidade pela metade, concede *Spatial Motion* intrínseca, `+26%` velocidade, `16%` esquiva, `-22%` MP/CD e `+20%` Emboscada.
  - **Estágio 4 — Soberano Abissal** (`1.500.000 EP` + Despertar + *Spatial Motion* dominada ou Soberano/Senhor das Sombras + `9 Resistências`): Forma Espiritual/Divina com voo, totalmente imune à Fotossensibilidade, *Darkness Attack Nullification*, *Magic Sense*, recuperação passiva de SHP no escuro, `+32%` velocidade, `22%` esquiva, `-30%` MP/CD e `+25%` Emboscada.
- **Nova Skill Intrínseca — `Domínio da Penumbra` (`tensura_ali_addon:umbral_domain`):**
  - Equipável nos slots normais do Tensura (cooldown nativo na HUD, Maestria `0 -> 100`, `-20%` MP/recarga ao dominar, `-15%` MP com *Soberano/Senhor das Sombras*).
  - Cria uma aura de escuridão (`8–14` blocos, `8–14s`) que aplica Cegueira e Lentidão em inimigos, anula penalidades de luz solar enquanto ativa e concede bônus de esquiva (`+10%–24%`) e dano de ataque (`+15%–40%`). Exigida dominada para evoluir para *Espreitador Fantasma*.
- **Três Contrapesos Temáticos:**
  - **Corpo Etéreo Frágil:** Vida máxima (`16 / 22 / 44 / 95`) e Armadura (`0 / 2 / 5 / 9`) reduzidas.
  - **Fotossensibilidade:** Sob sol direto de dia (fora do *Domínio da Penumbra*), sofre `+20%` dano, `-10%` velocidade e metade da esquiva nos Estágios 1–2 (metade no Estágio 3, imune no Estágio 4).
  - **Vulnerabilidade a Sagrado e Fogo:** `+25%` dano Sagrado/Luz e Fogo/Calor nos Estágios 1–2 até adquirir resistência ou evoluir ao Estágio 3.
- **Integração Completa:**
  - Suporte em `/aliran progress race` e `all`, `/aliran admin unlock_reqs shadowborn_race`, `/aliran admin skill grant umbral_domain`, 2 novas conquistas (`Filho da Penumbra`, `Soberano Abissal`), entrada no `Tensura Skill Wiki`, tags raciais do Tensura e tradução/configuração completa em EN-US e PT-BR.

---

## v1.9.1 — The Adapter & Adaptive Pulse Progression Rework (English — for CurseForge)

### Changed & Added — Intrinsic Skill `Adaptive Pulse` & Stage 2->3 Survival Evolution

- **New Intrinsic Skill — `Adaptive Pulse` (`tensura_ali_addon:adaptive_pulse`):**
  - Converted *Adaptive Pulse* from the racial keybind into a real **Intrinsic Skill** equippable in any Tensura skill slot, with native HUD cooldown, Mastery (`0 -> 100`, `+5` per use), `-20%` MP/cooldown bonus when mastered, and custom 32x32 icon.
  - Existing Adapter saves automatically receive `Adaptive Pulse` on login.
- **Reworked *The Adapter* Race Evolution Tree:**
  - **Stage 1 (`The Adapter`):** Starts with only *Adaptive Pulse* (no free *Adaptive Resistance* at spawn); the 3D Adaptation Wheel remains active for the race.
  - **Stage 1 -> Stage 2 (`Evolved Adapter`):** Now requires `50,000 EP`, `5 Resistances`, and **mastered `Adaptive Pulse` (`100%`)**.
  - **Stage 2 -> Stage 3 (`True Adapter`):** Now displays all *Adaptive Resistance* survival triggers live on Tensura's Race Evolution screen (`300,000 EP`, `7 Resistances`, `Distinct Damage Types Survived`, `Near-Death Survivals`, and `Simultaneous Harmful Effects Reached`, synced S2C via `AdaptationTriggerSyncPayload`) and **awakens the Unique Skill `Adaptive Resistance` upon evolving to Stage 3**.
- **Updated Adaptation Skill Evolution Chain (`Adaptive Pulse -> Adaptive Resistance -> Lord of Adaptation`):**
  - Outside *The Adapter* race, mastering `Adaptive Pulse` + completing **all** enabled survival triggers evolves `Adaptive Pulse` into `Adaptive Resistance` (`[acquisition_triggers].enabled` now defaults to `true`).
  - Evolving `Adaptive Resistance` into `Lord of Adaptation` now also requires **mastered `Adaptive Pulse` (`100%`)**.
- **Wiki, Commands & Admin Support:**
  - Added *Adaptive Pulse* and *Core Overload* entries plus the `Adaptive Pulse -> Adaptive Resistance -> Lord of Adaptation` route in `Tensura Skill Wiki`.
  - Updated `/aliran progress race`, `/aliran progress adaptation`, `/aliran admin unlock_reqs`, and `/aliran admin skill grant adaptive_pulse`.

---

## v1.9.1 — Rework de O Adaptador e Skill Intrínseca Pulso Adaptativo (Português)

### Alterado e Adicionado — Skill Intrínseca `Pulso Adaptativo` e Evolução Estágio 2->3

- **Nova Skill Intrínseca — `Pulso Adaptativo` (`tensura_ali_addon:adaptive_pulse`):**
  - *Pulso Adaptativo* foi convertido da keybind racial para uma **Skill Intrínseca** equipável nos slots normais de skill do Tensura, com cooldown nativo na HUD, Maestria (`0 -> 100`, `+5` por uso), `-20%` de MP e recarga ao dominar e ícone 32x32 próprio.
  - Saves existentes da raça O Adaptador recebem `Pulso Adaptativo` automaticamente no login.
- **Nova Progressão da Raça *O Adaptador*:**
  - **Estágio 1 (`O Adaptador`):** nasce apenas com *Pulso Adaptativo* (sem *Resistência Adaptativa* gratuita ao nascer), mantendo a Roleta 3D ativa pela própria raça.
  - **Estágio 1 -> Estágio 2 (`Adaptador Evoluído`):** agora exige `50.000 EP`, `5 Resistências` e **`Pulso Adaptativo` dominado (`100%`)**.
  - **Estágio 2 -> Estágio 3 (`Adaptador Verdadeiro`):** agora exibe os gatilhos de sobrevivência da *Resistência Adaptativa* ao vivo na tela de evolução de raça do Tensura (`300.000 EP`, `7 Resistências`, `Tipos de Dano Distintos`, `Sobrevivências Quase Morto` e `Efeitos Negativos Simultâneos`, sincronizados via `AdaptationTriggerSyncPayload`) e **desperta a Unique Skill `Resistência Adaptativa` ao concluir a evolução para o Estágio 3**.
- **Cadeia de Evolução de Skills (`Pulso Adaptativo -> Resistência Adaptativa -> Senhor da Adaptação`):**
  - Fora da raça O Adaptador, dominar `Pulso Adaptativo` + concluir **todos** os gatilhos ativos evolui `Pulso Adaptativo` para `Resistência Adaptativa` (`[acquisition_triggers].enabled` agora é `true` por padrão).
  - Evoluir `Resistência Adaptativa` para `Senhor da Adaptação` agora também exige **`Pulso Adaptativo` dominado (`100%`)**.
- **Wiki, Comandos e Admin:**
  - Adicionadas as entradas de *Pulso Adaptativo* e *Sobrecarga de Núcleo* + rota `Pulso Adaptativo -> Resistência Adaptativa -> Senhor da Adaptação` no `Tensura Skill Wiki`.
  - Atualizados `/aliran progress race`, `/aliran progress adaptation`, `/aliran admin unlock_reqs` e `/aliran admin skill grant adaptive_pulse`.

---

## v1.9.0 — New Starter Race: Construct of Magicule (English — for CurseForge)

### Added — Construct of Magicule Race Line (4 Evolution Stages)

- **Selectable Starter Race (`Magisteel Automaton -> Arcane Golem -> Sovereign Construct -> Divine Automaton`):**
  - Automatically added to Tensura's Reincarnation starting races (`[construct_race].addConstructToStartingRaces`), keeping standard human height (`1.00x`) across all 4 stages.
  - **Stage 1 — Magisteel Automaton:** High Armor (`+6`), Toughness (`+2`), Knockback Resist (`30%`), Spiritual Health (`+35`), `-8%` physical damage taken, `-8%` Forge MP/CD reduction, and intrinsic *Pain* & *Poison Resistance*.
  - **Stage 2 — Arcane Golem** (`40,000 EP` + `4 Resistances`): Reinforced frame with intrinsic *Strengthen Body*, `-12%` physical damage taken, `-14%` Forge synergy.
  - **Stage 3 — Sovereign Construct** (`250,000 EP` + mastered *Strengthen Body* + `7 Resistances`): Overcomes Lightning/Corrosion vulnerability, gains *Physical Attack Resistance* & *Steel Strength*, `-16%` physical damage taken, `-20%` Forge synergy.
  - **Stage 4 — Divine Automaton** (`1,500,000 EP` + Awakening + mastered *Steel Strength* + `10 Resistances`): Awakened Spiritual/Divine form with flight, zero speed/sinking penalties, *Pain/Poison Nullification*, *Magic Sense*, passive SHP recovery, `-20%` physical damage taken, and `-28%` Forge synergy.
- **Intrinsic Skill — `Core Overload` (`tensura_ali_addon:core_overload`):**
  - Delivered as a real **Intrinsic Skill** equippable in any Tensura skill slot (with native cooldown display and Mastery progression, rather than the racial keybind).
  - Spends Magicules (`300 * stage`, `-15%` with any Forge-line skill, `-20%` MP & cooldown when mastered) to grant Absorption (I–IV), Damage Resistance (I–II), partial durability repair to all equipped armor (`10%–30%`), and core HP/SHP self-repair (`12%–28%`).
- **Balanced Immunities & Three Distinct Trade-offs:**
  - Immune to Hunger, Drowning (infinite underwater breath), and natural Poison.
  - **Heavy Body:** `-10% / -8% / -5%` movement speed (Stages 1–3) and heavier underwater sinking (shed at Stage 4).
  - **Core Maintenance:** Disables free vanilla food-based natural regeneration (keeps food locked at 17 so you never starve and can always sprint, relying on Core Overload, potions, or healing skills).
  - **Lightning & Corrosion Vulnerability:** `+25%` incoming Electric and Corrosion damage at Stages 1–2 until you acquire the matching Resistance/Nullification or evolve to Stage 3.
- **Subtle 3D Back-Mounted Magisteel Core (`ConstructCoreRenderLayer`):**
  - Renders a rotating floating Magicule Crystal & Magisteel Gyro Ring behind the player's back, evolving visually across Stages 1–4, pulsing on Core Overload, synced in multiplayer, and toggleable via `[construct_race].renderConstructCore`.
- **Full Mod Integration:**
  - Updated `/aliran progress race`, `/aliran progress all`, `/aliran admin unlock_reqs construct_race`, 2 new Advancements (`Heart of Magisteel`, `Divine Automaton`), 4 custom 32x32 race icons, Tensura race tags, and full EN-US / PT-BR localization & config.

---

## v1.9.0 — Nova Raça Inicial: Construto de Magicule (Português)

### Adicionado — Linhagem Racial Construto de Magicule (4 Estágios de Evolução)

- **Raça Inicial Selecionável (`Autômato de Magisteel -> Golem Arcano -> Construto Soberano -> Autômato Divino`):**
  - Adicionada automaticamente à lista de raças iniciais da Reencarnação do Tensura (`[construct_race].addConstructToStartingRaces`), mantendo altura humana padrão (`1.00x`) em todos os 4 estágios.
  - **Estágio 1 — Autômato de Magisteel:** Alta Armadura (`+6`), Tenacidade (`+2`), Resistência a Knockback (`30%`), Vida Espiritual (`+35`), `-8%` dano físico recebido, `-8%` MP/CD na linha de Forja e skills intrínsecas *Pain Resistance* e *Poison Resistance*.
  - **Estágio 2 — Golem Arcano** (`40.000 EP` + `4 Resistências`): Chassi reforçado com *Strengthen Body*, `-12%` dano físico recebido e `-14%` sinergia de Forja.
  - **Estágio 3 — Construto Soberano** (`250.000 EP` + *Strengthen Body* dominada + `7 Resistências`): Supera a vulnerabilidade a Raio/Corrosão, recebe *Physical Attack Resistance* e *Steel Strength*, `-16%` dano físico recebido e `-20%` sinergia de Forja.
  - **Estágio 4 — Autômato Divino** (`1.500.000 EP` + Despertar + *Steel Strength* dominada + `10 Resistências`): Forma Espiritual e Divina com voo, sem penalidades de velocidade ou afundamento, *Pain/Poison Nullification*, *Magic Sense*, recuperação passiva de SHP, `-20%` dano físico recebido e `-28%` sinergia de Forja.
- **Skill Intrínseca — `Sobrecarga de Núcleo` (`tensura_ali_addon:core_overload`):**
  - Entregue como uma **Skill Intrínseca** equipável nos slots normais de skill do Tensura (com cooldown nativo na HUD e progressão de Maestria, sem usar a keybind racial).
  - Consome Magicules (`300 * estágio`, `-15%` com qualquer skill da linha de Forja, `-20%` MP e recarga ao dominar) para conceder Absorção (I–IV), Resistência (I–II), reparo parcial em todas as peças de armadura vestidas (`10%–30%`) e auto-reparo de HP/SHP do núcleo (`12%–28%`).
- **Imunidades e Contrapesos Temáticos:**
  - Imune a Fome, Afogamento (respiração infinita debaixo d'água) e Veneno natural.
  - **Corpo Pesado:** `-10% / -8% / -5%` velocidade de movimento (Estágios 1–3) e afundamento mais rápido na água (superado no Estágio 4).
  - **Manutenção de Núcleo:** Desativa regeneração natural gratuita por comida do vanilla (mantém fome fixa em 17 para nunca morrer de fome e sempre poder correr, dependendo de Sobrecarga de Núcleo, poções ou skills de cura).
  - **Vulnerabilidade a Raio e Corrosão:** `+25%` dano Elétrico e Corrosivo nos Estágios 1–2 até adquirir a Resistência/Nulificação correspondente ou evoluir para o Estágio 3.
- **Núcleo 3D Flutuante nas Costas (`ConstructCoreRenderLayer`):**
  - Renderiza um cristal de Magicule cercado por anéis giratórios de Magisteel nas costas do jogador, evoluindo visualmente nos 4 estágios, pulsando na Sobrecarga de Núcleo, sincronizado no multiplayer e ocultável em `[construct_race].renderConstructCore`.
- **Integração Completa:**
  - Suporte em `/aliran progress race`, `/aliran progress all`, `/aliran admin unlock_reqs construct_race`, 2 novas conquistas (`Coração de Magisteel`, `Autômato Divino`), 4 ícones 32x32 exclusivos, tags raciais do Tensura e tradução/configuração completa em EN-US e PT-BR.

---

## v1.8.2 — Relics Progress Tracker, Batch Book Extraction, New Advancements & Enriched Wiki (English — for CurseForge)

### Added

- **Relics & Materials Tracker (`/aliran progress relics`):**
  - Lists all **9 Gateway Relics** grouped by tier (*Tier 1 Basic*, *Tier 2 Intermediate Reliquaries*, *Tier 3 Crown of Gateways*) with live status (`Equipped`, `In Inventory`, or `Missing`).
  - Displays all **7 Gateway Relic materials** (*Adaptive Essence*, *Usurper Fragment*, *Sovereign Crest*, *Raw Magicule Crystal*, *Umbral Shard*, *Artifice Core*, *Heart of Gateways*) with current inventory counts and exact Gateway drop sources.
- **Lord of Artifice Quality-of-Life Upgrades (`ArtificeEvolutionHelper`):**
  - **Batch Enchanted Book Extraction:** `Sneak + Press` on *Forge Analysis* scans your entire main inventory for Enchanted Books, absorbs all new or higher-level enchantments straight into your Grimoire, turns emptied books back into plain Books, and stops safely if MP runs low.
  - **Grimoire Missing Radar:** `Sneak + Press` on *Enchantment Discovery* (0 MP, 0 cooldown) reports your current catalog progress (`X/Y`, `%`) and lists up to 5 missing sample enchantments.
- **4 New Custom Advancements (with automatic login & live sync):**
  - `Tempered Reliquary` (*Eclipse Reliquary* or *Sovereign Forge Reliquary*)
  - `Sovereign of Gateways` (*Crown of Gateways*)
  - `Omniscient Grimoire` (100% Mastery on *Lord of Artifice*)
  - `Master of All Gateways` (clear all 16 core Gateways)
- **Live `/aliran progress all` Breakdown & Enriched `Tensura Skill Wiki`:**
  - `/aliran progress all` now shows a live Gateway status breakdown (`Completed / Unlocked / Locked`) and a Relic summary (`Owned / Equipped`).
  - All 8 addon skill entries in `Tensura Skill Wiki` (EN-US & PT-BR) now include **Relics & Related Gateways** references and updated *Lord of Artifice* Sneak-mode documentation.

---

## v1.8.2 — Rastreador de Relíquias, Extração em Lote, Novas Conquistas e Wiki Enriquecida (Português)

### Adicionado

- **Rastreador de Relíquias e Materiais (`/aliran progress relics`):**
  - Lista todas as **9 Relíquias dos Portais** organizadas por tier (*Tier 1 Básicas*, *Tier 2 Relicários Intermediários*, *Tier 3 Coroa dos Portais*) com status ao vivo (`Equipada`, `No Inventário` ou faltante).
  - Exibe todos os **7 materiais de Gateways** (*Essência Adaptativa*, *Fragmento do Usurpador*, *Emblema do Soberano*, *Cristal de Magicule Bruto*, *Fragmento Umbral*, *Núcleo da Forja*, *Coração dos Portais*) com quantidade no inventário e a lista exata de Portais que dropam cada um.
- **Melhorias de Qualidade de Vida em *Senhor da Forja* (`ArtificeEvolutionHelper`):**
  - **Extração em Lote de Livros Encantados:** `Agachar + Pressionar` em *Análise de Forja* varre todo o inventário principal atrás de Livros Encantados, absorve encantamentos novos ou de nível superior direto para o Grimório, devolve livros esvaziados como Livro comum e interrompe com segurança se o MP acabar.
  - **Radar do Grimório:** `Agachar + Pressionar` em *Descoberta de Encantamento* (0 MP, 0 recarga) mostra o progresso atual do catálogo (`X/Y`, `%`) e até 5 exemplos de encantamentos pendentes.
- **4 Novas Conquistas Personalizadas (com sincronização automática no login e em tempo real):**
  - `Relicário Temperado` (*Relicário do Eclipse* ou *Relicário da Forja Soberana*)
  - `Soberano dos Portais` (*Coroa dos Portais*)
  - `Grimório Onisciente` (100% de Maestria em *Senhor da Forja*)
  - `Mestre de Todos os Portais` (concluir todos os 16 Gateways principais)
- **Resumo Detalhado no `/aliran progress all` e `Tensura Skill Wiki` Enriquecida:**
  - `/aliran progress all` agora exibe a contagem ao vivo de Gateways (`Concluídos / Liberados / Travados`) e o resumo de Relíquias (`Obtidas / Equipadas`).
  - Todas as 8 entradas de skills do addon no `Tensura Skill Wiki` (EN-US e PT-BR) agora exibem **Relíquias e Portais Relacionados** e a documentação dos novos modos de agachar do *Senhor da Forja*.

---

## v1.8.1 — Complete 19-Gateway Progression Locks, Pearl Tooltips & Chain Sync (English — for CurseForge)

### Added — Full 19-Gateway Lock Matrix (Advancements + Chained Gateways)

- **Multi-Requirement & Chained Gateway Progression (`GatewayAdvancementLockManager`):**
  - Expanded the global `[gateways].gatewayAdvancementLockEnabled` lock system to cover **all 19 Gateways**, supporting multiple Tensura Advancements and chained Gateway prerequisites simultaneously.
  - **9 Horde Gateways:** `goblin_patrol` (`empowerment`), `forest_hunt` (`getcha_better_leathers`), `direwolf_pack` (`hear_me_direwolves`), `spider_swarm` (`arachnophobic`), `orc_raiders` (`b_rank`), `barghest_pack` (`monster_tamer`), `lizardman_warband` (`a_rank` + `orc_raiders`), `creature_horde` (`vigilant`), `venom_nest` (`hiss_tory`).
  - **7 Tensura Base Boss & Faction Gateways:** `slime_surge` (`tamed_a_slime` + `a_rank`), `dwargon_trial` (`high_magisteel`), `colossus_forge_trial` (`spirit_protector`), `orc_disaster_trial` (`eat_or_be_eaten` + `orc_raiders`), `elemental_sanctum` (`conqueror_of_flames` + `labyrinth`), `otherworlder_gauntlet` (`master_unique_skill` + `s_rank` + `orc_disaster_trial` + `dwargon_trial`), `hinata_judgment` (`great_saint_of_the_west` + `higher_form` + `s_rank` + `otherworlder_gauntlet` + `elemental_sanctum`).
  - **3 Endgame Gateways (`tensura_neb`):** `carrion_hunt` (`higher_form` + `ruler_of_the_skies` + `hinata_judgment`), `rimuru_challenge` (`higher_form` + `ss_rank` + `ruler_of_monster` + `slime_surge` + `hinata_judgment`), `luminous_nightmare` (`higher_form` + `ss_rank` + `hell` + `hinata_judgment` + `carrion_hunt`).
- **Live Gateway Pearl Tooltips & Multiplayer Sync (`GatewayPearlTooltipHandler` + `GatewayProgressSyncPayload`):**
  - Hovering any `gateways:gate_pearl` displays live `[Unlocked]` / `[Locked]` status and a color-coded `[✔]` / `[✘]` checklist of required advancements and prerequisite Gateways, synced in real time on login, advancement earn, and Gateway completion.
- **Upgraded `/aliran progress gateways` & Lock Feedback:**
  - Differentiates completed (`[✔]`), unlocked (`[○] (Unlocked)`), and locked (`[✘] (Locked: ...)`) Gateways directly in chat; plays `CHEST_LOCKED` and prints every missing requirement when attempting to open a locked Pearl.

---

## v1.8.1 — Travas Completas dos 19 Gateways, Tooltip na Pérola e Cadeia de Progresso (Português)

### Adicionado — Matriz Completa de Travas dos 19 Gateways (Conquistas + Cadeia)

- **Suporte a Múltiplas Conquistas e Pré-requisitos em Cadeia (`GatewayAdvancementLockManager`):**
  - Expandido o sistema sob o toggle global único `[gateways].gatewayAdvancementLockEnabled` para cobrir **todos os 19 Gateways**, combinando múltiplas conquistas oficiais do Tensura com conclusão prévia de outros Gateways.
  - **9 Portais de Horda:** `goblin_patrol` (`empowerment`), `forest_hunt` (`getcha_better_leathers`), `direwolf_pack` (`hear_me_direwolves`), `spider_swarm` (`arachnophobic`), `orc_raiders` (`b_rank`), `barghest_pack` (`monster_tamer`), `lizardman_warband` (`a_rank` + `orc_raiders`), `creature_horde` (`vigilant`), `venom_nest` (`hiss_tory`).
  - **7 Portais de Boss e Facção:** `slime_surge` (`tamed_a_slime` + `a_rank`), `dwargon_trial` (`high_magisteel`), `colossus_forge_trial` (`spirit_protector`), `orc_disaster_trial` (`eat_or_be_eaten` + `orc_raiders`), `elemental_sanctum` (`conqueror_of_flames` + `labyrinth`), `otherworlder_gauntlet` (`master_unique_skill` + `s_rank` + `orc_disaster_trial` + `dwargon_trial`), `hinata_judgment` (`great_saint_of_the_west` + `higher_form` + `s_rank` + `otherworlder_gauntlet` + `elemental_sanctum`).
  - **3 Portais Endgame (`tensura_neb`):** `carrion_hunt` (`higher_form` + `ruler_of_the_skies` + `hinata_judgment`), `rimuru_challenge` (`higher_form` + `ss_rank` + `ruler_of_monster` + `slime_surge` + `hinata_judgment`), `luminous_nightmare` (`higher_form` + `ss_rank` + `hell` + `hinata_judgment` + `carrion_hunt`).
- **Tooltip ao Vivo na Pérola do Gateway e Sync Multiplayer (`GatewayPearlTooltipHandler` + `GatewayProgressSyncPayload`):**
  - Passar o mouse sobre qualquer `gateways:gate_pearl` exibe em tempo real `[Liberado]` / `[Travado]` e o checklist colorido (`[✔]` / `[✘]`) de conquistas e portais pré-requisitos, sincronizado automaticamente no login, ao ganhar conquistas e ao concluir Gateways.
- **`/aliran progress gateways` Aprimorado e Feedback Sonoro:**
  - Distingue portais concluídos (`[✔]`), liberados (`[○] (Liberado)`) e travados (`[✘] (Travado: ...)`) no chat; toca som de bloqueio e lista todos os requisitos faltantes ao tentar abrir uma Pérola travada.

---

## v1.8.0 — Gateway Advancement Lock System & Tier 1 Colossus Forge Trial (English — for CurseForge)

### Added — Global Gateway Advancement Lock & 19th Gateway

- **Global Advancement Lock Toggle (`[gateways].gatewayAdvancementLockEnabled`, default `true`):**
  - Intercepts `gateways:gate_pearl` activation (`PlayerInteractEvent.RightClickBlock` at `EventPriority.HIGH`) without adding a hard dependency on *Gateways to Eternity*.
  - When enabled, blocks opening locked Gateways until the player completes the associated Tensura Advancement (displaying a clear message with the required advancement). When disabled, unlocks all Gateways globally.
  - **Tier 1 Default Locks:**
    - `tensura_ali_addon:colossus_forge_trial` -> `tensura:spirit_protector` (defeat Elemental Colossus)
    - `tensura_ali_addon:dwargon_trial` -> `tensura:master_smith`
    - `tensura_ali_addon:elemental_sanctum` -> `tensura:labyrinth`
- **19th Gateway — Elemental Colossus Forge Trial (`tensura_ali_addon:colossus_forge_trial`):**
  - 4 balanced combat waves with active AI and zero Greater Elementals: `Metal Slimes` -> `Metal Slimes + Silver-armored Dwarves` -> `Armorsauruses + Metal Slimes` -> **Elemental Colossus** (awakened immediately on spawn).
  - Drops *Artifice Core*, *Raw Magicule Crystals*, *Pure Magisteel Block*, *Empty Element Cores*, *Heart of Gateways* chance, and progressive wave treasure caches + *Hell Ruins* thematic loot.
  - Added Pearl recipe (`gateway_colossus_forge_trial.json`), integrated into `GatewayCompletionTracker` (19 total Gateways), and added EN-US / PT-BR translations.
- **Automated Test Suite & Roadmap Update:** added 46 JUnit 5 tests covering lock rules, toggle behavior, and Tier 1 JSON validation; reorganized `docs/ROADMAP.md` for the 3-tier Gateway rollout.

---

## v1.8.0 — Trava de Conquistas nos Gateways e Tier 1: Forja do Colosso Elemental (Português)

### Adicionado — Toggle Global de Trava por Conquista e 19º Gateway

- **Toggle Global de Trava por Conquista (`[gateways].gatewayAdvancementLockEnabled`, padrão `true`):**
  - Intercepta o uso de `gateways:gate_pearl` (`PlayerInteractEvent.RightClickBlock` em `EventPriority.HIGH`) sem dependência rígida com o *Gateways to Eternity*.
  - Quando ligado, bloqueia a abertura de Gateways travados até que o jogador conclua a conquista exigida do Tensura (com aviso claro na tela). Quando desligado, libera todos os portais globalmente.
  - **Travas Padrão do Tier 1:**
    - `tensura_ali_addon:colossus_forge_trial` -> `tensura:spirit_protector` (derrotar o Elemental Colossus)
    - `tensura_ali_addon:dwargon_trial` -> `tensura:master_smith`
    - `tensura_ali_addon:elemental_sanctum` -> `tensura:labyrinth`
- **19º Gateway — Forja do Colosso Elemental (`tensura_ali_addon:colossus_forge_trial`):**
  - 4 ondas equilibradas com IA de combate real e sem Greater Elementals: `Metal Slimes` -> `Metal Slimes + Anões (silver_set)` -> `Armorsaurus + Metal Slimes` -> **Elemental Colossus** (acordado imediatamente ao surgir).
  - Dropa *Núcleo da Forja*, *Cristais de Magicule Bruto*, *Bloco de Pure Magisteel*, *Element Cores*, chance de *Coração dos Portais*, além de loots progressivos por onda e baú temático (`hell_ruins`).
  - Receita da Pérola adicionada (`gateway_colossus_forge_trial.json`), integrado ao `GatewayCompletionTracker` (19 Gateways no total) e traduzido em EN-US / PT-BR.
- **Testes Automatizados e Roadmap:** 46 testes JUnit 5 validando o toggle global, regras de bloqueio e integridade do 19º Gateway; `docs/ROADMAP.md` atualizado para o cronograma em 3 Tiers.

---

## v1.7.2 — Admin & Testing Commands (English — for CurseForge)

### Added — `/aliran admin` Command Suite (OP Level 2)

- **Requirement Unlocking (`/aliran admin unlock_reqs <line> [player]`):**
  - Supports `adaptation`, `possession_unique`, `possession_ultimate`, `command`, `shadow_unique`, `shadow_ultimate`, `artifice`, `adapter_race`, and `all` — automatically satisfies skill mastery, Awakening/Seed, minimum EP, absorbed skills, and required Resistances/Nullifications.
- **Lord of Artifice Grimoire Management (`/aliran admin artifice ...`):**
  - `unlock_all [level] [player]`: unlocks every valid enchantment in the pool at the given level (default 1), bringing Mastery straight to `100%`.
  - `max_all [player]`: unlocks and raises every valid enchantment to its maximum GUI bonus cap (`maxLevel + 3`, respecting `maxBonusBlacklist`) at `100%` Mastery.
  - `boost_all <amount> [player]`: increases the level of all currently stored Grimoire enchantments by `+<amount>` up to the GUI cap.
  - `add <enchantment_id> <level> [player]`: adds or sets a specific enchantment with tab-completion directly inside the Grimoire.
  - `clear_cooldowns [player]`: clears all *Lord of Artifice* mode cooldowns.
- **Skills, Relics & Gateways Testing Helpers:**
  - `/aliran admin skill grant <skill|all> [mastered] [player]` and `/aliran admin skill reset_cooldowns [player]`.
  - `/aliran admin relics give_all [player]` and `/aliran admin relics give_materials [player]`.
  - `/aliran admin gateways complete_all [player]` and `/aliran admin gateways reset [player]`.

---

## v1.7.2 — Comandos de Admin e Testes (Português)

### Adicionado — Conjunto de Comandos `/aliran admin` (OP Nível 2)

- **Completar Requisitos (`/aliran admin unlock_reqs <linha> [jogador]`):**
  - Suporta `adaptation`, `possession_unique`, `possession_ultimate`, `command`, `shadow_unique`, `shadow_ultimate`, `artifice`, `adapter_race` e `all` — satisfaz automaticamente maestria, Despertar/Seed, EP mínimo, skills absorvidas e Resistências/Nulificações exigidas.
- **Controle do Grimório do Senhor da Forja (`/aliran admin artifice ...`):**
  - `unlock_all [nível] [jogador]`: desbloqueia todos os encantamentos válidos do pool no nível escolhido (padrão 1), levando a Maestria a `100%`.
  - `max_all [jogador]`: desbloqueia e eleva todos os encantamentos válidos ao teto bônus da GUI (`maxLevel + 3`, respeitando `maxBonusBlacklist`) com `100%` de Maestria.
  - `boost_all <valor> [jogador]`: aumenta o nível de todos os encantamentos já guardados no Grimório em `+<valor>` até o teto da GUI.
  - `add <encantamento> <nível> [jogador]`: adiciona ou define um encantamento específico (com tab-complete) direto no Grimório.
  - `clear_cooldowns [jogador]`: zera as recargas dos modos do *Senhor da Forja*.
- **Skills, Relíquias e Gateways:**
  - `/aliran admin skill grant <skill|all> [mastered] [jogador]` e `/aliran admin skill reset_cooldowns [jogador]`.
  - `/aliran admin relics give_all [jogador]` e `/aliran admin relics give_materials [jogador]`.
  - `/aliran admin gateways complete_all [jogador]` e `/aliran admin gateways reset [jogador]`.

---

## v1.7.1 — Forge Gauntlets & Tiered Intermediate Relics (English — for CurseForge)

### Added — 3-Tier Relic Progression (6 Basic -> 2 Intermediate -> 1 Advanced)

- **New 6th Basic Relic — Forge Gauntlets (`hands`) + Material *Artifice Core*:**
  - Crafted from *Artifice Core* (dropped by Dwargon, Orc Disaster, Elemental Sanctum, Hinata, Otherworlder, and Rimuru Gateways), *Pure Magisteel Ingots*, *High Quality Magic Crystals*, and an *Anvil*.
  - **Bonuses:** `-30%` Discovery & Supreme Overforge cooldown, `-25%` MP cost on *Lord of Artifice* modes, `+40%` XP gained.
  - **Drawbacks:** `+25%` MP cost on other addon skills and `-20%` Attack Speed.
- **2 New Intermediate Relics (100% of all 3 fused bonuses + 50% drawbacks):**
  - **Eclipse Reliquary (`belt`):** fuses *Usurper's Seal* + *Umbral Cloak* + *Condensed Magicule Core* with full bonuses and halved drawbacks (`+25%` Possession MP, `+10%` sunlight dmg, `-7.5%` Armor, `-25%` Max HP).
  - **Sovereign Forge Reliquary (`bracelet`):** fuses *Adaptation Charm* + *Sovereign's Insignia* + *Forge Gauntlets* with full bonuses and halved drawbacks (`+50%` dmg taken, `-17.5%` Attack, `+17.5%` Rally MP, `+12.5%` other skills MP, `-10%` Attack Speed).
- **Strict Tier Exclusivity:**
  - Intermediate Relics **can be paired together** (`belt` + `bracelet`), but **cannot be equipped alongside any Basic Relic or the Crown of Gateways**.
  - Enforced immediately via Curios's `CurioCanEquipEvent` plus a server-side safety net that safely returns conflicting relics to your inventory.
- **3D Visuals & Curios Slots:**
  - Automatically registers `hands`, `belt`, and `bracelet` Curios slots on players and renders 3D player models for all 9 Relics (synced in multiplayer and respecting Curios's per-slot visibility toggle).

### Changed — Crown of Gateways (Advanced Relic)

- **Updated Pyramid Recipe:** *Crown of Gateways* (`head`) is now forged by uniting the **2 Intermediate Relics** (*Eclipse Reliquary* + *Sovereign Forge Reliquary*) + *Heart of Gateways* + *Pure Magisteel Blocks* + *High Quality Magic Crystals*.
- Added mild drawback-free *Forge Gauntlets* bonuses (`-15%` Discovery/Overforge CD, `-12%` Artifice MP, `+20%` XP gained) alongside all existing bonuses with zero drawbacks.

---

## v1.7.1 — Luvas da Forja e Relíquias Intermediárias (Português)

### Adicionado — Progressão de Relíquias em 3 Tiers (6 Básicas -> 2 Intermediárias -> 1 Avançada)

- **Nova 6ª Relíquia Básica — Luvas da Forja (`hands`) + Material *Núcleo da Forja*:**
  - Craftada com *Núcleo da Forja* (dropado nos portais Dwargon, Orc Disaster, Santuário Elemental, Hinata, Outromundistas e Rimuru), *Pure Magisteel Ingots*, *High Quality Magic Crystals* e uma *Bigorna*.
  - **Bônus:** `-30%` CD de Descoberta/Sobreforja, `-25%` MP nos modos do *Senhor da Forja* e `+40%` XP ganho.
  - **Drawbacks:** `+25%` custo de MP nas demais skills do mod e `-20%` Velocidade de Ataque.
- **2 Novas Relíquias Intermediárias (100% dos bônus das 3 fundidas + metade dos drawbacks):**
  - **Relicário do Eclipse (`belt`):** funde *Selo do Usurpador* + *Manto Umbral* + *Núcleo de Magicule Concentrado* com bônus completos e metade dos colaterais (`+25%` MP Possessão, `+10%` dano ao sol, `-7,5%` Armadura, `-25%` Vida Máx.).
  - **Relicário da Forja Soberana (`bracelet`):** funde *Amuleto da Adaptação* + *Insígnia do Soberano* + *Luvas da Forja* com bônus completos e metade dos colaterais (`+50%` dano recebido, `-17,5%` Ataque, `+17,5%` MP Chamado, `+12,5%` MP outras skills, `-10%` Vel. Ataque).
- **Exclusividade Rigorosa de Tier:**
  - As 2 Relíquias Intermediárias **podem ser usadas juntas** (`belt` + `bracelet`), mas **não podem ser equipadas com nenhuma Relíquia Básica nem com a Coroa dos Portais**.
  - Bloqueio ativo direto no slot do Curios (`CurioCanEquipEvent`) + rede de segurança no servidor que devolve itens conflitantes ao inventário.
- **Visual 3D e Slots Curios:**
  - Registra automaticamente os slots `hands`, `belt` e `bracelet` no Curios e renderiza modelos 3D para todas as 9 Relíquias no jogador (sincronizados no multiplayer e respeitando o botão de visibilidade por slot).

### Alterado — Coroa dos Portais (Relíquia Avançada)

- **Receita em Pirâmide:** a *Coroa dos Portais* (`head`) agora une as **2 Relíquias Intermediárias** (*Relicário do Eclipse* + *Relicário da Forja Soberana*) + *Coração dos Portais* + *Pure Magisteel Blocks* + *High Quality Magic Crystals*.
- Incorpora também bônus suaves da Forja (`-15%` CD Descoberta/Sobreforja, `-12%` MP Forja, `+20%` XP ganho) com zero efeitos colaterais.

---

## v1.7.0 — Forge & Creation Line: Lord of Artifice (English — for CurseForge)

### Added — Ultimate Skill: Lord of Artifice

- **Evolution & Migration:**
  - Requires mastered *Godly Craftsman* (`100%`), True Demon Lord or True Hero Awakening, and `1,500,000 EP` (all configurable).
  - Automatically migrates all stored enchantments and Spatial Storage items from both *Researcher* and *Godly Craftsman*, then replaces both Unique Skills.
- **Native Inheritance (`IResearcherEnchanter` + `ISpatialStorage`):**
  - Native Researcher Enchanting GUI upgraded to `+3` max bonus level above natural max and `1%` engraving curse chance (maintaining the endgame engravement blacklist).
  - Expanded Researcher Spatial Storage (`108` slots across 4 pages x `512` max stack size, with built-in crafting table and furnace).
  - Clean active-focused skill with no toggleable passive MP drain.
- **100% Enchantment-Catalog Mastery:**
  - Mastery (`0–100%`) is tied exclusively to the fraction of valid enchantments unlocked in your Grimoire across vanilla, Tensura, and installed mods (excluding curses and blacklisted engravements).
  - Reaching **100% Mastery** unlocks **Supreme Overforge** and cuts *Enchantment Discovery* cooldown and active MP costs in half.
- **6 Active Modes:**
  1. **Spatial Storage:** opens the `108`-slot x `512` Researcher storage.
  2. **Enchanting Grimoire:** opens the native Researcher Enchanting GUI directly.
  3. **Enchantment Discovery:** `15,000 MP`, `20 min` cooldown — rolls 1 random non-repeating enchantment at Lv. 1 straight into your Grimoire; once `100%` complete (`7,500 MP`, `10 min` cooldown), upgrades a random stored enchantment by `+1` level up to the `+3` GUI cap.
  4. **Arcane Repair / Supreme Overforge:** Press to fully repair the main-hand item and clear anvil repair penalty (`2,500 MP`, `15s` CD; `1,250 MP` at 100%). Sneak + Press (requires `100%` Mastery) triggers **Supreme Overforge**, upgrading compatible enchantments by `+1` up to `+4` bonus level and cleansing curses (`25,000 MP`, `120s` CD).
  5. **Forge Analysis (Quick Extraction):** extracts enchantments from the held item or enchanted book straight into your Grimoire, stripping absorbed enchantments without opening the GUI (`1,000 MP`, `3s` CD; `500 MP` at 100%).
  6. **Portable Workshop:** Press to open Tensura's **Smithing Bench** anywhere; Sneak + Press to open Vanilla's **Smithing Table** anywhere.
- **Integration & Polish:** added `/aliran progress artifice`, 1 new Challenge Advancement (*Sovereign of the Forge*), `Tensura Skill Wiki` description and evolution route (`Godly Craftsman -> Lord of Artifice`), custom 32x32 Ultimate Skill icon, full `artifice_line` config section, and complete EN-US / PT-BR localizations.

---

## v1.7.0 — Linha de Forja e Criação: Senhor da Forja (Português)

### Adicionado — Ultimate Skill: Senhor da Forja (`Lord of Artifice`)

- **Evolução e Migração:**
  - Exige *Godly Craftsman* dominada (`100%`), Despertar (`True Demon Lord` ou `True Hero`) e `1.500.000 EP` (todos configuráveis).
  - Migra automaticamente todos os encantamentos armazenados e itens do Armazenamento Espacial de *Researcher* e *Godly Craftsman*, substituindo ambas as Uniques.
- **Herança Nativa (`IResearcherEnchanter` + `ISpatialStorage`):**
  - GUI nativa de Encantamento aprimorada para `+3` nível bônus máximo e `1%` de chance de maldição por gravação (mantendo a blacklist de engravements endgame).
  - Armazenamento Espacial expandido (`108` slots em 4 páginas x `512` por pilha, com bancada e fornalha integradas).
  - Sem passiva toggle (sem dreno passivo de MP).
- **Maestria 100% Exclusivamente por Encantamentos:**
  - A maestria (`0–100%`) acompanha estritamente a proporção de encantamentos válidos desbloqueados no Grimório (vanilla + Tensura + mods, excluindo maldições e blacklist).
  - Ao atingir **100% de Maestria**, libera a **Sobreforja Suprema** e corta pela metade a recarga da *Descoberta* e os custos de MP dos modos ativos.
- **6 Modos Ativos:**
  1. **Armazenamento Espacial:** abre o armazenamento de `108` slots x `512`.
  2. **Mesa de Encantamento:** abre diretamente a GUI nativa do Researcher.
  3. **Descoberta de Encantamento:** `15.000 MP`, `20 min` CD — gera 1 encantamento aleatório sem repetição em Nv. 1 direto no Grimório; após completar `100%` (`7.500 MP`, `10 min` CD), evolui `+1` nível de um encantamento armazenado aleatório até o teto `+3` da GUI.
  4. **Reparo Arcano / Sobreforja Suprema:** Pressionar repara o item na mão principal e zera a penalidade de bigorna (`2.500 MP`, `15s` CD; `1.250 MP` aos 100%). Agachar + Pressionar (exige `100%` Maestria) ativa a **Sobreforja Suprema**, elevando `+1` nível nos encantamentos compatíveis até `+4` e purificando maldições (`25.000 MP`, `120s` CD).
  5. **Análise de Forja (Extração Rápida):** extrai os encantamentos do item/livro na mão principal direto para o Grimório, removendo os encantamentos absorvidos (`1.000 MP`, `3s` CD; `500 MP` aos 100%).
  6. **Oficina Portátil:** Pressionar abre a **Bancada de Ferreiro do Tensura** em qualquer lugar; Agachar + Pressionar abre a **Mesa de Ferraria do Vanilla**.
- **Integração e Acabamento:** adicionado `/aliran progress artifice`, 1 novo Advancement (*Soberano da Forja*), entrada e rota no `Tensura Skill Wiki` (`Godly Craftsman -> Senhor da Forja`), ícone 32x32 próprio, seção completa `artifice_line` na config in-game e traduções EN-US / PT-BR.

---

## v1.6.2 — 3D Visual Rendering for Equipped Relics (English — for CurseForge)

### Added — 3D Curios Relic Visuals

- **3D Player Model Rendering for All 6 Equipped Relics (`RelicsRenderLayer`):**
  - **Crown of Gateways (`head`):** royal golden crown with tall front spires and glowing cyan, violet, and crimson jewels resting atop the player's head.
  - **Umbral Cloak (`back`):** obsidian-violet shoulder mantle with golden-amethyst clasps and a flowing cape with violet rune trim that sways dynamically with movement.
  - **Sovereign's Insignia (`necklace`):** golden collar chain and luminous crimson-gold chest medallion.
  - **Usurper's Seal (`ring`):** ornate golden signet band with a glowing violet stone on the right hand.
  - **Adaptation Charm (`charm`):** miniature golden Dharma talisman swaying at the left hip.
  - **Condensed Magicule Core (`charm`):** rotating fullbright cyan crystal orb surrounded by a counter-rotating golden ring floating beside the right hip.
- **Multiplayer Sync, Curios Visibility Toggle & Config:** respects Curios's per-slot visibility toggle button (hiding the 3D visual without disabling Relic effects), syncs live visibility in multiplayer via `RelicVisualSyncPayload`, and adds a `renderEquippedRelics` toggle in `AliAddonConfig` (EN-US & PT-BR).

### Changed — Performance & Optimization

- **Client FPS (Render Layers):** added 4-tick caching in `RelicsRenderLayer` and `AdapterWheelRenderLayer` to eliminate hundreds of per-frame Curios/SkillAPI reflection lookups per second.
- **Server TPS (Combat & Tick):** early-return for non-players in `RelicEffectHandler.onLivingIncomingDamage`, single-pass equipped mask reuse in `RelicEffectHandler.onPlayerTick` (cuts Curios checks by >60%), and cached Resistance skill list + default instances in `ResistanceAdaptationHelper` (eliminates scanning the full skill registry and allocating test instances on every hit).

---

## v1.6.2 — Exibição Visual 3D das Relíquias Equipadas (Português)

### Adicionado — Visual 3D das Relíquias do Curios

- **Renderização 3D no Modelo do Jogador para todas as 6 Relíquias (`RelicsRenderLayer`):**
  - **Coroa dos Portais (`head`):** coroa dourada real com pontas elevadas e gemas luminosas (ciano, violeta e rubi) sobre a cabeça.
  - **Manto Umbral (`back`):** manto sombrio nos ombros com broches dourado-ametista e capa esvoaçante com barra rúnica roxa que acompanha a movimentação.
  - **Insígnia do Soberano (`necklace`):** corrente dourada e medalhão real rubi-dourado no peito.
  - **Selo do Usurpador (`ring`):** anel/faixa dourada com gema violeta brilhante na mão direita.
  - **Amuleto da Adaptação (`charm`):** mini talismã dourado balançando na cintura esquerda.
  - **Núcleo de Magicule Concentrado (`charm`):** cristal ciano giratório envolto por anel dourado contra-rotativo flutuando ao lado da cintura direita.
- **Sincronização Multiplayer, Botão de Visibilidade do Curios e Config:** respeita o botão de ocultar visual por slot do Curios (esconde o modelo 3D sem desativar os efeitos da Relíquia), sincroniza a visibilidade no multiplayer via `RelicVisualSyncPayload` e adiciona a opção `renderEquippedRelics` na config in-game (EN-US e PT-BR).

### Alterado — Performance e Otimização

- **FPS no Cliente (Render Layers):** cache de 4 ticks em `RelicsRenderLayer` e `AdapterWheelRenderLayer`, eliminando centenas de chamadas de reflection ao Curios/SkillAPI por segundo a cada frame.
- **TPS no Servidor (Combate e Tick):** retorno imediato para não-jogadores em `RelicEffectHandler.onLivingIncomingDamage`, reutilização de uma única leitura do bitmask de Relíquias em `onPlayerTick` (reduzindo consultas ao Curios em >60%) e cache da lista de Resistências + instâncias padrão em `ResistanceAdaptationHelper` (evitando varrer todo o registro de skills e alocar objetos a cada golpe).

---

## v1.6.1 — Direwolf Pack Gateway & Updated Crown of Gateways (English — for CurseForge)

### Added — New Gateway Trial

- **Direwolf Pack (`tensura_ali_addon:direwolf_pack`):**
  - 4 escalating waves of Tensura Direwolves (`Direwolves` -> `Alpha Direwolf` -> `Tempest Wolves` & `Black Fang` -> `Tempest Wolves` + **Tempest Star Wolf** Unique/Alpha Boss finale with `Black Lightning` and `Shadow Motion`).
  - Progressive wave treasure rolls (`1`/`2`/`3` rolls of `tier_horde_cache`), **4 rolls** of `tier_horde_cache` + **2 rolls** of `tensura:chests/orc_tent` on the final wave, and guaranteed *Umbral Shard* + *Adaptive Essence* + `450` XP on completion.
  - Added shaped Pearl recipe (`Low Quality Magic Crystal`, `Beast Horn`, `Monster Leather C`, `Ender Pearl`) and integrated into `/aliran progress gateways`.

### Changed — Crown of Gateways (Final Fused Relic)

- **Umbral Cloak Integration:** updated the *Crown of Gateways* crafting recipe into a 3x3 crown shape combining all **5** Relics (*Adaptation Charm*, *Umbral Cloak*, *Sovereign's Insignia*, *Usurper's Seal*, *Condensed Magicule Core*) + *Heart of Gateways* + 3x *Pure Magisteel Block*.
- Added mild drawback-free Shadow bonuses to the *Crown of Gateways* (`+4` blocks Shadow Storage/Army radius, `-8%` Shadow/Warp MP cost, `-10%` Warp cooldown, `+5%` Shadow Ambush damage with `+0.5s` window, and `+18%` Shadow Rest healing rate — zero sunlight/armor drawbacks).

---

## v1.6.1 — Gateway Alcateia de Direwolves e Coroa Atualizada (Português)

### Adicionado — Novo Portal de Gateway

- **Alcateia de Direwolves (`tensura_ali_addon:direwolf_pack`):**
  - 4 ondas crescentes de Direwolves do Tensura (`Direwolves` -> `Alpha Direwolf` -> `Tempest Wolves` e `Black Fang` -> `Tempest Wolves` + chefe final **Tempest Star Wolf** / Direwolf Estrela Alpha/Unique com `Black Lightning` e `Shadow Motion`).
  - Recompensas progressivas por onda (`1`/`2`/`3` rolls de `tier_horde_cache`), **4 rolls** de `tier_horde_cache` + **2 rolls** de `tensura:chests/orc_tent` na onda final e recompensa final com *Fragmento Umbral* + *Essência Adaptativa* + `450` XP.
  - Nova receita da Pérola (`Low Quality Magic Crystal`, `Beast Horn`, `Monster Leather C`, `Ender Pearl`) e registro no `/aliran progress gateways`.

### Alterado — Coroa dos Portais (Relíquia Final Fundida)

- **Integração do Manto Umbral:** receita da *Coroa dos Portais* atualizada em formato de coroa 3x3 unindo todas as **5** Relíquias (*Amuleto da Adaptação*, *Manto Umbral*, *Insígnia do Soberano*, *Selo do Usurpador*, *Núcleo de Magicule Concentrado*) + *Coração dos Portais* + 3x *Pure Magisteel Block*.
- Adicionados os bônus sombrios equilibrados sem colaterais à *Coroa dos Portais* (`+4` blocos no Armazenamento/Exército Sombrio, `-8%` custo de MP Sombra/Warp, `-10%` recarga de Warp, `+5%` dano na Emboscada com `+0,5s` de janela e `+18%` cura na sombra — sem vulnerabilidade ao sol nem penalidade de armadura).

---

## v1.6.0 — Space & Shadow Skill Line + Umbral Cloak Relic (English — for CurseForge)

### Added — Space & Shadow Skill Line

- **Unique Skill: Shadow Sovereign (`tensura_ali_addon:shadow_sovereign`):**
  - **Evolution Requirements:** mastered *Shadow Motion*, mastered *Spatial Motion*, unlocked *Black Flame*, Demon Lord Seed or Hero Egg, and `350,000 EP` (replaces *Shadow Motion* and *Spatial Motion*; keeps *Black Flame*; all configurable).
  - **Shadow Walk / Step & Ambush:** walk inside shadows with zero air drain or light-level restrictions, shadow-step behind targeted entities (`18` blocks), toggle *Shadow Veil* (Night Vision + speed & melee/projectile dodge stronger in darkness), and trigger **Shadow Ambush** (`+35%` damage on the first attack within `3s` after leaving Shadow Step).
  - **Army-Focused Shadow Storage:** stores subordinates, allies, humans, and summons within `15` blocks into native Tensura `Shadow Storage` items.
  - **Spatial Movement (`ISpatialMovement`):** grants `+4` Warp Points, Warp & Portal access (Dimensional Travel unlocked upon mastery), `30`-tick charge, `10s` cooldown, `80%` MP cost, plus `24`-block Spatial Blink (`36` mastered).
- **Ultimate Skill: Lord of Shadows (`tensura_ali_addon:lord_of_shadows`):**
  - **Evolution Requirements:** mastered *Shadow Sovereign*, mastered *Spatial Domination*, Awakening (`True Demon Lord` or `True Hero`), and `1,500,000 EP` (replaces *Shadow Sovereign* only; keeps *Spatial Domination*).
  - **Shadow Army & Shadow Rest:** adds **Area Army Recall / Deploy** (`40`-block radius to recall all nearby subordinates/allies at once, or Sneak+Press to deploy your entire stored army in formation) and passively **heals stored subordinates** (`2.5%` Max HP/SHP every `2s`) while resting inside `Shadow Storage`.
  - **Abyssal Ambush & Spatial Dominion:** `+60%` ambush damage + Blindness & Slowness II, `32`-block shadow step, `48`-block Spatial Blink (`72` mastered), `+8` Warp Points, Dimensional Travel always unlocked, `5`-tick charge (`0` mastered), `3s` cooldown, `50%` MP cost.

### Added — New Curios Relic & Gateway Material

- **Umbral Shard (`tensura_ali_addon:umbral_shard`):** new Gateway material dropped by dark/shadow trials (*Spider Swarm*, *Barghest Pack*, *Venomous Nest*, *Otherworlder Gauntlet*, and *Queen of Nightmares*).
- **Umbral Cloak (`tensura_ali_addon:umbral_cloak`, Curios `back` slot):**
  - **Bonuses:** `+8` blocks Shadow Storage & Army radius, `-15%` Shadow/Warp MP cost, `-20%` Warp cooldown, `+10%` Shadow Ambush damage (`+1s` ambush window), and `+35%` Shadow Rest healing rate.
  - **Drawbacks:** takes `+20%` extra damage under direct daytime sunlight and `-15%` personal Armor while equipped.

### Added — Progress, Advancements, Skill Wiki & Localization

- Added `/aliran progress shadow` (and integrated into `/aliran progress`).
- Added 2 Advancements (*Sovereign of Shadows* and *Monarch of the Abyss*), *Tensura Skill Wiki* descriptions and evolution trees, custom icons/textures, 33 new config entries, and full EN-US / PT-BR translations.
- **Curios Slot Registration Fix (1.21.1):** added `data/tensura_ali_addon/curios/entities/player.json` (`head`, `necklace`, `back`, `ring`, `charm`) and `slots/charm.json` (`size: 2`) so Curios slots appear automatically on players.
- **Tiered Gateway Wave Loot:** added 3 curated Tensura treasure loot tables (`tier_horde_cache`, `tier_mid_cache`, `tier_endgame_cache`), progressive wave rewards across all 17 Gateways (`1`–`3` rolls per wave), and **4 rolls** of the tier cache + **2 rolls** of thematic Tensura structure chest loot on every final wave.
- **Permanent Possession Bodies:** leftover bodies created by *Usurping Possession* and *Lord of Possession* are now permanent by default (`bodyDespawnSeconds = 0` sets negative clone life so they never despawn; still configurable).

---

## v1.6.0 — Linha de Espaço e Sombras + Relíquia Manto Umbral (Português)

### Adicionado — Linha de Espaço e Sombras

- **Unique Skill: Soberano das Sombras (`tensura_ali_addon:shadow_sovereign`):**
  - **Requisitos:** *Shadow Motion* dominada, *Spatial Motion* dominada, *Black Flame* desbloqueada, Demon Lord Seed ou Hero Egg e `350.000 EP` (substitui *Shadow Motion* e *Spatial Motion*, mantendo *Black Flame*; tudo configurável).
  - **Passo das Sombras e Emboscada:** caminha nas sombras sem sufocar nem trava de luz, teleporta atrás do alvo (`18` blocos), passiva toggle *Véu das Sombras* (Visão Noturna + velocidade e esquiva ampliadas no escuro) e **Emboscada das Sombras** (`+35%` dano no 1º golpe em até `3s` ao sair da sombra).
  - **Armazenamento Sombrio (Foco em Exército):** guarda subordinados, aliados, humanos e invocações em até `15` blocos usando os itens nativos de `Shadow Storage` do Tensura.
  - **Mobilidade Espacial (`ISpatialMovement`):** `+4` Pontos de Warp, Warp e Portal (Viagem Dimensional ao dominar), carga `30` ticks, recarga `10s`, custo `80%` MP e Salto Espacial de `24` blocos (`36` dominada).
- **Ultimate Skill: Senhor das Sombras (`tensura_ali_addon:lord_of_shadows`):**
  - **Requisitos:** *Soberano das Sombras* dominada, *Spatial Domination* dominada, Despertar (`True Demon Lord` ou `True Hero`) e `1.500.000 EP` (substitui apenas *Soberano das Sombras*, mantendo *Spatial Domination*).
  - **Exército das Sombras e Descanso Sombrio:** modo em área (`40` blocos) para recolher todos os subordinados/aliados ou Agachar+Pressionar para desdobrar o exército inteiro de uma vez, além de **curar passivamente os subordinados guardados na sombra** (`2,5%` HP/SHP máximo a cada `2s`).
  - **Emboscada Abissal e Domínio Espacial:** `+60%` dano + Cegueira e Lentidão II, Passo Sombrio em `32` blocos, Salto Espacial em `48` blocos (`72` dominada), `+8` Pontos de Warp, Viagem Dimensional liberada, carga `5` ticks (`0` dominada), recarga `3s` e custo `50%` MP.

### Adicionado — Nova Relíquia Curios e Material de Gateway

- **Fragmento Umbral (`tensura_ali_addon:umbral_shard`):** novo material dropado em Gateways temáticos (*Enxame de Aranhas*, *Matilha de Barghest*, *Ninho Venenoso*, *Desafio dos Outromundanos* e *Rainha dos Pesadelos*).
- **Manto Umbral (`tensura_ali_addon:umbral_cloak`, slot `back` do Curios):**
  - **Bônus:** `+8` blocos no Armazenamento/Exército Sombrio, `-15%` custo de MP Sombra/Warp, `-20%` recarga de Warp, `+10%` dano na Emboscada (`+1s` janela) e `+35%` taxa de cura na sombra.
  - **Drawbacks:** recebe `+20%` de dano extra sob luz solar direta e `-15%` de Armadura pessoal enquanto equipado.

### Adicionado — Progresso, Conquistas, Wiki e Traduções

- Adicionado `/aliran progress shadow` (integrado ao `/aliran progress`).
- Adicionados 2 Advancements (*Soberano das Sombras* e *Monarca do Abismo*), entradas e árvore evolutiva no *Tensura Skill Wiki*, ícones/texturas próprios, 33 opções na config e tradução completa em EN-US e PT-BR.
- **Correção de Slots do Curios (1.21.1):** adicionados `data/tensura_ali_addon/curios/entities/player.json` (`head`, `necklace`, `back`, `ring`, `charm`) e `slots/charm.json` (`size: 2`) para os slots aparecerem automaticamente no jogador.
- **Loots por Onda nos 17 Gateways:** adicionadas 3 loot tables de tesouro do Tensura (`tier_horde_cache`, `tier_mid_cache`, `tier_endgame_cache`), recompensas progressivas em todas as ondas (`1`–`3` rolls) e **4 rolls** do tesouro do tier + **2 rolls** de baú temático de estrutura do Tensura na onda final de cada Gateway.
- **Corpos Permanentes na Possessão:** corpos deixados por *Possessão Usurpadora* e *Senhor da Possessão* agora são permanentes por padrão (`bodyDespawnSeconds = 0` impede o despawn automático; continua configurável).

---

## v1.5.1 — Hardcore Balance Overhaul (English — for CurseForge)

### Changed — Balance & Progression

- **Adaptation Line Rebalance (Extreme):**
  - *Adaptive Resistance* is now limited by default to **Reincarnation** (added to Tensura's `startingSkills` pool) and **The Adapter** starter race; natural Survival triggers are disabled by default (re-enableable in config).
  - *Adaptive Resistance*: `60` hits per Resistance, `80`-tick cooldown per type, `-5%` adapting hit damage, `300 MP` per adaptation step.
  - *Lord of Adaptation* Evolution: now requires **Mastery 100% + Awakening (True Demon Lord / True Hero) + 1,000,000 EP + 12 real Tensura Resistances**.
  - *Lord of Adaptation*: `25` hits per Resistance, `65` hits per Nullification, `-15%` adapting hit damage, `2%` heal on completion, `1,000 MP` per step; *Adaptation Surge* costs `100,000 MP`, `300s` cooldown, and evolves `1` Resistance per cast (prioritizing highest progress).
- **The Adapter Race Rebalance:**
  - Evolution requirements aligned to the Extreme curve: Stage 2 (`50,000 EP` + `5` Resistances), Stage 3 (`300,000 EP` + mastered Unique + `10` Resistances), Stage 4 (`1,500,000 EP` + Awakening + *Lord of Adaptation* + `6` Nullifications).
  - Racial adaptation speed tuned to `-10% / -15% / -22% / -30%` hits; *Adaptive Pulse* cooldown raised to `45s` with `250 * stage` MP cost.
  - Kept low HP (`12 / 18 / 40 / 100 HP`) and decreasing height (`1.55x -> 1.00x`).
- **Lord of Command Rebalance (Hardcore):**
  - Fusion now requires **Awakening (True Demon Lord / True Hero) + 1,000,000 EP** in addition to mastered *Commander* + unlocked *Spearhead*.
  - Tuned buffs: `2.5x` Chant Speed, `+15%` melee/projectile dodge, `+60%` dodge negation, `35`-block War Aura & Fallen Inheritance range; *Sovereign Rally* costs `50,000 MP`, `90s` cooldown, `15%` heal.
- **Relics:** disabled offhand fallback by default now that Curios API is required (all Relic bonuses/drawbacks and Gateway scaling unchanged).
- **Progress & Wiki:** updated `/aliran progress` and *Tensura Skill Wiki* descriptions to match all new requirements and values.

---

## v1.5.1 — Grande Balanceamento Hardcore (Português)

### Alterado — Balanceamento e Progressão

- **Rebalanceamento da Linha da Adaptação (Extremo):**
  - *Resistência Adaptativa* agora é obtida por padrão apenas pela **Reencarnação** (injetada no pool `startingSkills` do Tensura) ou pela raça inicial **O Adaptador**; gatilhos naturais no Sobrevivência ficam desativados por padrão (reativáveis na config).
  - *Resistência Adaptativa*: `60` golpes por Resistência, `80` ticks de cooldown por tipo, `-5%` dano no golpe que adapta e `300 MP` por passo.
  - Evolução para *Senhor da Adaptação*: agora exige **Maestria 100% + Despertar (True Demon Lord / True Hero) + 1.000.000 EP + 12 Resistências reais**.
  - *Senhor da Adaptação*: `25` golpes por Resistência, `65` golpes por Nulificação, `-15%` dano no golpe que adapta, `2%` cura ao concluir, `1.000 MP` por passo; *Surto de Adaptação* custa `100.000 MP`, `300s` recarga e evolui `1` Resistência por uso (priorizando a mais avançada).
- **Rebalanceamento da Raça O Adaptador:**
  - Requisitos de evolução alinhados ao ritmo Extremo: Estágio 2 (`50.000 EP` + `5` Resistências), Estágio 3 (`300.000 EP` + Unique dominada + `10` Resistências), Estágio 4 (`1.500.000 EP` + Despertar + *Senhor da Adaptação* + `6` Nulificações).
  - Velocidade racial ajustada para `-10% / -15% / -22% / -30%` golpes; *Pulso Adaptativo* agora tem `45s` de recarga e custa `250 * estágio` MP.
  - Mantidos vida baixa (`12 / 18 / 40 / 100 HP`) e altura decrescente (`1.55x -> 1.00x`).
- **Rebalanceamento do Senhor do Comando (Hardcore):**
  - Fusão agora exige **Despertar (True Demon Lord / True Hero) + 1.000.000 EP** além de *Commander* dominada + *Spearhead* desbloqueada.
  - Buffs ajustados: `2.5x` Velocidade de Encantamento, `+15%` esquiva melee/projétil, `+60%` negação de esquiva, aura e herança em `35` blocos; *Chamado Soberano* custa `50.000 MP`, `90s` recarga e cura `15%`.
- **Relíquias:** fallback na mão secundária desativado por padrão agora que Curios API é obrigatório (bônus/drawbacks das Relíquias e escalonamento dos Gateways mantidos).
- **Progresso e Wiki:** `/aliran progress` e descrições do *Tensura Skill Wiki* atualizados para refletir os novos requisitos e valores.

---

## v1.5.1 — Hardcore Balance Overhaul (English — for CurseForge)

### Changed — Balance & Progression

- **Adaptation Line Rebalance (Extreme):**
  - *Adaptive Resistance* is now limited by default to **Reincarnation** (added to Tensura's `startingSkills` pool) and **The Adapter** starter race; natural Survival triggers are disabled by default (re-enableable in config).
  - *Adaptive Resistance*: `60` hits per Resistance, `80`-tick cooldown per type, `-5%` adapting hit damage, `300 MP` per adaptation step.
  - *Lord of Adaptation* Evolution: now requires **Mastery 100% + Awakening (True Demon Lord / True Hero) + 1,000,000 EP + 12 real Tensura Resistances**.
  - *Lord of Adaptation*: `25` hits per Resistance, `65` hits per Nullification, `-15%` adapting hit damage, `2%` heal on completion, `1,000 MP` per step; *Adaptation Surge* costs `100,000 MP`, `300s` cooldown, and evolves `1` Resistance per cast (prioritizing highest progress).
- **The Adapter Race Rebalance:**
  - Evolution requirements aligned to the Extreme curve: Stage 2 (`50,000 EP` + `5` Resistances), Stage 3 (`300,000 EP` + mastered Unique + `10` Resistances), Stage 4 (`1,500,000 EP` + Awakening + *Lord of Adaptation* + `6` Nullifications).
  - Racial adaptation speed tuned to `-10% / -15% / -22% / -30%` hits; *Adaptive Pulse* cooldown raised to `45s` with `250 * stage` MP cost.
  - Kept low HP (`12 / 18 / 40 / 100 HP`) and decreasing height (`1.55x -> 1.00x`).
- **Lord of Command Rebalance (Hardcore):**
  - Fusion now requires **Awakening (True Demon Lord / True Hero) + 1,000,000 EP** in addition to mastered *Commander* + unlocked *Spearhead*.
  - Tuned buffs: `2.5x` Chant Speed, `+15%` melee/projectile dodge, `+60%` dodge negation, `35`-block War Aura & Fallen Inheritance range; *Sovereign Rally* costs `50,000 MP`, `90s` cooldown, `15%` heal.
- **Relics:** disabled offhand fallback by default now that Curios API is required (all Relic bonuses/drawbacks and Gateway scaling unchanged).
- **Progress & Wiki:** updated `/aliran progress` and *Tensura Skill Wiki* descriptions to match all new requirements and values.

---

## v1.5.1 — Grande Balanceamento Hardcore (Português)

### Alterado — Balanceamento e Progressão

- **Rebalanceamento da Linha da Adaptação (Extremo):**
  - *Resistência Adaptativa* agora é obtida por padrão apenas pela **Reencarnação** (injetada no pool `startingSkills` do Tensura) ou pela raça inicial **O Adaptador**; gatilhos naturais no Sobrevivência ficam desativados por padrão (reativáveis na config).
  - *Resistência Adaptativa*: `60` golpes por Resistência, `80` ticks de cooldown por tipo, `-5%` dano no golpe que adapta e `300 MP` por passo.
  - Evolução para *Senhor da Adaptação*: agora exige **Maestria 100% + Despertar (True Demon Lord / True Hero) + 1.000.000 EP + 12 Resistências reais**.
  - *Senhor da Adaptação*: `25` golpes por Resistência, `65` golpes por Nulificação, `-15%` dano no golpe que adapta, `2%` cura ao concluir, `1.000 MP` por passo; *Surto de Adaptação* custa `100.000 MP`, `300s` recarga e evolui `1` Resistência por uso (priorizando a mais avançada).
- **Rebalanceamento da Raça O Adaptador:**
  - Requisitos de evolução alinhados ao ritmo Extremo: Estágio 2 (`50.000 EP` + `5` Resistências), Estágio 3 (`300.000 EP` + Unique dominada + `10` Resistências), Estágio 4 (`1.500.000 EP` + Despertar + *Senhor da Adaptação* + `6` Nulificações).
  - Velocidade racial ajustada para `-10% / -15% / -22% / -30%` golpes; *Pulso Adaptativo* agora tem `45s` de recarga e custa `250 * estágio` MP.
  - Mantidos vida baixa (`12 / 18 / 40 / 100 HP`) e altura decrescente (`1.55x -> 1.00x`).
- **Rebalanceamento do Senhor do Comando (Hardcore):**
  - Fusão agora exige **Despertar (True Demon Lord / True Hero) + 1.000.000 EP** além de *Commander* dominada + *Spearhead* desbloqueada.
  - Buffs ajustados: `2.5x` Velocidade de Encantamento, `+15%` esquiva melee/projétil, `+60%` negação de esquiva, aura e herança em `35` blocos; *Chamado Soberano* custa `50.000 MP`, `90s` recarga e cura `15%`.
- **Relíquias:** fallback na mão secundária desativado por padrão agora que Curios API é obrigatório (bônus/drawbacks das Relíquias e escalonamento dos Gateways mantidos).
- **Progresso e Wiki:** `/aliran progress` e descrições do *Tensura Skill Wiki* atualizados para refletir os novos requisitos e valores.

---

## v1.5.0 — Starter Challenge Race: The Adapter & Required Curios (English — for CurseForge)

### Changed — Dependencies

- **Curios API is now a required dependency** (`neoforge.mods.toml` and CurseForge metadata updated).

### Added — Starter Challenge Race: The Adapter

- **4-Stage Evolution Line (`tensura_ali_addon:adapter` -> `evolved_adapter` -> `true_adapter` -> `apex_adapter`):**
  - Automatically added to Tensura's Reincarnation starting races list (configurable).
  - **Stage 1 — The Adapter:** starts with *Adaptive Resistance* as an intrinsic skill, towering height (`1.55x` scale, `+0.4` step height), deliberately fragile HP (`12 HP`), `-15%` hits needed to adapt, and the active racial ability **Adaptive Pulse** (cleanses debuffs, grants Resistance, and heals `5% * stage` HP).
  - **Stage 2 — Evolved Adapter:** requires `20,000 EP` + `5` real Tensura Resistances; condenses to `1.35x` height (`18 HP`), `-25%` adaptation hits, and `+5%` extra damage mitigation while adapting.
  - **Stage 3 — True Adapter:** requires `150,000 EP` + mastered *Adaptive Resistance* (or *Lord of Adaptation*) + `10` Resistances; refines to `1.15x` height (`40 HP`), `-32%` adaptation hits, `+8%` extra mitigation, and passive HP/SHP regeneration.
  - **Stage 4 — Apex Adapter:** requires `500,000 EP` + Awakening (True Demon Lord / True Hero) + *Lord of Adaptation* + `5` Nullifications; compresses to human height (`1.00x`, `100 HP`), `-40%` adaptation hits, `+12%` extra mitigation, `spiritual`/`divine`/`has_creative_flight` race tags, stronger passive regeneration, and full debuff cleanse on *Adaptive Pulse*.
- **3D Floating Adaptation Wheel (Standard for the Adaptation Skill Line):**
  - Renders a golden 8-handled Dharma Wheel floating above any player with active *Adaptive Resistance* or *Lord of Adaptation* (any race) as well as *The Adapter* race line (both `wide` and `slim` skins, toggleable via `renderAdapterWheel` config).
  - Visually upgrades across 4 tiers (*Adaptive Resistance* -> Mastered *Adaptive Resistance* -> *Lord of Adaptation* -> Mastered *Lord of Adaptation*, or Adapter Race stages 1–4) and physically rotates with synced S2C animations (`+45°` per adaptation hit, `+90°` on Resistance unlock or *Adaptive Pulse*, `+180°` on Nullification evolution or *Adaptation Surge*).
- **Pure Adaptation Restriction (configurable):**
  - Blocks learning, activating, and toggling any **Unique** or **Ultimate** Skill other than *Adaptive Resistance* and *Lord of Adaptation*, and strips random starting Uniques rolled on reincarnation. Common, Intrinsic, Extra, Resistance, Nullification, Magic, and Battlewill skills remain unrestricted.
- **Progress, Advancements, Icons & Config:**
  - Added `/aliran progress race` (and integrated summary in `/aliran progress`).
  - Added 2 new Advancements (*Path of Pure Adaptation* and *Apex of Evolution*), 4 custom 32x32 race icons, 14 new `[adapter_race]` config options, and full EN-US / PT-BR localization.

---

## v1.5.0 — Raça Inicial: O Adaptador e Curios Obrigatório (Português)

### Alterado — Dependências

- **Curios API agora é dependência obrigatória** (atualizado em `neoforge.mods.toml` e nos metadados do CurseForge).

### Adicionado — Raça Inicial de Desafio: O Adaptador

- **Linha evolutiva de 4 estágios (`tensura_ali_addon:adapter` -> `evolved_adapter` -> `true_adapter` -> `apex_adapter`):**
  - Adicionada automaticamente à lista de raças iniciais da reencarnação do Tensura (configurável).
  - **Estágio 1 — O Adaptador:** nasce com *Resistência Adaptativa* como skill intrínseca, estatura alta (`1.55x` de escala, `+0.4` de altura de passo), vida propositalmente baixa (`12 HP`), `-15%` golpes para adaptar e habilidade racial ativa **Pulso Adaptativo** (remove debuffs, concede Resistência e cura `5% * estágio` de HP).
  - **Estágio 2 — Adaptador Evoluído:** exige `20.000 EP` + `5` Resistências reais; condensa para `1.35x` de altura (`18 HP`), `-25%` golpes para adaptar e `+5%` de mitigação extra ao adaptar.
  - **Estágio 3 — Adaptador Verdadeiro:** exige `150.000 EP` + *Resistência Adaptativa* dominada (ou *Senhor da Adaptação*) + `10` Resistências; refina para `1.15x` de altura (`40 HP`), `-32%` golpes para adaptar, `+8%` de mitigação extra e regeneração passiva de HP/SHP.
  - **Estágio 4 — Adaptador Ápice:** exige `500.000 EP` + Despertar (True Demon Lord / True Hero) + *Senhor da Adaptação* + `5` Nulificações; comprime para altura humana (`1.00x`, `100 HP`), `-40%` golpes para adaptar, `+12%` de mitigação extra, tags raciais `spiritual`/`divine`/`has_creative_flight`, regeneração mais forte e purificação total no *Pulso Adaptativo*.
- **Roleta 3D Flutuante de Adaptação (Padrão da Linha Adaptativa):**
  - Renderiza uma roda dourada 3D de 8 pontas flutuando acima da cabeça de qualquer jogador com *Resistência Adaptativa* ou *Senhor da Adaptação* ativa (em qualquer raça), além da raça *O Adaptador* (compatível com skins `wide` e `slim`, alternável via config `renderAdapterWheel`).
  - Evolui visualmente em 4 níveis (*Resistência Adaptativa* -> *Resistência Adaptativa* dominada -> *Senhor da Adaptação* -> *Senhor da Adaptação* dominada, ou estágios 1–4 do Adaptador) e gira sincronizada pela rede (`+45°` a cada golpe que adapta, `+90°` ao liberar Resistência ou usar *Pulso Adaptativo*, `+180°` ao evoluir Nulificação ou usar *Surto de Adaptação*).
- **Restrição de Adaptação Pura (configurável):**
  - Bloqueia aprender, ativar e alternar qualquer skill **Unique** ou **Ultimate** fora de *Resistência Adaptativa* e *Senhor da Adaptação*, removendo Uniques aleatórias da reencarnação. Skills Common, Intrinsic, Extra, Resistências, Nulificações, Magias e Battlewill continuam liberadas.
- **Progresso, Conquistas, Ícones e Config:**
  - Adicionado `/aliran progress race` (e resumo no `/aliran progress`).
  - Adicionados 2 Advancements (*Caminho da Adaptação Pura* e *Ápice da Evolução*), 4 ícones 32x32 das raças, 14 opções na aba `[adapter_race]` e tradução completa em EN-US e PT-BR.

---

## v1.4.0 / v1.4.1 — Gateway Relics, Materials & Completion Tracking (English — for CurseForge)

### Added — Gateway Materials & Craftable Curios Relics

- **5 Gateway Crafting Materials:** *Adaptive Essence*, *Usurper Fragment*, *Sovereign Crest*, *Raw Magicule Crystal*, and *Heart of Gateways* dropped reliably across all 17 built-in Gateway trials.
- **5 Craftable Curios Relics (Risk/Reward + Final Fused Relic):**
  - **Adaptation Charm (`charm`):** `-10%` hits needed to adapt | Drawback: `+100%` incoming damage taken.
  - **Usurper's Seal (`ring`):** removes HP/SHP weakening requirement on Possession and adds `+4` blocks range | Drawback: `+50%` Possession MP cost.
  - **Sovereign's Insignia (`necklace`):** `+15` blocks *Lord of Command* aura radius, `-25%` *Sovereign Rally* cooldown, `+15%` Chant Speed | Drawback: `-35%` personal Attack Damage and `+35%` Rally MP cost.
  - **Condensed Magicule Core (`charm`):** `+25%` Max Magicule & Aura, `+50%` Magicule & Aura Regen | Drawback: `-50%` Max Health.
  - **Crown of Gateways (`head`):** final fused Relic crafted from all 4 Relics + *Heart of Gateways* + Pure Magisteel Blocks; combines milder versions of all 4 bonuses plus Armor/Toughness with **zero drawbacks**.
- **Gateway Completion Tracking & Advancements:**
  - Added `/aliran progress gateways` to track cleared Gateway trials and 2 new Advancements (*Cursed Power* and *Gateway Conqueror*).
- **v1.4.1 Fix:** re-encoded all 10 item PNG textures cleanly and removed the redundant Curios slot tooltip line.

---

## v1.4.0 / v1.4.1 — Relíquias de Gateway, Materiais e Progresso de Portais (Português)

### Adicionado — Materiais e Relíquias Craftáveis (Curios)

- **5 Materiais de Gateway:** *Essência Adaptativa*, *Fragmento do Usurpador*, *Emblema do Soberano*, *Cristal de Magicule Bruto* e *Coração dos Portais* obtidos nos 17 Gateways do mod.
- **5 Relíquias Craftáveis (Risco/Recompensa + Relíquia Final Fundida):**
  - **Amuleto da Adaptação (`charm`):** `-10%` golpes para adaptar | Penalidade: `+100%` de dano recebido.
  - **Selo do Usurpador (`ring`):** remove a exigência de enfraquecer HP/SHP na Possessão e concede `+4` blocos de alcance | Penalidade: `+50%` de custo de MP na Possessão.
  - **Insígnia do Soberano (`necklace`):** `+15` blocos na aura de *Senhor do Comando*, `-25%` recarga no *Chamado Soberano* e `+15%` Velocidade de Encantamento | Penalidade: `-35%` de Dano de Ataque pessoal e `+35%` de custo de MP no Chamado.
  - **Núcleo de Magicule Concentrado (`charm`):** `+25%` Max Magicule e Aura, `+50%` Regeneração | Penalidade: `-50%` de Vida Máxima.
  - **Coroa dos Portais (`head`):** Relíquia final feita com as 4 Relíquias + *Coração dos Portais* + Blocos de Pure Magisteel; combina versões equilibradas dos 4 bônus com Armadura/Tenacidade e **nenhum efeito colateral**.
- **Rastreamento de Gateways e Conquistas:**
  - Adicionado `/aliran progress gateways` e 2 Advancements (*Poder com Preço* e *Conquistador de Portais*).
- **Correção v1.4.1:** corrigidas as texturas PNG dos 10 itens e removida a linha duplicada de slot do Curios no tooltip.

---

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
