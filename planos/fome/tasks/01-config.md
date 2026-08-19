# Task 1 — Config

Fase 1 — Saciedade. Sem dependências. Contexto em `../especificacao.md`.

Só declara os valores. Nada os lê ainda; existe para que todas as tasks seguintes já encontrem
as chaves prontas e para que a calibração no jogo não exija recompilar.

Seguir o padrão já usado no `Config`: `BUILDER.comment(...).defineInRange(...)` na construção, e
um campo `public static` derivado no `bake`, com as conversões `TICKS_PER_MINUTE` /
`TICKS_PER_SECOND` feitas ali.

## Bloco `satiety`

| Chave | Default | Faixa | O que é |
|---|---|---|---|
| `dropPerMinute` | `1.67` | 0,0 - 100,0 | pontos perdidos por minuto in-game. 0 desativa a fome. |
| `nutritionMultiplier` | `3.0` | 0,1 - 20,0 | o `K` de `nutrição × faixa × K` |
| `hungryThreshold` | `60` | 0 - 100 | abaixo disso ele aceita comida e o estágio vira "com fome" |
| `starvingThreshold` | `25` | 0 - 100 | abaixo disso o estágio vira "faminto" |
| `likedMultiplier` | `1.25` | 0,1 - 5,0 | faixa para delta 2-3 no `GiftTable` |
| `lovedMultiplier` | `1.5` | 0,1 - 5,0 | faixa para delta ≥ 4 |
| `irritationFloorHungry` | `25.0` | 0,0 - 100,0 | piso de `irritacao` com fome |
| `irritationFloorStarving` | `50.0` | 0,0 - 100,0 | piso de `irritacao` faminto |
| `sadnessFloorStarving` | `30.0` | 0,0 - 100,0 | piso de `tristeza`, só no faminto |
| `hungryLineChance` | `0.5` | 0,0 - 1,0 | chance da linha ociosa virar fala de fome, com fome |
| `starvingLineChance` | `0.8` | 0,0 - 1,0 | idem, faminto |

O multiplicador da faixa neutra é fixo em `1.0` e não vai para a config — ele **é** a definição
de "nutrição normal", e deixá-lo editável só cria um jeito de quebrar a escala inteira sem
perceber.

## Bloco `preference`

| Chave | Default | Faixa | O que é |
|---|---|---|---|
| `gainPerMeal` | `1.5` | 0,0 - 20,0 | peso somado ao item comido |
| `decayPerMinute` | `0.056` | 0,0 - 10,0 | peso perdido por item por minuto. 0 desativa o esquecimento. |
| `threshold` | `10.0` | 0,0 - 100,0 | peso a partir do qual o item é "favorito" para as falas |
| `maxWeight` | `20.0` | 1,0 - 100,0 | teto por item |
| `favouriteMoodBonus` | `1.0` | 0,0 - 20,0 | extra em `felicidade` ao comer o favorito |
| `missingAfterMinutes` | `20` | 0 - 600 | tempo sem comer o favorito até a fala de saudade liberar |

**A conta que precisa fechar** — está na especificação e vale repetir aqui, porque mudar um
desses números sozinho quebra o sistema em silêncio:

- alimentando só um item (~5 refeições/hora): ganho `7,5/h` − decaimento `3,33/h` = `+4,17/h`
  → limiar 10 em **~2h24**;
- parando de dar aquele item: 10 → 0 em **3h**.

Se `gainPerMeal` cair para `1.0`, o líquido vira `+1,67/h` e o limiar leva **6 horas**.

**Como testar:** `/reload` ou reiniciar e conferir que o TOML foi gerado com todas as chaves e
que nada quebrou. Nenhum comportamento muda nesta task.
