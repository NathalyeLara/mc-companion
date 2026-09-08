# 03 — Carregador bilíngue

**Depende de:** nada (independe de 01/02, mas as tasks 04–06 dependem desta).

## Objetivo

`SpeechPools` e `QnaPools` passam a saber que uma pasta `pt_br/` dentro de
`data/companion/speech/` e `data/companion/qna/` guarda a versão em português dos mesmos
nomes de pool/entrada, e as classes que consomem essas listas passam a pedir a lista do
idioma certo — caindo no inglês sozinhas quando falta o arquivo PT.

## Origem

`SpeechPools` ([speech/SpeechPools.java](../../../src/main/java/com/aikostar/companion/speech/SpeechPools.java))
e `QnaPools` ([qna/QnaPools.java](../../../src/main/java/com/aikostar/companion/qna/QnaPools.java))
já varrem `data/<namespace>/<directory>/` recursivamente via
`SimpleJsonResourceReloadListener` — um arquivo em `speech/pt_br/neutral.json` já chega
no `apply(Map<ResourceLocation, JsonElement> files, ...)` de hoje, só que com o `path()`
da `ResourceLocation` sendo `pt_br/neutral` em vez de `neutral`. O trabalho real é o
`name(ResourceLocation id)` de cada classe passar a reconhecer esse prefixo e guardar a
entrada com uma chave que separe idioma de nome de pool, e os métodos de leitura
(`lines(String pool)`, `entry(String id)`) ganharem uma variante que recebe o idioma.

## O que fazer

**`SpeechPools`**:

- Trocar `Map<String, List<String>> pools` por `Map<String, Map<String, List<String>>>`
  — idioma → pool → linhas — ou uma chave composta `"pt_br:neutral"` num mapa achatado;
  qualquer uma serve, a composta é menos código.
- `name(ResourceLocation id)`: quando o path começa com `pt_br/`, o idioma é `pt_br` e o
  nome do pool é o resto do path; caso contrário o idioma é `en_us` e o nome é o path
  inteiro, exatamente como hoje. Namespaces diferentes de `companion` continuam
  passando pelo `id.toString()` completo, sem o corte de idioma — datapacks de outros
  mods não entram nessa convenção.
- `lines(String language, String pool)`: devolve as linhas daquele idioma; se a chave
  não existir **mas** houver a chave em `en_us` para o mesmo pool, cai no inglês
  silenciosamente (mesmo espírito de "um pool malformado mantém o que já tinha" que a
  classe já pratica com JSON quebrado). `lines(String pool)` antigo pode continuar
  existindo como atalho para `en_us`, usado por quem ainda não foi convertido, e sumir
  quando as tasks 04/06/09 terminarem.
- O roll call de `LOGGER.info("Loaded {} speech pools...")` no fim de `apply` soma os
  dois idiomas separadamente, para ficar visível no log quantos arquivos PT pegaram.

**`QnaPools`**: mesmo tratamento — `entries` vira idioma → id → `QnaEntry`,
`entry(String language, String id)` cai no inglês se faltar a versão PT, e o roll call
existente (a task já teve todo esse cuidado — ver o comentário de classe sobre "any
QnaQuestion with no file loaded is named no log") passa a rodar por idioma, avisando
separadamente se faltar um arquivo PT de uma pergunta.

**Quem chama estas classes** — não é escopo desta task escrever as falas, mas é escopo
desta task fazer os pontos de chamada aceitarem o idioma. Levantamento dos chamadores:

- `LocalSpeech.deliver` ([speech/LocalSpeech.java](../../../src/main/java/com/aikostar/companion/speech/LocalSpeech.java))
  chama `SpeechPools.lines(pool)`. Precisa do idioma do dono da companion — já disponível
  via `CredentialStore.get(companion.getOwner().getUUID())` depois da task 02 (ou, se a
  02 ainda não estiver pronta quando esta for feita, aceitar o idioma como parâmetro
  novo passado por quem chama `speak`/`force`/`deliver`, adiando a resolução do dono para
  quem já a tem em mãos).
- `QnaResponse` e `QnaChains` (`qna/QnaResponse.java`, `qna/QnaChains.java`) chamam
  `QnaPools.entry(id)`. Mesma resolução de idioma.
- `RecentLines` (anti-repetição) continua chaveando só por nome de pool, não por idioma —
  trocar de idioma já reseta o histórico por design (README, "checkboxes ficam cinzas com
  mundo aberto"), então não há necessidade de duplicar a chave.

## Critério de aceite (QA)

1. O mod compila.
2. Criar `src/main/resources/data/companion/speech/pt_br/neutral.json` com uma linha de
   teste e um `/reload`: `SpeechPools.lines("pt_br", "neutral")` devolve a linha nova,
   `SpeechPools.lines("en_us", "neutral")` continua devolvendo as linhas em inglês
   inalteradas.
3. Pedir `SpeechPools.lines("pt_br", "mood_bored")` sem existir `pt_br/mood_bored.json`:
   devolve as linhas em inglês, não uma lista vazia.
4. Mesmo teste para `QnaPools.entry("pt_br", "hello")` com e sem
   `qna/pt_br/hello.json` presente.
5. Apagar `pt_br/neutral.json` (arquivo malformado, JSON quebrado) e dar `/reload`: o log
   avisa e `lines("pt_br", "neutral")` continua servindo o que estava carregado antes (ou
   o fallback para inglês, se nunca tiver havido uma versão PT válida) — nunca uma lista
   vazia por causa de um arquivo quebrado.
