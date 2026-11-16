# Falas Locais — Índice de Tasks

Cada task está em um arquivo separado em `tasks/`, para implementar uma de cada vez (não tudo
de uma vez). Contexto completo em [especificacao.md](especificacao.md); os textos estão em
[falas-ociosas.md](falas-ociosas.md) e [falas.md](../sistema-humor/falas.md).

## Fase 0 — Texto (não é código)
0. [tasks/00-limpeza-textos.md](tasks/00-limpeza-textos.md) — **bloqueia a Task 3.**

## Fase 1 — Fundação
1. [tasks/01-config.md](tasks/01-config.md)
2. [tasks/02-esqueleto-fala-local.md](tasks/02-esqueleto-fala-local.md)
3. [tasks/03-datapack-falas.md](tasks/03-datapack-falas.md)
4. [tasks/04-piso-de-silencio.md](tasks/04-piso-de-silencio.md)

## Fase 2 — Papo ocioso
5. [tasks/05-cadencia-ociosa.md](tasks/05-cadencia-ociosa.md)
6. [tasks/06-selecao-por-humor.md](tasks/06-selecao-por-humor.md)
7. [tasks/07-bloco-distante.md](tasks/07-bloco-distante.md)

## Fase 3 — Ocasiões reativas
8. [tasks/08-primeiro-encontro.md](tasks/08-primeiro-encontro.md)
9. [tasks/09-ataques.md](tasks/09-ataques.md)
10. [tasks/10-morte-do-jogador.md](tasks/10-morte-do-jogador.md)
11. [tasks/11-sendo-encarado.md](tasks/11-sendo-encarado.md)
12. [tasks/12-arma-empunhada.md](tasks/12-arma-empunhada.md)

## Fase 4 — Integração com a IA
13. [tasks/13-supressao-comida-vilarejo.md](tasks/13-supressao-comida-vilarejo.md)
14. [tasks/14-eventos-no-log.md](tasks/14-eventos-no-log.md)
15. [tasks/15-idioma-fixo.md](tasks/15-idioma-fixo.md)

## Fase 5 — Calibração
16. [tasks/16-debug-e-calibracao.md](tasks/16-debug-e-calibracao.md)

## Ordem sugerida

A Fase 1 é obrigatória primeiro — nada fala sem ela. Depois disso, **cada task da Fase 2 e da
Fase 3 é testável sozinha no jogo**: dá para parar em qualquer ponto e ter um mod funcionando.

A Fase 4 muda comportamento que hoje já funciona (fala por IA), então vem depois de o sistema
local estar em pé e testado. A Task 16 só faz sentido com o resto rodando.
