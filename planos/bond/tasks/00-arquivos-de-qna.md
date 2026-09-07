# Task 0 — Arquivos de QnA (texto, não é código)

Fase 0. Sem dependências. **Bloqueia as Tasks 5 e 6.** Contexto em `../especificacao.md`.

Transcrever os dois arquivos de texto para datapack. Nenhuma linha de Java nesta task; nenhum
comportamento muda. Existe separada porque é trabalho manual, demorado e conferível sozinho — e
porque as tasks que leem esses arquivos não têm o que testar sem eles.

## O que produzir

Vinte arquivos em `src/main/resources/data/companion/qna/`:

- `_generic.json` — o pool genérico de insistência
- um por pergunta, com o id da tabela da especificação: `who_are_you.json`, `what_are_you.json`,
  `i_love_you.json`, `hello.json`, `come_to_me.json`, `good_boy.json`, `sorry.json`,
  `do_something_cool.json`, `are_you_hungry.json`, `save_me.json`, `im_scared.json`,
  `is_the_mask_important.json`, `tell_me_a_joke.json`, `sit_down.json`, `thank_you.json`,
  `youre_funny.json`, `goodbye.json`, `calm_down.json`, `can_i_see_your_face.json`

## Schema

Está na especificação, em "Formato do datapack". Resumo:

| Chave | Obrigatória | O que é |
|---|---|---|
| `comment` | não | nota para quem edita |
| `tiers.low` / `.mid` / `.high` / `.max` | sim | as 4 falas daquele tier |
| `chain` | não | a corrente de repetição, na ordem |
| `chain_high_bond` | não | acrescentada ao fim da `chain` só em `HIGH`/`MAX` |

## De onde vem cada coisa

**`tiers`** ← [falasErespostas.md](../../especificações/QnA%20jester/falasErespostas.md), nos quatro
blocos:

| Bloco no arquivo | Linha | Chave |
|---|---|---|
| BOND BAIXO | 24 | `low` |
| BOND MÉDIO | 122 | `mid` |
| BOND MÉDIO-ALTO | 219 | `high` |
| BOND MÁXIMO | 316 | `max` |

Cada bloco tem as 19 perguntas na mesma ordem, 4 falas cada. Os emojis nos cabeçalhos são só
decoração do arquivo — não entram no JSON.

**`chain`** ← [tooMuchQuestions.md](../../especificações/QnA%20jester/tooMuchQuestions.md).
Achatar os estágios na ordem em que aparecem, sem separador. As falas marcadas "Bond alto" vão
para `chain_high_bond`, não para `chain`.

Só oito perguntas têm corrente: `i_love_you`, `sorry`, `sit_down`, `tell_me_a_joke`, `hello`,
`goodbye`, `come_to_me`, `save_me`. As outras onze **não recebem** as chaves `chain` nem
`chain_high_bond`.

**`_generic.json`** ← as 15 falas do topo do `tooMuchQuestions.md` ("Depois de algumas perguntas
seguidas" + "Se continuar insistindo"), achatadas na ordem, só na chave `chain`. Sem `tiers`.

## Cuidados

- **Aspas tipográficas.** Os textos usam `“ ”` e `’`. No JSON as aspas delimitadoras são `"`
  normais; o conteúdo mantém os apóstrofos tipográficos como estão (`I'm` no arquivo é `’`, não
  `'`). Copiar exatamente — o Jester tem uma voz e ela está na pontuação.
- **A resposta "normal" que abre cada corrente não vai na `chain`.** No `tooMuchQuestions.md` várias
  seções começam com "Primeira vez / Resposta normal: ...". Essa fala já está nos `tiers`; repeti-la
  na `chain` faria o segundo clique dizer a mesma coisa que o primeiro.
- **`i_love_you`** tem quatro estágios ("Segunda vez", "Terceira vez", "Se o jogador NÃO parar",
  "Depois de MUITA insistência") — todos entram na `chain`, nessa ordem, dando 16 falas.
- Os comentários em português do `tooMuchQuestions.md` ("Aqui eu faria uma progressão própria...",
  "KKKKKKK") são notas do autor, não falas. Ficam de fora, ou viram `comment`.

## Como testar

Não há o que rodar. Conferir:

1. Os 20 arquivos existem e são JSON válido (`python -m json.tool` em cada um, ou o próprio
   `/reload` depois da Task 5).
2. Cada arquivo de pergunta tem exatamente 4 falas em cada um dos 4 tiers — 76 falas por bloco,
   304 no total.
3. As oito correntes batem com a contagem da tabela "Quem tem corrente escrita" na especificação.
4. Nenhuma fala aparece duas vezes dentro do mesmo arquivo.
