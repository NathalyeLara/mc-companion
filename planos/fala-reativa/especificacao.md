# Fala Reativa — Especificação

Resultado do `/grill-me` sobre a ideia de mover a chamada da IA do chat digitado para os eventos do mundo, e sobre `planos/sistema-humor/modeloFala.md`. Este arquivo é a fonte de verdade das decisões tomadas; `tasks.md` quebra a implementação em passos e `backlog.md` guarda o que foi deliberadamente adiado.

## O problema

Hoje a IA só é chamada por `/companion say` ([`CompanionCommand.java:94`](../../src/main/java/com/aikostar/companion/command/CompanionCommand.java)). O companion nunca fala por conta própria: presentes já mexem no humor e viram memória, mas o único retorno para o jogador é uma partícula. Biomas e estruturas não existem no código.

O objetivo é inverter isso: **o mundo dispara a fala**, e o jogador responde escolhendo entre opções.

## A interação completa

```
gatilho (presente / bioma / estrutura)
  → 1ª call: IA devolve FALA + 3 opções rotuladas (positiva / negativa / neutra)
  → chat mostra a fala e as 3 opções embaralhadas, clicáveis
  → jogador clica em uma
  → 2ª call: contexto anterior + a escolha
  → IA devolve FALA de reação + DELTAS nos 8 eixos sociais
```

### Faseamento

| Fase | Entrega |
|---|---|
| **1** | Tudo até a primeira FALA. A IA já gera e o parser já lê as 3 opções com seus tons — mas elas **não** são exibidas e são descartadas. Nenhum delta é aplicado. |
| **2** | Exibição embaralhada e clicável, escolha, 2ª call, deltas. Não refaz nada da Fase 1: o formato de saída e o parser já chegam prontos. |

O corte existe para validar gatilhos, custo real de API e qualidade das falas **antes** de dobrar o número de chamadas e construir a máquina de estado de diálogo.

## Arquitetura

Uma classe nova, `CompanionEventLog`, por companion, em memória. Recebe eventos estruturados (não strings), decide quais viram chamada de IA e guarda o histórico recente que alimenta o prompt.

Foi considerado e **descartado** ler o `latest.log` do Forge: a informação desejada não é logada por ninguém hoje, então teria de ser escrita pelo próprio mod primeiro — passar por um arquivo de texto no meio só perderia os objetos (`ItemStack`, `CompanionEntity`, UUID do dono), dependeria de config de log4j do usuário e adicionaria I/O não determinístico ao server tick.

### Fluxo de um gatilho

1. Evento ocorre e é oferecido ao `CompanionEventLog`.
2. **Gate de contexto**: o companion tem dono, o dono está online, no mesmo `Level`, dentro de `memoryProximityRadius`. Falhou → descarta.
3. **Gate de call em voo**: já existe uma chamada pendente para este companion? Descarta **sem** consumir ficha da cota nem cooldown.
4. **Gate de cooldown global**: menos de `speechCooldownSeconds` desde a última fala? Descarta **sem** consumir ficha.
5. **Filtro específico do gatilho** (inédito / dwell / cooldown por bioma — ver abaixo).
6. **Cota 2/5** (só bioma e estrutura).
7. Registra a entrada no log, monta o prompt e dispara a chamada assíncrona.

## Os 3 gatilhos

| Gatilho | Origem | Filtro próprio | Cota 2/5 |
|---|---|---|---|
| **PRESENTE** | `MemoryTriggers.onGift`, já existente | O cooldown de 2s de `memoryGiftCooldownTicks` já existe | Não — sempre fala |
| **BIOMA** | Bioma na posição do **companion** muda e permanece 5s (config) | Bioma inédito sempre conta; bioma repetido só volta a contar após `biomeRevisitMinutes` (default 30) sem comentário daquele bioma | Sim |
| **ESTRUTURA** | `ServerLevel.structureManager().getStructureWithPieceAt(pos, ...)` na posição do companion, checado a cada 40 ticks | Mesma lógica de inédito + cooldown de revisita | Sim |

Presente sempre fala porque é uma ação deliberada do jogador — dar um diamante e o Jester ficar mudo lê como bug. Bioma e estrutura acontecem sozinhos enquanto o jogador anda, então lá o filtro faz sentido.

A referência de posição é sempre o **companion**, não o jogador: é ele quem reage, e ele segue o dono de qualquer forma.

"Construção" significa **estrutura gerada pelo mundo** (vila, fortaleza, mansão, templo, monumento, cidade antiga, ruínas — e estruturas de outros mods, de graça). Detectar construções feitas pelo jogador foi para o backlog: não existe API para isso, só heurística cara e cheia de falso positivo.

### Cota 2/5

Saco embaralhado de 5 fichas: 2 `FALA`, 3 `SILENCIO`. Cada gatilho elegível consome uma ficha; quando o saco esvazia, reembaralha.

Garante exatamente 2 falas a cada 5 gatilhos — nunca 5 silêncios seguidos nem 5 falas seguidas. Previsível para o custo, imprevisível para o jogador. Foi preferido a uma probabilidade de 40% justamente pela variância: 40% por gatilho pode entregar 8 biomas em silêncio ou 4 falas em rajada.

O estado do saco é persistido em NBT.

## Freios de custo

- **Cooldown global** entre duas falas do mesmo companion, seja qual for o gatilho: `speechCooldownSeconds`, default 90.
- **Uma call em voo por companion.** Gatilho que chega durante uma chamada pendente é ignorado e não consome ficha nem cooldown.
- **Gate de contexto** (dono online, perto, mesmo mundo) antes de qualquer coisa.

## Prompt (1ª call)

Montado no momento do gatilho:

1. **Personalidade do Jester** — segue em inglês, como já está em `MoodPrompt.PERSONALITY`.
2. **Os 13 eixos de humor** com valor e intensidade textual, como `MoodPrompt.describe` já faz, mais a linha de tom de `MoodPrompt.tone`.
3. **Instrução de idioma**: `reply in <idioma>`, derivada de `ServerPlayer.getLanguage()` do dono (patch do Forge; devolve `pt_br`, `en_us`, …, com `en_us` de default). Mapa pequeno de código → nome do idioma; código desconhecido cai em inglês.
4. **O evento em si**: item recebido e a reação da `GiftTable` / nome do bioma / nome da estrutura.
5. **Contexto do mundo** (o bloco do `modeloFala.md`): distância até o dono, vida do dono (`12/20`), item na mão do dono, mob hostil mais próximo e a que distância, hora do dia, dimensão. Tudo leitura barata da entidade, sem varredura pesada.
6. **Memórias ativas** do `MemoryLog` com o peso atual.
7. **3 rótulos curtos** dos eventos recentes do `CompanionEventLog` (`há 2min: ganhou ferro`), para a IA não se repetir.

### Formato de resposta

```
FALA:
...

RESPOSTA_POSITIVA:
...

RESPOSTA_NEUTRA:
...

RESPOSTA_NEGATIVA:
...
```

As opções são **rotuladas pelo tom** e não numeradas: o embaralhamento na entrega só funciona se o mod souber qual é qual depois que o jogador clicar. A ordem de exibição é embaralhada; a ordem no protocolo é fixa.

O parser da Fase 1 já lê as quatro partes. Só a `FALA` é usada.

**Fallback**: resposta que não bate com o formato → usa o texto cru como fala, nenhuma opção, nenhum delta, sem exceção.

## Segunda call e deltas (Fase 2)

Disparada quando o jogador clica em uma opção. Recebe o contexto anterior (fala do Jester + a opção escolhida, com seu tom) e devolve a fala de reação mais um bloco de deltas.

Os deltas vêm da IA, nos **8 eixos sociais** (`Afeto`, `Confiança`, `Irritação`, `Frustração`, `Ressentimento`, `Felicidade`, `Raiva`, `Tristeza`), com clamp de `aiDeltaClamp` (±5, já no config) antes de aplicar. Os outros 4 eixos (`Medo`, `Ansiedade`, `Tédio`, `Curiosidade`) continuam sendo só por gatilho de jogo, e `Relação` só por memória.

Trade-off aceito conscientemente: uma tabela determinística por tom seria testável e impossível de quebrar por parse ruim, mas perderia a capacidade da IA de julgar que uma resposta "positiva" foi na verdade condescendente. A escolha foi pela expressividade — em troca, o humor deixa de ser determinístico e todo parse malformado perde os deltas em silêncio.

Isto é a Task 9 do sistema de humor, agora com formato de texto em vez de JSON.

### Estado do diálogo

- **Um diálogo aberto por companion.**
- **Expira em `dialogueTimeoutSeconds`** (default 60). Passado o prazo, as opções morrem em silêncio; clicar depois responde "esse momento já passou".
- **Gatilho novo com diálogo aberto é descartado**, sem consumir ficha. Nada de fila e nada de substituir as opções debaixo do dedo do jogador.
- Entrega via `Component` clicável com `ClickEvent.RUN_COMMAND` apontando para `/companion reply <n>` oculto — o caminho padrão na 1.20.1 sem código de cliente.

## Canal de saída

Chat do jogo, `sendSystemMessage` no `ServerPlayer` dono: `<Jester> …`. Só o dono vê. É o que já funciona hoje, sem código novo de rede ou render, e não polui o chat dos outros jogadores.

## Chat digitado

`/companion say` sai da experiência do jogador. Fica como `/companion debug say`, OP-only: é a única forma de exercitar a rota da API sem sair procurando bioma inédito, e de testar chave e modelo depois de mexer no config.

## Falhas e ciclo de vida

- **Sem API key ou erro da API** → só `LOGGER`, **nunca** mensagem no chat. Com gatilho automático, mensagem de erro vira spam.
- **Resposta que chega tarde demais** (companion morto ou descarregado, dono desconectado) é descartada em silêncio.
- Toda entrega de fala volta para a thread do servidor via `server.execute(...)`, como o código atual já faz.

## Persistência (NBT do companion)

- Biomas já comentados, com timestamp do último comentário.
- Estruturas já comentadas, com timestamp.
- Estado do saco de fichas da cota 2/5.
- Timestamp da última fala (cooldown global).

O histórico recente do `CompanionEventLog` e o diálogo aberto **não** são persistidos: são contexto de curto prazo e não fazem sentido atravessando um restart.

## Configuração

Novo grupo `speech` no `Config.java`:

| Opção | Default | O quê |
|---|---|---|
| `speechCooldownSeconds` | 90 | Mínimo entre duas falas do mesmo companion |
| `biomeDwellSeconds` | 5 | Tempo dentro de um bioma novo para contar como "entrou" |
| `biomeRevisitMinutes` | 30 | Antes disso, bioma repetido não volta a ser gatilho |
| `structureRevisitMinutes` | 30 | Idem para estruturas |
| `speechQuotaSize` / `speechQuotaHits` | 5 / 2 | O saco de fichas |
| `dialogueTimeoutSeconds` | 60 | Prazo do diálogo aberto (Fase 2) |

`aiDeltaClamp` já existe e é reusado na Fase 2.

## Estado atual do código (referência, levantado antes do grill)

- IA chamada só em [`CompanionCommand.say`](../../src/main/java/com/aikostar/companion/command/CompanionCommand.java); resposta é texto cru, sem parse.
- [`MemoryTriggers.onGift`](../../src/main/java/com/aikostar/companion/memory/MemoryTriggers.java) já resolve o presente via `GiftTable` e aplica humor + memória; o retorno ao jogador é só partícula (`CompanionEntity.showGiftReaction`).
- `MoodPrompt` já monta personalidade + 13 eixos + linha de tom, e manda `Always reply in English`.
- `MemoryEntry` guarda só tipo, timestamp e peso — nenhum detalhe do evento.
- Task 9 do sistema de humor (parse estruturado com deltas) ainda **não** implementada; esta spec a absorve na Fase 2.
- Nada de bioma ou estrutura existe no código.
- Minecraft 1.20.1, Forge 47.1.3.
