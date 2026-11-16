# Task 10 — Placeholder `{item}`

Fase 5 — Preferências. Sem dependências. Contexto em `../especificacao.md`.

Dá ao `LocalSpeech` a capacidade de dizer o nome de um item. Task curta e isolada — dá para
fazer a qualquer momento.

## O problema

`LocalSpeech.deliver` manda a string do JSON **literal** para o chat. Não existe substituição em
lugar nenhum do mod. Então *"No apple today?"* é impossível hoje, e é a fala que paga o sistema
de preferências inteiro: o efeito vem do Jester provar que reparou em **qual item era**.
Contorná-la com *"the usual"* é construir o motor e não ligar.

## A mudança

Uma sobrecarga de `speak()` recebendo um `Map<String,String>`, e um `replace` sobre a linha
escolhida antes do `sendSystemMessage`.

- Todos os call sites existentes ficam intactos — a sobrecarga sem mapa delega para a com mapa
  vazio.
- A substituição acontece **depois** do `pick()`, para que a anti-repetição do `RecentLines`
  continue trabalhando sobre a linha crua do JSON. Guardar a linha já substituída faria
  *"No apple today?"* e *"No bread today?"* contarem como falas diferentes, e ele repetiria o
  mesmo molde seguidamente.
- Placeholder ausente na linha não é erro: nem toda fala do pool precisa nomear o item, e
  misturar as duas formas no mesmo pool é o comportamento desejado.

## O nome do item

`item.getDescription().getString()` — resolve no servidor, com o idioma do servidor. Como a
config já fixa o idioma do Jester em inglês, bate. Num servidor em outro idioma sairia
misturado; é uma limitação aceita, não um bug a resolver aqui.

**Singular.** Não existe pluralização automática, e *"You didn't bring apple today?"* está
errado em inglês. Os pools da Task 0 são escritos em torno do singular (*"No {item} today?"*,
*"Where's my {item}?"*), o que evita o problema inteiro sem código.

**Como testar:** criar um pool de teste com `"I want {item}."`, chamar `/companion say` nele e
confirmar que sem mapa a linha sai literal com as chaves visíveis (comportamento aceitável para
um pool mal usado). Depois, com a Task 11 no ar, confirmar o nome real aparecendo. Dizer a mesma
fala com dois itens diferentes e confirmar pelo `RecentLines` que ela não sai duas vezes
seguidas.
