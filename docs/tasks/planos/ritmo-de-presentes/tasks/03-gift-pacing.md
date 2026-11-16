# Task 3 — GiftPacing

Fase 2 — Orçamento de presentes. Depende da Task 0 (pool `gift_refused`). Não depende da Fase 1.
Contexto em `../especificacao.md`.

A peça nova do plano. Dono do orçamento de trocas e do relógio de bloqueio de um único Jester —
não persistido, mesma categoria de `CompanionEventLog`/`RecentLines`/`IdleChatter`: campo comum
em `CompanionEntity`, recriado do zero a cada load.

## Classe nova: `speech/GiftPacing.java`

Seguir o estilo do resto do pacote `speech` (javadoc de classe explicando o *porquê*, não só o
*o quê*; `SpeechCooldown.remaining` como o utilitário de stamp+duração já usado por
`CompanionEventLog`/`IdleChatter` — reusar em vez de reinventar).

Estado:
```java
private final CompanionEntity companion;
private int exchangesLeft = Config.giftExchangeBudget;
private long lockedUntil = SpeechCooldown.NEVER; // ou um stamp, ver abaixo
private boolean exchangeOpen; // uma troca está em andamento agora
```

(`SpeechCooldown.NEVER` é package-private hoje — ou expor um jeito de reusar, ou guardar aqui um
stamp `lockStart` e usar `SpeechCooldown.remaining(lockStart, now, lockoutTicks)` do mesmo jeito
que `IdleChatter` faz. Preferir reuso: se `NEVER` precisar ficar visível fora do pacote `speech`,
`GiftPacing` já está no mesmo pacote, então não há problema de visibilidade.)

### API

- `boolean isLocked()` — `SpeechCooldown.remaining(lockStart, now, lockoutTicks) > 0`, onde
  `lockoutTicks = Config.giftLockoutSeconds * 20`.
- `long lockRemaining()` — os ticks restantes, para o debug (Task 6).
- `int exchangesLeft()` — para o debug.
- `boolean canAccept()` — `!isLocked()` (a checagem que `receiveGift` chama antes de qualquer
  coisa; o orçamento em si só é decrementado quando uma troca *fecha*, não quando abre — ver
  abaixo).
- `void exchangeStarted()` — chamado quando `CompanionSpeech.fire` é efetivamente disparado para
  um evento de presente (ver Task 4). Marca `exchangeOpen = true`. Não mexe no orçamento ainda.
- `void tick()` — chamado do tick do `CompanionEntity` (junto dos outros `.tick()` em
  `CompanionEntity.tick()`). Só faz algo se `exchangeOpen`:
  ```java
  if (!this.exchangeOpen) return;
  if (this.companion.getEventLog().isPendingCall() || this.companion.hasOpenDialogue()) return;
  this.exchangeOpen = false;
  this.exchangesLeft--;
  if (this.exchangesLeft <= 0) {
      this.exchangesLeft = Config.giftExchangeBudget;
      this.lockStart = this.companion.level().getGameTime();
  }
  ```
  Isto fecha a troca tanto quando a reação final chegou (`pendingCall` cai e o diálogo já foi
  consumido por `DialogueChat`) quanto quando o diálogo caducou sem resposta
  (`hasOpenDialogue()` já retorna false sozinho quando `Dialogue.isExpired` — ver
  `CompanionEntity.getDialogue()`, que limpa o campo na leitura preguiçosa). Não precisa
  duplicar a lógica de expiração.

  **Cuidado com a ordem**: no tick em que `exchangeStarted()` é chamado, `pendingCall` já está
  true (arma antes do disparo — ver `CompanionEventLog.offer`/`callStarted`), então o próprio
  tick que abre a troca não a fecha no mesmo instante. Mas é preciso garantir que o primeiro
  `tick()` depois de `exchangeStarted()` não rode *antes* de `pendingCall` ter sido setado — como
  `receiveGift` chama tudo de forma síncrona no mesmo tick do servidor antes do próximo
  `CompanionEntity.tick()`, isso já é garantido pela ordem natural de chamada (ver Task 4).

- Sem `save`/`load` — propositalmente. Um restart devolve `exchangesLeft = Config.giftExchangeBudget`
  e `lockStart` não setado (sem bloqueio).

## Ligação em `CompanionEntity`

```java
private final GiftPacing giftPacing = new GiftPacing(this);
public GiftPacing getGiftPacing() { return this.giftPacing; }
```
E em `tick()`, junto do resto: `this.giftPacing.tick();` — mesmo bloco condicional (server-side)
dos outros `.tick()` da lista (`idleChatter.tick()` etc.).

## Como testar

Ainda não há ligação com `receiveGift` (Task 4), então o teste aqui é por unidade/inspeção:
- Compila.
- `giftPacing.exchangesLeft()` começa em `Config.giftExchangeBudget`.
- Chamar `exchangeStarted()` manualmente (via um teste ad-hoc ou observando na Task 4) e simular
  fechamento — confirmar que depois de `giftExchangeBudget` fechamentos, `isLocked()` vira true e
  `exchangesLeft()` volta ao valor cheio só depois de `giftLockoutSeconds`.
