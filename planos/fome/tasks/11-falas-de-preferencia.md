# Task 11 — Falas de preferência

Fase 5 — Preferências. Depende das Tasks 0, 6, 9 e 10. Contexto em `../especificacao.md`.

As duas falas que o sistema inteiro existe para produzir. Ambas só disparam **acima do limiar**
(peso ≥ 10): elas afirmam que uma história aconteceu, e a história precisa ter acontecido.

## `favourite_eaten` — comendo o favorito

Substitui o pool `food` quando o item comido é o favorito acima do limiar.

Mesmo cooldown de comida, mesma marca de tempo, mesmo caminho da Task 5 — a única diferença é
qual pool o `FoodSpeech` pede. Nenhum canal novo, nenhuma cadência nova.

## `favourite_missing` — saudade do favorito

**Ocupa a vaga da fala de fome** da Task 6. Quando o `IdleChatter` já decidiu que vai sair uma
fala de fome (`hungry` ou `starving`), e existe um favorito acima do limiar não comido há mais
de `missingAfterMinutes` (20), sai `favourite_missing` em vez do pool genérico.

Nenhuma cadência nova, nenhum canal novo, nenhum volume de fala a mais: a fome já é o momento
natural para sentir falta de uma comida específica, e o `PreferenceLog` já guarda o
`lastEaten` de que essa condição precisa.

A ordem de decisão fica:

```
1. IdleChatter: a moeda deu cara?
2. sorteio do estágio: essa vai ser fala de fome?
3. se sim: tem favorito acima do limiar e sem comer há 20 min?
      sim  → favourite_missing   (com {item})
      não  → hungry / starving
4. se não: SpeechMood.select(...) como hoje
```

## O `{item}`

Só o `favourite_missing` precisa dele de verdade — é ele que nomeia. O `favourite_eaten` pode
usar dêixis (*these*, *this*), já que o item está literalmente na mão de quem entregou.

O mapa é montado no ponto de disparo, com o `Item` vindo de `PreferenceLog.favourite()`.

**Como testar:** com os números de preferência acelerados (Task 9), alimentar maçã até cruzar o
limiar; a próxima maçã tem que sair no `favourite_eaten` em vez do `food`. Depois parar de dar
maçã, deixar passar os 20 minutos (ou baixar `missingAfterMinutes` para 1), deixar ele com fome
e esperar as falas ociosas: as de fome têm que virar `favourite_missing` **com a palavra
"apple"** no meio. Confirmar que, abaixo do limiar, nenhum dos dois pools aparece nunca.
