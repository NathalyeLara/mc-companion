# Task 3 — Comer e recusar

Fase 1 — Saciedade. Depende da Task 2. Contexto em `../especificacao.md`.

**A task de maior risco do plano**: mexe no `receiveGift`, que hoje já funciona para todos os
presentes do jogo. Tudo que não é comestível tem que sair daqui idêntico ao que entrou.

## O novo caminho de um item comestível

O critério de "é comida" passa a ser `stack.getItem().isEdible()` puro. Três saídas:

| Situação | Retorno | Saciedade | Humor | Memória | Partícula |
|---|---|---|---|---|---|
| `reaction.isNegative()` | `true` (consome) | — | negativo, como hoje | como hoje | `ANGRY_VILLAGER` |
| estágio `SACIADO` | **`false`** (item volta) | — | **nada** | **nada** | `SMOKE` |
| com fome / faminto | `true` (consome) | **+pontos** | positivo, como hoje | como hoje | `HAPPY_VILLAGER` |

Pontos: `nutrition × faixa × K`, com a faixa vinda do delta do `GiftReaction`:

```
delta ≤ -2  →  recusa (não chega aqui)
delta 0-1   →  1.0
delta 2-3   →  Config.satietyLikedMultiplier   (1.25)
delta ≥ 4   →  Config.satietyLovedMultiplier   (1.5)
```

A faixa neutra valer `1.0` é o ponto que não pode ser "simplificado" para um multiplicador
linear sobre o delta: **batata e cenoura estão em `0` no `GiftTable`**, e linear faria uma
cenoura alimentar zero. Cenoura alimenta igual a pão.

## Recusa por saciedade

`receiveGift` retornando `false` já faz o item ficar na mão do jogador — o javadoc do método já
promete isso e o caminho do "presente recente demais" já usa. Nada novo a inventar.

Mas hoje `showGiftReaction` só roda quando o presente é **aceito**. Precisa passar a rodar na
recusa por saciedade também, com `SMOKE`. Sem isso, uma entrega engolida pelo cooldown de fala e
uma recusa ficam indistinguíveis para o jogador — ele vê o item sumir ou não sumir e mais nada.

## Limpezas que esta task carrega

- **`FoodSpeech.covers` perde o `&& !reaction.isNegative()`.** Todo comestível é local agora;
  comida ruim tem pool escrito (`food_bad`, Task 5). Nenhum comestível chama a API.
- **A tag `companion:food` e o bolo saem.** A tag existe só para o bolo (`#forge:foods` é
  redundante com `isEdible()`), e o bolo não tem `FoodProperties`, então não tem como alimentar.
  Apagar `data/companion/tags/items/food.json` e a constante `FOOD` do `FoodSpeech`. Bolo passa a
  ser presente comum e vai para a IA.
- **Ele continua não comendo do chão.** O `PickupItemGoal` não é tocado.

## O que não muda

Qualquer item não comestível — TNT, diamante, espada, flor, poção — percorre o `receiveGift`
exatamente como hoje. Se algum deles mudar de comportamento, a task está errada.

**Como testar:** com `dropPerMinute` alto para chegar rápido no faminto —
1. dar pão e ver a saciedade subir 15 no `/companion`;
2. dar bife e ver subir 24;
3. dar biscoito e ver subir 6;
4. dar cenoura e ver subir 15 (mesmo sendo delta 0);
5. encher acima de 60 e tentar dar mais comida: **o item tem que voltar para a mão** e sair
   fumaça;
6. dar carne podre: item some, partícula raivosa, saciedade **não** muda;
7. dar TNT, diamante e uma espada: reação idêntica à de antes desta task;
8. dar bolo: vai para a IA como presente comum.
