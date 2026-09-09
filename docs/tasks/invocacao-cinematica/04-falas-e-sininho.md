# 04 — As falas e o sininho

**Depende de:** 03 (performance e trava de câmera).

## Objetivo

Acabado o número, ele fala. Uma abertura sorteada entre três, um respiro de três
segundos, e a fala com que ele entrega o sininho — o item chegando ao inventário no mesmo
instante da frase que o explica.

## Origem

Hoje o sininho cai no inventário **no mesmo tick do spawn, calado**, dentro de
`JesterMaskItem.summon()`. Ele aparece do nada e o jogador não sabe o que é.

E existe uma colisão que precisa ser resolvida aqui:
[speech/FirstMeeting.java](../../../src/main/java/com/aikostar/companion/speech/FirstMeeting.java)
já solta uma apresentação, uma vez na vida, assim que o dono chega perto do Jester. Como
o dono está do lado dele no instante da invocação, adicionar as falas novas sem mais nada
daria ao jogador **duas apresentações seguidas**. As falas novas são inequivocamente de
primeiro encontro, então são elas que ficam: o `FirstMeeting` é marcado como cumprido no
nascimento (task 02, `t=20`) e nunca dispara. `first_meeting.json` continua no
repositório, intocado e inerte.

As falas saem por `LocalSpeech.force`, como as da morte e da volta em `JesterRevival` — a
versão que ignora a trava de silêncio e o "meio de conversa", porque são falas pedidas
pela cena e não sorteadas pelo ambiente. O carregador bilíngue já resolve `pt_br` sozinho:
basta o arquivo existir nas duas pastas.

## O que fazer

**Pools novas**, em `data/companion/speech/` (inglês) e `data/companion/speech/pt_br/`:

`jester_summon.json` — as três aberturas, sorteadas:

| en | pt_br |
|---|---|
| ...Oh. So this is the one who called me. Hm. I expected something different. Well... you have my attention. Now, tell me—what exactly did you summon me for? | ...Oh. Então é este que me chamou. Hm. Eu esperava outra coisa. Bem... você tem a minha atenção. Agora me diga — pra que exatamente você me invocou? |
| ...Oh. So you're the one who called me. Hm. How curious. Well... I suppose we'll be seeing a lot of each other. | ...Oh. Então é você quem me chamou. Hm. Que curioso. Bem... suponho que vamos nos ver bastante. |
| ...You called, and here I am. Convenient, isn't it? Well... you've got yourself a Jester now. | ...Você chamou, e aqui estou. Conveniente, não? Bem... agora você tem um Jester. |

As duas primeiras abrem quase iguais em inglês de propósito, e a diferença tem de
sobreviver à tradução: a primeira diz *"this is the one"* (ele te avaliando, em terceira
pessoa) e a segunda *"you're the one"* (direto).

`jester_summon_bell.json` — uma linha só, fixa (nome escolhido para não colidir com
`jester_bell.json`, que é a fala de **tocar** o guizo):

> I suppose we should have some way of keeping in touch, shouldn't we? Here, take this little bell. Give it a ring whenever you want to speak with me. I'll hear it.

> Suponho que devêssemos ter algum jeito de manter contato, não é mesmo? Tome, fique com este sininho. Toque sempre que quiser falar comigo. Eu vou ouvir.

**Na cena:**

- **t=162** — acabada a performance, `LocalSpeech.force(companion, "jester_summon", owner)`.
- **t=222** — `jester_summon_bell`, e **no mesmo tick** o sininho no inventário (com o
  `drop` de sempre se estiver cheio) e a badalada de `ModSounds.BELL`. Os três juntos: a
  frase explica o item que acabou de aparecer.

**Fora da cena:** tirar a entrega do sininho de `summon()`, e travar o `FirstMeeting`
como cumprido no nascimento.

## Critério de aceite (QA)

1. Invocar: acabado o número, sai **uma** das três aberturas, e três segundos depois a
   fala do sininho.
2. O sininho aparece no inventário **junto** com a fala dele, com o som de sino — nunca antes.
3. A apresentação antiga (*"Ladies and gentlemen! And... you."* e as outras cinco) **não
   aparece**, nem na hora nem depois de andar com ele.
4. Com o mod em português, as duas falas saem em português; em inglês, em inglês.
5. Invocar três vezes em mundos diferentes e ver as três aberturas distintas saindo.
6. Com o inventário cheio, o sininho cai no chão em vez de sumir.
7. `/reload` não acusa nenhum dos arquivos novos como JSON malformado.
