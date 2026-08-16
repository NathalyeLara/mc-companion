# Sons Ociosos — Índice de Tasks

Cada task está em um arquivo separado em `tasks/`, para implementar uma de cada vez (não tudo de
uma vez). Contexto completo em [especificacao.md](especificacao.md).

## Fase 0 — Assets (não é código)
0. [tasks/00-conversao-mono.md](tasks/00-conversao-mono.md) — **bloqueia tudo.**

## Fase 1 — Fundação
1. [tasks/01-config.md](tasks/01-config.md)
2. [tasks/02-registro-e-sounds-json.md](tasks/02-registro-e-sounds-json.md)
3. [tasks/03-debug-forcado.md](tasks/03-debug-forcado.md)

## Fase 2 — Cadência
4. [tasks/04-cadencia-neutra.md](tasks/04-cadencia-neutra.md)

## Fase 3 — Humor
5. [tasks/05-selecao-por-humor.md](tasks/05-selecao-por-humor.md)
6. [tasks/06-debug-da-selecao.md](tasks/06-debug-da-selecao.md)

## Ordem sugerida

A Task 0 bloqueia tudo: sem os arquivos mono em `assets/`, nada toca posicionalmente e todo
teste das outras tasks mente.

A Task 3 vem **antes** da cadência de propósito. Ela é o que transforma "registrei os sons e
espero que funcione" em "ouvi os 19 arquivos, sei que tocam, sei o alcance de cada grupo". Sem
ela, um erro de caminho de arquivo na Task 2 só apareceria minutos depois na Task 4, disfarçado
de "a moeda não está caindo".

Da Task 4 em diante **cada task é testável sozinha no jogo** — dá para parar em qualquer ponto e
ter um mod funcionando. A Task 4 entrega o sistema completo com humor desligado; a Task 5 liga o
humor por cima; a Task 6 só torna a Task 5 verificável sem cronômetro.
