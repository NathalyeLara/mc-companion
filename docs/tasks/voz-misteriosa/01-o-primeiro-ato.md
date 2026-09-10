# 01 — O primeiro ato

**Depende de:** —.

## Por que

O jogador entra num mundo com o mod instalado e não há nada ali. O Jester existe atrás de
uma receita que ninguém tem motivo para procurar. Esta task é a porta: a primeira coisa
que o mod diz a um jogador novo, e a única que ele precisa ouvir para conseguir começar.

Ela também traz toda a estrutura que o segundo ato vai usar — a classe, os flags, o
agendamento por tick — então é ela que decide se o resto fica barato ou caro.

## O que fazer

Classe nova `com.aikostar.companion.speech.MysteriousVoice`,
`@Mod.EventBusSubscriber(bus = Bus.FORGE)`, **servidor apenas**. Dois handlers, o mesmo par
que `BellReplenish` já usa: `PlayerEvent.PlayerLoggedInEvent` e `TickEvent.ServerTickEvent`.

**Quem recebe.** No login, o jogador entra na fila do primeiro ato se — e só se — as três
coisas forem verdade: o flag do primeiro ato não está gravado, `JesterBind.isBound()` é
falso, e ele não tem nenhuma máscara no inventário. Qualquer uma delas quebra, e ele nunca
mais é considerado naquele mundo.

**O agendamento.** Cinco segundos depois do login sai a primeira linha; as outras duas vêm
~3s depois uma da outra. O tempo é contado no `ServerTickEvent`, num mapa em memória de
jogador para o tick da próxima linha. Não a cada tick para cada jogador online — só para
quem está na fila, e o mapa esvazia sozinho quando a última linha sai.

**O que persiste é só "já saiu".** Um único flag booleano no `getPersistentData()` sob
`PERSISTED_NBT_TAG`, com chave namespaced `companion:MysteriousActOne`, exatamente como
`JesterBind` faz. O agendamento em si nunca é gravado: se o jogador deslogar no meio dos
cinco segundos, o flag ainda não está lá e o ato inteiro recomeça no próximo login. Gravar
o flag na **última** linha, não na primeira, é o que faz isso funcionar.

**Como a linha aparece.** `player.sendSystemMessage(...)` com `Component.translatable`,
estilizado em itálico e cinza-escuro. A chave viaja para o cliente e o `ModLanguage`
resolve no idioma do mod — nada de idioma nesta classe.

**O texto.** Três chaves `message.companion.mysterious.act_one.0/1/2` em
`assets/companion/lang/en_us.json` e `pt_br.json`. A primeira é a chegada — a linha na
chave de *"so you're new to this world, I see..."*. A segunda é a olhada no jogador. A
terceira é a lista, e é a única que carrega informação: **quatro pedaços de ferro, um olho
que observa, farinha de osso, linha**. Nomes na voz dela, não nomes de item do jogo — o
jogador reconhece o que é a partir da descrição, que é o ponto.

A voz não é o Jester. Não usa a pontuação dele, não faz piada de plateia, não chama o
jogador de público. Ela observa e acha graça.

## Critério de aceite (QA)

1. O mod compila.
2. Mundo novo: cinco segundos depois de entrar, a primeira linha aparece; as outras duas
   vêm em seguida, uma a cada ~3s. Itálico cinza, sem nome e sem prefixo.
3. Sair e entrar de novo no mesmo mundo: nenhuma linha aparece.
4. Morrer e renascer: nenhuma linha aparece.
5. Ir para o Nether ou para o End e voltar: nenhuma linha aparece.
6. Criar um mundo novo: as três linhas aparecem de novo.
7. Trocar o idioma do mod para português no menu principal e criar um mundo: as três
   linhas saem em português.
8. Entrar num mundo já com a máscara no inventário (`/give`): nenhuma linha aparece, nem
   nesse login nem em nenhum outro daquele mundo.
9. Entrar num mundo com o Jester já invocado: nenhuma linha aparece.
10. Deslogar 2 segundos depois de entrar, antes de qualquer linha: no próximo login o ato
    inteiro sai do começo, as três linhas.
11. Deslogar entre a segunda e a terceira linha: no próximo login as três saem de novo,
    do começo.
12. Dois jogadores em multiplayer: cada um recebe as suas três linhas no seu próprio
    tempo, e nenhum vê as do outro.
