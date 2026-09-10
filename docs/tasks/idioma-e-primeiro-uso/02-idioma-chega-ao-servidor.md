# 02 — Idioma chega ao servidor

**Depende de:** 01 (settings.json do cliente).

## Objetivo

O idioma e o modo de IA escolhidos pelo jogador chegam ao servidor no login, do mesmo
jeito que a key já chega hoje — e chegam **mesmo sem key**, o que hoje não acontece.

## Origem

Hoje `CredentialsPacket` ([network/CredentialsPacket.java](../../../src/main/java/com/aikostar/companion/network/CredentialsPacket.java))
carrega só `apiKey` e `model`, e `ClientForgeEvents.onLoggingIn`
([client/ClientForgeEvents.java:52](../../../src/main/java/com/aikostar/companion/client/ClientForgeEvents.java#L52))
só o envia **quando há key** — sem key, `warnIn` é armado e a função retorna sem mandar
nada. Isso é o problema central desta task: um jogador PT sem key hoje não tem como
avisar o servidor de que fala português, porque nenhum packet sai.

`CredentialStore` ([credentials/CredentialStore.java](../../../src/main/java/com/aikostar/companion/credentials/CredentialStore.java))
já é o padrão certo para isso — em memória, por uuid, esquecido no logout — só precisa
guardar mais um valor.

## O que fazer

**`CredentialsPacket`**: soma `language` (String) e `aiEnabled` (boolean) ao corpo —
`writeUtf`/`readUtf` para o idioma (mesmo cap de tamanho pequeno que `model` já usa,
uns 8 caracteres bastam) e `writeBoolean`/`readBoolean` para o flag. Não é preciso um
packet novo nem mexer no id posicional em `ModNetwork.register()` — é o mesmo packet
crescendo dois campos, como `model` já divide o corpo com `apiKey`.

Cuidado ao decidir o construtor: hoje `CredentialsPacket(CompanionCredentials)` deriva
tudo de um único record. Com o settings entrando, o chamador (`ClientForgeEvents` e a
tela de Config) vai ter em mãos um `CompanionCredentials` **e** um `CompanionSettings`
separados — o construtor precisa aceitar os dois, não só o primeiro.

**`CredentialStore`**: troca de guardar só `CompanionCredentials` para guardar também o
idioma e o `aiEnabled` recebidos — ou um record novo `PlayerSession(CompanionCredentials
credentials, String language, boolean aiEnabled)` no lugar do valor atual, com um getter
por campo. `CompanionCredentials.EMPTY` continua sendo o "nada configurado ainda"; o
idioma default nesse caso é `SpeechLanguage.DEFAULT` (inglês), que é o que já vale hoje
para um jogador sem sessão nenhuma no store.

**`ClientForgeEvents.onLoggingIn`**: o envio do packet deixa de estar atrás do
`if (!credentials.hasKey()) { ...; return; }`. A lógica vira: monta o packet com
`CredentialsFile.load()` e `SettingsFile.load()`, manda sempre (respeitando o já
existente `if (event.getConnection() == null || !ModNetwork.CHANNEL.isRemotePresent(...))
return;` — isso continua igual, é o servidor vanilla sem o mod que não deve receber
nada). O aviso amarelo de "sem key" (`warnIn`) continua existindo, mas passa a considerar
também `aiEnabled` — ver task 10, que cobre exatamente esse ponto.

**`CredentialsPacket.handle`**: grava os três valores (key, modelo, idioma, aiEnabled) no
store num só `CredentialStore.put`.

**Quem lê o idioma para o prompt**: `CompanionSpeech` hoje usa `Config.speechLanguage`
(`companion/speech/CompanionSpeech.java:93` e `:140`) e `CompanionCommand` também
([command/CompanionCommand.java:455](../../../src/main/java/com/aikostar/companion/command/CompanionCommand.java#L455)
e `:1285`). Os dois pontos passam a ler o idioma do dono a partir de
`CredentialStore.get(ownerId)` — o texto inteiro em inglês que `SpeechLanguage.byCode`
devolveria (`"English"`, `"Brazilian Portuguese"`, ...), convertido do código curto
`en_us`/`pt_br` guardado no store. `Config.speechLanguage` e a entrada `speechLanguage`
do toml ficam mortos — esta task só para de lê-los. (Depois desta série os dois foram
apagados do `Config`; ver README, "fora de escopo".)

## Critério de aceite (QA)

1. O mod compila.
2. Sem `credentials.json` nenhum, entrar num mundo local: o `CredentialsPacket` ainda
   sai (checar com um log temporário ou breakpoint) e o servidor recebe idioma e
   `aiEnabled` do padrão (`en_us`, `true`).
3. Com `settings.json` marcando `pt_br`, entrar num mundo: um comando ou log que leia
   `CredentialStore.get(ownerId)` no servidor mostra `pt_br`/o texto correspondente.
4. Deslogar e reconectar: o valor no store reflete o que está no disco naquele momento
   (não fica preso ao valor da conexão anterior).
