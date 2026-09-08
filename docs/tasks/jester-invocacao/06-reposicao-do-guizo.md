# 06 — Reposição do guizo

**Depende de:** 02.

## Por que

O guizo não tem receita — ele é objeto do vínculo, não item de crafting. E na task 07 ele
vira a **única** porta para a tela de bond/QnA. Se o dono perder o guizo na lava, no void,
ou jogar fora sem querer, ele fica sem acesso ao QnA para sempre — do mesmo jeito
irreversível que a máscara.

## O que fazer

Verificar se o dono, já vinculado, tem **algum** Small Bell no inventário (inclusive na
offhand). Se não tiver, o Jester **entrega** um.

**Quando verificar:**
- No login do jogador.
- Quando o jogador renasce.
- Periodicamente, de poucos em poucos segundos (não a cada tick — é uma varredura de
  inventário).

**Como entregar:** o Jester precisa estar por perto e não estar "se recompondo" (task 04).
Como o teleporte automático da task 03 garante que ele está sempre perto, isso não trava
nada na prática — só evita a cena absurda de um guizo aparecer do nada com ele a 2000
blocos ou morto.

A entrega é uma cena, não uma regra invisível: uma fala dele, o som `ModSounds.BELL`, e o
item indo para o inventário (ou caindo aos pés do dono se o inventário estiver cheio).

Cooldown para não entregar dois seguidos enquanto o item ainda está no chão a caminho do
inventário.

## Critério de aceite (QA)

1. O mod compila.
2. Jogar o guizo na lava: em poucos segundos o Jester entrega outro, com fala e som.
3. Morrer e perder o guizo no void: ao renascer, ele entrega outro.
4. Ter um guizo no inventário: ele **não** entrega mais nenhum. Nunca se acumulam dois.
5. Ter o guizo na offhand ou no fim da hotbar: continua contando, ele não entrega outro.
6. Entrar no mundo sem guizo nenhum: ele entrega um logo no login.
7. Enquanto ele está "se recompondo" (task 04), nenhum guizo aparece; a entrega acontece
   depois que ele volta.
8. Um jogador **não vinculado** nunca recebe guizo nenhum.
9. Inventário cheio: o guizo cai no chão aos seus pés em vez de sumir.
