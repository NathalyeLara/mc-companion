# 01 — A máscara cai

**Depende de:** nada. É pré-requisito de todas as outras.

## Objetivo

A máscara para de flutuar e passa a cair. O gatilho da invocação deixa de ser um
contador de quarenta ticks e passa a ser o **pouso**. Nada da encenação entra ainda:
no instante em que ela encosta no chão acontece exatamente o que acontece hoje aos 40
ticks — o Jester nasce, o vínculo é marcado, o sininho é entregue, o sino toca.

## Origem

Hoje, em [item/JesterMaskItem.java](../../../src/main/java/com/aikostar/companion/item/JesterMaskItem.java),
`onEntityItemUpdate` devolve `true` durante quarenta ticks. Esse `true` **pula o resto do
`ItemEntity.tick()` inteiro** — é por isso que a máscara não cai, não queima, não some e
não pode ser pega, e é por isso que o contador teve de morar na tag da stack em vez de no
`getAge()`. É esse mecanismo que esta task reaproveita, invertido: o tick continua sendo
pulado, mas agora a queda tem de acontecer **à mão**, porque quem pularia o tick é o mesmo
que aplicaria a gravidade.

Duas armadilhas dessa inversão:

- A máscara caindo como `ItemEntity` comum **queima na lava e no fogo** e some em
  explosão. Como a invocação é uma por jogador para sempre, perder a máscara é perder o
  Jester. Ela tem de continuar intocável enquanto cai.
- Em água funda ou caindo no void, `onGround` **nunca** fica verdadeiro. Sem uma trava, a
  invocação simplesmente não acontece — e a partir da task 02 isso vira uma tela preta
  presa para sempre.

## O que fazer

Em `JesterMaskItem`:

- Apagar `hover()` e a constante `RITUAL_TICKS`. `RITUAL_PARTICLES` também sai (a estrela
  do ritual não tem mais onde tocar).
- `TAG_TOSSED` deixa de contar ritual e passa a contar **ticks de queda**, com o mesmo
  nome de chave e o mesmo papel de gate: sem a marca, nada acontece.
- Enquanto a máscara não pousou, o tick continua sendo pulado (`return true`), e a queda é
  aplicada à mão dentro do `onEntityItemUpdate`: gravidade, movimento e atrito nos mesmos
  valores que o `ItemEntity` usaria, para que a queda seja indistinguível de uma queda
  normal aos olhos do jogador. `setNoGravity(false)`; a máscara **não** fica parada.
- Enquanto cai: imune a fogo, lava e explosão, sem despawn e sem poder ser pega
  (`setPickUpDelay` alto, `setInvulnerable(true)`, `clearFire()` a cada tick).
- **Pousou** (`entity.onGround()`): dispara `summon(...)` na posição em que ela parou.
- **Trava de 100 ticks:** se o contador chegar a 100 sem pouso, dispara `summon(...)` na
  posição atual assim mesmo.
- `summon(...)` continua fazendo hoje o que já faz — spawn, `JesterBind.bind`, sininho,
  sino, partículas, `discard()`. Ele será desmontado na task 02; aqui ele fica intacto.

O gate de "já tem Jester" continua antes de tudo: quem já invocou solta a marca e a
máscara volta a ser item comum, caindo e podendo ser pega.

## Critério de aceite (QA)

1. Jogar a máscara com **Q** no chão plano: ela cai como um item normal (não fica parada
   no ar) e o Jester nasce onde ela parou.
2. Jogar de cima de uma torre alta: ela cai a queda inteira e só invoca ao tocar o chão.
3. Jogar dentro de lava: **não queima**, e a invocação acontece.
4. Jogar num lago fundo: ela afunda; em no máximo 5 segundos a invocação acontece de
   qualquer jeito (trava dos 100 ticks).
5. Tentar correr e pegar a máscara no meio da queda: não é possível.
6. Morrer com a máscara no bolso, jogar num funil e num dispenser: nada invoca.
7. Com o Jester já invocado, jogar uma segunda máscara: ela cai normalmente, pode ser
   pega de volta, e nada acontece.
