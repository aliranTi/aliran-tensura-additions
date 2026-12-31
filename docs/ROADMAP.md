# Roadmap — Aliran Tensura Additions

Este documento mantém o planejamento vivo do mod **Aliran Tensura Additions** (`tensura_ali_addon`), dividido em fases incrementais para desenvolvimento, balanceamento e validação por partes.

---

## Fase 1 (v1.3.0) — Wiki In-Game, Progresso e Conquistas *(Concluída)*
**Objetivo:** Tornar toda a progressão do mod legível e acompanhável dentro do jogo, sem depender de consulta externa.

- [x] **Planejamento persistente em `docs/ROADMAP.md`**
- [x] **Comando `/aliran progress [all|adaptation|possession|command]`**
  - Disponível para qualquer jogador (sem necessidade de OP), consultando apenas os próprios dados.
  - Checklist colorido (`[✔]` / `[✘]`) refletindo em tempo real todas as configurações de `AliAddonConfig`:
    - **Adaptação:** progresso dos 4 gatilhos naturais (`Adaptive Resistance`), maestria da Unique, status de Despertar, total de Resistências/Nulificações e adaptações em andamento.
    - **Possessão:** requisitos completos de `Usurping Possession` (Possession dominada, Absorb & Dissolve, Seed/Egg, EP atual vs mínimo, skills extras configuradas) e de `Lord of Possession` (True DL/Hero, maestria da Unique, EP, skills absorvidas `X/10`, skills extras configuradas).
    - **Comando:** progresso de `Commander` (maestria) e `Spearhead` (desbloqueio) para `Lord of Command`.
- [x] **Árvore de Conquistas (Advancements)**
  - Aba própria `Aliran Tensura Additions` cobrindo as 3 linhas de skills (`Adaptive Resistance` -> `Lord of Adaptation`, `Usurping Possession` -> `Lord of Possession`, `Lord of Command`).
  - Recompensa apenas com XP vanilla (sem afetar balanceamento de EP ou maestria do Tensura).
  - Sincronização automática no login e no desbloqueio de skills (compatível com saves já existentes).
- [x] **Integração Opcional com `Tensura Skill Wiki` (`foxablazeaqzl_wiki`)**
  - Carregada exclusivamente no cliente quando `foxablazeaqzl_wiki` estiver instalado (sem dependência obrigatória).
  - Registra as 5 skills do mod com descrições detalhadas em EN-US e PT-BR e conecta suas rotas de evolução na árvore visual do wiki (`Possession` + `Absorb & Dissolve` -> `Usurping Possession` -> `Lord of Possession`; `Adaptive Resistance` -> `Lord of Adaptation`; `Commander` + `Spearhead` -> `Lord of Command`), preservando todas as entradas originais do wiki.

---

## Fase 2 (v1.4.0) — Itens, Relíquias, Gateways e Curios *(Concluída)*
**Objetivo:** Dar recompensas exclusivas aos 17 Gateways embutidos com relíquias temáticas (com sistema de risco/recompensa) e integração opcional ao Curios.

- [x] **Integração Opcional com Curios API**
  - Curios como dependência opcional (tags em `data/curios/tags/item/` + detecção via reflection em `CuriosCompat`).
  - Fallback automático sem Curios: as relíquias funcionam equipadas na mão secundária (`offhand`).
- [x] **5 Relíquias Craftáveis com Recursos dos Gateways (4 com Drawbacks + Relíquia Final Fundida)**
  - **5 Materiais exclusivos dropados nos 17 Gateways:** *Essência Adaptativa*, *Fragmento do Usurpador*, *Emblema do Soberano*, *Cristal de Magicule Bruto* e *Coração dos Portais*.
  - **Amuleto da Adaptação (`charm`):** `-10%` golpes para adaptar Resistências/Nulificações | Drawback: `+100%` dano recebido.
  - **Selo do Usurpador (`ring`):** remove a exigência de enfraquecer HP/SHP na Possessão + `+4` blocos de alcance | Drawback: `+50%` custo de MP na Possessão.
  - **Insígnia do Soberano (`necklace`):** `+15` blocos de aura em Senhor do Comando, `-25%` recarga do Chamado Soberano e `+15%` velocidade de encantamento | Drawback (Peso do Comando): `-35%` dano físico pessoal e `+35%` custo de MP no Chamado Soberano.
  - **Núcleo de Magicule Concentrado (`charm`):** `+25%` Max Magicule/Aura e `+50%` regeneração de Magicule/Aura | Drawback: `-50%` Vida Máxima.
  - **Relíquia Final — Coroa dos Portais (`head`):** craftada unindo as **4 Relíquias + Coração dos Portais + Pure Magisteel Blocks**, combinando versões mais suaves de todos os bônus (`-5%` golpes de adaptação, `+2` blocos e `+25%` tolerância HP/SHP na possessão, `+8` blocos de aura / `-12%` recarga do Chamado / `+10%` encantamento, `+12%` Max Magicule/Aura e `+25%` regen, `+4` Armadura e `+3` Tenacidade) **sem nenhum efeito colateral**.
- [x] **Rastreador Opcional de Gateways Concluídos**
  - Registro persistente por jogador (`GatewayCompletionTracker`) via tag de chefe final `ali_gateway_finale:<id>`.
  - Exibição no comando `/aliran progress gateways` + 2 novos Advancements (`first_relic` e `gateway_conqueror`).

---

## Fase 3 (v1.5.0 a v1.7.0) — Raça Adaptativa e Novas Linhas de Skills *(Concluída)*
**Objetivo:** Expandir o conteúdo jogável com a raça de desafio **O Adaptador** e novas linhas temáticas de skills (Espaço e Sombras; Forja e Criação).

### Fase 3A (v1.5.0) — Raça Inicial de Desafio: `O Adaptador` (`ManasCore Race`) *(Concluída)*
- [x] **Árvore Evolutiva de 4 Estágios (selecionável ao nascer na tela de Raças do Tensura):**
  1. **O Adaptador (`adapter`):** nasce apenas com `Adaptive Pulse` (Skill Intrínseca equipável nos slots de skill que purifica efeitos negativos, concede Resistência e cura HP) e a Roleta 3D acima da cabeça.
  2. **Adaptador Evoluído (`evolved_adapter`):** exige `50.000 EP` + `5 Resistências reais do Tensura` + `Adaptive Pulse` dominado (`100%`). Aceleração racial `-15%` golpes e `+5%` mitigação extra ao adaptar.
  3. **Adaptador Verdadeiro (`true_adapter`):** exige na tela de raça do Tensura `300.000 EP` + os gatilhos de sobrevivência da *Resistência Adaptativa* (`7 Resistências`, `Tipos de Dano Distintos`, `Sobrevivências Quase Morto` e `Efeitos Negativos Simultâneos`) e **desperta a Unique Skill `Adaptive Resistance` ao evoluir**. Aceleração racial `-22%` golpes, `+8%` mitigação extra ao adaptar e regeneração leve de HP/SHP.
  4. **Adaptador Ápice (`apex_adapter`):** exige `1.500.000 EP` + Awakening (`True Demon Lord` ou `True Hero`) + `Lord of Adaptation` (que também exige `Adaptive Pulse` dominado) + `6 Nulificações reais do Tensura`. Aceleração racial `-30%` golpes, `+12%` mitigação extra ao adaptar, voo espiritual/divino e atributos de endgame.
- [x] **Restrição Pura da Raça (configurável):** bloqueia o aprendizado, toggle e ativação de qualquer outra **Unique Skill** e **Ultimate Skill** além de `Adaptive Resistance` e `Lord of Adaptation` (mantendo Common, Intrinsic, Extra, Resistências e Nulificações 100% livres).
- [x] Integração com `/aliran progress`, Advancements, ícones 32x32, tags raciais do Tensura e `AliAddonConfig`.

### Fase 3B (v1.6.0) — Linha de Espaço e Sombras + Manto Umbral *(Concluída)*
- [x] **Unique Skill: `Shadow Sovereign` (Soberano das Sombras)**
  - **Requisitos:** `Shadow Motion` dominada + `Spatial Motion` dominada + `Black Flame` desbloqueada + Seed/Egg + `350.000 EP` (substitui `Shadow Motion` e `Spatial Motion`, mantém `Black Flame`).
  - **Shadow Walk / Step & Combate:** caminhar na sombra sem sufocar e sem restrição de luz, teleporte atrás do alvo (18 blocos), passiva toggle *Véu das Sombras* (Visão Noturna, velocidade e esquiva) e **Emboscada das Sombras** (+35% dano no 1º golpe em até 3s ao sair da sombra).
  - **Shadow Storage (Exército):** guarda subordinados, aliados, humanos e invocações em até 15 blocos.
  - **Mobilidade Espacial (`ISpatialMovement`):** +4 Pontos de Warp, Warp + Portal (Viagem Dimensional ao dominar), carga 30t, recarga 10s, custo 80%.
- [x] **Ultimate Skill: `Lord of Shadows` (Senhor das Sombras)**
  - **Requisitos:** `Shadow Sovereign` dominada + `Spatial Domination` dominada + Despertar (True Demon Lord / True Hero) + `1.500.000 EP` (substitui apenas `Shadow Sovereign`, mantendo `Spatial Domination`).
  - **Exército das Sombras & Descanso Sombrio:** modo em área (40 blocos) para Recolher todos os subordinados ou Agachar+Pressionar para Desdobrar todo o exército de uma vez, além de **cura passiva** (2,5% HP/SHP a cada 2s) enquanto descansam na sombra.
  - **Emboscada Abissal & Domínio Espacial:** +60% dano + Cegueira/Lentidão II ao sair da sombra; `ISpatialMovement` com +8 Pontos de Warp, Viagem Dimensional liberada, carga 5t (0t dominada), recarga 3s, custo 50%.
- [x] **Nova Relíquia Curios — `Manto Umbral` (`back`) + Material `Fragmento Umbral`:**
  - Bônus equilibrados (+8 blocos no Armazenamento/Exército, -15% MP Sombra/Warp, -20% recarga Warp, +10% dano e +1s na Emboscada, +35% cura na sombra) com drawback (+20% dano sob luz solar direta e -15% Armadura pessoal).
- [x] Integração com `/aliran progress shadow`, 2 Advancements, `Tensura Skill Wiki`, ícones, receita, loot de Gateways e `AliAddonConfig`.

### Fase 3C (v1.7.0) — Linha de Forja e Criação *(Concluída)*
- [x] **Ultimate Skill: `Lord of Artifice` (Senhor da Forja)**
  - **Requisitos:** `Godly Craftsman` dominada (`100%`) + Despertar (`True Demon Lord` ou `True Hero`) + `1.500.000 EP` (configuráveis). Substitui `Researcher` e `Godly Craftsman` migrando todos os encantamentos e itens armazenados.
  - **Herança Nativa (`IResearcherEnchanter` + `ISpatialStorage`):** GUI nativa de Encantamento (`+3` nível bônus, `1%` chance de maldição por gravação) e Armazenamento Espacial expandido (`108 slots` / 4 páginas x `512` pilha, com bancada e fornalha integradas). Sem passiva toggle.
  - **Maestria 100% Exclusivamente por Encantamentos:** maestria vinculada estritamente ao total de encantamentos válidos desbloqueados (vanilla + Tensura + mods, excluindo maldições e blacklist). Atingir **100%** libera a **Sobreforja Suprema** e corta pela metade o cooldown da Descoberta e o custo de MP dos modos ativos.
  - **6 Modos Ativos:**
    1. *Armazenamento Espacial* (`108 slots x 512`).
    2. *Mesa de Encantamento* (GUI nativa).
    3. *Descoberta de Encantamento* (`15.000 MP`, `20 min` CD; gera 1 encantamento aleatório sem repetição em Nv. 1 direto na GUI; aos 100%, custa `7.500 MP` / `10 min` CD e sobe `+1` nível de um encantamento armazenado aleatório até `+3`).
    4. *Reparo Arcano / Sobreforja Suprema* (Pressionar: repara item na mão + zera custo de bigorna por `2.500 MP`, `15s` CD; Agachar+Pressionar aos 100%: `+1` nível nos encantamentos compatíveis até `+4` e remove maldições por `25.000 MP`, `120s` CD).
    5. *Análise de Forja (Extração Rápida)* (extrai encantamentos do item/livro na mão direto pra GUI removendo os absorvidos; `1.000 MP`, `3s` CD).
    6. *Oficina Portátil* (Pressionar: Bancada de Ferreiro do Tensura; Agachar+Pressionar: Mesa de Ferraria do Vanilla).
- [x] Integração com `/aliran progress artifice`, Advancement (`Soberano da Forja`), `Tensura Skill Wiki`, ícone 32x32 e `AliAddonConfig`.

### Fase 4 (v1.8.0 a v1.8.1) — Sistema de Trava de Conquistas nos 19 Gateways e 19º Portal *(Concluída)*
**Objetivo:** Introduzir o sistema global de bloqueio por conquistas e progressão em cadeia na abertura de Gateways (controlado por uma única configuração booleana) e cobrir todos os 19 Gateways com tooltips ao vivo e status no `/aliran progress gateways`.

- [x] **Sistema Global de Bloqueio por Conquista e Cadeia (`gatewayAdvancementLockEnabled`)**
  - Interceptação em `PlayerInteractEvent.RightClickBlock` (`EventPriority.HIGH`) inspecionando `gateways:gate_pearl` e o componente `gateways:gateway`.
  - Toggle global único em `AliAddonConfig` (`[gateways].gatewayAdvancementLockEnabled`, padrão `true`): quando ativo, exige todas as conquistas do Tensura e Gateways pré-requisitos configurados; quando desativado, libera todos os 19 portais.
  - Tooltip ao vivo na Pérola (`GatewayPearlTooltipHandler` + `GatewayProgressSyncPayload`) e status `[✔]` / `[○] (Liberado)` / `[✘] (Travado)` no `/aliran progress gateways`.
- [x] **19º Gateway (`colossus_forge_trial` — *Forja do Colosso Elemental*):** 4 ondas progressivas com mobs de combate real (`tensura:metal_slime`, `tensura:dwarf` com `silver_set`, `tensura:armorsaurus`) e chefe final `tensura:elemental_colossus`, travado por `tensura:spirit_protector`.
- [x] **Travas Completas dos 19 Gateways (`v1.8.1`):**
  - **9 Portais de Horda:** cada portal travado por conquista temática de mob/rank do Tensura (`lizardman_warband` também em cadeia com `orc_raiders`).
  - **7 Portais de Boss & Facção:** travas temáticas de chefes, ranks e cadeia (`orc_disaster_trial`, `otherworlder_gauntlet`, `hinata_judgment`).
  - **3 Portais Endgame (`tensura_neb`):** travas de Despertar, Rank SS, Charybdis, Ruler of Monsters, Hell e cadeia a partir de `hinata_judgment`.

### Fase 5 e Fase 6 (v1.8.2) — Progresso de Relíquias, Melhorias de Forja, Conquistas e Wiki Enriquecida *(Concluída)*
- [x] **Subcomando `/aliran progress relics`:** lista todas as 9 Relíquias por tier (Equipada / No Inventário / Faltante) e todos os 7 materiais de Gateways com contagem no inventário e fontes exatas de drop.
- [x] **Qualidade de vida em *Senhor da Forja* (`Lord of Artifice`):**
  - Absorção em lote de Livros Encantados no inventário via `Agachar + Pressionar` em *Análise de Forja*.
  - Radar do Grimório via `Agachar + Pressionar` em *Descoberta de Encantamento* (0 MP / 0 CD), listando progresso e exemplos de encantamentos pendentes.
- [x] **4 Novas Conquistas Personalizadas (com sync automático):** `intermediate_reliquary`, `crown_of_gateways`, `artifice_grimoire_complete` e `gateway_master`.
- [x] **Progresso ao Vivo & Wiki Enriquecida:** resumo detalhado de Gateways (`Concluídos / Liberados / Travados`) e Relíquias no `/aliran progress all`, além de notas de **Relíquias e Portais Relacionados** nas 8 entradas de skills do `Tensura Skill Wiki`.

---

## Próximas Etapas — Expansão das 4 Novas Raças Iniciais (`v1.9.0` a `v2.0.0`)

### Fase 7A (v1.9.0) — Raça Inicial: `Construto de Magicule` (`ManasCore Race`) *(Concluída)*
- [x] **Árvore Evolutiva de 4 Estágios (altura 1.00x, selecionável na Reencarnação):**
  1. **Autômato de Magisteel (`magisteel_automaton`):** alta Armadura/Tenacidade/SHP, mitigação física `-8%`, sinergia de Forja `-8%`, imunidade a fome/afogamento/veneno e skill intrínseca **Sobrecarga de Núcleo** (equipável nos slots de skill: escudo de absorção + resistência + reparo parcial da armadura e do núcleo). Contrapesos: Corpo Pesado (`-10%` velocidade, afunda mais rápido), Manutenção de Núcleo (sem regen natural gratuita por comida) e `+25%` vulnerabilidade a Raio/Corrosão até resistir.
  2. **Golem Arcano (`arcane_golem`):** `40.000 EP` + `4 Resistências reais`. Recebe `Strengthen Body`, `-12%` dano físico, `-14%` MP/CD na Forja, Corpo Pesado `-8%`.
  3. **Construto Soberano (`sovereign_construct`):** `250.000 EP` + `Strengthen Body` dominada + `7 Resistências reais`. Supera a vulnerabilidade a Raio/Corrosão, recebe `Physical Attack Resistance` + `Steel Strength`, `-16%` dano físico, `-20%` MP/CD na Forja, Corpo Pesado `-5%`.
  4. **Autômato Divino (`divine_automaton`):** `1.500.000 EP` + Despertar (`True Demon Lord` / `True Hero`) + `Steel Strength` dominada + `10 Resistências reais`. Forma Espiritual/Divina com voo, sem penalidade de velocidade/afundamento, `Pain/Poison Nullification`, `Magic Sense`, `-20%` dano físico e `-28%` MP/CD na Forja.
- [x] **Visual 3D (ocultável na config):** Núcleo 3D de Magisteel/Magicule flutuando nas costas com anéis giratórios, pulso em Sobrecarga e sincronização multiplayer (`ConstructCoreSyncPayload`).
- [x] Integração com `/aliran progress race`, `/aliran admin unlock_reqs construct_race`, 2 Advancements (`construct_origin`, `divine_automaton`), ícones 32x32, tags raciais do Tensura e `AliAddonConfig`.

### Fase 7A.1 (v1.9.1) — Rework de `O Adaptador` & Skill Intrínseca `Pulso Adaptativo` *(Concluída)*
- [x] **Conversão de `Pulso Adaptativo` (`tensura_ali_addon:adaptive_pulse`)** em Skill Intrínseca equipável nos slots do Tensura (com Maestria, cooldown na HUD e `-20%` MP/CD ao dominar).
- [x] **Nova progressão de `O Adaptador`:** nasce apenas com `Pulso Adaptativo`; Estágio 1->2 exige `Pulso Adaptativo` dominado; Estágio 2->3 exibe os gatilhos de sobrevivência ao vivo na tela de raça do Tensura (com sync S2C) e desperta `Resistência Adaptativa`; `Senhor da Adaptação` também exige `Pulso Adaptativo` dominado.

### Fase 7B (v1.9.2) — Raça Inicial: `Nascido das Sombras` (`ManasCore Race`) *(Concluída)*
- [x] **Árvore Evolutiva de 4 Estágios (esguio `0.90x -> 1.00x`, partículas sutis de sombra sem camada 3D):**
  1. **Nascido das Sombras (`shadowkin`):** `0.90x` altura, `16 HP`, `0` Armadura, `+15%` velocidade, `8%` esquiva natural, Visão Noturna, `Darkness Attack Resistance`, sinergia de Sombras (`-10%` MP/CD, `+10%` Emboscada) e Skill Intrínseca **Domínio da Penumbra** (`umbral_domain`). Contrapesos: Corpo Etéreo Frágil, Fotossensibilidade sob sol direto (`+20%` dano, `-10%` vel., metade da esquiva) e `+25%` vulnerabilidade a Sagrado/Fogo até resistir.
  2. **Espreitador Fantasma (`phantom_stalker`):** `40.000 EP` + **`Domínio da Penumbra` dominado (`100%`)** + `3 Resistências`. Recebe `Shadow Motion` intrínseca, `0.94x`, `+20%` velocidade, `12%` esquiva, `-16%` MP/CD e `+15%` Emboscada.
  3. **Senhor Umbral (`umbral_lord`):** `250.000 EP` + `Shadow Motion` dominada (ou *Soberano/Senhor das Sombras*) + `6 Resistências`. Supera vulnerabilidade Sagrado/Fogo, corta Fotossensibilidade pela metade, recebe `Spatial Motion` intrínseca, `0.97x`, `+26%` velocidade, `16%` esquiva, `-22%` MP/CD e `+20%` Emboscada.
  4. **Soberano Abissal (`abyssal_sovereign`):** `1.500.000 EP` + Despertar + `Spatial Motion` dominada (ou *Soberano/Senhor das Sombras*) + `9 Resistências`. Forma Espiritual/Divina com voo (`1.00x`), imune à Fotossensibilidade, `Darkness Attack Nullification`, `Magic Sense`, regen passiva de SHP no escuro, `+32%` velocidade, `22%` esquiva, `-30%` MP/CD e `+25%` Emboscada.
- [x] Integração com `/aliran progress race`, `/aliran admin unlock_reqs shadowborn_race`, `Tensura Skill Wiki`, 2 Advancements (`shadowborn_origin`, `abyssal_sovereign`), tags raciais e `AliAddonConfig`.

### Fase 7C (v1.9.3) — Raça Inicial: `Descendente Astral` (`ManasCore Race`) *(Concluída)*
- [x] **Árvore Evolutiva de 4 Estágios (altura `1.00x`, Glass Cannon de Magia Pura + Halo/Constelação 3D atrás dos ombros):**
  1. **Descendente Astral (`astral_kin`):** `14 HP`, `0` Armadura, `-25%` dano físico, `+25%` Max Magicule, `+0.40` Regen de Magicule, `+35%` Chant Speed, `-8%` custo de magias, `Magic Sense` e Skill Intrínseca **Selo Celestial** (`celestial_seal`). Bônus sob céu noturno aberto (`+15%` Chant, `+0.30` Regen). Contrapesos: Físico Frágil, Dependência de Céu em cavernas/subsolo e `+20%` vulnerabilidade física corpo a corpo até resistir.
  2. **Nascido das Estrelas (`starborn`):** `45.000 EP` + **`Selo Celestial` dominado (`100%`)** + `3 Resistências`. Recebe `Thought Acceleration` intrínseca, `+40%` Max Magicule, `+0.75` Regen, `+60%` Chant Speed e `-14%` custo de magias.
  3. **Sábio Astral (`astral_sage`):** `280.000 EP` + `Thought Acceleration` dominada + `6 Resistências`. Supera vulnerabilidade física corpo a corpo, corta penalidade de subsolo pela metade, recebe `Magic Resistance` intrínseca, `+60%` Max Magicule, `+1.20` Regen, `+95%` Chant Speed e `-20%` custo de magias.
  4. **Soberano Celestial (`celestial_sovereign`):** `1.500.000 EP` + Despertar + `Magic Resistance` (ou `Nullification`) + `9 Resistências`. Forma Espiritual/Divina com voo, sem penalidade de subsolo, recebe `Chant Annulment` e `Magic Nullification`, regen passiva de SHP sob céu aberto, `+85%` Max Magicule, `+1.80` Regen, `+140%` Chant Speed e `-28%` custo de magias.
- [x] **Visual 3D (ocultável na config):** Halo/Constelação 3D sutil atrás dos ombros (`AstralHaloRenderLayer` + `AstralHaloSyncPayload`), pulsando ao conjurar *Selo Celestial*.
- [x] Integração com `/aliran progress race`, `/aliran admin unlock_reqs astral_race`, `Tensura Skill Wiki`, 2 Advancements (`astral_origin`, `celestial_sovereign`), tags raciais e `AliAddonConfig`.

### Fase 7C.1 (v1.9.4) — Compatibilidade com Modpacks Grandes e Hardening de APIs *(Concluída)*
- [x] Esquiva do Nascido das Sombras migrada para `TensuraAttributes.AUTO_MELEE_DODGE_CHANCE` / `AUTO_PROJECTILE_DODGE_CHANCE`, varredura única no `CuriosCompat` (Curios + Accessories/CCLayer), guarda de 1ª pessoa nas 4 camadas 3D, hook nativo `GateEvent.Completed`, integração opcional de XP com `Apothic Attributes` e novos toggles para criadores de modpack.

### Fase 7C.2 (v1.10.0) — Repaginação Visual Estilo Tensura, Nova GUI de Progresso e Overlay/HUD *(Concluída)*
- [x] **Ícones Quadrados das 12 Skills (`32x32`):** moldura chanfrada idêntica ao Tensura (`#9C6031` Intrínsecas, `#11727A` Unique, `#B8860B` dourado-carmesim com cantos rubi nas Ultimates) + símbolos centrais redesenhados em fluxo híbrido (IA -> pixel art).
- [x] **16 Sprites de Itens (`16x16`) + Texturas 3D:** contornos coloridos suaves estilo Tensura e brilho animado `.mcmeta` nas 2 Relíquias Intermediárias e na Coroa dos Portais.
- [x] **Nova GUI de Progresso (`AliranProgressScreen`):** janela própria no estilo azul-abissal/grafite do Tensura com 2 abas (*Raça & Skills* e *Gateways & Relíquias*), aberta via keybind configurável, botão injetado sem Mixin no menu do Tensura (`ScreenEvent`) ou `/aliran gui`.
- [x] **Overlay / HUD Dinâmico (`AliranHudOverlay`):** compacto acima da hotbar (posição e indicadores configuráveis), exibindo apenas estados ativos (*Domínio da Penumbra*, *Emboscada das Sombras*, *Estado Ambiental Racial* e *Progresso Rápido de Adaptação*).
- [x] **Adoção de APIs Oficiais (sem dependências extras ao jogador):** `ICurioRenderer` + ponte tipada do Curios, modelos 3D em **GeckoLib 4.7.5** (`.geo.json` + `.animation.json` editáveis no Blockbench), ponte tipada opcional para `Gateways to Eternity` e plugin opcional de **JEI / EMI** com páginas de informação de drops, relíquias e travas dos portais.
- [ ] **Revisão Posterior dos Sprites de Itens *(Pendência planejada)*:** revisitar e refinar novamente os sprites dos itens (relíquias e materiais) após avaliação detalhada in-game para ajustes finos de silhueta e acabamento.

### Fase 7D (v2.0.0) — Raça Inicial & Ritual: `Quimera Espiritual` *(Concluída — Release v2.0.0)*
- [x] **Entrega 1 (v2.0.0) — Base da Quimera, Árvore Ramificada de 5 Estágios & Sustentação Predatória:**
  - `ChimeraData` persistente (`ModAttachments`), 7 raças (`Lesser -> Greater -> Feral / Umbral / Arcane -> Apex -> Absolute Being`), alinhamento progressivo (`DEFAULT` nos Estágios 1–2 com `needAir/needFood` -> `CHAOS` no Estágio 3+ abrindo True DL & True Hero).
  - Fraqueza inicial brutal (`8 HP`, `0` Armadura, `-25%` dano, `0% -> 50% -> 100%` regen passiva de HP e Magicule), Sifão em hits, Colheita Letal em abates, skill intrínseca **`Síntese Quimérica`** (Devorar/Surto), os **5 traços permanentes de mobilidade** (*Aquático* com respiração/nado, *Alado*, *Saltador*, *Noturno*, *Térmico*), base das 7 ativas selecionáveis no `R` e comandos de progresso/admin.
- [x] **Entrega 2 (v2.0.1) — Carne Mutável (`shifting_flesh`):** skill intrínseca `Carne Mutável` (3 modos estilo *Body Armor*: Lâmina Biomórfica Viva `32x32` escalando por kills em 5 tiers, Carapaça Viva de 4 peças `16x16` com elmo aberto de coroa carmesim e Garra Escavadora Viva `chimeric_claw` `32x32` multiuso em paleta sangue-seco e osso envelhecido).
- [x] **Entrega 3 (v2.0.2) — GUI da Quimera (`Shift + R`), Seletor do `R`, 10 Traços de Genoma & 6 Fusões:** tela `ChimeraGenomeScreen` na keybind racial `Shift + R` (e `/aliran chimera` / botão na GUI de Progresso), seletor livre das 7 habilidades ativas do `R` fora de recarga, toggles instantâneos das 5 Mobilidades, Slots de Genoma (`1..5`) com trava fora de combate (`10s` configurável), 10 traços equipáveis (6 biológicos + 4 Ecos duplos das raças do addon), 6 Fusões automáticas com descoberta progressiva (`???`) e indicadores dinâmicos na HUD (*Surto Quimérico* e recarga do `R`).
- [x] **Hotfix v2.0.2.1 — Rebalanceamento da Quimera, Carne Mutável, Voo de Elytra & Regra de Espaço das Fusões:**
  - *Carne Mutável:* marcos de abates ampliados (`0 / 50 / 200 / 500 / 1200`), trava de Tier efetivo pelo Estágio (`min(killTier, stage)`), Garra travada ao Estágio, atributos diversificados do Tensura por peça (`Degradação Física`, `Nega Esquiva`, `Alcance`, `Barreira Física/Mágica`, `SHP`, `Max Aura`, `Esquiva`, `Alcance de Bloco`) com dano/armadura brutos contidos, e custo proporcional pesado de MP (`35%` Lâmina/Garra, `15%`/peça na Carapaça, `-25%` dominada, reembolso anti-exploit de `50%` ao recolher manualmente).
  - *Evolução:* EPs ajustados + abates muito maiores (`25k / 75`, `150k / 250`, `850k / 650 + 1 fusão`, `2.5M / 1.500 + TODOS os 15/15 traços e genomas` para *Ser Absoluto*).
  - *Membrana Alada (3 níveis):* Est. 1 Planagem -> Est. 2–3 **Voo de Elytra real** (qualquer armadura) -> Est. 4–5 Voo Livre (`mayfly`).
  - *Regra de Espaço das Fusões:* `-1` Slot de Genoma por cada traço compartilhado por `2+` Fusões ativas (acumulável, com auto-remoção segura de excedentes e suporte dinâmico na GUI).
- [x] **Entrega 4 (v2.0.3) — Guia Geral In-Game via Patchouli *(Integração Opcional — Módulo Inicial: Quimera)*:** base do livro oficial do mod (`tensura_ali_addon:aliran_guide` — *Compêndio de Aliran*) via **Patchouli** (100% opcional sem crash se ausente, receita condicional `Livro + Osso`, comando `/aliran guide [item]`, localizado com paridade total em `en_us` e `pt_br`, estruturado em categorias modulares), inaugurando com o capítulo completo da **Quimera Espiritual** (7 entradas cobrindo os 5 estágios e 3 vertentes atualizados na `v2.0.2.1`, sustentação predatória e *Devorar Essência*, *Carne Mutável* com custos/reembolso de MP e atributos do Tensura, catálogo completo dos 5 traços de mobilidade + Voo de Elytra, os 10 traços de genoma + 4 Ecos Raciais, receitas das 6 Fusões + desconto de slot compartilhado e as 7 habilidades ativas do `R`).
- [x] **Entrega 4.1 (v2.0.3.1) — Predação Quimérica, Célula Mimética, Gerenciador de Mimetismo & Unique Exclusiva `Predador Quimérico`:** 11º traço de Genoma (`Célula Mimética`, total `16/16` traços; desbloqueio híbrido por mobs com skills ou `#chimera_echo_mimic`), Modo 3 em `Síntese Quimérica` (`Predação Quimérica` com cone 3D preto nativo `PredatorMistProjectile`), mimetização temporária nativa via ManasCore (`60–120s`, respeitando `no_plundering` / `SkillPlunderEvent`), despertar de `Predator` nativo (Est. 3+), conversão voluntária na Unique exclusiva `Predador Quimérico` (4 modos + Estômago 81 slots migrando itens do `Predator` + `-20%` MP em `Carne Mutável` + `+1` cap mimético), nova **Aba 3 (`Mimetismo`)** na `ChimeraGenomeScreen` (timer ao vivo, `[PIN]` anti-sobrescrita, `[X]` descarte e Biblioteca LRU de 12 amostras re-manifestáveis com MP), recuperação percentual progressiva conservadora de MP e AP em Predações e abates com a Lâmina Viva, rolagem na `ChimeraGenomeScreen`, descoberta estrita de Fusões (`???` até AMBOS os traços), migração automática de `CooldownList` em saves existentes e entrada 8 no Compêndio Patchouli.
- [x] **Entrega 5 (v2.0.4) — Ritual do Núcleo Quimérico, Provão Quimérico, Curva Contínua de HP (`1.000+ HP`), Visual Ósseo 3D (GeckoLib), Better Combat & Predação Suprema Canalizada:**
  - **Predação Suprema Canalizada (`Predador Quimérico` — Modo 0):** canalização estilo `Gluttony` (`onHeld` até `8s` / `160` ticks, interrompe imediatamente ao soltar a keybind com retração suave do cone preto sem dano duplicado ou quebra de blocos e aplica cooldown de `4s`).
  - **Curva Contínua de HP Sem Saltos & Metas Quiméricas:** base fixa `8 HP` em todos os 7 estágios da Quimera (zero salto ao evoluir), crescendo a cada `25` abates (`32 -> 116 -> 372 -> 984 -> 1.000+ HP` no Estágio 5 sem teto, com cauda logarítmica suave após `2.000` kills), + metas complementares de Chefes (`1/3/5/10/20`), Traços (`4/8/12/16`) e Mimetizações (`5/15/30/50`).
  - **Medula Quimérica (`chimeric_marrow`) + 20º Gateway (`Provão Quimérico` / `chimera_trial`):** material próprio dropado no novo Gateway temático de 4 ondas predatórias (e drop bônus em *Horda de Criaturas* e *Ninho Venenoso*).
  - **Ritual do Núcleo Quimérico (`ChimeraCoreItem`):** craftado com `1x Coração de Portal + 4x Medula Quimérica + 4x Osso` — muta Não-Quimeras preservando até `40 HP` da raça anterior; concede **`2x HP` permanente (1x)** exclusivamente para Quimeras de Reencarnação (`8 HP`); núcleos extras concedem `+1` progresso em traços bloqueados e `+10` abates.
  - **Exoesqueleto Ósseo 3D + Asas Dinâmicas (GeckoLib 4.7.5):** `ChimeraOrnamentRenderLayer` com coluna vertebral, costelas curvas (Est. 3+), esporas dorsais (Est. 4–5) e asas orgânicas 3D quando *Membrana Alada* está `ON`, com toggle no cabeçalho do `Shift + R` e na Config + sync multiplayer (`ChimeraVisualSyncPayload`, protocolo `"14"`).
  - **Suporte Better Combat + `SwordItem` + Tooltip Verde**, 3 Conquistas (`chimera_origin`, `chimeric_predator`, `absolute_being`), JEI e Entrada 9 do Patchouli (*Ritual e Metas*).
- [x] **Hotfix v2.0.4.1 — Ritual dos 5 Domínios Sem Sobreposição, Animação de Totem, Segurança Hardcore & Polimento 3D/Predação:**
  - *Núcleo Quimérico:* carregamento migrado para **5 domínios disjuntos e data-driven** (`Céus`, `Profundezas`, `Submundo`, `Sombras`, `Espiritual`) com checklist `[+]/[ ]` na tooltip, animação nativa de **Totem na tela** (`ChimeraCoreEffectPayload`) + efeito *Marionette Heart* **100% seguro no Hardcore** (sem dano de `ENERGY_DRAIN` em SHP).
  - *Predação Suprema:* cone preto contínuo durante os `8s` (`life = 60`), cadência `10` ticks (`0,5s`) estilo *Predator* e drops de mobs + itens no cone roteados ao *Estômago Quimérico*.
  - *Visual 3D & Arte:* asas em leque com membrana carmesim recortada `64x64`, **5 pares de costelas + esterno central**, correção dos sinais de rotação/UV no GeckoLib e novo sprite orgânico de vértebra/tendões da *Medula Quimérica*.
- [x] **Entrega 6 (v2.0.5) — Armadura 3D da Carapaça Viva & Upgrade 3D do Armamento Simbiótico (GeckoLib):** modelo 3D completo para a **Carapaça Viva** via `GeoItem` + `GeoArmorRenderer` (padrão `bernie-g/geckolib-examples` 1.21.1, com animações de equipar/desequipar em cascata, elmo aberto com coroa em M + costeletas, e defesas sem overlay de barreira na skin), upgrade 3D para a **Garra Escavadora** (`neoforge:separate_transforms`), **`Flesh Razor` (Katana Quimérica 3D)** animada via GeckoLib em estética hiper-orgânica (cabo de carne/tendões, fio cortante limpo, costelas dorsais curvas, coração pulsante e evolução visual em 5 Tiers, com nome único por formato) e remoção de glint do armamento simbiótico, tendo como principal inspiração estrutural a `Body Armor` do Tensura em carne e osso.
- [x] **Entrega 6.1 (v2.0.5.1) — Compêndio Completo de Aliran (Patchouli), Escudo na Garra & Polimento 3D Final:** expandido o livro oficial in-game (`tensura_ali_addon:aliran_guide`) para todas as **6 categorias principais** (`39` JSONs em `en_us` + `39` em `pt_br`, `38` links internos clicáveis validados automaticamente, botão de 1 clique nas GUIs `AliranProgressScreen` e `ChimeraGenomeScreen`), adicionado bloqueio de escudo nativo (`ItemAbilities.SHIELD_BLOCK`) + pose compacta de guarda em 1ª pessoa e modelo 3D espelhado para offhand na `Chimeric Claw`, e recolhimento suave das asas 3D da Quimera nas costas quando fora de voo.
- [x] **Entrega 7 (v2.0.1) — Arsenal Vivo Multi-Formato (Entrega 1: Menu Radial Híbrido, `Bonebreaker` e `Rib Aegis`):**
  - **`Carne Mutável` (4 Modos) + Menu Radial Híbrido (`LivingArsenalRadialScreen`):** Modo 0 abre o Menu Radial nativo (clique rápido ou segurar `>= 180ms` e soltar) para manifestar (`35%` MP), recolher ou morfar entre Armas Vivas na mão por **`0 MP` + `5%` HP atual** (não-letal, `2s` CD) preservando durabilidade %, EP e abates/Tiers compartilhados; Modo 3 manifesta/recolhe a `Égide de Costelas` direto na Offhand (`25%` MP).
  - **Katana *(v2.0.5)*:** `Flesh Razor` (*Navalha de Carne*) — Estágio 1 (padrão).
  - **Espada Grande (`Bonebreaker` / *Quebra-Ossos* — v2.0.1):** Estágio 2 + `Carapaça Titânica` — modelo 3D Darkin em 5 Tiers (100% Per-Face UV), Better Combat `claymore` (2 mãos), `1.38x` dano, Sweep Pesado (`>= 90%`) e Esmagamento (`>= 95%`/crítico).
  - **Escudo de Carne (`Rib Aegis` / *Égide de Costelas* — v2.0.1):** Estágio 2 + (`Carapaça Titânica` ou `Elasticidade de Slime`) — modelo 3D de costelas em 5 Tiers na Offhand e **Parry Perfeito** exclusivo (`0.4s`, recarga `2s`, `0` durabilidade, Explosão 3D de Espinhos `65%..115%`, atordoamento e `+2%` MP/AP).
- [ ] **Expansão Futura (v2.0.2) — Arsenal Vivo Multi-Formato (Entrega 2):** plugar os 3 formatos restantes no enum `ChimericWeaponForm` e expandir o Menu Radial automaticamente para 5 fatias:
  - **Lança (Spear):** `Spine Lance` (*Lança Espinhal* — Estágio 2 + `Tendões de Predador`)
  - **Foice (Scythe):** `Rib Reaper` (*Ceifadora de Costelas* — Estágio 3 + `Fome Vampírica`, com dentes serrilhados no arco da lâmina)
  - **Arco (Bow):** `Tendon Bow` (*Arco de Tendão* — Estágio 3 + `Núcleo Arcano` ou `Olhos Noturnos`)
- [ ] **Expansão Futura de Genomas e Fusões da Quimera *(Pendência planejada)*:** adicionar novos traços de Genoma, novas receitas de Fusões automáticas (com suporte a rolagem/paginação na grade da `ChimeraGenomeScreen`) e novas ativas do `R` em atualizações futuras.

---

## Fase 8 (Futura) — Integração com Apotheosis *(Planejada)*
**Objetivo:** Integrar de forma opcional os sistemas do mod com o ecossistema **Apotheosis** (`Apotheosis`, `Apothic Attributes` e `Apothic Enchanting` na 1.21.1), evitando duplicações/conflitos em modpacks grandes e adicionando sinergias nativas.

- [ ] **`Apothic Attributes`:** harmonizar bônus de ganho de XP, cura/regeneração, esquiva e modificadores de atributos das Relíquias e Raças com os atributos nativos do Apothic Attributes quando presente.
- [ ] **`Apothic Enchanting`:** compatibilizar `Lord of Artifice` (grimório, extração em lote, Descoberta e Sobreforja Suprema) com os limites expandidos e encantamentos do Apothic Enchanting.
- [ ] **`Apotheosis` (World Tiers, Afixos e Gemas):** garantir coexistência limpa com os 20 Gateways (evitando conflito de escalamento em chefes/ondas) e explorar sinergias/recompensas opcionais temáticas sem exigir dependência obrigatória.

---

## Fase 9 (Futura) — Projeto de Entidades Customizadas *(Planejada)*
**Objetivo:** Desenvolver criaturas, invocações e chefes próprios do **Aliran Tensura Additions** usando GeckoLib 4.7.5 (modelos 3D, animações e IA dedicada), expandindo a fauna do mundo, os Gateways temáticos e o ecossistema de predação/absorção de skills.

- [ ] **Bestiário & Chefes Temáticos Próprios:** entidades exclusivas ligadas às linhagens do mod (ex.: feras quiméricas selvagens, construtos autômatos renegados, sombras abissais e sentinelas astrais) integráveis ao *Provão Quimérico* e futuros Gateways.
- [ ] **Integração com Tensura & Quimera:** EP nativo, habilidades equipáveis para mimetismo/predação, drops exclusivos e entradas dedicadas no *Compêndio de Aliran* (Patchouli).

---

## Fase 10 (Futura) — Proposta de Skill: Barreira Física (`Physical Barrier` / *Égide Cinética*) *(Planejada)*
**Objetivo:** Introduzir uma linha de barreira focada em **combate corpo a corpo, impacto cinético e colisão física real**, criando uma identidade própria e complementar à **`Ranged Barrier`** nativa do Tensura (sem duplicá-la ou substituí-la).

- [ ] **Diferenciação clara em relação à `Ranged Barrier` do Tensura:**
  - *`Ranged Barrier` (Tensura nativo):* foco defensivo em bloquear/mitigar **projéteis e ataques à distância/mágicos** ao redor do usuário.
  - *`Barreira Física` (Addon):* foco em **força cinética, golpes corpo a corpo, repulsão e obstrução física no espaço** — ignora/não substitui defesa contra magia pura, permitindo uso complementar sem sobreposição.
- [ ] **Conceito Mecânico (rascunho inicial para refinamento via `/grill-me`):**
  - **Passiva Toggle (*Escudo Cinético*):** reserva própria de integridade (sustentada por Aura/AP) que absorve exclusivamente **dano corpo a corpo, impacto de queda, investidas e knockback**, regenerando fora de combate ou ao aparar golpes.
  - **Modo 1 — *Muralha Tangível / Cúpula Física*:** materializa uma barreira física sólida/colidível no terreno (com durabilidade própria e efeito visual 3D) que bloqueia fisicamente o avanço e investidas de mobs, diferente de uma aura passiva de redução de dano.
  - **Modo 2 — *Aparar Cinético (Parry)*:** janela curta de bloqueio ativo que anula um golpe corpo a corpo, repele/atordoa o atacante e converte parte do impacto absorvido em onda de choque ou Aura.
  - **Modo 3 — *Ruptura Cinética* (ao dominar):** estilhaça a carga restante da barreira em um pulso radial físico que afasta inimigos cercados.
- [ ] **Integração & Balanceamento:** custos em **AP (Aura)** em vez de apenas MP, possível progressão `Extra -> Unique` (ou sinergia com `Multilayer Barrier` do Tensura e `Construto de Magicule`), totalmente configurável em `AliAddonConfig` e documentada no *Compêndio de Aliran*.

---

## Diretrizes Permanentes do Projeto
- **Compatibilidade opcional:** `Gateways to Eternity`, `Tensura: Not Enough Bosses`, `Tensura: Unique Monsters`, `Tensura Skill Wiki` e `Patchouli` devem permanecer dependências opcionais sem causar crash quando ausentes.
- **Configurabilidade:** novos valores de balanceamento, custos, cooldowns e toggles devem ser expostos em `AliAddonConfig` com traduções EN-US e PT-BR.
- **Localização completa:** todo texto voltado ao jogador (skills, comandos, conquistas, wiki e config) deve ser entregue em `en_us.json` e `pt_br.json`.
- **Compilação apenas quando finalizar a etapa:** toda versao precisa ser ajustada antes de compilar, compilar apenas quando permitido