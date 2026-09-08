# 10 — Aviso de "sem key" respeita o modo escolhido

**Depende de:** 01 (settings.json do cliente), 08 (tela de boas-vindas).

## Objetivo

O aviso amarelo no chat ("Companion has no API key...") só aparece para quem nunca
decidiu nada, ou para quem tinha uma key e a perdeu — nunca para quem escolheu
deliberadamente "Jogar sem IA". Depois da task 08, ter `aiEnabled == false` deixa de ser
sinônimo de "configuração incompleta".

## Origem

Hoje o aviso é armado sempre que `!CredentialsFile.load().hasKey()`
([client/ClientForgeEvents.java:52-59](../../../src/main/java/com/aikostar/companion/client/ClientForgeEvents.java#L52-L59)),
e mostrado 2 segundos depois do login
([client/ClientForgeEvents.java:88-97](../../../src/main/java/com/aikostar/companion/client/ClientForgeEvents.java#L88-L97)).
Isso é exatamente correto para quem nunca abriu a tela de boas-vindas (mas depois da
task 08 esse caso praticamente não existe mais — Começar exige uma decisão) e para quem
apagou a key do disco depois. É errado para quem passou pela tela e marcou "Jogar sem
IA" de propósito: hoje essa pessoa não tem key e veria o aviso todo santo login, como se
tivesse esquecido de configurar algo.

## O que fazer

**`ClientForgeEvents.onLoggingIn`**: a condição que arma `warnIn` passa de
`!credentials.hasKey()` para `!credentials.hasKey() && SettingsFile.load().aiEnabled()`
— só avisa quando falta key **e** a IA está ligada. Marcar "Jogar sem IA" na tela de
boas-vindas ou na de Config zera esse aviso para sempre (até o jogador religar a IA e
ficar sem key de novo).

**Texto do aviso** (`message.companion.no_api_key`, `assets/companion/lang/*.json`):
revisar se a frase ainda faz sentido no novo contexto — hoje diz só "set one in
Mods > Companion > Config"; vale mencionar também que dá para desligar a IA por lá, para
quem lê o aviso e prefere não usar key nenhuma ter o caminho dito explicitamente, em vez
de descobrir sozinho. Ajustar nos dois idiomas.

## Critério de aceite (QA)

1. O mod compila.
2. Passar pela tela de boas-vindas marcando "Jogar sem IA", entrar num mundo: nenhum
   aviso amarelo aparece no chat.
3. Passar pela tela de boas-vindas com uma key válida, depois apagar `credentials.json`
   à mão e entrar num mundo: o aviso aparece (key sumiu, mas a IA continua "ligada" na
   preferência).
4. Com IA desligada e depois religada pela tela de Config sem colocar key: o aviso volta
   a aparecer no próximo login.
5. O texto do aviso, nos dois idiomas, está atualizado e claro.
