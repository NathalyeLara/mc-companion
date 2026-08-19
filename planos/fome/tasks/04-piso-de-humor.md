# Task 4 — Piso de humor

Fase 1 — Saciedade. Depende da Task 2. Contexto em `../especificacao.md`.

Faz a fome pesar no humor sem somar nada.

## Por que piso e não soma

`irritacao` volta a 0 sozinha a `2,0/min`. Um empurrão de `+2,5/min` deixaria líquido `+0,5/min`
— e passaria a interagir com tudo o mais que mexe no eixo. Levar um golpe do dono estando com
fome estouraria a irritação, e o culpado seria invisível.

Piso não soma com nada, então não estoura. E no instante em que ele come, o piso some e o
decaimento normal cuida do resto sozinho.

## `MoodState` ganha o conceito

Hoje `MoodState.tick()` só sabe puxar cada eixo para a sua baseline. Passa a aceitar um piso por
eixo, respeitado durante o decaimento:

- o decaimento nunca leva o eixo **abaixo** do piso;
- o piso **não empurra** um eixo que já está acima dele, e **não sobe** um eixo que está abaixo
  por outro motivo — ele só barra a descida. Um Jester recém-invocado com fome não pula de 0 para
  25 de irritação num tick; ele chega lá pelo caminho normal e simplesmente não volta.

Manter isso como "barreira" e não como "valor mínimo instantâneo" importa: a versão instantânea
faria a irritação saltar no exato tick em que a saciedade cruza 60, o que o jogador leria como um
bug.

Os pisos são passados pelo chamador, não guardados no `MoodState` — ele não deve saber que fome
existe.

## Quem calcula os pisos

O `CompanionEntity`, no tick, a partir do estágio da saciedade:

| Estágio | `irritacao` | `tristeza` |
|---|---|---|
| Saciado | — | — |
| Com fome | `irritationFloorHungry` (25) | — |
| Faminto | `irritationFloorStarving` (50) | `sadnessFloorStarving` (30) |

A tristeza só entra no faminto de propósito: ela decai a `0,5/min`, quatro vezes mais devagar que
a irritação, então ele fica melancólico um bom tempo **depois** de já ter comido. É isso que dá
peso a tê-lo deixado passar fome, e é o único efeito da fome que sobrevive à refeição.

**Como testar:** com `dropPerMinute` alto, acompanhar `/companion` enquanto a saciedade cai.
Confirmar que a irritação sobe até parar em 25, depois em 50 ao cruzar o faminto, que a tristeza
só começa a segurar no faminto, e que dar comida faz a irritação voltar a cair na hora enquanto
a tristeza demora bem mais. Bater no Jester com fome e confirmar que a irritação sobe muito
acima do piso e depois volta **até** o piso, não até 0.
