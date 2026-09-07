# Task 8 — Efeitos de comportamento (FUTURO, fora do escopo)

Fase 4. Depende da **Task 7**. **Não implementar junto com as anteriores.**

Este arquivo não é uma task pronta: é o registro do que ficou de fora e por quê, para que a decisão
não se perca e para que a próxima conversa comece de um lugar melhor do que uma folha em branco.

## O que é

Quatro das 19 perguntas deveriam mudar o comportamento do Jester, não só produzir fala:

| Pergunta | `QnaEffect` | O que deveria fazer |
|---|---|---|
| Sit down | `SIT` | fica parado esperando, sem seguir o jogador |
| Save me | `DEFEND_MODE` | entra em modo agressivo contra mobs e protege o jogador |
| Calm down | `CALM` | sai do modo agressivo |
| Come to me | `COME` | vem até o jogador |

O enum `QnaEffect` (Task 4) já declara os quatro. Nada os consome.

## Por que ficou de fora

Cada um mexe na árvore de goals da `CompanionEntity`, precisa de estado em NBT, de sincronia para a
animação, e de uma regra de saída — o que tira o Jester de `SIT` se o jogador nunca voltar? Isso não
cabe junto com uma interface nova sem transformar a entrega num bloco impossível de revisar.

O `SIT` ainda depende de uma **pose sentada** que não existe no modelo. Essa é uma peça de arte, não
de código, e tem um cronograma próprio.

## O que já sabemos

- **`COME` é o mais barato.** `MoveToOwnerGoal` e `ApproachOwnerGoal` já existem; o efeito é
  provavelmente disparar o que já está ali, não escrever um goal novo.
- **`SIT` e `DEFEND_MODE`/`CALM` são estados**, não ações. Precisam de NBT (ao contrário de `COME`) e
  de sincronia para o cliente animar. `SIT` bloqueia o `FollowOwnerGoal`; `DEFEND_MODE` mexe no
  `DefendGoal`/`HuntGoal`.
- **As falas já existem** para os quatro, nos quatro tiers, e as correntes de repetição de
  `sit_down`, `save_me` e `come_to_me` foram escritas **assumindo que o estado existe** — *"Still
  sitting."*, *"You can stop checking."*, *"I haven't moved."* só fazem sentido com ele realmente
  sentado. Enquanto a Task 8 não vier, essas falas dizem uma coisa que não é verdade. É o custo
  conhecido de separar as tasks, e é aceitável: elas continuam engraçadas.

## Quebrar em pelo menos

1. Pose sentada no modelo e na animação (arte).
2. `SIT` como estado: NBT, sincronia, bloqueio dos goals de movimento, regra de saída.
3. `DEFEND_MODE` / `CALM` como estado, no `DefendGoal` e no `HuntGoal`.
4. `COME` como ação.
5. Ligar os quatro ao `QnaEffect` no handler da Task 7.


_____________________

INFORMAÇÕES IMPORTANTES. 

~ A ANIMAÇÃO DE SENTAR ESTÁ EM "C:\Users\AikoStar\Desktop\jester_animations\sitting.animation.json" JUNTO COM "C:\Users\AikoStar\Desktop\jester_animations\idle_sitting.animation.json" QUE FICA CONSTANTEMENTE ATIVADO DURANTE O TEMPO EM QUE O JESTER ESTÁ SENTADO
~ `COME` APENAS FAZ O JESTER DELIBERADAMENTE ANDAR ATÉ O JOGADOR. O JESTER TAMBÉM VOLTARÁ A IR ATRÁS DE INIMIGOS PARA ATACA-LOS PORQUE AGORA ELE TEM UMA ANIMAÇÃO DE ATAQUE REAL. "C:\Users\AikoStar\Desktop\jester_animations\heavy_swing.animation.json"
