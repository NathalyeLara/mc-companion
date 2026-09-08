# 05 — Feedback da morte: falas e HUD

**Depende de:** 04.

## O problema

Sem sinal nenhum, um minuto de ausência é indistinguível de "perdi ele para sempre". O
jogador vai procurar o corpo, achar que é bug, e o momento mais dramático que o mod tem
passa em silêncio.

O `speech/DeathSpeech.java` que existe hoje trata da morte do **jogador**, não da dele.
Não existe nada escrito para a morte do Jester.

## O que fazer

**Fala na morte.** Uma linha no instante em que ele cai. Pool nova em
`data/companion/speech`, junto das outras — assim dá para editar o texto com `/reload`
sem rebuild, que é a razão de as falas viverem lá.

Atenção ao mesmo problema que o `DeathSpeech` resolve para o jogador: a linha precisa
chegar num momento em que o dono consiga ler. Ao contrário da morte do jogador, aqui não
tem tela de morte no caminho, então mandar na hora deve bastar — mas se o dono estiver em
outra dimensão ou muito longe, vale decidir se a linha vai mesmo assim (recomendado: vai,
é justamente quando ele mais precisa saber).

**Contagem no HUD.** O dono vê quanto falta enquanto ele se recompõe. Reaproveitar o HUD
que já existe (ver `client/ClientForgeEvents.java`) em vez de criar um segundo overlay.

A contagem vive no servidor (task 04), então precisa de um pacote para o cliente. O
`network/BondPacket.java` é o modelo do caminho: pacote → `ClientHooks` → cache no cliente
→ o HUD lê do cache. Não precisa ser por tick: mandar no início, no fim, e a cada segundo
já é mais do que suficiente para um contador de minuto.

Não usar `SynchedEntityData` para isso: o Jester pode estar no spawnpoint, longe do dono e
fora do alcance de tracking, e o dado nunca chegaria.

**Fala na volta.** Outra linha no momento em que ele teleporta de volta para o seu lado.
Pool própria, separada da fala de morte.

**Som e partículas** no momento da volta, para a materialização não ser silenciosa.

## Critério de aceite (QA)

1. O mod compila.
2. Matar o Jester: aparece uma fala dele no chat, no ato.
3. Durante o minuto, o HUD mostra que ele está se recompondo, com o tempo caindo.
4. O contador do HUD chega a zero no mesmo instante em que ele aparece do seu lado.
5. Na volta, aparece uma fala diferente da de morte, mais som e partículas.
6. Deslogar no meio: ao entrar, o HUD mostra o tempo **restante**, não o minuto cheio.
7. Editar os textos das duas pools novas e rodar `/reload`: os textos novos aparecem sem
   precisar recompilar.
8. Quando ele está vivo e normal, o HUD **não** mostra contagem nenhuma.
9. Matar o Jester estando em outra dimensão: a fala e o HUD funcionam mesmo assim.
