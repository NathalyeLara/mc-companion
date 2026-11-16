# Task 5 — Presente fura os cooldowns da IA

Fase 3. Depende da Fase 2 estar de pé (orçamento + bloqueio já limitando o spam) — furar os
cooldowns antes disso reabriria exatamente o problema que a Fase 2 fecha. Contexto em
`../especificacao.md`.

## O que fazer

Em `CompanionEventLog.isReady()`:
```java
public boolean isReady() {
    return this.canSpeak()
            && !this.pendingCall
            && !this.companion.hasOpenDialogue()
            && !this.isSilenced()
            && !this.isOnCooldown();
}
```
`isSilenced()` (floor de 20s) e `isOnCooldown()` (cooldown de 90s da IA) precisam deixar de
barrar quando o evento é um presente. A forma mais simples é dar a `offer(SpeechEvent event)`
consciência do tipo, já que ele existe (`event.type() == SpeechEventType.PRESENTE`) e
`needsQuota` já faz exatamente essa distinção por tipo logo abaixo:

```java
public boolean offer(SpeechEvent event) {
    if (!this.isReady(event)) {
        return false;
    }
    ...
}

public boolean isReady(SpeechEvent event) {
    boolean isGift = event.type() == SpeechEventType.PRESENTE;
    return this.canSpeak()
            && !this.pendingCall
            && !this.companion.hasOpenDialogue()
            && (isGift || !this.isSilenced())
            && (isGift || !this.isOnCooldown());
}
```

Manter `isReady()` sem argumento (delegando para `isReady(null)` tratado como "não é presente",
ou mantendo os dois métodos) para os call sites que só querem checar prontidão genérica antes de
gastar o "shot" de um trigger de bioma/estrutura — ver o uso de `isReady()` nesses triggers
(`BiomeTrigger`/`StructureTrigger`) e não quebrar essa chamada.

**`pendingCall` e `hasOpenDialogue()` continuam barrando sempre**, presente incluso — furar esses
dois reabriria o Problema 1 (fala por cima de chamada em andamento) que a Task 2 fechou; o
`GiftPacing` da Task 3/4 já lida com "presente durante outra troca" via recusa muda, então este
caso nem chega até aqui.

## O que não muda

- Todo evento que não é `PRESENTE` (bioma, estrutura, arma, morte, ataque) continua respeitando
  o floor de 20s e o cooldown de 90s exatamente como hoje.
- `needsQuota` não muda — presente já não gastava quota, continua assim.

## Como testar

1. Fazer o Jester falar uma linha qualquer (ex.: forçar `/companion say neutral`) e, menos de
   20s depois, dar um presente não-comestível — a fala do presente deve sair mesmo com o floor
   correndo.
2. Fazer o Jester comentar um bioma/gerar uma chamada de IA por trigger automático, e menos de
   90s depois dar um presente — o presente deve falar mesmo com o cooldown de 90s ainda correndo.
3. Repetir o caso 2 na ordem inversa (presente primeiro, depois andar por um bioma novo dentro de
   90s) — o bioma **continua** sendo barrado pelo cooldown de 90s que o presente armou
   (`lastSpeechTime`), só o presente em si é isento.
4. Confirmar que, com o orçamento de `GiftPacing` esgotado (bloqueio de 3 minutos ativo), o
   presente ainda é recusado normalmente pela Task 4 — este furo é só sobre os cooldowns da IA,
   não sobre o orçamento novo.
