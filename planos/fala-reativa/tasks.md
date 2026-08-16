# Fala Reativa — Tasks

Quebra da implementação descrita em `especificacao.md`. Cada task tem um arquivo próprio em `tasks/`, com escopo fechado e critério de pronto. O que foi adiado está em `backlog.md`.

## Fase 1 — Config e infraestrutura

| # | Task | Depende de |
|---|---|---|
| 1 | [Config do grupo `speech`](tasks/01-config-speech.md) | — |
| 2 | [`CompanionEventLog` e o tipo de evento](tasks/02-event-log.md) | 1 |
| 3 | [Cota 2/5 e cooldown global](tasks/03-cota-e-cooldown.md) | 1, 2 |

## Fase 1 — Gatilhos

| # | Task | Depende de |
|---|---|---|
| 4 | [Gatilho de presente](tasks/04-gatilho-presente.md) | 2, 3 |
| 5 | [Gatilho de bioma](tasks/05-gatilho-bioma.md) | 2, 3 |
| 6 | [Gatilho de estrutura](tasks/06-gatilho-estrutura.md) | 2, 3 |
| 7 | [Persistência em NBT](tasks/07-persistencia.md) | 3, 5, 6 |

## Fase 1 — Prompt e entrega

| # | Task | Depende de |
|---|---|---|
| 8 | [Contexto do mundo no prompt](tasks/08-contexto-mundo.md) | 2 |
| 9 | [Idioma pelo cliente do dono](tasks/09-idioma.md) | — |
| 10 | [Formato de resposta e parser](tasks/10-formato-resposta.md) | 8 |
| 11 | [Entrega da fala e `/companion debug say`](tasks/11-entrega-fala.md) | 10 |

## Fase 2 — Diálogo

| # | Task | Depende de |
|---|---|---|
| 12 | [Exibição embaralhada e clicável](tasks/12-opcoes-clicaveis.md) | 10, 11 |
| 13 | [Estado do diálogo e expiração](tasks/13-estado-dialogo.md) | 12 |
| 14 | [Segunda call e deltas de humor](tasks/14-segunda-call-deltas.md) | 13 |

## Ordem sugerida

Fase 1 inteira, na ordem numérica. As tasks 8 e 9 são independentes das 4–7 e podem sair antes se for conveniente. A Fase 2 só começa depois da Fase 1 estar rodando no jogo e o custo real de API estar medido.
