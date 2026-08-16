# Task 8 — Contexto do mundo no prompt

Fase 1 — Prompt e entrega. Depende da Task 2. Contexto completo em `../especificacao.md`.

Expandir o prompt de sistema para além de personalidade + humor, com o bloco de contexto do `../../sistema-humor/modeloFala.md`.

## O que `MoodPrompt` já faz

Personalidade em inglês, os 13 eixos com intensidade textual (`describe`), e uma linha de tom derivada dos eixos (`tone`). Nada disso muda.

## O que acrescentar

Um bloco novo, montado no momento do gatilho a partir do companion e do dono:

1. **O evento** — o `detail` do `SpeechEvent` que disparou a chamada. É a coisa mais importante do prompt; deixar claro que é a isso que ele está reagindo.
2. **Contexto do mundo**, tudo leitura barata da entidade, sem varredura pesada:
   - distância até o dono, em blocos
   - vida do dono, no formato `12/20`
   - item na mão do dono
   - mob hostil mais próximo e a que distância (`level().getEntitiesOfClass(Monster.class, ...)` num raio modesto, ~24 blocos — este é o único item com custo real, e roda uma vez por chamada de IA, não por tick)
   - hora do dia (dia/entardecer/noite, não o tick cru)
   - dimensão
3. **Memórias ativas** do `MemoryLog`, com o peso atual, em palavras e não em números.
4. **Três rótulos curtos** do `CompanionEventLog.recent(3)`, com a idade em minutos: `há 2min: ganhou ferro`.

## Cuidados

- Nenhum número interno do sistema vaza para a fala: a regra em `MoodPrompt.RULES` de nunca mencionar os números vale para tudo que este bloco acrescenta.
- O bloco vem **depois** da personalidade e das regras, e antes da instrução final de idioma (Task 9).
- Se o dono ficou offline entre o gatilho e a montagem do prompt, abortar a chamada em silêncio.

## Pronto quando

- O prompt montado contém as quatro seções, e é inspecionável (log em nível debug, ou o `/companion debug say` da Task 11).
- Sem mob hostil por perto, a linha correspondente some em vez de dizer "nenhum".
- Sem memórias ativas, a seção some.
- Compila.
