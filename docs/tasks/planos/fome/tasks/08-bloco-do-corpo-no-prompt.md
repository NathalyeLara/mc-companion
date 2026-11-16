# Task 8 — Bloco do corpo no prompt

Fase 4. Depende das Tasks 2 e 7. Contexto em `../especificacao.md`.

Faz a IA saber que ele tem fome.

## O bloco

Entra no `MoodPrompt.assemble`, logo **depois** do bloco de humor e antes do `context`. Fome é
estado do corpo, irmã do estado emocional — não é "o que acabou de acontecer no mundo", que é o
que o `SpeechContext` cobre.

```
What your body is telling you right now:
- fullness: 34/100 (getting hungry)
- you last ate about 40 minutes ago
```

**Some inteiro quando saciado.** É a mesma regra do `describeNearestMonster` no `SpeechContext`:
quando não há nada, a linha desaparece em vez de anunciar que não há nada. Um
`fullness: 92/100` convidaria o modelo a comentar a barriga cheia toda vez.

## Por que o número pode aparecer

O javadoc do `SpeechContext` diz que nada interno chega ao modelo como número, e que os dois que
passam (vida e distância) passam porque **são coisas que o jogador lê na própria tela**. A barra
da Task 7 põe a saciedade exatamente lá. É por isso que esta task depende da 7 — sem a barra, o
número seria estado interno vazando e o bloco teria que ser só palavras.

## O tempo desde a última refeição

Exige um `long lastMealTime` no `SatietyState`, salvo no NBT. É a informação mais humana das
duas, e é ela que alimenta a ideia da comida virar memória.

O timestamp vai ser necessário para as preferências de qualquer jeito (Task 11), então nasce
aqui.

Descrever em palavras arredondadas, como o `describeHistory` já faz (`"just now"`,
`"40 minutes ago"`), não em ticks. E omitir a linha quando ele nunca comeu — um Jester recém-
invocado não tem "última refeição", e `"you last ate 0 minutes ago"` seria mentira nos dois
sentidos possíveis.

## O que a IA continua não podendo fazer

**A saciedade não entra na lista de deltas.** Não é um `MoodAxis`, então não aparece
automaticamente no `format` — mas vale conferir que nenhuma das duas montagens de formato
(`reactionFormat` e o JSON) a lista. Se o modelo puder escrever `satiety: +30`, ele se alimenta
na base da conversa.

**Como testar:** com fome, provocar uma fala de IA (dar um presente não comestível) e ler o
prompt no log do servidor: o bloco tem que estar lá com o número certo. Encher a barra e repetir:
o bloco tem que sumir inteiro. Conferir que a resposta do modelo não traz `satiety` nos deltas —
e que, se trouxer, é ignorada.
