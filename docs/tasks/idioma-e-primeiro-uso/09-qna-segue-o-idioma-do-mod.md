# 09 — Botões do Q&A seguem o idioma do mod

**Depende de:** 01 (settings.json do cliente).

> **Superada.** O esquema de sufixo descrito aqui (`gui.companion.qna.hello.pt_br`, as 19
> chaves duplicadas nos dois arquivos de lang) foi implementado e depois desfeito:
> `ModLanguage` passou a escolher o arquivo de lang pelo idioma do mod para a interface
> inteira, e com isso a chave simples voltou a bastar. As chaves são de novo
> `gui.companion.qna.<id>`, e `getTranslationKey()` não recebe idioma. O objetivo abaixo
> continua valendo — só o meio mudou.

## Objetivo

Os 19 botões do menu de Q&A mostram o texto no idioma escolhido no mod
(`settings.json`), não no idioma do cliente Minecraft — para o botão que o jogador
aperta e a resposta que o Jester dá estarem sempre na mesma língua, mesmo quando alguém
joga com o Minecraft em inglês e o Jester em português (ou o contrário).

## Origem

`QnaList` monta cada linha com `Component.translatable(question.getTranslationKey())`
([client/screen/QnaList.java:132](../../../src/main/java/com/aikostar/companion/client/screen/QnaList.java#L132)),
e `QnaQuestion.getTranslationKey()` devolve `"gui.companion.qna." + id`
([qna/QnaQuestion.java:85-87](../../../src/main/java/com/aikostar/companion/qna/QnaQuestion.java#L85-L87)).
`Component.translatable` resolve essa chave pelo idioma **ativo do cliente Minecraft**
(`Options.languageCode`, o que está em Opções > Idioma) — não há como fazer duas chaves
`gui.companion.qna.hello` coexistirem, uma por idioma do mod, dentro do mesmo
`en_us.json`/`pt_br.json` sem depender de qual dos dois arquivos o Minecraft carregou.
A saída é ter chaves com o idioma **no nome**, presentes idênticas nos dois arquivos de
lang, e escolher o sufixo pelo idioma do mod em vez de deixar o Minecraft escolher o
arquivo inteiro.

## O que fazer

**`QnaQuestion`**: `getTranslationKey()` vira `getTranslationKey(String modLanguage)`,
devolvendo `"gui.companion.qna." + this.id + "." + modLanguage` (`modLanguage` sendo
`"en_us"` ou `"pt_br"`, os mesmos códigos da task 01). A sobrecarga sem argumento pode
continuar existindo chamando a nova com `SpeechLanguage.DEFAULT`'s código, só para não
quebrar outros lugares que a usem sem querer decidir idioma — mas o ponto de uso real
(`QnaList`) passa a chamar sempre a versão com idioma.

**`assets/companion/lang/en_us.json` e `pt_br.json`**: as 19 chaves
`gui.companion.qna.<id>` (ex.: `gui.companion.qna.hello`) viram **duas** chaves cada,
`gui.companion.qna.<id>.en_us` e `gui.companion.qna.<id>.pt_br` — com o mesmo texto
duplicado idêntico nos dois arquivos de lang (a chave `.en_us` tem o mesmo valor em
`en_us.json` e em `pt_br.json`; o mesmo vale para `.pt_br`). Isso é o que garante que o
botão mostra o texto certo independente de qual dos dois arquivos o cliente Minecraft
carregou — a escolha passa a ser só o sufixo da chave, resolvido em Java, e o
`Component.translatable` deixa de decidir idioma sozinho para esse caso específico.

**`QnaList`**: o construtor de cada linha passa a receber (ou ler de algum lugar
acessível — `SettingsFile.load().language()` é o caminho mais direto, já que a tela é
client-only) o idioma do mod, e chama `question.getTranslationKey(language)`.

**Fora desta task**: nome de item, título de tela (`gui.companion.config.title`, etc.),
tooltip, subtítulo de som, nome de tecla — tudo isso continua lido do jeito atual,
seguindo só o idioma do cliente Minecraft. Só as 19 chaves do Q&A duplicam.

## Critério de aceite (QA)

1. O mod compila.
2. Com o cliente Minecraft em inglês e o idioma do mod em português: os 19 botões do
   menu de Q&A aparecem em português, e o resto da UI do mod (título da tela, nomes de
   item) continua em inglês.
3. Com o cliente Minecraft em português e o idioma do mod em inglês: o inverso — botões
   em inglês, resto da UI em português.
4. Com os dois no mesmo idioma (o caso comum): nenhuma mudança visível em relação a hoje.
5. Trocar o idioma do mod (task 07) e reabrir o menu de Q&A sem reiniciar o jogo: os
   botões refletem o novo idioma imediatamente.
