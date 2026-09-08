# 03 — Teleporte automático estilo lobo

**Depende de:** nada. Precisa estar pronta **antes** da 04, que depende do estado
"se recompondo" definido aqui.

## O problema

Hoje o Jester **nunca teleporta**. O `MoveToOwnerGoal` só chama
`getNavigation().moveTo()` (`entity/goal/MoveToOwnerGoal.java:68`) — não existe o
teleporte que um lobo vanilla faz ao passar de 12 blocos. E o `ComeGoal`, que é a única
coisa que traz ele de volta sob comando, **anda** e desiste em 30 segundos
(`entity/goal/ComeGoal.java:26`).

Resultado: dá para perder o Jester vivo, com facilidade e sem recuperação — portal do
Nether, morrer e renascer longe, elytra, barco, ou simplesmente correr. Com invocação
única isso deixa de ser inconveniência e vira game over silencioso.

## O que fazer

**Mesma dimensão** — no `FollowOwnerGoal` (ou no `MoveToOwnerGoal`, se for o lugar certo
para os três goals herdarem): se o dono está a mais de ~24 blocos **e** a navegação não
tem rota até ele, teleportar para perto do dono em vez de continuar tentando andar.

Procurar uma posição segura ao redor do dono (chão sólido, sem sufocar, sem lava) e cair
para "ao lado do dono" se nada servir. O vanilla faz isso em `TamableAnimal`; vale olhar
como referência de raio e de teste de posição.

**Outra dimensão** — nenhum goal roda, porque o Jester nem está no mesmo `Level`. Precisa
de um handler no servidor, fora dos goals: periodicamente, se o dono está online e o
Jester dele está em outra dimensão, mover o Jester para a dimensão do dono.

## O estado "se recompondo"

Um flag no `CompanionEntity` (ex.: `isRecovering()`) que **suspende o teleporte automático
e o follow**. Aqui ele nasce sempre `false` e não é usado por ninguém — é a task 04 que
liga. Mas ele tem que existir e ser respeitado *aqui*, senão a 04 quebra: o Jester
renascido no spawnpoint se teleportaria para o dono no primeiro tick e o minuto de espera
simplesmente não existiria.

## Cuidados

- Não teleportar enquanto o dono está sentado, digitando, ou o Jester está no meio de uma
  ação — o mesmo tipo de respeito que o `ComeGoal` já tem pelas prioridades de goal.
- Não teleportar se ele está sentado por ordem do dono (`isSitting()`): sentar é uma ordem,
  e sair andando sozinho a contrariaria.
- Um cooldown curto, para não teleportar em loop se o dono estiver num lugar onde nenhuma
  posição segura existe.

## Critério de aceite (QA)

1. O mod compila.
2. Correr 100 blocos em linha reta: o Jester aparece do seu lado em vez de ficar para trás.
3. Atravessar um portal do Nether sozinho: em poucos segundos ele aparece no Nether com você.
4. Morrer longe da base e renascer: ele chega até você.
5. Fugir de barco ou elytra: ele acompanha.
6. Mandar ele sentar e andar 50 blocos: ele **continua sentado** onde estava, não teleporta.
7. Ficar a 10 blocos dele numa sala aberta: ele **anda** normalmente, sem teleportar. O
   teleporte é a exceção para quando andar não resolve, não o comportamento padrão.
8. Deixar ele no Overworld, ir para o End e ficar lá alguns minutos: ele atravessa.
