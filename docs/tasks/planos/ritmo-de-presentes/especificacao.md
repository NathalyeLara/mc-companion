# Ritmo de presentes — especificação

Dois problemas do mesmo lugar: **falas locais poluindo o chat durante uma chamada de IA**, e
**presentes podendo ser spammados** sem limite. Decidido em grilling — ver histórico da conversa.

## Problema 1 — Falas locais por cima da chamada

`LocalSpeech.speak()` só respeita o *silence floor* de 20s (`Config.silenceFloorTicks`). Não olha
se há uma chamada de IA em voo (`CompanionEventLog.pendingCall`) nem se há um diálogo aberto
(`CompanionEntity.hasOpenDialogue()`). Resultado: idle chatter, `stared_at`, ataque, comida,
aldeia e arma podem soltar uma fala no meio de uma troca com o modelo, poluindo o chat.

**Regra nova:** `LocalSpeech.speak()` (as três sobrecargas) passa a checar, além do silence floor,
se o Jester está **ocupado** — chamada em voo ou diálogo aberto — e nesse caso não fala.

- Cobre da chamada sair até a fala final chegar ao chat, **ou** até o diálogo caducar (60s,
  `Config.dialogueTimeoutTicks`) se o jogador nunca responder.
- `LocalSpeech.force()` (usado por `first_meeting`, morte do jogador, `/companion say`) e
  `LocalSpeech.say()` (usado pelo menu de Q&A) **não mudam** — são ação explícita do jogador ou
  ocasião única, e sempre respondem.

## Problema 2 — Spam de presentes

Hoje `MemoryTriggers.onGift` só tem 2s de cooldown (`Config.memoryGiftCooldownTicks`); fora isso
o jogador pode empurrar presentes sem parar.

**Regra nova:** orçamento de **2 trocas completas** por janela; ao esgotar, **3 minutos**
(`Config.giftLockoutSeconds`) sem aceitar presentes não-comestíveis, com falas próprias de
recusa. Ao final da janela de bloqueio, o orçamento volta a 2.

### O que é uma "troca completa"

A chamada de IA disparada por `SpeechEvent.gift` (`CompanionSpeech.fire`) mais a resposta do
jogador ao diálogo aberto mais a reação final do Jester (`CompanionSpeech.react` →
`deliverReaction`). Uma troca fecha quando não há mais chamada em voo **nem** diálogo aberto —
seja porque o jogador respondeu e a reação chegou, seja porque o diálogo caducou em 60s sem
resposta (ignorar a pergunta também fecha e gasta a troca; não é brecha para spammar).

### O que conta no orçamento

- Só **presentes não-comestíveis** (os que hoje passam por `eventLog.offer` e disparam
  `CompanionSpeech.fire`). Comida (`FoodSpeech.covers`) fica **fora de tudo isto**: continua
  sempre aceita, sempre local, nunca conta e nunca é recusada — é o único jeito de alimentar o
  Jester e as próprias regras de saciedade já governam ela.
- Uma troca só é debitada quando a **primeira fala do Jester chega ao chat** (o `deliver()` de
  `CompanionSpeech`). Uma chamada que falha (rede, chave errada) ou que é barrada por outro motivo
  não gasta nada — o jogador não é punido por um erro que não é dele.

### Presente no meio de uma troca (chamada em voo ou diálogo aberto)

Recusa **muda**: o item fica na mão, sai um puff de partículas e uma mensagem na actionbar —
igual ao padrão já existente de `message.companion.not_owner`. Nada no chat, para não poluir
justamente a conversa que está rolando.

### Presente durante o bloqueio de 3 minutos

Recusa **falada**: item fica na mão, partículas, e uma linha nova do pool `gift_refused`
(datapack, a escrever). Essa fala **ignora o silence floor de 20s** — mesmo trato do menu de
Q&A: o jogador apertou o botão de dar presente, uma ação explícita merece resposta sempre. (Se
por acaso o Jester estiver no meio de outra troca nesse instante, prevalece a recusa muda do
caso anterior — nunca fala por cima de uma chamada.)

### Presente fura os cooldowns da IA

O evento `PRESENTE` passa a furar tanto o cooldown global de 90s da IA
(`CompanionEventLog.isOnCooldown`) quanto o silence floor de 20s
(`CompanionEventLog.isSilenced`) dentro de `isReady()`/`offer()`. É ato deliberado do jogador —
entregar um item e ganhar silêncio de volta lê como bug — e o teto real agora é o orçamento de
2 + o bloqueio de 3 minutos, mais duro que os 90s.

## Config novo

```java
public static int giftExchangeBudget = 2;
public static int giftLockoutSeconds = 180;
```
Seguindo o padrão do resto do sistema de fala (`Config.speechCooldownTicks` etc.), como opções
do Forge config, calibráveis de ouvido sem recompilar.

## Persistência

**Não persiste.** Nem o orçamento nem o relógio de bloqueio vão para o NBT do Jester — como o
resto do estado curto de fala (diálogo, chamada em voo, histórico de eventos). Um restart do
mundo devolve o orçamento cheio; ninguém reinicia o mundo só para burlar 3 minutos de espera.

## Peças novas

- **`GiftPacing`** (novo, em `speech/` ou `gift/`): dono do orçamento e do relógio de bloqueio de
  um Jester. Não persistido, guardado como campo comum em `CompanionEntity` (como
  `CompanionEventLog`, `RecentLines` etc.).
  - `boolean isLocked()` — true durante os 3 minutos.
  - `long lockRemaining()` — para o debug/`/companion` readout, no mesmo espírito de
    `SpeechCooldown.remaining`.
  - Fecha a troca por **tick** (verificando `!pendingCall && !hasOpenDialogue()` a cada tick do
    Jester enquanto uma troca estiver aberta) — cobre resposta dada e diálogo caducado no mesmo
    lugar, sem duplicar a lógica de expiração que já vive em `Dialogue.isExpired`.
  - Ao fechar a 2ª troca da janela, arma o relógio de 3 minutos.

## O que não muda

- Comida: caminho intacto, sempre local, sempre aceita (dentro das regras de saciedade já
  existentes).
- Todo item não-comestível continua indo para `GiftTable`, `MemoryTriggers.onGift`,
  `showGiftReaction`, bond — só a permissão de **falar sobre ele agora** que ganha o novo portão.
- `Config.memoryGiftCooldownTicks` (2s) continua existindo — é outra coisa, o cooldown da
  memória/humor, não o de fala.

## Como testar (visão geral; cada task tem os passos próprios)

1. Provocar uma chamada de IA (dar um presente não-comestível) e, enquanto ela está no ar,
   forçar uma fala automática (ex.: atacar o Jester) — não deve aparecer nada no chat até a
   troca fechar.
2. Dar dois presentes não-comestíveis seguidos, respondendo rápido às perguntas — o segundo tem
   que falar mesmo com menos de 90s desde o primeiro.
3. Tentar um terceiro presente logo em seguida — item volta pra mão, fala de recusa no chat.
4. Esperar os 3 minutos e tentar de novo — aceita normalmente, orçamento volta a 2.
5. Dar um presente e, enquanto a troca está aberta, tentar dar outro — item volta pra mão,
   só partículas + actionbar, nada no chat.
6. Dar comida durante o bloqueio de 3 minutos — sempre aceita, sem ligação nenhuma com o resto.
7. Abrir um diálogo e não responder por 60s — a troca fecha sozinha e conta para o orçamento.
