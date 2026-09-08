# 04 — Morte e renascimento

**Depende de:** 02 (o vínculo e o lugar no NBT do dono) e 03 (o estado "se recompondo").

## Objetivo

O Jester morre normalmente, mas **volta sozinho** — sem gastar máscara, e lembrando de
tudo. Reaparece no spawnpoint do dono na hora, e teleporta para o lado dele 1 minuto depois.

## Por que salvar NBT

O bond mora no **jogador** e sobrevive a tudo (`bond/Bond.java:82`). Todo o resto mora no
**Jester** e morre com ele: humor, saciedade, preferências, memórias, gatilhos de memória,
log de falas, sentado/defendendo (`entity/CompanionEntity.java:935`). Sem salvar, ele
voltaria amnésico — e num mod cujo coração é o vínculo, apagar a memória dele é pior do
que matá-lo.

## O que fazer

**Na morte** — `LivingDeathEvent` filtrando `CompanionEntity` com dono:

1. Capturar o NBT inteiro dele (`saveWithoutId(new CompoundTag())`) **antes** da remoção.
2. Guardar no NBT persistente do dono, ao lado da flag da task 02:
   `companion:JesterNbt` e `companion:JesterRespawnTicks` (1200 = 60s × 20).
3. Deixar ele morrer normalmente. Nada de cancelar o evento.

**Se o dono está online**, recriar o Jester **imediatamente**:

- Posição: `ServerPlayer.getRespawnPosition()` / `getRespawnDimension()`. Se não existe,
  está bloqueada ou não dá para achar lugar seguro, usar o spawn do mundo; se nem isso
  servir, nascer direto ao lado do dono.
- Carregar o NBT salvo de volta nele, restaurando vida cheia.
- Marcar `isRecovering(true)` — é isso que impede o teleporte da task 03 de anular o
  minuto de espera. Ele fica no spawnpoint, vivo, sem seguir ninguém.

**Se o dono está offline**, não faz nada além de guardar. O NBT fica esperando.

**A contagem** roda em `PlayerTickEvent` (servidor, fase END), no dono:

- Só decrementa com o dono **online**. Deslogar congela; entrar retoma de onde parou.
- Se o dono entra e existe `JesterNbt` sem Jester vivo (morreu com ele offline), é aí que
  o Jester é recriado no spawnpoint e a contagem começa.
- Ao zerar: `isRecovering(false)` e teleportar o Jester para o lado do dono. Limpar o
  `JesterNbt` e o contador.

**A flag do vínculo não é tocada.** Morrer não desvincula, e não devolve máscara.

## Cuidados

- O Jester "se recompondo" não deve seguir, não deve teleportar, e não deve sair andando
  do spawnpoint. Mas **deve** poder ser atacado e morrer de novo — se morrer durante a
  recomposição, o ciclo simplesmente recomeça do zero.
- Se o dono estiver **no** spawnpoint quando ele morre, vai ver o Jester materializar ali.
  Esse é o ponto da mecânica; vale garantir que a posição escolhida seja visível e não
  dentro de um bloco.
- Idempotência: o handler não pode criar dois Jesters se o evento disparar duas vezes, e
  não pode recriar no login se já existe um vivo.

## Critério de aceite (QA)

1. O mod compila.
2. Matar o Jester com `/kill @e[type=companion:companion]` estando longe da base: ele some,
   e você **não** consegue vê-lo por perto.
3. Ir até o seu spawnpoint durante o minuto: ele está lá, vivo, parado, sem te seguir.
4. Esperar 1 minuto onde você estiver: ele teleporta para o seu lado.
5. Depois de voltar, abrir o menu de bond: o **bond está igual** ao de antes da morte.
6. Depois de voltar, checar humor e memórias por `/companion` (mood/memory): **iguais** aos
   de antes da morte. Ele não é um Jester novo.
7. Se ele estava com fome antes de morrer, continua com a mesma saciedade.
8. Nenhuma máscara foi consumida, e nenhuma máscara nova é necessária.
9. Matar ele, sair do mundo aos 20 segundos, entrar de novo: a contagem **retoma** — não
   reinicia do zero nem termina instantaneamente.
10. Num servidor, matar o Jester com o dono offline; quando o dono entra, o Jester aparece
    no spawnpoint dele e a contagem começa naquele momento.
11. Matar ele **durante** a recomposição: o ciclo recomeça, sem duplicar Jester.
12. Depois de voltar, ele volta a seguir e a teleportar normalmente (task 03 destravada).
13. Em nenhum momento existem dois Jesters seus ao mesmo tempo.
