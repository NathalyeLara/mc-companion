# Fome e preferências — Índice de Tasks

Cada task está em um arquivo separado em `tasks/`, para implementar uma de cada vez. Contexto
completo em [especificacao.md](especificacao.md); os textos estão em
[../falas_fome](../falas_fome).

## Fase 0 — Texto (não é código)
0. [tasks/00-pools-de-fala.md](tasks/00-pools-de-fala.md) — **bloqueia as Tasks 5 e 11.**

## Fase 1 — Saciedade
1. [tasks/01-config.md](tasks/01-config.md)
2. [tasks/02-satiety-state.md](tasks/02-satiety-state.md)
3. [tasks/03-comer-e-recusar.md](tasks/03-comer-e-recusar.md)
4. [tasks/04-piso-de-humor.md](tasks/04-piso-de-humor.md)

## Fase 2 — A voz da fome
5. [tasks/05-falas-de-comida.md](tasks/05-falas-de-comida.md)
6. [tasks/06-preempcao-no-papo-ocioso.md](tasks/06-preempcao-no-papo-ocioso.md)

## Fase 3 — HUD
7. [tasks/07-hud-de-barras.md](tasks/07-hud-de-barras.md)

## Fase 4 — Prompt
8. [tasks/08-bloco-do-corpo-no-prompt.md](tasks/08-bloco-do-corpo-no-prompt.md)

## Fase 5 — Preferências
9. [tasks/09-preference-log.md](tasks/09-preference-log.md)
10. [tasks/10-placeholder-item.md](tasks/10-placeholder-item.md)
11. [tasks/11-falas-de-preferencia.md](tasks/11-falas-de-preferencia.md)
12. [tasks/12-favorito-no-humor-e-no-prompt.md](tasks/12-favorito-no-humor-e-no-prompt.md)

## Fase 6 — Memória
13. [tasks/13-assunto-na-memoria.md](tasks/13-assunto-na-memoria.md)

## Fase 7 — Calibração
14. [tasks/14-debug-e-calibracao.md](tasks/14-debug-e-calibracao.md)

## Ordem sugerida

A **Fase 1 é obrigatória primeiro** e é onde mora o risco: a Task 2 é o medidor, a Task 3 muda o
`receiveGift`, que hoje já funciona. Depois delas, tudo é aditivo.

A partir da Fase 2, **cada task é testável sozinha no jogo** e dá para parar em qualquer ponto e
ter um mod funcionando. Em particular:

- **Parando na Task 6** você já tem o sistema de fome completo do ponto de vista do jogador:
  ele fica com fome, reclama, come, recusa. Só não tem barra nem contexto de IA.
- **Parando na Task 8** você tem tudo isso mais a IA sabendo da fome.
- As Fases 5 e 6 são um sistema à parte que só *usa* a fome; podem ser adiadas sem deixar nada
  pela metade.

A Task 9 entra deliberadamente **sem efeito nenhum** — só registra e mostra no debug. É o único
jeito de calibrar os números de preferência antes que qualquer fala dependa deles.

A Task 14 só faz sentido com o resto rodando.
