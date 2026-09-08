# 04 — Falas dos pools em português

**Depende de:** 03 (carregador bilíngue).

## Objetivo

Um arquivo `data/companion/speech/pt_br/<nome>.json` para cada um dos 26 arquivos que já
existem em `data/companion/speech/`, com a mesma quantidade de linhas, na voz do Jester
em português. Nenhum código nesta task — é datapack puro, testável com `/reload`.

## Origem

Cada arquivo original é a referência de tom, tamanho e formato. O schema é idêntico —
`{"comment": "...", "lines": [...]}` — só o `comment` pode ficar em português também
(é para quem edita, não para o jogo) e as `lines` precisam bater exatamente na
**quantidade** de linhas do arquivo em inglês, porque `RecentLines` (anti-repetição) usa
o tamanho do pool para decidir a janela de linhas recentes a evitar — um pool PT menor
esgotaria a variedade mais rápido que o mesmo pool em inglês.

Lista dos 26 arquivos e sua contagem de linhas (conferida em
`data/companion/speech/*.json`):

| Arquivo | Linhas | Arquivo | Linhas |
|---|---|---|---|
| `neutral.json` | 44 | `mood_downcast.json` | 12 |
| `player_death.json` | 42 | `mood_happy.json` | 12 |
| `jester_death.json` | 30 | `mood_irritated.json` | 12 |
| `jester_return.json` | 30 | `starving.json` | 12 |
| `mob_attack.json` | 30 | `favourite_eaten.json` | 10 |
| `player_attack.json` | 30 | `favourite_missing.json` | 10 |
| `mood_afraid.json` | 12 | `food.json` | 10 |
| `mood_anxious.json` | 12 | `food_full.json` | 10 |
| `mood_attached.json` | 12 | `stared_at.json` | 7 |
| `mood_bored.json` | 12 | `first_meeting.json` | 6 |
| `mood_curious.json` | 12 | `weapon_sword.json` | 5 |
| `mood_distant.json` | 12 | `village.json` | 5 |
| `food_bad.json` | 12 | `weapon_bow.json` | 4 |
| `hungry.json` | 12 | | |
| `ignored.json` | 12 | | |

Total: **429 falas**.

## O que fazer

Para cada arquivo da lista, criar `data/companion/speech/pt_br/<mesmo nome>.json` com o
mesmo `"lines"` array traduzido — recriado, não convertido palavra por palavra — na voz
já fechada: teatral, neutra, brasileira, tratamento "você", **com acento**. Ler o
`comment` de cada arquivo original antes de traduzir: ele diz o que o pool é (ex.:
"Bored — pure absurdity", "The resting pool — mysterious + funny + the jester touch") e
isso é o que rege o tom de cada linha, mais do que a tradução literal do texto em inglês.

Onde `{item}` ou outro `{placeholder}` aparece no meio de uma linha em inglês (ex.:
`favourite_eaten.json`, `food_bad.json`), a versão em português usa o mesmo nome de
placeholder entre chaves — `LocalSpeech.fill` substitui por nome, não por posição.

Manter as constantes de cada arquivo — não inventar linha a mais nem a menos por
arquivo, mesmo que pareça natural em português; a contagem batendo é o que a task 03
espera para o fallback e para o anti-repetição não desbalancear entre os dois idiomas.

## Critério de aceite (QA)

1. Os 26 arquivos existem em `data/companion/speech/pt_br/`, cada um com o mesmo número
   de linhas do arquivo em inglês correspondente.
2. Todos são JSON válido (`/reload` no jogo não acusa nenhum arquivo malformado no log).
3. Com o idioma do mod em português (após a task 07), jogar um tempo e ouvir pelo menos
   um pool de cada categoria (humor, comida, combate, ociosidade, ser encarado) — nenhuma
   linha aparece cortada, sem sentido, ou em inglês misturado no meio.
4. Nenhuma linha ultrapassa o que cabe confortavelmente numa mensagem de chat (mesma
   régua informal que as linhas em inglês já seguem — a mais longa do inglês é a régua).
