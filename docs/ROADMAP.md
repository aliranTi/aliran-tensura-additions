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

## Fase 3 (v1.5.0 / v2.0.0) — Novas Skills, Condições de Gateway e Raças
**Objetivo:** Expandir o conteúdo jogável com novas linhas de skills, requisitos ligados aos Gateways e raças customizadas via `ManasCore Race`.

- [ ] **Nova Linha — Espaço e Sombras**
  - Evolução de `Spatial Motion` / `Shadow Motion` focada em mobilidade tática.
  - **Aprimoramento do Shadow Storage:** expansão de acesso/capacidade removendo ou reduzindo limitações do armazenamento sombrio padrão.
- [ ] **Nova Linha — Forja e Criação**
  - Evolução de `Researcher` / `Blacksmith` focada em análise, forja e suporte.
  - **Habilidade Ativa — Descoberta de Encantamento:** cooldown altíssimo (configurável) para gerar um encantamento aleatório **sem repetição**, enviando o encantamento desbloqueado **direto para a GUI de encantamentos do Researcher / Blacksmith**.
  - **Progressão de Maestria:** a maestria desta skill é atrelada **exclusivamente à quantidade total de encantamentos desbloqueados** — ao desbloquear todos os encantamentos disponíveis, a maestria atinge **100%**.
- [ ] **Condição de Gateway nas Skills do Mod (Opcional/Configurável)**
  - Cada linha de skill do mod pode exigir enfrentar/vencer um Gateway específico correspondente.
  - Ativo somente quando `Gateways to Eternity` estiver instalado e configurável em `AliAddonConfig` (ignorado automaticamente sem o mod de Gateways).
- [ ] **Raças Customizadas (`ManasCore Race`)**
  - **1 nova raça inicial completa:** selecionável ao nascer, com árvore própria de evoluções até Awakening.
  - **1 evolução secreta de endgame:** desbloqueada por requisitos avançados ligados aos Gateways e Awakening.
  - *Nota:* os temas exatos, atributos e skills intrínsecas de ambas as raças serão definidos em conjunto no início da Fase 3.

---

## Diretrizes Permanentes do Projeto
- **Compatibilidade opcional:** `Gateways to Eternity`, `Tensura: Not Enough Bosses`, `Tensura: Unique Monsters`, `Tensura Skill Wiki` e `Curios API` devem permanecer dependências opcionais sem causar crash quando ausentes.
- **Configurabilidade:** novos valores de balanceamento, custos, cooldowns e toggles devem ser expostos em `AliAddonConfig` com traduções EN-US e PT-BR.
- **Localização completa:** todo texto voltado ao jogador (skills, comandos, conquistas, wiki e config) deve ser entregue em `en_us.json` e `pt_br.json`.
