# Task 0 — Pools de fala

Fase 0 — Texto. Não é código. **Bloqueia as Tasks 5 e 11.**

Converter [../../falas_fome](../../falas_fome) em JSON no formato que o `SpeechPools` já lê, e
escrever os dois pools que ainda não existem.

## Já escritos — só converter

| Arquivo | Bloco na origem | Linhas |
|---|---|---|
| `speech/food.json` | 🍖 gosta + está com fome | 10 |
| `speech/food_full.json` | 🍎 gosta + não está com fome | 10 |
| `speech/food_bad.json` | 🥬 recusa/detesta | 12 |
| `speech/hungry.json` | 🍽️ Hungry | 12 |
| `speech/starving.json` | 🥩 Starving | 12 |

O `food.json` **já existe** com 8 falas antigas ("Finally, food.", "I needed that.", ...). Elas
são substituídas pelas 10 novas — as antigas são telegráficas demais e foram escritas quando
comida era um caso só.

Formato, igual aos pools existentes:

```json
{
  "comment": "...",
  "lines": ["...", "..."]
}
```

## Por escrever — 2 pools novos

Só disparam acima do limiar de preferência (peso 10). Usam o placeholder `{item}` da Task 10, e
o nome do item chega no **singular** — não existe pluralização automática, então
`"You didn't bring {item} today?"` sairia como *"apple"*, não *"apples"*.

### `speech/favourite_eaten.json` — comendo o item favorito

O tom é reconhecimento, não surpresa. Ele já sabe que gosta disso; a graça é ele dizer que
sabe. ~10 falas. Referência do `ideias_novas.md`:

> "You know... I've grown rather fond of these."

Dá para escrever sem `{item}` usando dêixis (*these*, *this*), o que é mais seguro. Misturar as
duas formas no mesmo pool funciona.

### `speech/favourite_missing.json` — saudade do favorito

Sai na vaga da fala de fome quando ele está com fome e não come o favorito há um tempo. **Aqui
o `{item}` importa** — é a fala que prova que ele reparou em qual item era, e é ela que paga o
sistema inteiro. ~10 falas, todas em torno do singular. Referência:

> "You didn't bring apples today?"

Formas que funcionam no singular: `"No {item} today?"`, `"Where's my {item}?"`, `"You forgot the
{item}."`, `"I could really go for a {item} right now."`, `"You used to bring me {item}."`

**Como testar:** a Task 5 e a Task 11 falham em silêncio com um aviso no log se o pool não
existir (`LocalSpeech.deliver` já loga `No local speech pool named '...'`). Depois de criados,
`/companion say <pool>` diz uma linha de qualquer um deles na hora.
