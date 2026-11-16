# Task 2 — Mudo durante a troca

Fase 1 — Fundação. Sem dependências (não depende da Task 1). Contexto em `../especificacao.md`.

Resolve sozinha metade da queixa original: falas ociosas / reativas soltando por cima de uma
chamada de IA em andamento.

## O que fazer

Em `LocalSpeech.java`, as três sobrecargas de `speak(...)` (a que recebe `Map`, a que recebe
`ServerPlayer`, e a de um argumento que delega para a de `Map`) checam hoje só
`companion.getEventLog().isSilenced()`. Adicionar a mesma checagem que já existe em
`CompanionEventLog.isReady()` para "ocupado":

```java
if (companion.getEventLog().isPendingCall() || companion.hasOpenDialogue()) {
    LOGGER.debug("Dropping local line from '{}': the companion is mid-exchange", pool);
    return false;
}
```

Antes ou depois do check de `isSilenced()` — ordem não importa, ambos são early-return que
resultam no mesmo "silêncio, log e sai". Manter o log de debug existente para o silence floor e
adicionar um equivalente para o novo motivo, para o `/companion debug` conseguir distinguir os
dois casos depois (a Task 6 usa isso).

**Não mexer em `force()` nem em `say()`** — continuam respondendo sempre, é ação explícita do
jogador (`/companion say`, `first_meeting`, morte, menu de Q&A).

`CompanionEventLog.isPendingCall()` e `CompanionEntity.hasOpenDialogue()` já existem e são
públicos — não precisa criar nada novo aqui, só ligar o que já está lá.

## Como testar

1. Dar um presente não-comestível para abrir uma chamada de IA. Enquanto ela está no ar (antes
   da primeira fala chegar), forçar uma fala automática — por exemplo atacar o Jester
   (`AttackSpeech`) ou esperar o idle chatter rolar — e confirmar que **nada** aparece no chat
   até a fala do presente chegar.
2. Depois que a fala do presente abre o diálogo (a dica "(type in the chat to answer)"), repetir
   o teste antes de responder: nenhuma fala automática deve aparecer até o jogador responder ou
   os 60s de `dialogueTimeoutTicks` passarem.
3. Confirmar que o menu de Q&A (`/companion` GUI → pergunta) e `/companion say <pool>` continuam
   funcionando normalmente mesmo com uma chamada em voo — não devem ser afetados por esta task.
4. Confirmar no log (`LOGGER.debug`) que a linha nova de "mid-exchange" aparece nos casos 1 e 2,
   e não nos outros.
