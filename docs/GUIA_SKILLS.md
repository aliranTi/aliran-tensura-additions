# Guia Completo — Aliran Tensura Additions (v1.9.3)

Referência completa de tudo o que o **Aliran Tensura Additions** (`tensura_ali_addon`) adiciona ao Minecraft 1.21.1 (NeoForge) com **Tensura: Reincarnated**: raças iniciais jogáveis, skills intrínsecas, Unique e Ultimate Skills, relíquias Curios em 3 tiers com visuais 3D, 19 desafios de Gateways com travas de progressão, conquistas e comandos.

> **Configuração In-Game:** Quase todos os números, requisitos, custos de MP, recargas, escalonamento de mobs, travas de Gateways e visuais 3D podem ser ajustados dentro do jogo em **Mods -> Aliran Tensura Additions -> Config**.

---

## Índice

1. [Requisitos e Integrações](#1-requisitos-e-integrações)
2. [Raças Iniciais Jogáveis (4 Linhagens — 16 Estágios)](#2-raças-iniciais-jogáveis-4-linhagens--16-estágios)
3. [Skills Intrínsecas (4 Skills)](#3-skills-intrínsecas-4-skills)
4. [As 5 Linhas de Skills Unique e Ultimate (8 Skills)](#4-as-5-linhas-de-skills-unique-e-ultimate-8-skills)
5. [Sistema de Relíquias Curios (9 Relíquias e 7 Materiais)](#5-sistema-de-relíquias-curios-9-relíquias-e-7-materiais)
6. [19 Gateways to Eternity, Escalonamento e Travas](#6-19-gateways-to-eternity-escalonamento-e-travas)
7. [Comandos (`/aliran progress` e `/aliran admin`)](#7-comandos-aliran-progress-e-aliran-admin)
8. [Conquistas (23 Advancements)](#8-conquistas-23-advancements)
9. [Índice de IDs do Mod](#9-índice-de-ids-do-mod)

---

## 1. Requisitos e Integrações

### Dependências Obrigatórias
- **Minecraft:** `1.21.1` (NeoForge)
- **ManasCore:** `4.0.0.2+`
- **Tensura: Reincarnated:** `2.0.1.5+`
- **Curios API:** obrigatória (habilita todos os slots de relíquias e botão de visibilidade 3D)

### Integrações Opcionais (detectadas automaticamente sem causar crash se ausentes)
- **Gateways to Eternity (`gateways`):** carrega os 19 portais balanceados, receitas de pérolas, escalonamento de ondas, tooltips de requisitos ao vivo e drops de materiais de relíquias.
- **TenSura: Not Enough Bosses (`tensura_neb`):** habilita automaticamente os 3 Gateways de chefes Endgame (*Caçada de Carrion*, *Desafio de Rimuru* e *Rainha dos Pesadelos*).
- **Tensura: Unique Monsters (`tr_unique_monsters`):** aplica automaticamente o marcador de Monstro Único nas ondas finais dos portais de horda.
- **Tensura Skill Wiki (`foxablazeaqzl_wiki`):** registra in-game as descrições completas em EN-US/PT-BR, notas de relíquias/portais relacionados e todas as setas de evolução na árvore visual do wiki.

---

## 2. Raças Iniciais Jogáveis (4 Linhagens — 16 Estágios)

Todas as 4 linhagens são adicionadas automaticamente à tela de Reencarnação do Tensura (configurável em `[adapter_race]`, `[construct_race]`, `[shadowborn_race]` e `[astral_race]`) e possuem acompanhamento ao vivo no comando `/aliran progress race`.

### 2.1. O Adaptador (Raça de Desafio — Adaptação Pura)

Raça de desafio focada exclusivamente na linha da Adaptação. Possui **vida máxima propositalmente baixa**, começa muito alta e vai condensando a altura a cada evolução, exibe uma **Roleta Dourada 3D flutuante acima da cabeça** (que gira fisicamente a cada passo de adaptação) e **bloqueia o aprendizado, toggle e ativação de qualquer outra Unique ou Ultimate Skill** além de *Resistência Adaptativa* e *Senhor da Adaptação* (Common, Intrinsic, Extra, Resistências e Nulificações continuam 100% livres).

| Estágio | Raça (ID) | Altura / Vida Base | Skills Intrínsecas | Aceleração / Mitigação Racial | Requisitos de Evolução (Tela de Raça) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | **O Adaptador** (`adapter`) | `1.55x` / `12 HP` | `Pulso Adaptativo` | `-10%` golpes p/ adaptar | *(Raça Inicial)* |
| **2** | **Adaptador Evoluído** (`evolved_adapter`) | `1.35x` / `18 HP` | `Pulso Adaptativo` | `-15%` golpes / `+5%` mitigação ao adaptar | `50.000 EP` + `5 Resistências` + **`Pulso Adaptativo` dominado (`100%`)** |
| **3** | **Adaptador Verdadeiro** (`true_adapter`) | `1.15x` / `40 HP` | **`Resistência Adaptativa`** + `Pulso Adaptativo` | `-22%` golpes / `+8%` mitigação / regen passiva HP+SHP | `300.000 EP` + `7 Resistências` + **Gatilhos de Sobrevivência ao vivo na tela de raça** (`5 Tipos de Dano Distintos`, `3 Sobrevivências Quase Morto <= 20% HP`, `3 Debuffs Simultâneos`) |
| **4** | **Adaptador Ápice** (`apex_adapter`) | `1.00x` / `100 HP` | `Senhor da Adaptação` + `Pulso Adaptativo` | `-30%` golpes / `+12%` mitigação / Espiritual + Divino + Voo + regen HP+SHP | `1.500.000 EP` + Despertar (TDL/Hero) + `Senhor da Adaptação` + `6 Nulificações` |

> **Destaque v1.9.1:** O Adaptador nasce **apenas com `Pulso Adaptativo`** (sem *Resistência Adaptativa* grátis no Estágio 1). A Unique Skill **Resistência Adaptativa** é despertada ao concluir os gatilhos de sobrevivência e evoluir do Estágio 2 para o Estágio 3 (*Adaptador Verdadeiro*).

---

### 2.2. Construto de Magicule (Autômato Tanque — Sinergia de Forja)

Raça inicial de autômato forjado em Magisteel e Magicule, mantendo **altura humana padrão (`1.00x`)** em todos os 4 estágios e exibindo um **Núcleo 3D de Magisteel flutuando nas costas** (evolui em cor e anéis por estágio, pulsa na Sobrecarga de Núcleo e pode ser ocultado em `[construct_race].renderConstructCore`).

#### Imunidades e Contrapesos
- **Imunidades:** imune a Fome, Afogamento (ar infinito debaixo d'água) e Veneno natural.
- **Contrapeso 1 — Corpo Pesado:** redução de velocidade de movimento (`-10%` Estágio 1 -> `-8%` Estágio 2 -> `-5%` Estágio 3 -> `0%` Estágio 4) e afundamento mais rápido na água (Estágios 1–3).
- **Contrapeso 2 — Manutenção de Núcleo:** desativa a regeneração natural gratuita por comida do vanilla (trava a barra de fome em `17`, permitindo correr sempre sem nunca morrer de fome, mas exigindo *Sobrecarga de Núcleo*, poções ou skills de cura para recuperar HP).
- **Contrapeso 3 — Vulnerabilidade a Raio e Corrosão:** nos Estágios 1 e 2, recebe `+25%` de dano Elétrico e Corrosivo até adquirir a respectiva Resistência/Nulificação ou evoluir para o Estágio 3 (*Construto Soberano*).

| Estágio | Raça (ID) | Atributos Principais | Skills Intrínsecas | Mitigação Física / Sinergia Forja | Requisitos de Evolução |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | **Autômato de Magisteel** (`magisteel_automaton`) | `24 HP`, `+35 SHP`, `+6` Armadura, `+2` Tenacidade, `30%` KB Resist, `-10%` Vel. | `Sobrecarga de Núcleo`, `Pain Resistance`, `Poison Resistance` | `-8%` dano físico / `-8%` MP e CD em *Senhor da Forja* | *(Raça Inicial)* |
| **2** | **Golem Arcano** (`arcane_golem`) | `36 HP`, `+90 SHP`, `+10` Armadura, `+4` Tenacidade, `50%` KB Resist, `-8%` Vel. | Estágio 1 + `Strengthen Body` | `-12%` dano físico / `-14%` MP e CD na Forja | `40.000 EP` + `4 Resistências reais` |
| **3** | **Construto Soberano** (`sovereign_construct`) | `65 HP`, `+240 SHP`, `+14` Armadura, `+7` Tenacidade, `75%` KB Resist, `-5%` Vel. | Estágio 2 + `Physical Attack Resistance`, `Steel Strength` | `-16%` dano físico / `-20%` MP e CD na Forja *(supera vulnerabilidade Raio/Corrosão)* | `250.000 EP` + `Strengthen Body` dominada + `7 Resistências reais` |
| **4** | **Autômato Divino** (`divine_automaton`) | `130 HP`, `+600 SHP`, `+20` Armadura, `+10` Tenacidade, `95%` KB Resist, `0%` penal. Vel. | `Sobrecarga de Núcleo`, `Pain/Poison Nullification`, `Physical Attack Resistance`, `Strengthen Body`, `Steel Strength`, `Magic Sense` | `-20%` dano físico / `-28%` MP e CD na Forja / Espiritual + Divino + Voo + regen SHP | `1.500.000 EP` + Despertar (TDL/Hero) + `Steel Strength` dominada + `10 Resistências reais` |

---

### 2.3. Nascido das Sombras (Assassino Ágil — Sinergia de Espaço e Sombras)

Raça inicial furtiva e extremamente ágil (`0.90x -> 1.00x` altura), com partículas sutis de sombra nos pés ao se mover no escuro (sem camada 3D extra), Visão Noturna passiva e forte sinergia com *Soberano das Sombras* e *Senhor das Sombras*.

#### Contrapesos
- **Corpo Etéreo Frágil:** vida máxima (`16 / 22 / 44 / 95 HP`) e armadura base (`0 / 2 / 5 / 9`) reduzidas.
- **Fotossensibilidade:** sob sol direto de dia (e fora do *Domínio da Penumbra*), sofre `+20%` dano, `-10%` velocidade e perde metade da esquiva nos Estágios 1–2 (metade no Estágio 3; imune no Estágio 4).
- **Vulnerabilidade a Sagrado e Fogo:** `+25%` dano Sagrado/Luz e Fogo/Calor nos Estágios 1–2 até adquirir a respectiva resistência ou evoluir ao Estágio 3.

| Estágio | Raça (ID) | Altura / Atributos | Skills Intrínsecas | Esquiva / Sinergia Sombras | Requisitos de Evolução |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | **Nascido das Sombras** (`shadowkin`) | `0.90x` / `16 HP`, `0` Armadura, `+15%` Vel. | `Domínio da Penumbra`, `Darkness Attack Resistance` | `8%` esquiva / `-10%` MP e CD, `+10%` Emboscada | *(Raça Inicial)* |
| **2** | **Espreitador Fantasma** (`phantom_stalker`) | `0.94x` / `22 HP`, `+2` Armadura, `+20%` Vel. | Estágio 1 + **`Shadow Motion`** | `12%` esquiva / `-16%` MP e CD, `+15%` Emboscada | `40.000 EP` + **`Domínio da Penumbra` dominado (`100%`)** + `3 Resistências` |
| **3** | **Senhor Umbral** (`umbral_lord`) | `0.97x` / `44 HP`, `+5` Armadura, `+26%` Vel. | Estágio 2 + **`Spatial Motion`** | `16%` esquiva / `-22%` MP e CD, `+20%` Emboscada *(supera Sagrado/Fogo, metade do sol)* | `250.000 EP` + `Shadow Motion` dominada (ou *Soberano/Senhor das Sombras*) + `6 Resistências` |
| **4** | **Soberano Abissal** (`abyssal_sovereign`) | `1.00x` / `95 HP`, `+9` Armadura, `+32%` Vel. | `Domínio da Penumbra`, `Darkness Nullification`, `Magic Sense` (+ `Shadow`/`Spatial Motion` se não evoluídos) | `22%` esquiva / `-30%` MP e CD, `+25%` Emboscada / Imune ao sol + Espiritual + Divino + Voo + regen SHP no escuro | `1.500.000 EP` + Despertar + `Spatial Motion` dominada (ou *Soberano/Senhor das Sombras*) + `9 Resistências` |

---

### 2.4. Descendente Astral (Magia Pura — Glass Cannon)

Raça inicial focada exclusivamente em **poder mágico e velocidade de encantamento** (altura `1.00x`), exibindo um **Halo/Constelação 3D sutil** girando atrás dos ombros (ocultável em `[astral_race].renderAstralHalo`).

#### Contrapesos e Bônus Estelar
- **Bônus Sob Céu Noturno:** sob o céu aberto à noite, ganha `+15%` Chant Speed e `+0.30` Regen de Magicule extras.
- **Físico Frágil:** vida máxima baixa (`14 / 20 / 38 / 85 HP`), pouca Armadura (`0 / 2 / 5 / 8`) e `-25%` a `-10%` dano físico corpo a corpo.
- **Dependência de Céu:** em cavernas/subsolo fechado (sem ver o céu), perde `-25%` Chant Speed e `-0.35` Regen nos Estágios 1–2 (metade no 3, imune no Estágio 4).
- **Vulnerabilidade Física Corpo a Corpo:** `+20%` dano físico direto corpo a corpo nos Estágios 1–2 até obter *Physical Attack Resistance/Nullification* ou evoluir ao Estágio 3.

| Estágio | Raça (ID) | Atributos Físicos | Bônus Mágicos | Skills Intrínsecas | Requisitos de Evolução |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | **Descendente Astral** (`astral_kin`) | `14 HP`, `0` Armadura, `-25%` Melee | `+25%` Max Magicule, `+0.40` Regen, `+35%` Chant, `-8%` Custo Magias | `Selo Celestial`, `Magic Sense` | *(Raça Inicial)* |
| **2** | **Nascido das Estrelas** (`starborn`) | `20 HP`, `+2` Armadura, `-20%` Melee | `+40%` Max Magicule, `+0.75` Regen, `+60%` Chant, `-14%` Custo Magias | Estágio 1 + `Thought Acceleration` | `45.000 EP` + **`Selo Celestial` dominado (`100%`)** + `3 Resistências` |
| **3** | **Sábio Astral** (`astral_sage`) | `38 HP`, `+5` Armadura, `-15%` Melee | `+60%` Max Magicule, `+1.20` Regen, `+95%` Chant, `-20%` Custo Magias *(supera vuln. melee, metade subsolo)* | Estágio 2 + `Magic Resistance` | `280.000 EP` + `Thought Acceleration` dominada + `6 Resistências` |
| **4** | **Soberano Celestial** (`celestial_sovereign`) | `85 HP`, `+8` Armadura, `-10%` Melee | `+85%` Max Magicule, `+1.80` Regen, `+140%` Chant, `-28%` Custo Magias / Sem penalidade de subsolo + Espiritual + Divino + Voo | `Selo Celestial`, `Magic Sense`, `Thought Acceleration`, `Chant Annulment`, `Magic Nullification` | `1.500.000 EP` + Despertar + `Magic Resistance/Nullification` + `9 Resistências` |

---

## 3. Skills Intrínsecas (4 Skills)

Todas são **Intrinsic Skills reais** equipáveis nos slots normais de skills do Tensura (com cooldown nativo na HUD e progressão de Maestria `0 -> 100`, `+5` por uso — ao dominar em `100%`, reduzem o próprio custo de MP e recarga em `20%`).

| Skill Intrínseca | ID | Origem | Efeito |
| :--- | :--- | :--- | :--- |
| **Pulso Adaptativo** | `tensura_ali_addon:adaptive_pulse` | Intrínseca inicial de *O Adaptador* | Consome `250 * estágio` MP (`45s` CD). Purifica `1 / 2 / 3 / TODOS` os efeitos negativos, concede Resistência I/II (`5 + 2*estágio` s) e cura `5% * estágio` do HP máximo. **Obrigatória dominada (`100%`)** para evoluir para *Adaptador Evoluído*, *Resistência Adaptativa* (fora da raça) e *Senhor da Adaptação*. |
| **Sobrecarga de Núcleo** | `tensura_ali_addon:core_overload` | Intrínseca inicial de *Construto de Magicule* | Consome `300 * estágio` MP (`-15%` com qualquer skill da linha de Forja; `45s` CD). Concede Absorção I–IV, Resistência I–II (`8 + 3*estágio` s), repara `10%–30%` de durabilidade de toda armadura vestida e restaura `12%–28%` de HP e SHP do núcleo. |
| **Domínio da Penumbra** | `tensura_ali_addon:umbral_domain` | Intrínseca inicial de *Nascido das Sombras* | Consome `250 * estágio` MP (`-15%` com *Soberano/Senhor das Sombras*; `40s` CD). Cria aura de escuridão (`8–14` blocos, `8–14s`) que cega/retarda inimigos, anula penalidades solares e dá `+10%–24%` esquiva e `+15%–40%` dano. **Obrigatória dominada (`100%`)** para evoluir para *Espreitador Fantasma*. |
| **Selo Celestial** | `tensura_ali_addon:celestial_seal` | Intrínseca inicial de *Descendente Astral* | Consome `300 * estágio` MP (`18s` CD). Dispara feixe astral perfurante (`28–46` blocos) com dano mágico escalado com `Max Magicule`, aplicando Brilho e **Vulnerabilidade Mágica** (`+20%–45%` dano mágico recebido por `10–16s`). **Obrigatória dominada (`100%`)** para evoluir para *Nascido das Estrelas*. |

---

## 4. As 5 Linhas de Skills Unique e Ultimate (8 Skills)

| Linha | Unique Skill | Ultimate Skill |
| :--- | :--- | :--- |
| **1. Adaptação** | Resistência Adaptativa (`adaptive_resistance`) | Senhor da Adaptação (`lord_of_adaptation`) |
| **2. Possessão** | Possessão Usurpadora (`usurping_possession`) | Senhor da Possessão (`lord_of_possession`) |
| **3. Comando** | *(Fusão de `Commander` + `Spearhead`)* | Senhor do Comando (`lord_of_command`) |
| **4. Espaço e Sombras** | Soberano das Sombras (`shadow_sovereign`) | Senhor das Sombras (`lord_of_shadows`) |
| **5. Forja e Criação** | *(Evolução de `Godly Craftsman`)* | Senhor da Forja (`lord_of_artifice`) |

---

### 4.1. Linha da Adaptação

#### Unique Skill: Resistência Adaptativa (`tensura_ali_addon:adaptive_resistance`)
- **Como obter:**
  1. **Reencarnação:** disponível no sorteio inicial de Unique Skills (configurável).
  2. **Raça O Adaptador:** despertada automaticamente ao evoluir do Estágio 2 (*Adaptador Evoluído*) para o Estágio 3 (*Adaptador Verdadeiro*) após cumprir os gatilhos de sobrevivência na tela de raça.
  3. **Evolução de `Pulso Adaptativo` (outras raças):** dominar `Pulso Adaptativo` (`100%`) **e** concluir **todos** os 4 gatilhos habilitados na config (`3 Resistências reais`, `5 Tipos de Dano Distintos`, `3 Sobrevivências Quase Morto <= 20% HP` e `3 Efeitos Negativos Simultâneos`).
- **Passiva (`[Toggle]`):** adapta-se a danos e debuffs recebidos (`60 golpes` por Resistência, `80 ticks` de cooldown por tipo, `300 MP` por passo, `-5%` dano no golpe que adapta). Desbloqueia **apenas Resistências reais** (não evolui para Nulificações). Exibe a **Roleta 3D de Adaptação** acima da cabeça de qualquer jogador que a possua ativa.
- **Modos ativos:**
  - *Status da Adaptação:* lista Resistências/Nulificações, maestria e adaptações em andamento.
  - *Evoluir: Senhor da Adaptação:* executa a evolução manual quando os requisitos estiverem completos.

#### Ultimate Skill: Senhor da Adaptação (`tensura_ali_addon:lord_of_adaptation`)
- **Requisitos de evolução:**
  1. `Resistência Adaptativa` dominada (`100%`)
  2. `Pulso Adaptativo` dominado (`100%`)
  3. Despertar (`True Demon Lord` ou `True Hero`)
  4. `1.000.000 EP`
  5. `12 Resistências reais do Tensura`
- **Passiva (`[Toggle]`):** desbloqueia Resistências em `25 golpes` e evolui Resistências para **Nulificações reais** em `65 golpes` (`1.000 MP` por passo), reduz dano do golpe que adapta em `15%` e cura `2%` do HP máximo a cada Resistência/Nulificação concluída.
- **Modos ativos:**
  - *Status da Adaptação*
  - *Surto de Adaptação* (`100.000 MP`, `300s` CD): evolui imediatamente `1` Resistência em andamento (ou elegível) para Nulificação.

---

### 4.2. Linha da Possessão

#### Unique Skill: Possessão Usurpadora (`tensura_ali_addon:usurping_possession`)
- **Requisitos (desbloqueio automático):**
  1. `Possession` dominada (`100%`)
  2. `Absorb and Dissolve` dominada (`100%`)
  3. `Demon Lord Seed` ou `Hero Egg` (ou Despertar)
  4. `200.000 EP`
  5. Skills extras desbloqueadas: `Sage`, `Paralysing Breath` (Evil Centipede) e `Poisonous Breath` (Tempest Serpent)
- **Efeitos:** segue as regras da `Possession` com alcance de `8 blocos`, tetos de `1.500 HP` / `150 Ataque`, custo `1.000 MP` (`10s` CD; voltar ao corpo original é grátis e o corpo abandonado é **permanente** por padrão), **absorvendo permanentemente** todas as skills não-Unique, não-Ultimate e não-Resistências do alvo.
- **Modos ativos:** *Possessão Usurpadora* e *Evoluir: Senhor da Possessão*.

#### Ultimate Skill: Senhor da Possessão (`tensura_ali_addon:lord_of_possession`)
- **Requisitos:**
  1. `Possessão Usurpadora` dominada (`100%`)
  2. Despertar (`True Demon Lord` ou `True Hero`)
  3. `1.000.000 EP`
  4. `10 skills` absorvidas permanentemente usando `Possessão Usurpadora`
  5. Extra Skill `Body Double` desbloqueada
- **Efeitos:** possui quase qualquer ser vivo ou espiritual — **incluindo chefes e alvos `NO_POSSESSION`** — em até `15 blocos` (HP `<= 50%`, SHP `<= 50%` ou EP `<= 100%` do seu máximo; atravessa `Spiritual Attack Nullification` com limiares pela metade; tetos de `5.000 HP` / `500 Ataque`, `5.000 MP`, `10s` CD, corpo permanente). Absorve permanentemente **todas as skills do alvo** (incluindo Unique Skills), exceto Resistências/Nulificações e Ultimate Skills.
- **Modos ativos:** *Possessão Espiritual* (2 etapas) e *Possessão Direta* (em 1 clique sem entrar em Forma Espiritual).

---

### 4.3. Linha do Comando

#### Ultimate Skill: Senhor do Comando (`tensura_ali_addon:lord_of_command`)
- **Requisitos (fusão automática):**
  1. `Commander` dominada (`100%`)
  2. `Spearhead` desbloqueada *(não exige maestria)*
  3. Despertar (`True Demon Lord` ou `True Hero`)
  4. `1.000.000 EP`
- **Passiva (`[Toggle]` — Aura de Guerra Soberana):** velocidade de encantamento `2.5x`, Aceleração de Pensamento, Degradação de Resistência `+2.0`, Esquiva Física/Projétil `+15%`, Negação de Esquiva `+60%`; irradia `Spearhead` + `Inspiração II` (`III` dominada) para aliados e subordinados em `35 blocos`; herda automaticamente skills elegíveis (não-Ultimate) de subordinados caídos em até `35 blocos`.
- **Modos ativos:**
  - *Comando de Formação* (Ficar / Seguir / Vagar / Escudo Humano; `Shift` envia comando direcionado)
  - *Comando de Alvo*
  - *Dominação de Pensamento*
  - *Chamado Soberano* (`50.000 MP`, `90s` CD): cura `15%` do HP máximo, purifica debuffs e fortalece você e aliados próximos por `20s`.

---

### 4.4. Linha de Espaço e Sombras

#### Unique Skill: Soberano das Sombras (`tensura_ali_addon:shadow_sovereign`)
- **Requisitos (desbloqueio automático):**
  1. `Shadow Motion` dominada (`100%`)
  2. `Spatial Motion` dominada (`100%`)
  3. `Black Flame` desbloqueada
  4. `Demon Lord Seed` ou `Hero Egg` (ou Despertar)
  5. `350.000 EP`
- **Passiva (`[Toggle]` — Véu das Sombras):** Visão Noturna, bônus de velocidade e esquiva (amplificados no escuro/sombra). O 1º ataque em até `3s` ao sair da sombra ativa **Emboscada das Sombras (`+35%` dano)**.
- **6 Modos ativos:**
  1. *Caminhada Sombria (Segurar):* entra nas sombras sem sufocar nem restrição de luz (`60 MP/s`).
  2. *Passo das Sombras:* teleporta atrás do alvo mirado (`18 blocos`, `60 MP`).
  3. *Armazenamento Sombrio:* guarda subordinados, aliados, humanos e invocações (`15 blocos`).
  4. *Salto Espacial:* blink curto (`24 blocos`; `36` dominada).
  5. *Warp / Portal Espacial:* menu nativo de Mobilidade Espacial (`+4` Pontos de Warp, Warp/Portal, Viagem Dimensional ao dominar, carga `30t`, `10s` CD, custo `80%`).
  6. *Evoluir (Senhor das Sombras).*

#### Ultimate Skill: Senhor das Sombras (`tensura_ali_addon:lord_of_shadows`)
- **Requisitos:**
  1. `Soberano das Sombras` dominada (`100%`)
  2. `Spatial Domination` dominada (`100%`) *(mantida após a evolução)*
  3. Despertar (`True Demon Lord` ou `True Hero`)
  4. `1.500.000 EP`
- **Passiva (`[Toggle]` — Véu Abissal e Descanso Sombrio):** aprimora velocidade/esquiva, **Emboscada Abissal (`+60%` dano + Cegueira e Lentidão II)** e **cura passivamente subordinados descansando nos itens de Armazenamento Sombrio (`2.5%` HP/SHP a cada 2s)**.
- **6 Modos ativos:**
  1. *Caminhada Abissal (Segurar)* (`40 MP/s`)
  2. *Passo Abissal das Sombras* (`32 blocos`, `40 MP`)
  3. *Armazenamento Sombrio* (`25 blocos`)
  4. *Exército das Sombras:* Pressionar recolhe todos os aliados/subordinados em `40 blocos`; **`Agachar + Pressionar`** desdobra todo o exército armazenado de uma vez.
  5. *Salto Espacial* (`48 blocos`; `72` dominada)
  6. *Domínio de Warp Espacial* (`+8` Pontos de Warp, Viagem Dimensional, carga `5t` / `0t` dominada, `3s` CD, custo `50%`).

---

### 4.5. Linha de Forja e Criação

#### Ultimate Skill: Senhor da Forja (`tensura_ali_addon:lord_of_artifice`)
- **Requisitos (desbloqueio automático):**
  1. `Godly Craftsman` dominada (`100%`)
  2. Despertar (`True Demon Lord` ou `True Hero`)
  3. `1.500.000 EP`
  - Substitui `Researcher` e `Godly Craftsman`, migrando automaticamente todos os encantamentos do Grimório e todos os itens do Armazenamento Espacial.
- **Maestria 100% pelo Catálogo de Encantamentos:** a maestria depende **exclusivamente** de quantos encantamentos válidos (vanilla + Tensura + mods, excluindo maldições e blacklist) você desbloqueou no Grimório. Atingir **100%** libera a **Sobreforja Suprema** e corta pela metade o cooldown da Descoberta e os custos de MP dos modos ativos.
- **6 Modos ativos:**
  1. *Armazenamento Espacial:* `108 slots` (4 páginas) x `512` itens por pilha, com bancada e fornalha integradas.
  2. *Mesa de Encantamento:* GUI nativa do Researcher (`+3` nível bônus máximo, `1%` chance de maldição por gravação).
  3. *Descoberta de Encantamento (`Agachar`: Radar do Grimório):*
     - **Pressionar:** descobre `1` encantamento aleatório sem repetição (Nv. 1) direto no Grimório (`15.000 MP`, `20 min` CD; aos 100%, custa `7.500 MP` / `10 min` CD e sobe `+1` nível de um encantamento armazenado até `+3`).
     - **`Agachar + Pressionar`:** aciona o **Radar do Grimório** (`0 MP`, `0 CD`), mostrando progresso (`X/Y`, `%`) e até 5 exemplos de encantamentos pendentes.
  4. *Reparo Arcano (`Agachar`: Sobreforja Suprema):*
     - **Pressionar:** repara 100% do item na mão principal e zera penalidade de bigorna (`2.500 MP`, `15s` CD).
     - **`Agachar + Pressionar` (aos 100% Maestria):** **Sobreforja Suprema** — sobe `+1` nível em encantamentos compatíveis (até `+4` acima do máximo natural), purifica maldições, repara e zera bigorna (`25.000 MP`, `120s` CD).
  5. *Análise de Forja (`Agachar`: Lote de Livros):*
     - **Pressionar:** extrai encantamentos do item/livro na mão principal direto para o Grimório (`1.000 MP`, `3s` CD).
     - **`Agachar + Pressionar`:** **Extração em Lote** — varre o inventário principal atrás de Livros Encantados, absorve encantamentos novos/superiores direto pro Grimório, transforma livros esvaziados em Livro comum e para com segurança se faltar MP.
  6. *Oficina (`Agachar`: Ferraria Vanilla):*
     - **Pressionar:** abre a **Bancada de Ferreiro do Tensura** portatilmente.
     - **`Agachar + Pressionar`:** abre a **Mesa de Ferraria do Vanilla**.

---

## 5. Sistema de Relíquias Curios (9 Relíquias e 7 Materiais)

Todas as 9 Relíquias possuem **modelos 3D renderizados no jogador** (respeitam automaticamente o botão de visibilidade do Curios e podem ser desligadas em `[relics].renderEquippedRelics`).

> **Regra de Exclusividade dos Tiers:**
> - **Tier 1 (6 Relíquias Básicas):** podem ser combinadas livremente entre si ou com a Coroa dos Portais.
> - **Tier 2 (2 Relicários Intermediários):** podem ser usados **juntos entre si**, mas **NÃO podem** ser equipados ao mesmo tempo com Relíquias Básicas nem com a Coroa dos Portais.
> - **Tier 3 (Coroa dos Portais):** relíquia final fundida sem efeitos colaterais.

### Tier 1 — 6 Relíquias Básicas (Alto Poder + Drawback)

| Relíquia | Slot Curios | Bônus | Efeito Colateral (Drawback) | Material Principal |
| :--- | :--- | :--- | :--- | :--- |
| **Amuleto da Adaptação** (`adaptation_charm`) | `charm` | `-10%` golpes para adaptar Resistências e Nulificações | `+100%` todo dano recebido (2x dano) | *Essência Adaptativa* |
| **Selo do Usurpador** (`usurper_seal`) | `ring` | Remove exigência de enfraquecer HP/SHP na Possessão + `+4` blocos de alcance | `+50%` custo de MP na Possessão | *Fragmento do Usurpador* |
| **Insígnia do Soberano** (`sovereign_insignia`) | `necklace` | `+15` blocos aura de Comando, `-25%` recarga Chamado Soberano, `+15%` Chant Speed | `-35%` Dano de Ataque pessoal e `+35%` MP no Chamado | *Emblema do Soberano* |
| **Núcleo de Magicule Concentrado** (`condensed_magicule_core`) | `charm` | `+25%` Max Magicule e Aura, `+50%` Regeneração Magicule e Aura | `-50%` Vida Máxima | *Cristal de Magicule Bruto* |
| **Manto Umbral** (`umbral_cloak`) | `back` | `+8` blocos Armaz./Exército Sombrio, `-15%` MP Sombra/Warp, `-20%` CD Warp, `+10%` dano e `+1s` na Emboscada, `+35%` cura na sombra | `+20%` dano sob luz solar direta e `-15%` Armadura | *Fragmento Umbral* |
| **Luvas da Forja** (`artifice_gauntlets`) | `hands` | `-30%` CD Descoberta/Sobreforja, `-25%` MP na Forja, `+40%` XP ganho | `+25%` MP em outras skills do mod e `-20%` Velocidade de Ataque | *Núcleo da Forja* |

### Tier 2 — 2 Relicários Intermediários (100% dos Bônus + 50% dos Drawbacks)

| Relíquia | Slot Curios | Fusão (Receita) | Efeito |
| :--- | :--- | :--- | :--- |
| **Relicário do Eclipse** (`eclipse_reliquary`) | `belt` | *Selo do Usurpador* + *Manto Umbral* + *Núcleo de Magicule* | **100%** dos bônus das 3 relíquias com apenas **50%** dos efeitos colaterais de cada uma. |
| **Relicário da Forja Soberana** (`sovereign_forge_reliquary`) | `bracelet` | *Amuleto da Adaptação* + *Insígnia do Soberano* + *Luvas da Forja* | **100%** dos bônus das 3 relíquias com apenas **50%** dos efeitos colaterais de cada uma. |

### Tier 3 — Relíquia Final (Sem Drawbacks)

| Relíquia | Slot Curios | Receita | Efeito |
| :--- | :--- | :--- | :--- |
| **Coroa dos Portais** (`gateway_sovereign_crown`) | `head` | *Relicário do Eclipse* + *Relicário da Forja Soberana* + *Coração dos Portais* + *Pure Magisteel Blocks* | Combina versões equilibradas de **todas as 6 linhas** (`-5%` golpes adaptação; `+2` blocos e `+25%` tolerância HP/SHP na possessão; `+8` blocos aura / `-12%` CD Chamado / `+10%` Chant; `+4` blocos / `-8%` MP / `-10%` Warp CD / `+5%` Emboscada / `+18%` cura sombra; `-15%` CD Forja / `-12%` MP Forja / `+20%` XP; `+12%` Max EP/Aura, `+25%` regen, `+4` Armadura, `+3` Tenacidade) com **ZERO efeitos colaterais**. |

### 7 Materiais Exclusivos e Onde Farmar

| Material | ID | Gateways onde dropa |
| :--- | :--- | :--- |
| **Essência Adaptativa** | `adaptive_essence` | *Caçada da Floresta*, *Enxame de Aranhas*, *Alcateia de Direwolves*, *Horda da Floresta*, *Ninho Venenoso* |
| **Fragmento do Usurpador** | `usurper_fragment` | *Patrulha Goblin*, *Incursão Orc*, *Matilha de Barghest*, *Bando Lizardman*, *Desastre Orc* |
| **Emblema do Soberano** | `sovereign_crest` | *Retaliação de Dwargon*, *Desafio dos Outromundanos*, *Julgamento de Hinata* |
| **Cristal de Magicule Bruto** | `raw_magicule_crystal` | *Maré de Slimes*, *Santuário Elemental*, *Forja do Colosso Elemental* |
| **Fragmento Umbral** | `umbral_shard` | *Enxame de Aranhas*, *Matilha de Barghest*, *Alcateia de Direwolves*, *Ninho Venenoso*, *Desafio dos Outromundanos*, *Rainha dos Pesadelos* |
| **Núcleo da Forja** | `artifice_core` | *Retaliação de Dwargon*, *Forja do Colosso Elemental*, *Desastre Orc*, *Santuário Elemental*, *Desafio dos Outromundanos*, *Julgamento de Hinata*, *Desafio de Rimuru* |
| **Coração dos Portais** | `gateway_heart` | *Forja do Colosso Elemental* (50%), *Julgamento de Hinata* (50%), *Caçada de Carrion*, *Desafio de Rimuru*, *Rainha dos Pesadelos* |

---

## 6. 19 Gateways to Eternity, Escalonamento e Travas

### Como funciona o Sistema de Gateways
- **Escalonamento garantido:** mobs dos portais recebem multiplicadores progressivos de HP, Ataque, EP/SHP, Armadura, Tenacidade, Resistências e skills de combate por onda (totalmente configurável em `[gateways]`).
- **Loots por onda:** todas as ondas dão caches de tesouro progressivos (`Horde`, `Elite`, `Endgame`) além de loots temáticos do Tensura e materiais de Relíquias na conclusão.
- **Trava Global por Conquista e Cadeia (`[gateways].gatewayAdvancementLockEnabled`, padrão `true`):**
  - Passar o mouse sobre qualquer **Pérola de Gateway** exibe ao vivo `[Liberado]` ou `[Travado]` junto do checklist colorido de conquistas e portais pré-requisitos.
  - Desligar essa única configuração libera todos os 19 Gateways imediatamente.

### Grupo 1 — 9 Portais de Horda (com Monstro Único na onda final)

| Portal | ID | Chefe Final | Conquista(s) do Tensura | Gateway Pré-requisito |
| :--- | :--- | :--- | :--- | :--- |
| **Patrulha Goblin** | `goblin_patrol` | Unique Goblin Chief | `tensura:empowerment` | — |
| **Caçada da Floresta** | `forest_hunt` | Unique Blade Tiger | `tensura:getcha_better_leathers` | — |
| **Alcateia de Direwolves** | `direwolf_pack` | Star Wolf (Tempest Star Wolf) | `tensura:hear_me_direwolves` | — |
| **Enxame de Aranhas** | `spider_swarm` | Unique Black Spider | `tensura:arachnophobic` | — |
| **Incursão Orc** | `orc_raiders` | Unique Orc | `tensura:b_rank` | — |
| **Matilha de Barghest** | `barghest_pack` | Unique Barghest | `tensura:monster_tamer` | — |
| **Bando Lizardman** | `lizardman_warband` | Unique Lizardman | `tensura:a_rank` | `orc_raiders` |
| **Horda da Floresta** | `creature_horde` | Unique Giant Bear | `tensura:vigilant` | — |
| **Ninho Venenoso** | `venom_nest` | Unique Tempest Serpent | `tensura:hiss_tory` | — |

### Grupo 2 — 7 Portais de Chefes e Facções (Tensura Base)

| Portal | ID | Chefe / Destaques | Conquista(s) do Tensura | Gateway(s) Pré-requisito |
| :--- | :--- | :--- | :--- | :--- |
| **Maré de Slimes** | `slime_surge` | Slimes + Metal Slimes -> **Supermassive Slime** | `tamed_a_slime`, `a_rank` | — |
| **Retaliação de Dwargon** | `dwargon_trial` | Anões armados -> **Gazel Dwargo** | `high_magisteel` | — |
| **Forja do Colosso Elemental** | `colossus_forge_trial` | Metal Slimes -> Anões Prata -> Armorsaurus -> **Elemental Colossus** | `spirit_protector` | — |
| **Desastre Orc** | `orc_disaster_trial` | Orcs + Orc Lords -> **Orc Disaster** | `eat_or_be_eaten` | `orc_raiders` |
| **Santuário Elemental** | `elemental_sanctum` | Undine -> Sylphide -> War Gnome -> Ifrit -> **Akash** | `conqueror_of_flames`, `labyrinth` | — |
| **Desafio dos Outromundanos** | `otherworlder_gauntlet` | Otherworlders -> Shizu -> **Ifrit** | `master_unique_skill`, `s_rank` | `orc_disaster_trial`, `dwargon_trial` |
| **Julgamento de Hinata** | `hinata_judgment` | Espíritos Elementais -> **Hinata Sakaguchi** | `great_saint_of_the_west`, `higher_form`, `s_rank` | `otherworlder_gauntlet`, `elemental_sanctum` |

### Grupo 3 — 3 Portais Endgame (`TenSura: Not Enough Bosses`)

| Portal | ID | Chefe Final | Conquista(s) do Tensura | Gateway(s) Pré-requisito |
| :--- | :--- | :--- | :--- | :--- |
| **Caçada de Carrion** | `carrion_hunt` | Bestas -> **Carrion** | `higher_form`, `ruler_of_the_skies` | `hinata_judgment` |
| **Desafio de Rimuru** | `rimuru_challenge` | Aliança de Tempest -> **Rimuru (Ogre Fight)** | `higher_form`, `ss_rank`, `ruler_of_monster` | `slime_surge`, `hinata_judgment` |
| **Rainha dos Pesadelos** | `luminous_nightmare` | Daemons -> **Luminous Valentine** | `higher_form`, `ss_rank`, `hell` | `hinata_judgment`, `carrion_hunt` |

---

## 7. Comandos (`/aliran progress` e `/aliran admin`)

### Comandos do Jogador (disponíveis sem OP)
- `/aliran progress` ou `/aliran progress all` — visão geral completa (raça atual se for do mod, todas as 5 linhas de skills, resumo de Relíquias `Obtidas/Equipadas` e resumo de Gateways `Concluídos/Liberados/Travados`).
- `/aliran progress race` — estágio atual, bônus raciais e checklist da próxima evolução de *O Adaptador* ou *Construto de Magicule*.
- `/aliran progress adaptation` — checklist da linha da Adaptação (`Pulso Adaptativo`, gatilhos, `Resistência Adaptativa` e `Senhor da Adaptação`).
- `/aliran progress possession` — checklist de `Possessão Usurpadora` e `Senhor da Possessão`.
- `/aliran progress command` — checklist de `Senhor do Comando`.
- `/aliran progress shadow` — checklist de `Soberano das Sombras` e `Senhor das Sombras`.
- `/aliran progress artifice` — checklist de `Senhor da Forja` e progresso do Grimório (`X/Y`, `%`).
- `/aliran progress relics` — lista todas as 9 Relíquias por tier (`Equipada` / `No Inventário` / faltante) e todos os 7 materiais com contagem no inventário e Gateways de origem.
- `/aliran progress gateways` — lista os 19 Gateways com status `[Concluído]`, `[Liberado]` ou `[Travado: requisitos faltantes]`.

### Comandos de Administração e Testes (OP Nível 2)
- `/aliran admin unlock_reqs <linha> [player]` — completa requisitos de evolução de: `adaptation`, `possession_unique`, `possession_ultimate`, `command`, `shadow_unique`, `shadow_ultimate`, `artifice`, `adapter_race`, `construct_race`, `shadowborn_race`, `astral_race` ou `all`.
- `/aliran admin artifice unlock_all [level] [player]` — desbloqueia todos os encantamentos válidos do Grimório no nível escolhido (leva Maestria direto a 100%).
- `/aliran admin artifice max_all [player]` — eleva todos os encantamentos do Grimório ao nível bônus máximo.
- `/aliran admin artifice boost_all <amount> [player]` — soma `+N` níveis em todos os encantamentos armazenados.
- `/aliran admin artifice add <enchantment> <level> [player]` — adiciona um encantamento específico ao Grimório.
- `/aliran admin artifice clear_cooldowns [player]` — zera cooldowns do *Senhor da Forja*.
- `/aliran admin skill grant <skill|all> [mastered] [player]` — entrega qualquer skill do mod (incluindo `adaptive_pulse` e `core_overload`), opcionalmente já dominada.
- `/aliran admin skill reset_cooldowns [player]` — zera todas as recargas das skills do mod.
- `/aliran admin relics give_all [player]` / `give_materials [player]` — entrega todas as 9 Relíquias ou 16x de todos os 7 materiais.
- `/aliran admin gateways complete_all [player]` / `reset [player]` — marca todos os Gateways ativos como concluídos ou reseta o progresso.

---

## 8. Conquistas (23 Advancements)

Aba própria **Aliran Tensura Additions** com sincronização automática no login e em tempo real (recompensas apenas em XP vanilla):

- **Raiz:** `Aliran Tensura Additions` (`root`)
- **Linha de Adaptação:** `Instinto Adaptativo` (`adaptive_resistance`) -> `Soberano da Adaptação` (`lord_of_adaptation`)
- **Linha de Possessão:** `Usurpador de Corpos` (`usurping_possession`) -> `Senhor dos Receptáculos` (`lord_of_possession`)
- **Linha de Comando:** `Comandante Supremo` (`lord_of_command`)
- **Linha de Sombras:** `Soberano das Sombras` (`shadow_sovereign`) -> `Monarca do Abismo` (`lord_of_shadows`)
- **Linha de Forja:** `Soberano da Forja` (`lord_of_artifice`) -> `Grimório Onisciente` (`artifice_grimoire_complete`)
- **Raça O Adaptador:** `Caminho da Adaptação Pura` (`adapter_origin`) -> `Ápice da Evolução` (`apex_adapter`)
- **Raça Construto de Magicule:** `Coração de Magisteel` (`construct_origin`) -> `Autômato Divino` (`divine_automaton`)
- **Raça Nascido das Sombras:** `Filho da Penumbra` (`shadowborn_origin`) -> `Soberano Abissal` (`abyssal_sovereign`)
- **Raça Descendente Astral:** `Filho das Estrelas` (`astral_origin`) -> `Soberano Celestial` (`celestial_sovereign`)
- **Relíquias:** `Poder com Preço` (`first_relic`) -> `Relicário Temperado` (`intermediate_reliquary`) -> `Soberano dos Portais` (`crown_of_gateways`)
- **Gateways:** `Conquistador de Portais` (`gateway_conqueror` — 5 portais) -> `Mestre de Todos os Portais` (`gateway_master` — todos os 16 portais base)

---

## 9. Índice de IDs do Mod

### Raças (`tensura_ali_addon:`)
- `adapter`, `evolved_adapter`, `true_adapter`, `apex_adapter`
- `magisteel_automaton`, `arcane_golem`, `sovereign_construct`, `divine_automaton`
- `shadowkin`, `phantom_stalker`, `umbral_lord`, `abyssal_sovereign`
- `astral_kin`, `starborn`, `astral_sage`, `celestial_sovereign`

### Skills (`tensura_ali_addon:`)
- **Intrinsic:** `adaptive_pulse`, `core_overload`, `umbral_domain`, `celestial_seal`
- **Unique:** `adaptive_resistance`, `usurping_possession`, `shadow_sovereign`
- **Ultimate:** `lord_of_adaptation`, `lord_of_possession`, `lord_of_command`, `lord_of_shadows`, `lord_of_artifice`

### Itens — Relíquias e Materiais (`tensura_ali_addon:`)
- **Relíquias:** `adaptation_charm`, `usurper_seal`, `sovereign_insignia`, `condensed_magicule_core`, `umbral_cloak`, `artifice_gauntlets`, `eclipse_reliquary`, `sovereign_forge_reliquary`, `gateway_sovereign_crown`
- **Materiais:** `adaptive_essence`, `usurper_fragment`, `sovereign_crest`, `raw_magicule_crystal`, `umbral_shard`, `artifice_core`, `gateway_heart`
