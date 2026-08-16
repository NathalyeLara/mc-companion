# Task 2 — `CompanionEventLog` e o tipo de evento

Fase 1 — Infraestrutura. Depende da Task 1. Contexto completo em `../especificacao.md`.

Criar o pacote `speech` com o log de eventos em memória que passa a ser o único ponto de entrada da IA.

## `SpeechEvent`

Um record (ou classe pequena) com:

- `SpeechEventType type` — enum `PRESENTE`, `BIOMA`, `ESTRUTURA`. Cada um com uma `key` estável, como `MemoryType` já faz.
- `String detail` — o que a IA precisa saber: nome do item e o peso da reação da `GiftTable`, ou o nome legível do bioma, ou o nome da estrutura.
- `long timestamp` — `level().getGameTime()` no momento do evento.

Além do `detail` completo, o evento precisa saber produzir um **rótulo curto** para o histórico do prompt (`ganhou ferro`, `entrou no deserto`), porque o prompt leva só três desses.

## `CompanionEventLog`

Uma instância por `CompanionEntity`, criada como campo final ao lado de `MemoryLog` e `MemoryTriggers`, e exposta por um getter.

Responsabilidades:

- Guardar as últimas N entradas (N pequeno, 8 basta) num buffer circular, descartando as mais velhas.
- `List<SpeechEvent> recent(int count)` — as `count` mais recentes, mais nova primeiro, para o prompt.
- `void tick()` — chamado de `CompanionEntity.tick()`, só no lado servidor, junto de `mood.tick()` e companhia. Por enquanto só avança timers internos; os gates entram na Task 3.

O log **não** é persistido: é contexto de curto prazo.

## Gate de contexto

Um método que responde se este companion pode falar agora: tem `ownerUUID`, o dono está online (`getOwner() != null`), no mesmo `Level` e dentro de `Config.memoryProximityRadius`. A lógica de proximidade já existe em `MemoryTriggers.isOwnerNear()` — extrair para um lugar comum em vez de duplicar.

## Pronto quando

- `companion.getEventLog()` existe e devolve o log.
- Registrar um evento à mão e ler `recent(3)` devolve os três mais recentes, mais novo primeiro.
- O buffer não cresce sem limite.
- O gate de contexto responde `false` para companion sem dono, dono offline, dono em outra dimensão e dono longe.
- Compila.
