# Task 6 — Preempção no papo ocioso

Fase 2 — A voz da fome. Depende das Tasks 0, 2 e 5. Contexto em `../especificacao.md`.

Faz o Jester reclamar de fome sozinho — **sem criar canal de fala novo**.

## O problema que esta task existe para não criar

Ele vai passar ~36 minutos de cada hora com fome. Se as falas de fome fossem um gatilho próprio,
com moeda e cooldown seus (como o `StareSpeech` ou o `WeaponSpeech`), o volume total de fala do
mod quase dobraria. O sistema inteiro é calibrado para o contrário: piso de silêncio de 20s,
cooldown de 4 min no ocioso, cota 2-em-5 na IA, cooldown próprio em cada gatilho.

Então a fome não ganha voz nova. Ela **toma a vaga** da fala ociosa.

## A mudança

No `IdleChatter`, entre "a moeda deu cara" e "peça o pool ao `SpeechMood`":

```
se estágio != SACIADO e random < chanceDoEstagio:
    pool = estágio.pool()      // "hungry" ou "starving"
senão:
    pool = SpeechMood.select(...)   // como hoje
```

Chances: `hungryLineChance` 50%, `starvingLineChance` 80%.

O sorteio (em vez de preempção total) é deliberado: preempção total calaria as 108 falas de
humor durante mais da metade do tempo de jogo, e a persona viraria um estômago. Com sorteio, a
fome vai furando a conversa cada vez mais sem apagar o resto — e o bloco de humor que sair vai
estar tingido de irritação de qualquer jeito, porque o piso da Task 4 já garante
`irritacao ≥ 25`.

## Cooldown pela metade no faminto

No estágio `FAMINTO`, `idleCooldownTicks` vale **metade** (4 min → 2 min). É o único momento em
que insistir é o comportamento certo, e é finito: termina quando o jogador dá comida.

Não vira config própria — é uma divisão por 2 sobre o valor já configurável, para não haver dois
números que precisam ser mantidos coerentes à mão.

## O que não muda

Tudo o mais no `IdleChatter` fica idêntico: a moeda a cada 20s, a checagem de
`eventLog.canSpeak()`, não gastar cota da IA, não armar o cooldown de 90s, não entrar no log de
eventos, não persistir. A fala de fome é uma fala ociosa — só o texto muda.

**Como testar:** com `dropPerMinute` alto e `idleChance` alto, ficar parado perto dele por ~10
minutos anotando cada fala e o estágio no momento. Com fome, esperar aproximadamente metade das
falas do bloco `hungry` e metade dos blocos de humor. No faminto, esperar a maioria de
`starving` e o dobro da frequência. Dar comida e confirmar que ele volta a falar só de humor,
na cadência normal.
