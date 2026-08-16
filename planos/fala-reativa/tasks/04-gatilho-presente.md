# Task 4 — Gatilho de presente

Fase 1 — Gatilhos. Depende das Tasks 2 e 3. Contexto completo em `../especificacao.md`.

Ligar o presente, que já existe por inteiro no lado do humor, ao `CompanionEventLog`.

## O que já existe

`CompanionEntity.mobInteract` → `MemoryTriggers.onGift(stack)` → `GiftTable.lookup(stack)` → registra a memória `PRESENTE` e aplica as emoções da tabela. O retorno ao jogador é só partícula, em `showGiftReaction`.

Nada disso muda. O gatilho de fala entra **em cima**, sem alterar o comportamento de humor.

## O que fazer

Depois de `onGift` devolver uma `GiftReaction` não nula (nula = dentro do cooldown de 2s, já filtrado), montar um `SpeechEvent` do tipo `PRESENTE` e oferecê-lo ao log.

O `detail` precisa dar à IA o suficiente para reagir **ao item certo e à intensidade certa**:

- Nome legível do item (`stack.getHoverName().getString()`).
- Se a reação foi boa, ruim ou indiferente, e quão forte — derivado de `reaction.weight()` (-5 a +5). Palavra, não número: a IA não deve ver a escala interna.
- As emoções que a `GiftTable` acabou de mexer, se houver, também como palavra.

Rótulo curto para o histórico: `ganhou <item>`.

`PRESENTE` **não** passa pela cota — presente é ação deliberada do jogador, e o Jester ficar mudo depois de receber um diamante lê como bug. Ele passa por todos os outros gates (contexto, call em voo, cooldown global).

## Pronto quando

- Dar um item ao companion registra um `SpeechEvent` de `PRESENTE` com o nome do item no `detail`.
- Dar um item com o dono a 50 blocos não registra nada.
- Dar dois itens em sequência dentro do cooldown global registra só o primeiro.
- O humor e a memória continuam se comportando exatamente como antes.
- Compila.
