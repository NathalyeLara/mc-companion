# 05 — Pendência e casos feios

**Depende de:** 04 (as falas e o sininho).

## Objetivo

O desfecho da invocação nunca se perde. Deslogar, trocar de dimensão ou morrer no meio da
cena e voltar entrega as duas falas e o sininho — sem repetir a performance e sem repetir
o escuro.

## Origem

A cena leva onze segundos entre o pouso e o sininho, e `JesterBind.bind` acontece no
segundo um. Uma queda de conexão em qualquer ponto no meio deixa o jogador com o Jester
para sempre (a flag foi marcada), **sem** as falas de estreia e **sem** o sininho — que é
o item que dá acesso ao QnA. Uma invocação é uma por jogador para sempre: não há segunda
chance de acertar isso.

Onde a flag mora já está decidido pelo próprio [bind/JesterBind.java](../../../src/main/java/com/aikostar/companion/bind/JesterBind.java),
que diz na documentação que é ele quem "possui essa fatia inteira do NBT do jogador, e não
só o boolean". Ela vai ali, sob a sua própria chave namespaced, em
`PERSISTED_NBT_TAG` — o subtag que o Forge copia no `PlayerEvent.Clone`, e é por isso que
morrer no meio da cena também é coberto de graça, sem handler nosso.

O padrão de retomada é o do `JesterRevival.onPlayerTick`: a contagem corre no tick do
**dono**, então deslogar congela e entrar retoma. É a mesma razão de sempre — nos momentos
em que o Jester pode não estar carregado, o tick do jogador é a única coisa que ainda roda.

## O que fazer

- Uma flag persistida de **desfecho pendente**, marcada no nascimento (`t=20`, junto com o
  `bind`) e limpa na entrega do sininho (`t=222`).
- Se o dono sair da cena antes de `t=222` — deslogou, trocou de dimensão, morreu — a cena
  é abortada com segurança: **blindness removido, invulnerabilidade removida, trava de
  câmera solta**. Nada pode ficar pendurado no jogador.
- Ao voltar, com a flag pendente e o Jester por perto, o desfecho corre sozinho: fala
  sorteada, três segundos, fala do sininho, sininho, sino. **Sem** performance e **sem**
  tela preta — o jogador já viu o que viu; repetir seria mostrar de novo um número pela
  metade.
- Se ele voltar e o Jester ainda não estiver carregado ou perto, esperar e tentar de novo,
  como o `JesterRevival` faz com o `RETRY_INTERVAL` — a pendência só é limpa quando as
  falas efetivamente chegaram ao chat.
- A entrega tem de ser **idempotente**: dois logins seguidos, um chunk que voltou ou um
  tick duplicado não podem render dois sininhos nem duas falas.

## Critério de aceite (QA)

1. Deslogar **durante o escuro** e voltar: sem tela preta, sem performance; as duas falas
   saem e o sininho chega, uma vez só.
2. Deslogar **no meio da performance** e voltar: mesmo resultado.
3. Deslogar **entre a fala sorteada e a fala do sininho** e voltar: as duas falas e o
   sininho chegam — repetir a abertura é aceitável, faltar o sininho não é.
4. Morrer durante a cena (com `/kill`, já que o dono é invulnerável até `t=162`) e
   renascer: o desfecho chega.
5. Entrar no Nether pelo portal durante a cena: o desfecho chega do outro lado.
6. Nos cinco casos acima, conferir com `/effect` e mexendo o mouse que **não sobrou**
   blindness nem trava de câmera.
7. Deslogar e entrar três vezes seguidas com a pendência aberta: **um** sininho no total,
   nunca dois.
8. Fluxo normal, sem deslogar nenhuma vez: nada muda em relação à task 04, e a pendência
   é aberta e fechada sem o jogador perceber.
