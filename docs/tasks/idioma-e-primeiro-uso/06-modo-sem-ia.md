# 06 — Modo sem IA: os três gatilhos mudos

**Depende de:** 03 (carregador bilíngue), 04 (falas dos pools em português — para a voz
já estar calibrada nos dois idiomas).

## Objetivo

Com `aiEnabled == false` (ver task 01/02), os três gatilhos que hoje só falam via chamada
à IA passam a falar de um pool escrito, com o nome do bioma/estrutura/presente encaixado
por `{name}`. Com `aiEnabled == true` nada muda — continuam indo para
`CompanionSpeech.fire` como hoje.

## Origem

Hoje, sem key configurada, `OpenRouterClient.request` falha com `ModelException`
(`ai/OpenRouterClient.java:98`) e o erro é engolido em silêncio por `CompanionSpeech.fire`
(propósito documentado na própria classe: "a dead network, a missing key or an answer
that comes home to a companion nobody is around to hear all end the same way: a log entry
and silence"). Os três pontos afetados:

- **Bioma** — `BiomeTrigger.tryOffer` ([speech/BiomeTrigger.java:91-99](../../../src/main/java/com/aikostar/companion/speech/BiomeTrigger.java#L91-L99)),
  sempre `CompanionSpeech.fire`.
- **Estrutura** — `StructureTrigger.tryOffer` ([speech/StructureTrigger.java:114-125](../../../src/main/java/com/aikostar/companion/speech/StructureTrigger.java#L114-L125)),
  sempre `CompanionSpeech.fire`. A vila já é tratada à parte em `speakVillage` (linha 138),
  com pool escrito (`VILLAGE_POOL`) — não faz parte desta task.
- **Presente não comestível** — `CompanionEntity` linhas
  [892-903](../../../src/main/java/com/aikostar/companion/entity/CompanionEntity.java#L892-L903):
  `!edible && speaks` chama `CompanionSpeech.fire(this, gift)`.

Comida, humor, ociosidade, ser encarado, combate e morte já são 100% locais
(`LocalSpeech`/`FoodSpeech`/`IdleChatter`/`StareSpeech`/`AttackSpeech`/`DeathSpeech`) e
não precisam de nada nesta task.

## O que fazer

**Sete pools novos**, em `data/companion/speech/` e a tradução espelhada em
`data/companion/speech/pt_br/`:

| Pool | Dispara quando | Placeholder | Linhas (por idioma) |
|---|---|---|---|
| `biome_first` | primeira vez num bioma | `{name}` | 12 |
| `biome_return` | volta a um bioma já visitado | `{name}` | 10 |
| `structure_first` | primeira vez numa estrutura | `{name}` | 12 |
| `structure_return` | volta a uma estrutura conhecida | `{name}` | 10 |
| `gift_liked` | presente com `reaction.isPositive()` | `{name}` | 10 |
| `gift_neutral` | presente com peso 0 (nem positivo nem negativo) | `{name}` | 8 |
| `gift_disliked` | presente com `reaction.isNegative()` | `{name}` | 10 |

Total: 72 falas por idioma, 144 no total — mesma voz teatral já fechada nas tasks 04/05.
`{name}` recebe exatamente o que `readableName(...)` já produz nos dois triggers
existentes (ex.: "Plains", "Jungle Temple") e `stack.getHoverName().getString()` no caso
do presente — os mesmos valores que hoje só o prompt da IA via.

**`BiomeTrigger.tryOffer`**: antes de decidir entre `CompanionSpeech.fire` e nada, checa
o `aiEnabled` do dono (via `CredentialStore.get(ownerId)`, task 02 — ou o caminho que a
02 tiver deixado pronto para consultar o modo do dono a partir de uma entidade). Sem IA,
chama `LocalSpeech.speak(this.companion, firstVisit ? "biome_first" : "biome_return",
Map.of("name", readableName(biome)))` em vez de `CompanionSpeech.fire`. O `offer`/`record`
no `eventLog` continua igual — é o mesmo evento sendo registrado, só a saída muda de
lugar; a chamada local não deve gastar a cota nem armar o cooldown de noventa segundos do
`isReady()` que só faz sentido para uma chamada de API (mesmo raciocínio que
`speakVillage` já aplica à vila).

**`StructureTrigger.tryOffer`**: mesmo tratamento, com `structure_first`/`structure_return`.

**`CompanionEntity`, bloco do presente**: quando `!edible` e o dono está sem IA, em vez de
`CompanionSpeech.fire(this, gift)`, chama `LocalSpeech.speak(this, poolFor(reaction),
Map.of("name", stack.getHoverName().getString()))`, onde `poolFor` escolhe entre
`gift_liked`/`gift_neutral`/`gift_disliked` pelos already-existentes `isPositive()` /
`isNegative()` de `GiftReaction`. O `eventLog.offer(gift)` que hoje decide se `speaks` é
`true` continua sendo o gate — só a escolha de quem fala (API ou pool) muda.

## Critério de aceite (QA)

1. O mod compila.
2. Com `aiEnabled = false` no settings e nenhuma key configurada: andar por um bioma
   novo produz uma fala do `biome_first`/`biome_return` com o nome do bioma encaixado
   corretamente, nos dois idiomas.
3. Mesmo teste entrando numa estrutura (não vila) — floresta de troncos gigantes, templo
   na selva, o que estiver perto.
4. Dar um presente inedível (ex.: uma pedra) ao Jester com IA desligada: uma fala de
   `gift_liked`/`gift_neutral`/`gift_disliked` sai, coerente com a reação do
   `GiftTable` para aquele item.
5. Com `aiEnabled = true` e uma key válida: os três gatilhos continuam se comportando
   exatamente como hoje (chamando a API), sem regressão.
6. Nenhum dos três gatilhos, no modo sem IA, gasta a cota de chamadas ou arma o cooldown
   de noventa segundos do `EventLog` — dá para visitar vários biomas/estruturas seguidos
   sem esperar.
