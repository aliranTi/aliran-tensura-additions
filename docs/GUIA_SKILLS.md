# Guia de Skills e Portais — Aliran Tensura Additions (v1.2.0)

Guia completo de como desbloquear, evoluir e usar todas as **Unique Skills** e **Ultimate Skills** adicionadas pelo **Aliran Tensura Additions** (`tensura_ali_addon`).

> **Dica:** Todos os números, requisitos opcionais, custos de MP, alcances e recargas deste guia podem ser ajustados diretamente dentro do jogo em **Mods → Aliran Tensura Additions → Config**.

---

## Visão Geral das Linhas de Evolução

| Linha | Pré-Evolução (Unique) | Evolução Final (Ultimate) |
| :--- | :--- | :--- |
| **Adaptação** | Resistência Adaptativa (`tensura_ali_addon:adaptive_resistance`) | Senhor da Adaptação (`tensura_ali_addon:lord_of_adaptation`) |
| **Possessão** | Possessão Usurpadora (`tensura_ali_addon:usurping_possession`) | Senhor da Possessão (`tensura_ali_addon:lord_of_possession`) |
| **Comando** | *(Fusão de `Commander` + `Spearhead` do Tensura)* | Senhor do Comando (`tensura_ali_addon:lord_of_command`) |

---

## 1. Linha da Adaptação

### Unique Skill: Resistência Adaptativa (`tensura_ali_addon:adaptive_resistance`)

#### Como conseguir (gatilhos naturais no Survival)
A skill desperta automaticamente ao cumprir **qualquer um** dos 4 gatilhos abaixo (por padrão, no modo Sobrevivência; pode ser habilitado no Criativo na config):

1. **Acúmulo de Resistências:** Desbloquear **3 Resistências reais do Tensura** (ex.: Resistência a Fogo, Veneno, Dor etc.).
2. **Variedade de Danos:** Sobreviver a **5 tipos/categorias distintas de dano** (ex.: físico, fogo, queda, veneno, afogamento, magia etc.).
3. **Sobreviver à Beira da Morte:** Sobreviver **3 vezes** a golpes que deixem sua vida em **20% ou menos** (com intervalo mínimo de 10 segundos entre contagens).
4. **Sobrecarga de Debuffs:** Ficar afetado por **3 efeitos negativos simultâneos** (ex.: Veneno + Lentidão + Fraqueza ao mesmo tempo).

> O progresso dos gatilhos é salvo mesmo se você morrer ou trocar de dimensão.

#### O que faz
- Enquanto ligada (**toggle ON**, ativada automaticamente ao aprender), adapta-se passivamente aos danos e efeitos de status recebidos (com cooldown de **2 segundos / 40 ticks** por tipo de resistência):
  - Desbloqueia **apenas Resistências reais** do Tensura após **25 golpes** daquele tipo (**não evolui para Nulificações** — Nulificações são exclusivas do `Senhor da Adaptação`).
  - Reduz em **15%** o dano do golpe que aciona uma etapa de adaptação.
- **Modos ativos:**
  - **Status da Adaptação:** mostra no chat quantas Resistências/Nulificações você já tem, seu progresso atual e sua maestria para evolução.
  - **Evoluir: Senhor da Adaptação:** tenta evoluir manualmente para a Ultimate.

---

### Ultimate Skill: Senhor da Adaptação (`tensura_ali_addon:lord_of_adaptation`)

#### Como conseguir
- **Evolução manual:** Use o modo **Evoluir: Senhor da Adaptação** da `Resistência Adaptativa` quando cumprir o requisito:
  - **Padrão:** ter a `Resistência Adaptativa` **masterizada (100/100)** **OU** despertar como **True Demon Lord / True Hero**.
  - *(Na config, você pode alterar `Evoluir Apenas com Maestria` para exigir **ambos** ao mesmo tempo).*
- **Evolução automática:** Se você já tiver a `Resistência Adaptativa` **masterizada** no momento em que despertar como **True Demon Lord** ou **True Hero**, ela evolui automaticamente.
- Substitui a `Resistência Adaptativa` mantendo todas as suas Resistências, Nulificações e progresso parcial intactos.

#### O que faz
- Desbloqueia Resistências reais após **8 golpes** e evolui Resistências desbloqueadas para **Nulificações** após **20 golpes adicionais**.
- Reduz em **35%** o dano dos golpes que acionam adaptação.
- Cura **5% da vida máxima** sempre que conclui uma nova Resistência ou Nulificação.
- **Modos ativos:**
  - **Status da Adaptação:** exibe seu resumo completo de adaptações.
  - **Surto de Adaptação** (`10.000 MP`, recarga de `60s`): evolui instantaneamente suas Resistências em progresso (ou uma elegível) direto para Nulificação.

---

## 2. Linha da Possessão

### Unique Skill: Possessão Usurpadora (`tensura_ali_addon:usurping_possession`)

#### Como conseguir
Desbloqueia **automaticamente** assim que você cumprir **todos** os requisitos abaixo *(todos ajustáveis na tela de Config do jogo)*:
1. **Possession** (`tensura:possession`) **masterizada**;
2. **Absorb and Dissolve** (`tensura:absorb_dissolve`) **masterizada**;
3. Ser **Demon Lord Seed** ou **Hero Egg** *(ou já ser True Demon Lord / True Hero)*;
4. Ter pelo menos **200.000 EP**;
5. Ter desbloqueado as seguintes **Skills Extras / de mobs específicos** *(lista editável na config)*:
   - **Sage** (`tensura:sage`)
   - **Paralysing Breath** (`tensura:paralysing_breath` — Evil Centipede)
   - **Poisonous Breath** (`tensura:poisonous_breath` — Tempest Serpent)

- Substitui a `Possession` base mantendo `Absorb and Dissolve` e preservando o vínculo com o seu `OriginalBody` caso você já esteja em Forma Espiritual.

#### O que faz
- Segue a mesma linha e regras de elegibilidade da `Possession` base (entrar em Forma Espiritual deixando seu corpo original e possuir corpos materiais enfraquecidos; alcance padrão de **8 blocos**, custo de **1.000 MP** ao possuir um alvo novo e **0 MP** ao voltar ao próprio corpo).
- **Diferencial:** Ao possuir um alvo, **absorve permanentemente** todas as skills **não-Unique, não-Ultimate e não-Resistências** dele (Common, Extra, Intrinsic, magias e artes).
  - *(Na config, você pode ativar `Absorver Também Resistências` caso queira que a Unique também absorva Resistências).*
- **Modos ativos:**
  - **Possessão Usurpadora:** entra/sai da Forma Espiritual e possui o alvo mirado.
  - **Evoluir: Senhor da Possessão:** evolui manualmente para a Ultimate (ou informa o que falta).

---

### Ultimate Skill: Senhor da Possessão (`tensura_ali_addon:lord_of_possession`)

#### Como conseguir
Desbloqueia **automaticamente** (ou pelo modo **Evoluir** da Unique, que também mostra um checklist completo do que falta no chat) ao cumprir **todos** os requisitos abaixo *(todos configuráveis no jogo)*:
1. **Possessão Usurpadora** (`tensura_ali_addon:usurping_possession`) **masterizada (100/100)**;
2. Ser **True Demon Lord** ou **True Hero**;
3. Ter pelo menos **1.000.000 EP**;
4. Ter absorvido permanentemente pelo menos **10 skills** usando a `Possessão Usurpadora`;
5. Ter a Extra Skill **Body Double** (`tensura:body_double`) desbloqueada *(lista editável na config)*.

- Substitui a `Possessão Usurpadora` preservando o seu `OriginalBody`.

#### O que faz
- **Possessão abrangente:** Ignora as restrições de `no_possession` e `spiritual` do Tensura — pode possuir a maioria dos seres vivos e espirituais, incluindo **chefes** (Wither, Ender Dragon, Warden, Ifrit, Orc Disaster, Hinata, Shizu, Gazel, daemons, espíritos etc.).
  - Continua bloqueando por segurança entidades inanimadas/dummies (exceto `Bone Golem`), alvos invulneráveis, seres sem corpo em Forma Espiritual e jogadores em Criativo/Espectador.
  - Ignora `Spiritual Attack Resistance` e atravessa `Spiritual Attack Nullification` (com penalidade de limiar configurável).
  - Limiares ampliados: alcance de **15 blocos**, alvo com **HP ≤ 50%**, **SHP ≤ 50%** ou **EP ≤ 100%** do seu EP máximo; teto de atributos copiados de **5.000 HP** e **500 de Ataque** (custo de **5.000 MP**, recarga de `10s`; voltar ao corpo original é grátis).
- **Absorção permanente total:** Absorve permanentemente **todas** as skills do alvo (incluindo **Unique Skills**), com exceção apenas de **Resistências/Nulificações** e **Ultimate Skills**.
- **Modos ativos:**
  - **Possessão Espiritual:** fluxo em duas etapas (entra em Forma Espiritual → possui o alvo).
  - **Possessão Direta:** mira no alvo mesmo em forma física para deixar seu corpo original e tomar o alvo em um único clique.

---

## 3. Linha do Comando

### Ultimate Skill: Senhor do Comando (`tensura_ali_addon:lord_of_command`)

#### Como conseguir
Fusão automática de duas Unique Skills do Tensura base — desbloqueia assim que você tiver:
1. **Commander** (`tensura:commander`) **masterizada**;
2. **Spearhead** (`tensura:spearhead`) desbloqueada — **Spearhead NÃO precisa de maestria**.

- Substitui `Commander` e `Spearhead` de forma limpa (removendo os modificadores antigos e ativando a Ultimate automaticamente).

#### O que faz
- **Passiva ativável (toggle ON) no usuário:**
  - Velocidade de encantamento `3.0x`, Aceleração de Pensamento, Degradação de Resistência `+2.0`, Esquiva Física `+20%`, Esquiva de Projéteis `+20%` e Negação de Esquiva `+75%`.
- **Aura de Guerra combinada (raio de 45 blocos):**
  - Aplica simultaneamente **Spearhead** e **Inspiração** a aliados e subordinados próximos (nível **II** ao desbloquear e nível **III** quando masterizada).
- **Herança dos Caídos evoluída:**
  - Quando um subordinado morre em um raio de **45 blocos** (configurável; `0` = dimensão inteira), você herda permanentemente as skills elegíveis dele (não temporárias e não Ultimate) e ganha maestria na skill.
- **Modos ativos:**
  - **Comando de Formação:** alterna todos os subordinados próximos entre *Ficar / Seguir / Vagar / Escudo Humano*; segurando **Shift**, envia o comando de movimento direcionado do Commander.
  - **Comando de Alvo:** define o comportamento de ataque/alvo dos subordinados.
  - **Dominação de Pensamento:** subjuga/encanta alvos (igual ao Commander).
  - **Chamado Soberano** (`10.000 MP`, recarga de `30s`): cura **30%** da vida máxima, remove todos os efeitos negativos e aplica um surto de **Spearhead III/IV**, **Inspiração III/IV**, **Absorção II**, **Força II** e **Velocidade II** em você e em todos os aliados/subordinados próximos por `20s`.

---

## IDs das Skills (para referência / comandos)

- `tensura_ali_addon:adaptive_resistance` — Resistência Adaptativa *(Unique)*
- `tensura_ali_addon:lord_of_adaptation` — Senhor da Adaptação *(Ultimate)*
- `tensura_ali_addon:usurping_possession` — Possessão Usurpadora *(Unique)*
- `tensura_ali_addon:lord_of_possession` — Senhor da Possessão *(Ultimate)*
- `tensura_ali_addon:lord_of_command` — Senhor do Comando *(Ultimate)*

---

## 4. Gateways to Eternity Integrados (17 Portais Balanceados)

Todos os portais abaixo vêm embutidos no **Aliran Tensura Additions** sob o namespace `tensura_ali_addon:` — **sem quebrar nenhum portal padrão do Gateways to Eternity ou de outros mods**, e só carregam quando `gateways` estiver instalado (os chefes do NEB só carregam se `tensura_neb` também estiver presente).

> **Compatibilidade com `Tensura: Unique Monsters`:** As ondas finais dos portais de horda aplicam automaticamente o marcador `tr_unique_monsters:unique_marker` no spawn (sem loops de command block/mcfunction).

### Hordas Early/Mid-Game (com Monstro Único na onda final)
| Portal | ID | Chefe Final | Receita (formato cruz `+` ao redor de Ender Pearl com 2 Low Quality Magic Crystals) |
| :--- | :--- | :--- | :--- |
| **Patrulha Goblin** | `tensura_ali_addon:goblin_patrol` | Unique Goblin Chief | `2x Monster Leather D` |
| **Incursão Orc** | `tensura_ali_addon:orc_raiders` | Unique Orc | `2x Raw Porkchop` |
| **Caçada da Floresta** | `tensura_ali_addon:forest_hunt` | Unique Blade Tiger | `2x Bone` |
| **Enxame de Aranhas** | `tensura_ali_addon:spider_swarm` | Unique Black Spider | `2x String` |
| **Matilha de Barghest** | `tensura_ali_addon:barghest_pack` | Unique Barghest | `2x Rotten Flesh` |
| **Bando Lizardman** | `tensura_ali_addon:lizardman_warband` | Unique Lizardman | `2x Iron Ingot` |
| **Horda da Floresta** | `tensura_ali_addon:creature_horde` | Unique Giant Bear | `2x Leather` |
| **Ninho Venenoso** *(Novo!)* | `tensura_ali_addon:venom_nest` | Unique Tempest Serpent | `1x Serpent Scale + 1x Centipede Stinger` *(ótimo para farmar Paralysing/Poisonous Breath!)* |

### Chefes & Desafios do Tensura Base
| Portal | ID | Chefe / Ondas Principais |
| :--- | :--- | :--- |
| **Maré de Slimes** | `tensura_ali_addon:slime_surge` | Slimes + Metal Slimes → **Supermassive Slime** *(receita de alto custo)* |
| **Retaliação de Dwargon** | `tensura_ali_addon:dwargon_trial` | Anões armados → **Gazel Dwargo** |
| **Desastre Orc** | `tensura_ali_addon:orc_disaster_trial` | Orcs + Orc Lords → **Orc Disaster** |
| **Desafio dos Outromundanos** | `tensura_ali_addon:otherworlder_gauntlet` | Otherworlders → **Shizu** → **Ifrit** |
| **Santuário Elemental** *(Novo!)* | `tensura_ali_addon:elemental_sanctum` | **Undine → Sylphide → War Gnome → Ifrit → Akash** |
| **Julgamento de Hinata** | `tensura_ali_addon:hinata_judgment` | Espíritos Elementais → **Hinata Sakaguchi** |

### Chefes Endgame (`TenSura: Not Enough Bosses` — carregam automaticamente com `tensura_neb`)
| Portal | ID | Chefe Final |
| :--- | :--- | :--- |
| **Caçada de Carrion** | `tensura_ali_addon:carrion_hunt` | Bestas → **Carrion** |
| **Desafio de Rimuru** | `tensura_ali_addon:rimuru_challenge` | Aliança de Tempest → **Rimuru (Ogre Fight)** |
| **Rainha dos Pesadelos** | `tensura_ali_addon:luminous_nightmare` | Daemons → **Luminous Valentine** |
