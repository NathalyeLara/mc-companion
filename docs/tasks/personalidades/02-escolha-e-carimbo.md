# 02 — Escolha no menu e carimbo na invocação

**Depende de:** 01.

## Por que

A personalidade inicial é uma preferência do jogador, escolhida fora do mundo. Ela só vira a
personalidade de um Jester no momento em que ele nasce. Esta task leva a preferência do PC do
jogador até o servidor e a grava no Jester quando a máscara o invoca. A tela que muda a
preferência vem na 04; aqui ela ainda pode ser editada no `settings.json` para testar.

## O que fazer

**Preferência.** O `CompanionSettings` ganha o campo `personality` (id; padrão `"sassy"`), e o
`SettingsFile` lê e grava esse campo. Um id desconhecido no arquivo cai para o padrão com aviso no
log, como o idioma.

**Envio ao servidor.** O `CredentialsPacket` e o `PlayerSession` passam a carregar o id junto com o
idioma e o `aiEnabled`. Esse é o mesmo pacote que já vai no login e quando a config é salva.

**Carimbo.** Quando o `JesterMaskItem` invoca o Jester, depois que a invocação dá certo, faça
`PersonalityStore.set(dono, personalidade da sessão)`. O servidor confere o id que recebeu:

- id desconhecido → `DEFAULT`;
- id de uma personalidade **incompleta** no servidor (ver 03, `PersonalityPools.isComplete`) →
  `DEFAULT`. Até a 03 existir, só o `sassy` é aceito.

**Não sobrescrever.** Se o dono **já tem** registro no `PersonalityStore`, o carimbo não acontece.
Isso cobre a máscara reaproveitada e a troca feita antes pelo comando ou pelo Editar Mundo.

**Não muda depois.** Mudar a preferência no `settings.json` (ou na tela da 04) com um Jester já
existente não mexe nele. O `PlayerSession` só é lido no momento do carimbo.

## Critério de aceite (QA)

1. O mod compila.
2. `settings.json` sem o campo: o jogo abre normalmente, e o campo aparece como `"sassy"` na
   próxima vez que o arquivo for salvo.
3. Com `"personality": "shy"` no `settings.json` (depois da 03, com o Tímido completo), mundo novo:
   o Jester invocado é tímido. Confira com `/companion personality <você>`.
4. Trocar o `settings.json` para `"grumpy"` e entrar de novo no mesmo mundo: o Jester continua tímido.
5. Mundo novo depois disso: o Jester nasce rabugento.
6. Com um id inválido no `settings.json`, o Jester nasce Debochado e há um aviso no log.
7. Multiplayer: dois jogadores com preferências diferentes invocam e cada Jester nasce com a do
   próprio dono.
