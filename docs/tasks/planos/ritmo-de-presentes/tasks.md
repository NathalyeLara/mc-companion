# Ritmo de presentes — Índice de Tasks

Cada task está em um arquivo separado em `tasks/`, para implementar uma de cada vez. Contexto
completo em [especificacao.md](especificacao.md).

## Fase 0 — Texto (não é código)
0. [tasks/00-pool-de-recusa.md](tasks/00-pool-de-recusa.md) — **bloqueia a Task 3.**

## Fase 1 — Fundação
1. [tasks/01-config.md](tasks/01-config.md)
2. [tasks/02-mudo-durante-a-troca.md](tasks/02-mudo-durante-a-troca.md)

## Fase 2 — Orçamento de presentes
3. [tasks/03-gift-pacing.md](tasks/03-gift-pacing.md)
4. [tasks/04-ligacao-no-receivegift.md](tasks/04-ligacao-no-receivegift.md)

## Fase 3 — Presente fura cooldown da IA
5. [tasks/05-presente-fura-cooldowns.md](tasks/05-presente-fura-cooldowns.md)

## Fase 4 — Calibração
6. [tasks/06-debug-e-calibracao.md](tasks/06-debug-e-calibracao.md)

## Ordem sugerida

A Task 0 é texto, sem risco, e pode andar em paralelo com o resto. A Fase 1 é independente da
Fase 2 — dá pra fazer a 2 (mudo durante a troca) sozinha e já resolver metade da queixa original.
A Fase 2 depende da Fase 0 (precisa do pool de recusa) mas não da Fase 1. A Fase 3 depende da
Fase 2 estar de pé — furar os cooldowns antes do orçamento existir reabriria o spam. A Task 6
só faz sentido com tudo o resto rodando.
