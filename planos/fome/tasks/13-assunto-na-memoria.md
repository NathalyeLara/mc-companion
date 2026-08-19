# Task 13 — Assunto na memória

Fase 6 — Memória. Sem dependências. Contexto em `../especificacao.md`.

Independente de todo o resto do plano: dá para fazer antes, depois ou nunca, sem quebrar nada.

## O que muda

`MemoryEntry` guarda hoje `tipo + timestamp + peso`. Uma memória `PRESENTE` sabe que ganhou
*algo*, nunca *o quê*.

Ganha um `String subject` opcional (vazio = sem assunto), salvo no NBT junto do resto, e usado
por `SpeechContext.describeMemories` quando existe:

- hoje: `- a gift your owner gave you, which still warms you quite a bit`
- depois: `- the apple your owner gave you, which still warms you quite a bit`

Quem preenche: `MemoryTriggers.onGift`, com o nome do item. É a memória mais comum do mod, e a
única em que o assunto é óbvio — as outras (`PROTECAO`, `ATAQUE`, `ABANDONO`, `CONVIVENCIA`)
continuam com assunto vazio e a frase antiga.

`MemoryType` ganha um segundo molde de frase, com espaço para o assunto, ao lado do
`promptName` que já tem. Mesmo padrão do `labelPrefix` no `SpeechEventType`: o tipo carrega como
se fala dele, em vez de o consumidor manter uma tabela paralela.

## Compatibilidade

Saves antigos não têm a chave: `load` lê string vazia e a frase sai como hoje. Nenhuma migração.

## O que esta task explicitamente **não** é

O sistema de marcos (`FIRST_APPLE`, `PLAYER_SAVED_ME`, `FIRST_VILLAGE`, `FIRST_NETHER_VISIT`) da
ideia 5 do `ideias_novas.md`. Aquilo é um plano próprio, do tamanho deste, e metade dele
(biomas, estruturas, Nether) não tem relação nenhuma com comida.

Mas o campo de assunto é a peça que aquele plano vai precisar de qualquer jeito. Tê-la pronta faz
ele virar só "quais marcos" em vez de "como memórias guardam substantivos" — que é a parte
difícil.

**Como testar:** dar uma maçã, rodar `/companion` e ver a memória de presente com o assunto
preenchido. Provocar uma fala de IA e ler o prompt no log: a linha da memória tem que nomear a
maçã. Bater no Jester e confirmar que a memória de ataque continua com a frase antiga, sem
assunto. Abrir um mundo salvo antes desta task e confirmar que as memórias antigas carregam sem
erro.
