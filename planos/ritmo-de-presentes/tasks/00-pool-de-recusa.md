# Task 0 — Pool de recusa

Fase 0 — Texto. Sem risco de código. Contexto em `../especificacao.md`.

## O que fazer

Novo arquivo `src/main/resources/data/companion/speech/gift_refused.json`, no formato dos pools
existentes (ver `food_bad.json` para o schema: `comment` + `lines`).

Falas curtas, ditas quando o jogador tenta dar um presente não-comestível durante os 3 minutos
de bloqueio (`Config.giftLockoutSeconds`) depois de esgotar o orçamento de trocas. O tom não é
"não gosto do item" (isso é o `GiftTable`/`GiftReaction`) — é "já demais por agora, espera um
pouco". 10-14 linhas, seguindo o mesmo registro (seco, teatral, um pouco de deboche) das outras
pools do Jester.

Sugestões de ganho (ajustar o texto final para o tom do resto do mod, em inglês como as outras
pools):

- "Enough gifts for now."
- "I need a moment before the next one."
- "Save it. I'm still processing the last one."
- "Not yet. Give me a minute."
- "One at a time. That's the deal."
- "I'm not a vending machine."
- "Later. I mean it."
- "You're spoiling me too fast."
- "Hold that thought — and the item."

## Como testar

`/companion say gift_refused` (ou `/companion reload` + o comando) solta uma das linhas no chat
sem erro no log e sem quebrar o parse do datapack.
