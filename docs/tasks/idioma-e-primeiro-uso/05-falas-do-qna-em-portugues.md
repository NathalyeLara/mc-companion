# 05 — Falas do Q&A em português

**Depende de:** 03 (carregador bilíngue).

## Objetivo

Um arquivo `data/companion/qna/pt_br/<nome>.json` para cada um dos 20 arquivos que já
existem em `data/companion/qna/`, com os mesmos tiers, o mesmo `chain` (quando houver) e
a mesma quantidade de linhas em cada um. Datapack puro, testável com `/reload`, sem
código.

## Origem

`QnaEntry` ([qna/QnaEntry.java](../../../src/main/java/com/aikostar/companion/qna/QnaEntry.java))
exige as quatro tiers presentes (`hasEveryTier()`) para qualquer entrada que não seja
`_generic` — um arquivo PT que só traduzir três das quatro tiers é rejeitado inteiro pelo
carregador (mantendo o que já estava carregado, que via task 03 é o fallback em inglês).
`_generic.json` é o único arquivo sem tiers, só `chain`.

Lista dos 20 arquivos e sua contagem (tiers somadas + chain, conferida em
`data/companion/qna/*.json`):

| Arquivo | Linhas | Arquivo | Linhas |
|---|---|---|---|
| `i_love_you.json` | 32 | `im_scared.json` | 16 |
| `sit_down.json` | 25 | `is_the_mask_important.json` | 16 |
| `hello.json` | 24 | `thank_you.json` | 16 |
| `sorry.json` | 24 | `what_are_you.json` | 16 |
| `tell_me_a_joke.json` | 24 | `who_are_you.json` | 16 |
| `come_to_me.json` | 21 | `youre_funny.json` | 16 |
| `save_me.json` | 21 | `_generic.json` | 15 |
| `goodbye.json` | 20 | | |
| `are_you_hungry.json` | 16 | | |
| `calm_down.json` | 16 | | |
| `can_i_see_your_face.json` | 16 | | |
| `do_something_cool.json` | 16 | | |
| `good_boy.json` | 16 | | |

Total: **382 falas**.

## O que fazer

Para cada arquivo, criar `data/companion/qna/pt_br/<mesmo nome>.json` mantendo a
estrutura `{"comment", "tiers": {"low", "mid", "high", "max"}, "chain": [...]}` (ou só
`"chain"` no caso do `_generic`), com o mesmo número de linhas em cada tier/chain do
original. A tier é a proximidade do vínculo — `low` é distante e seco, `max` é afetuoso —
então a tradução de cada linha precisa manter o grau de calor daquela tier específica, não
só o sentido da frase. Ler o `comment` de cada arquivo: vários explicam a intenção por
trás de uma linha específica (ex.: `hello.json` menciona por que a linha "Hello." normal
não se repete no chain).

O `chain` é o que sai quando o jogador insiste na mesma pergunta — precisa soar como
irritação crescente ou o Jester perdendo a paciência com a repetição, não como mais
respostas da mesma pergunta.

Mesma voz da task 04: teatral, neutra, brasileira, "você", com acento, recriação e não
tradução literal.

## Critério de aceite (QA)

1. Os 20 arquivos existem em `data/companion/qna/pt_br/`, cada um com o mesmo número de
   linhas em cada tier (e no chain, quando houver) do arquivo em inglês correspondente.
2. Todos são JSON válido — `/reload` não acusa nada malformado no log, e o roll call de
   `QnaPools` não aponta nenhuma pergunta faltando em português.
3. Com o idioma do mod em português, abrir o menu de Q&A (tecla/guizo) e testar as 19
   perguntas pelo menos uma vez cada, incluindo repetir a mesma pergunta várias vezes
   seguidas para ouvir o chain.
4. Perguntar a mesma coisa em vínculo baixo e em vínculo alto (`/companion bond` ou
   jogando até subir de tier) e confirmar que o tom muda entre as tiers em português como
   muda em inglês.
