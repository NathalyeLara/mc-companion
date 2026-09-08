# 02 — Vínculo e invocação pela máscara

**Depende de:** 01.

## Objetivo

Jogar a Jester Mask com **Q** invoca o Jester, uma única vez por jogador, para sempre.
A partir daí a máscara é um item morto.

## O vínculo

Uma flag no NBT persistente do dono, no mesmo lugar e do mesmo jeito que o bond
(`Player.PERSISTED_NBT_TAG`, ver `bond/Bond.java:82`). Sobrevive à morte do jogador e ao
reload, que é exatamente o que "para sempre" exige.

Classe nova, sugestão `bind/JesterBind.java`, com o mínimo: `isBound(ServerPlayer)`,
`bind(ServerPlayer)`. A chave `companion:JesterBound`. A task 04 vai pendurar mais coisa
no mesmo lugar (o NBT do Jester morto e a contagem), então vale a classe já nascer
pensando em ser a dona desse pedaço do NBT do jogador.

**A flag nunca é limpa.** Nem pela morte do Jester (ele volta sozinho — task 04), nem
por nada. Não existe desvincular.

## O drop deliberado

Morte, funil, dispenser e bloco quebrado passam todos pelo mesmo caminho de `ItemEntity`
com o `thrower` preenchido, então não dá para distinguir olhando só o item caído. A
distinção vem do `ItemTossEvent`, que **só** dispara quando o jogador aperta Q:

- No `ItemTossEvent`, se o stack é a máscara, marcar o `ItemStack` (ex.: uma tag
  `companion:Tossed`). A marca viaja no item caído porque o `ItemEntity` carrega o stack.
- No `JesterMaskItem.onEntityItemUpdate(ItemStack, ItemEntity)` — o hook do Forge chamado
  na primeira linha do `ItemEntity.tick()`, a cada tick enquanto o item está no chão —
  só agir se a marca estiver lá.

Sem isso, morrer em lava com a máscara no bolso invocaria o Jester dentro da lava e
gastaria a sua única invocação.

## A invocação

No `onEntityItemUpdate`, servidor apenas (`entity.level() instanceof ServerLevel`):

1. O dono é `entity.getOwner()` — o `thrower`, que o `Player.drop()` preenche. Sem dono
   `ServerPlayer`, não faz nada.
2. Se `JesterBind.isBound(dono)` → **não invoca e não consome**. O item fica no chão como
   qualquer outro e pode ser recolhido de volta. Retornar `false` para o tick normal seguir.
3. Encenação opcional de alguns ticks (`entity.getAge()`), com o item parado no ar
   (`setDeltaMovement(Vec3.ZERO)`, `setNoGravity(true)`), partículas de `ModParticles` e o
   som `ModSounds.BELL`. Retornar `true` durante a encenação, para o item não cair, não
   despawnar e não poder ser recolhido no meio.
4. Cria o `CompanionEntity`, `setOwner(dono.getUUID())`, `finalizeSpawn(..., MobSpawnType.TRIGGERED, ...)`,
   `addFreshEntity`.
5. `JesterBind.bind(dono)`.
6. Entrega **um Small Bell** ao dono (task 06 cuida da reposição depois disso).
7. `entity.discard()` — a máscara é consumida.

## O tooltip da máscara inerte

O tooltip roda no cliente, e o cliente não sabe se o jogador já está vinculado — a flag
está no NBT do servidor. Precisa de sincronização.

O caminho já existe e é o mesmo do bond: `network/BondPacket.java` → `ClientHooks.setBond`
→ `ClientBond`. Ou o pacote do bond carrega também o booleano do vínculo, ou nasce um
pacote irmão. Sincronizar nos mesmos três momentos que o `Bond` já sincroniza
(`Bond.onLogin`, `onChangedDimension`, `onRespawn`, em `bond/Bond.java:147`) mais no
instante da invocação.

Com isso, `JesterMaskItem.appendHoverText` mostra:

- **Não vinculado:** o texto atual, "What could happen if you threw it on the ground?"
- **Vinculado:** uma linha nova dizendo que ela já está ligada ao seu Jester e não serve
  para mais nada.

Lang nos dois idiomas.

## Critério de aceite (QA)

1. O mod compila.
2. Jogar a máscara com **Q**, sem nunca ter invocado: o item fica parado no ar, solta
   partículas e som, some, e o Jester aparece no lugar.
3. O Jester que apareceu é seu: bater papo, dar comida e abrir o menu funcionam como se
   tivesse vindo do spawn egg.
4. Um Small Bell entrou no seu inventário na invocação.
5. Craftar uma segunda máscara: o tooltip dela está **diferente** do da primeira, dizendo
   que já está ligada ao seu Jester.
6. Jogar essa segunda máscara com Q: ela **só cai no chão**, não some, não invoca nada, e
   pode ser recolhida de volta.
7. Sair do mundo e voltar: o tooltip continua dizendo que está vinculado (a sincronização
   no login funciona).
8. Morrer segurando uma máscara **nunca usada**: o item cai do cadáver como qualquer outro
   e **não invoca nada**. Dá para recolher e usar depois.
9. Deixar a máscara cair de um bloco quebrado, ou soltá-la por um dispenser: não invoca.
10. Em servidor com dois jogadores, cada um consegue invocar o seu, uma vez cada.
