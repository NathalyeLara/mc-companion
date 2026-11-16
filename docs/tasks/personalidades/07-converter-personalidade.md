# 07 — Converter as falas de uma personalidade

**Depende de:** 03, e um `falas-<id>.md` entregue nesta pasta.

**Repete uma vez por personalidade:** `sweet`, `shy`, `grumpy`, `hyper`, `snob`, na ordem em que os
arquivos chegarem.

## Por que

As falas são escritas em markdown, em inglês, seguindo o [contrato](contrato-das-falas.md). O jogo
lê JSON, em en_us e pt_br, nas pastas da task 03. Esta task é a conversão, e é ela que libera a
personalidade na tela de escolha.

## O que fazer

**1. Validar o markdown** contra o checklist do contrato (seção 8), **antes** de converter. Para cada
problema, aponte a pool e a fala e devolva para correção. Não corrija a voz por conta própria:

- pool faltando ou vazia (são 39 de speech e 20 de Q&A);
- título de pool alterado ou desconhecido;
- fala do Debochado esquecida (compare com o `falas-debochado.md`);
- fala com aspas em volta, asterisco ou mais de duas frases;
- `{name}` ou `{item}` escrito errado, faltando onde deveria ou com `{item}s`;
- tier de Q&A sem exatamente 4 falas, ou chain com menos de 4;
- romance fora do tier `max`.

Problemas pequenos de forma (aspas em volta, espaço sobrando) podem ser corrigidos direto, e você
avisa quais foram.

**2. Gerar os JSONs en_us** em `data/companion/speech/<id>/` e `data/companion/qna/<id>/`, no mesmo
esquema dos do Debochado:

- **speech:** `{ "comment": ..., "lines": [...] }`. O `comment` é copiado do Debochado.
- **Q&A:** `tiers`, mais `chain`, `chain_high_bond` e `chain_max_bond` quando existirem.

**3. Traduzir para pt_br** em `<id>/pt_br/`, mantendo a voz da personalidade. O Tímido hesita em
português também, o Nobre continua formal ("vossa", "plebeu"), o Caótico continua elétrico. Mantenha
`{name}`/`{item}` intactos e a mesma ordem das chains. Traduza o sentido, não palavra por palavra, mas
sem inventar falas novas.

**4. Conferir a completude.** Depois do `/reload`, o log não pode listar nenhuma pool faltando para
essa personalidade, e ela tem que aparecer na tela de escolha.

**5. Mandar a tradução para revisão.** Entregue um resumo com 10 a 15 pares en → pt de pools
diferentes, para você conferir se a voz se manteve em português.

## Critério de aceite (QA)

1. O build passa e o `/reload` não tem erro no log.
2. O log não lista pools faltando para essa personalidade.
3. A personalidade aparece na tela de escolha (boas-vindas, config e Editar Mundo).
4. Mundo novo com ela, **sem IA**: primeiro encontro, comida (com fome, sem fome, ruim), presente,
   apanhar, Q&A em vários tiers. Todas as falas soam como a personalidade, e nenhuma como o Debochado.
5. O mesmo com o idioma em pt_br.
6. Com IA: a fala da IA e as locais soam como o mesmo personagem.
7. Q&A no bond `MAX`: o romance leve aparece só ali, se você o escreveu.
