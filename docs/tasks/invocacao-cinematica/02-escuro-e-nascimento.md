# 02 — A cena: escuro e nascimento

**Depende de:** 01 (a máscara cai).

## Objetivo

O pouso deixa de invocar num tick só e passa a **abrir uma cena**. A tela do dono fecha
em preto, o Jester nasce dentro do escuro — em silêncio, sem partícula, virado de frente
para ele — e a tela abre. O jogador nunca vê o momento da aparição.

Ao fim desta task a cena termina aí: assim que clareia, o Jester está parado ali e o
sininho já está no inventário, calado, como hoje. Performance e falas são das tasks 03 e 04.

## Origem

Não existe nada no mod que dirija uma sequência ao longo de vários ticks do lado do
jogador. O que mais se parece é [entity/JesterRevival.java](../../../src/main/java/com/aikostar/companion/entity/JesterRevival.java):
ele conta no `PlayerTickEvent` do **dono**, e não no tick do Jester, justamente porque
precisa funcionar nos momentos em que não há Jester nenhum tickando. A cena da invocação
tem exatamente esse problema entre `t=0` e `t=20` — a máscara já sumiu do papel de ator e
o Jester ainda não existe. O mesmo desenho serve, e a task 05 vai depender dele.

Do `JesterRevival` também vem, pronto, a busca por chão pisável (`ground()` / `isSafe()`,
com `BlockPathTypes.WALKABLE` e caixa de colisão livre) e o fallback de nascer ao lado do
dono. A máscara pode muito bem parar num buraco de um bloco, em cima de uma cerca ou num
vão onde o Jester não cabe, e hoje `summon()` não verifica nada — ele faz `moveTo` na
posição bruta.

O blindness não corta seco: removido o efeito, a névoa leva cerca de um segundo para
abrir. Por isso o efeito sai aos 40 e não aos 60 — a clareada tem de **terminar** no tick
em que a task 03 vai começar a performance.

## O que fazer

**Classe nova** (sugestão: `entity/SummonScene.java`, ao lado do `JesterRevival`, no mesmo
molde de subscriber Forge) que dirige a cena tick a tick a partir do dono:

- **t=0** — badalada de `ModSounds.BELL` na posição da máscara. `MobEffects.BLINDNESS`
  aplicado **só ao dono** (`ServerPlayer`), sem partículas de poção e sem ícone. Dono e
  Jester marcados como invulneráveis e não-alvejáveis.
- **t=20** — o Jester nasce. Posição: onde a máscara parou; se ali não couber, o chão
  pisável mais próximo num raio de 2 (mesma busca do `JesterRevival`); se nem isso, ao
  lado do dono. Yaw: **calculado a partir da posição do dono**, de frente para ele — não
  `owner.getYRot()`, que hoje o deixa de costas. Sem som e sem partícula: a materialização
  é invisível de propósito. Aqui entram `JesterBind.bind(owner)` e o `discard()` da máscara.
- **t=40** — blindness removido. A clareada nativa corre sozinha até t≈60.
- **t=60** — fim da cena, por enquanto. A invulnerabilidade cai aqui até a task 03
  estendê-la ao fim da performance.

O sininho continua sendo entregue como hoje, no nascimento, calado. Sai na task 04.

A cena tem de sobreviver ao dono deslogar no meio sem deixar ninguém invulnerável para
sempre nem cego para sempre — o tratamento completo é a task 05, mas **já nesta task** o
blindness e a invulnerabilidade têm de cair de qualquer jeito ao fim do prazo, mesmo que
o resto da cena falhe.

## Critério de aceite (QA)

1. Jogar a máscara: no instante do pouso ouve-se o sino e a tela fecha em preto.
2. Quando a tela clareia, o Jester já está lá, **de frente para você**. Em nenhum momento
   é possível ver ele aparecer.
3. O escuro dura cerca de três segundos — o suficiente para pesar, sem parecer travamento.
4. Jogar a máscara dentro de um buraco de um bloco, em cima de uma cerca e encostada numa
   parede: nas três, o Jester nasce inteiro, em pé, sem ficar entufado num bloco.
5. Com um segundo jogador ao lado no servidor: **a tela dele não escurece**, e ele vê o
   Jester aparecer normalmente.
6. Levar um creeper ou um esqueleto para perto e invocar: nem o dono nem o Jester tomam
   dano durante o escuro.
7. Depois da cena, o blindness não fica sobrando: a tela está limpa e `/effect` não lista
   nada no jogador.
