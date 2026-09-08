# Task 4 — Ligação no `receiveGift`

Fase 2 — Orçamento de presentes. Depende da Task 3 (`GiftPacing`). Contexto em
`../especificacao.md`.

**Task de risco médio**: mexe em `CompanionEntity.receiveGift`, que hoje já funciona para todo
presente do jogo, comida incluída. A comida não pode mudar de comportamento nesta task.

## Onde entram os dois novos portões

`receiveGift` já separa `edible` no topo. O novo código só se aplica ao ramo **não-comestível**
(`!edible`), e entra **depois** do `giftCooldown` (`memoryTriggers.onGift`, que continua
intocado — é outra coisa, 2s de cooldown de memória/humor) e **antes** de `eventLog.offer`:

```java
if (!edible) {
    if (this.giftPacing.isLocked()) {
        // bloqueio de 3 minutos: recusa falada
        this.showGiftParticles(ModParticles.STAR.get());
        LocalSpeech.force(this, "gift_refused"); // ignora o silence floor, como diagnosticado na Task 0
        return false;
    }
    if (this.eventLog.isPendingCall() || this.hasOpenDialogue()) {
        // meio de outra troca: recusa muda
        this.showGiftParticles(ModParticles.STAR.get());
        if (player instanceof ServerPlayer server) {
            server.displayClientMessage(Component.translatable("message.companion.gift_busy"), true);
        }
        return false;
    }
}
```

Isto tem que vir **antes** de `memoryTriggers.onGift` ser chamado (que já gasta o cooldown de
2s e grava memória) — uma recusa por orçamento/bloqueio não pode deixar rastro nenhum: sem
memória, sem humor, sem bond, sem consumir o cooldown de 2s. Reler a ordem atual do método e
mover os dois `if` acima de `GiftReaction reaction = this.memoryTriggers.onGift(stack);`, mas
**depois** do bloco de "satiety cheia" (que só se aplica a `edible` mesmo, então a ordem relativa
a ele não importa) — confirmar isso lendo o método atual antes de editar, porque a ordem exata
dos early-returns já existentes é a parte delicada desta task.

Novo texto em `en_us.json`/`pt_br.json`, junto de `message.companion.not_owner`:
```json
"message.companion.gift_busy": "Jester is busy — try again in a moment."
```
```json
"message.companion.gift_busy": "Jester esta ocupado - tente de novo daqui a pouco."
```

## Onde `exchangeStarted()` é chamado

No trecho existente:
```java
SpeechEvent gift = SpeechEvent.gift(stack, reaction, this.level().getGameTime());
boolean speaks = !edible && this.eventLog.offer(gift);
...
} else if (speaks) {
    CompanionSpeech.fire(this, gift);
}
```
Adicionar `this.giftPacing.exchangeStarted();` logo depois de `CompanionSpeech.fire(this, gift);`
— só quando a chamada é de fato disparada (não quando `offer` recusa por outro gate; nesse caso
não há troca para fechar depois, e não queremos que `GiftPacing.tick()` fique esperando por uma
troca que nunca abriu).

## O que não muda

- Todo o ramo `edible` — comida não toca em `giftPacing`.
- `GiftTable`, `MemoryTriggers.onGift`, `showGiftReaction`, `addBond` para o caminho aceito —
  idênticos ao que já funcionam hoje.
- O item continua voltando pra mão do jogador em toda recusa (`return false`) — mesmo contrato
  que já existe para o caso de saciedade cheia e de `giftCooldown`.

## Como testar

1. Dar um presente não-comestível, responder à pergunta rápido — a troca fecha (confirmar via
   `/companion` debug da Task 6, ou só observando o chat) e um segundo presente logo em seguida
   ainda é aceito.
2. Dar um terceiro presente não-comestível logo depois do segundo (dentro do orçamento de 2) —
   deve ser recusado com a fala do pool `gift_refused`, item na mão, partícula `STAR`.
3. Repetir a tentativa de presente enquanto o bloqueio de 3 minutos está ativo — sempre a mesma
   recusa falada, nunca conta como uma "terceira troca" que reinicia o relógio.
4. Dar um presente, e **antes** de responder à pergunta (diálogo aberto), tentar dar outro —
   deve ser a recusa muda: só partículas + mensagem na actionbar, nada no chat.
5. Esperar os 3 minutos completos e tentar de novo — aceito normalmente, orçamento volta a 2.
6. Dar comida durante o bloqueio de 3 minutos — sempre aceita, sem qualquer interação com
   `giftPacing`.
7. Confirmar que `memoryTriggers.onGift`, o humor e o bond **não mudam** em nenhuma das recusas
   acima (comparar `/companion mood` e `/companion bond` antes/depois).
