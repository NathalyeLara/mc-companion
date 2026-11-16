# Task 3 — Fontes de bond

Fase 1. Depende da **Task 1** (a **2** deixa o teste visual mais fácil, mas não é obrigatória).
Contexto em `../especificacao.md`.

Faz o número subir sozinho. A quarta fonte — perguntas — fica na **Task 7**, junto com o resto do
menu.

## Os valores

Constantes em Java, documentadas onde são usadas. Nada vai para o `Config`.

| Fonte | Bond |
|---|---|
| Comida aceita | `+2` |
| Presente não-comestível | `+3` |
| Convivência (5 min) | `+1` |

A conta que esses números precisam fechar está na especificação, em "Ganhos". Ela merece um
comentário no código: mudar um deles sozinho quebra o ritmo de 25h em silêncio.

## Comida e presente

Ponto único: `CompanionEntity.receiveGift`. Os dois ramos já estão separados ali pelo `edible`.

**Só conta o que ele aceita.** As saídas antecipadas do método — cheio demais, não aceita presente
daquele jogador, pilha vazia — já retornam antes; o bond entra depois delas, junto com o humor e a
memória. Uma oferta recusada tem que deixar o mundo exatamente como encontrou, e isso já é uma
regra escrita naquele método.

Um presente **negativo** (`GiftTable` diz que é ofensivo) ainda dá bond? **Sim, os mesmos +3.** O
bond registra que os dois interagiram, não se deu certo; a bronca é da `IRRITACAO`, que já acontece.
Documentar essa decisão no ponto onde o bond é somado, porque ela parece um bug para quem lê depois.

## Convivência

Contador próprio no tick do servidor da `CompanionEntity`, ao lado dos outros relógios que já vivem
ali.

```
se isOwnerNear():  contador++
senão:             contador = 0
se contador >= 5 minutos em ticks:  Bond.add(dono, 1); contador = 0
```

**Cinco minutos contínuos**, e o contador zera assim que o dono se afasta — é convivência, não tempo
acumulado.

Fora de NBT. Um contador de até 5 minutos que reinicia no relog custa ao jogador, na pior das
hipóteses, um ponto de bond.

Sem detecção de AFK. Ficar parado ao lado dele rende `12/h`, ou **83 horas** para chegar a 1000 —
não é um exploit que valha código, e a alternativa (exigir que o jogador tenha se movido) puniria
quem está minerando parado ou construindo no lugar.

`isOwnerNear()` já cobre dono online, vivo, na mesma dimensão e dentro do raio. Não reimplementar
isso.

## Como testar

1. `/companion bond set 0`. Dar um item **não-comestível** que ele aceite → `3`.
2. Dar comida com ele com fome → `5` (`+2`).
3. Dar comida com ele **cheio** (ele recusa) → continua `5`.
4. Dar um item ofensivo da `GiftTable` → `+3` mesmo assim, e a irritação sobe como já subia.
5. Ficar 5 minutos parado ao lado dele sem fazer nada → `+1`. Conferir que **não** dá `+1` a cada
   tick nem a cada minuto.
6. Ficar 4 minutos perto, afastar-se 30 segundos, voltar e ficar mais 2 minutos → **nada**. O
   contador zerou.
7. Ir para o Nether e ficar 5 minutos lá com o Jester no Overworld → nada.
