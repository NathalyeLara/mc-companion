# Task 9 — `PreferenceLog`

Fase 5 — Preferências. Depende das Tasks 1 e 3. Contexto em `../especificacao.md`.

O registro de gostos. **Entra deliberadamente sem efeito nenhum**: ele conta, decai, persiste e
aparece no debug, e mais nada. Falas são a Task 11, humor e prompt a Task 12.

Isso é de propósito e é a razão de esta ser uma task separada. Os números de preferência são os
mais difíceis de calibrar do plano inteiro (a conta precisa fechar em duas direções ao mesmo
tempo), e a única forma honesta de ajustá-los é vê-los andar no `/companion` durante horas de
jogo, sem nenhuma fala dependendo deles ainda.

## `com.aikostar.companion.preference.PreferenceLog`

Espelha o `MemoryLog`.

- `Map<Item, Float>` — peso por item.
- `record(Item)`: soma `gainPerMeal` (1,5), com teto em `maxWeight` (20,0). Depois `trim()`.
- `tick()`: cada peso perde `decayPerMinute / 1200` por tick, nunca abaixo de 0; entradas que
  chegam a 0 são removidas.
- `trim()`: acima de **8 itens**, descarta o de menor peso. Mesmo padrão do `MemoryLog`, e
  resolve melhor que um cap seco — o que sobra é exatamente o que ele mais comeu, que é
  exatamente o que "preferência" significa.
- `Item favourite()`: o de maior peso, ou null se vazio. **Sem limiar** — quem precisa de limiar
  é quem consome (Task 12).
- `boolean isFavourite(Item)`: topo **e** peso ≥ `threshold`.
- `long lastEaten(Item)`: guardado junto do peso, para a fala de saudade (Task 11).
- `save`/`load` como `ListTag` de `{Id, Weight, LastEaten}`, no padrão do `VisitLog`. Ids que não
  parseiam mais (mod removido) são descartados no load em vez de derrubar o load inteiro.

**Nunca negativo.** Enjoar de comer sempre a mesma coisa contradiz diretamente a fala que o
sistema existe para produzir; é um sistema de sinal oposto e merece ser decidido por si.

## Ligação

- Campo no `CompanionEntity`, `tick()` no bloco server-side, save/load no NBT.
- **`record` é chamado num lugar só**: na saída "comeu" da Task 3. Recusa por saciedade e recusa
  por nojo **não** contam. Se a recusa contasse, o jogador construiria o gosto dele oferecendo a
  mesma maçã sem nunca perdê-la.

## Debug

`/companion` lista os itens registrados com peso, ordenados, marcando qual está acima do limiar.
Sem isto a task não tem como ser verificada — é literalmente o único efeito visível dela.

**Como testar:** com `gainPerMeal` e `decayPerMinute` bem altos para comprimir horas em minutos,
alimentar maçã repetidamente e ver o peso subir no `/companion` e cruzar o limiar. Parar de dar
maçã e ver o peso cair até a entrada sumir. Alimentar 9 itens diferentes e confirmar que a lista
para em 8 e que o descartado foi o de menor peso. Oferecer comida com ele saciado e confirmar
que **nada** foi registrado. Reiniciar o mundo e conferir que os pesos voltaram.
