# 03 — Performance e trava de câmera

**Depende de:** 02 (a cena: escuro e nascimento).

## Objetivo

A tela abre **no número**. No tick em que a visão termina de clarear, o Jester começa a
performance, e a câmera do dono fica presa nele até a animação acabar. O jogador é
obrigado a assistir.

## Origem

O lado do Jester já está pronto: `CompanionEntity.playPerformance()`
([entity/CompanionEntity.java:1277](../../../src/main/java/com/aikostar/companion/entity/CompanionEntity.java#L1277))
dispara o trigger, congela o yaw em `actionYaw`, marca `DATA_POSE_CHOREOGRAPHED` e trava o
passo por `PERFORMANCE_TICKS` — 5,0833s no arquivo, 102 ticks. Ele não anda e não olha
para os lados enquanto o número corre, que é exatamente o pedido. O comando de debug
`/companion debug performance` já exercita esse caminho.

O lado do jogador **não existe**: não há nada no mod que mexa na câmera de um
`ServerPlayer`. A trava se faz reescrevendo yaw e pitch a cada tick pelo
`player.connection.teleport(...)`, apontando para os olhos do Jester. Reescrever todo tick
é o que torna a trava dura — o cliente aplica o movimento do mouse localmente, e o
servidor o desfaz no tick seguinte.

O yaw do Jester está congelado desde o nascimento (task 02, virado para o dono), então a
mira do jogador e a pose dele se encaram durante o número inteiro.

## O que fazer

Na classe da cena, continuando a linha do tempo:

- **t=60** — `companion.playPerformance()`. A trava de câmera começa neste tick.
- **t=60 a t=162** — a cada tick, apontar a câmera do dono para os olhos do Jester
  (`connection.teleport` com a posição atual do jogador intocada e yaw/pitch calculados).
  **Só a câmera**: o WASD continua funcionando e o jogador pode andar, pular e cair.
- **t=162** — a performance acaba; a trava solta e a invulnerabilidade dos dois (que na
  task 02 caía aos 60) passa a cair aqui.

A trava **nunca solta por distância**. Se o jogador correr para longe durante os cinco
segundos, ele corre olhando para trás — é o comportamento desejado, e evita que sair
correndo vire uma forma de cancelar a cena.

Cuidados: a posição passada ao `teleport` tem de ser a posição **atual** do jogador a cada
tick, ou a trava o prende no lugar; e o pitch tem de mirar os olhos do Jester, não os pés,
ou de perto a câmera aponta para o chão.

## Critério de aceite (QA)

1. Jogar a máscara: quando a tela clareia, o Jester **já está começando** o número — não
   há um instante dele parado antes de começar.
2. Durante os cinco segundos, mexer o mouse em todas as direções: a câmera resiste e
   volta sozinha para ele.
3. Durante os cinco segundos, andar com WASD: o jogador anda, e a câmera continua nele.
4. Correr para longe durante o número: a câmera continua presa, sem soltar.
5. Colar no Jester e olhar: a câmera aponta para a cabeça dele, não para os pés.
6. Fim do número: a câmera solta imediatamente e o mouse volta a responder por completo.
7. O Jester não anda e não vira a cabeça durante a animação inteira.
8. `/companion debug performance` continua funcionando como antes, **sem** travar a
   câmera de ninguém — a trava é da cena de invocação, não da animação.
