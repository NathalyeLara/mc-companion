# Task 4 — Enum das perguntas

Fase 2. Sem dependências. Contexto em `../especificacao.md`.

Só a lista. Não lê datapack, não fala, não dá bond — existe para que a tela (Task 6), o pacote
(Task 7) e o loader (Task 5) possam ser escritos contra uma lista que já está no lugar, e para que a
tradução dos rótulos possa ser conferida sem nenhum comportamento por trás.

## `qna/QnaEffect`

```java
public enum QnaEffect { NONE, COME, DEFEND_MODE, SIT, CALM }
```

**Nada consome esse enum nesta entrega.** Ele existe agora porque adicionar o campo depois
significaria mexer nas 19 constantes de novo, e porque a lista de quais perguntas terão
comportamento é uma decisão de design já tomada — vale registrá-la onde ela não se perde.

Javadoc dizendo isso em voz alta, para que quem ler não passe meia hora procurando quem usa.

## `qna/QnaQuestion`

Enum de 19 constantes, **na ordem da tabela da especificação**, que é a ordem do
`falasErespostas.md` e a ordem da lista na tela.

Cada constante carrega:

| Campo | Exemplo | Para quê |
|---|---|---|
| `id` | `i_love_you` | nome do arquivo em `data/companion/qna/`, e o que trafega no pacote |
| chave de tradução | `gui.companion.qna.i_love_you` | o rótulo do botão |
| `effect` | `QnaEffect.NONE` | reservado |

Os ids estão na tabela "As 19 perguntas" da especificação; copiar exatamente, porque eles são nome
de arquivo. Os efeitos: `come_to_me` → `COME`, `save_me` → `DEFEND_MODE`, `sit_down` → `SIT`,
`calm_down` → `CALM`, as outras quinze `NONE`.

Mais um `static QnaQuestion byId(String id)` devolvendo `null` para desconhecido — o pacote da Task
7 recebe id de cliente e não pode confiar nele.

**A ordem do enum é a ordem da tela.** Não ordenar alfabeticamente nem por efeito na hora de
desenhar: a ordem do arquivo agrupa as perguntas por tom (as de identidade primeiro, as de comando
no meio, *"Can I see your face?"* por último) e isso é intencional.

## Traduções

`lang/en_us.json` e `lang/pt_br.json`, 19 chaves cada.

Em `en_us`, o rótulo é a pergunta exatamente como está no `falasErespostas.md` — *"Who are you?"*,
*"I'm scared"*, *"Can I see your face?"*. Em `pt_br`, a tradução natural; o Jester responde sempre
em inglês (`speechLanguage` está fixo, ver `planos/falas-locais/especificacao.md`), mas o botão é
interface, não fala dele.

Aproveitar para já adicionar as quatro chaves de tier da Task 1 (`gui.companion.bond.tier.*`) se
ainda não estiverem lá.

## Como testar

Nada roda. Conferir:

1. Compila.
2. As 19 constantes existem, na ordem da especificação, com os ids exatos.
3. Cada id tem um arquivo correspondente da Task 0 (`i_love_you` ↔ `i_love_you.json`) — conferir os
   19 nomes um a um. Um typo aqui vira uma pergunta muda na Task 5, e o log só vai dizer "pool
   desconhecido".
4. Os quatro efeitos estão nas quatro perguntas certas.
5. Todas as chaves de tradução existem nos dois lang files, sem sobrar nem faltar.
