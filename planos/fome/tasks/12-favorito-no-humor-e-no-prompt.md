# Task 12 — Favorito no humor e no prompt

Fase 5 — Preferências. Depende das Tasks 8 e 9. Contexto em `../especificacao.md`.

Os dois efeitos da preferência que não são fala. Pequena, mas é ela que impede o gosto do Jester
de ser só um adjetivo.

## Bônus de humor

Comer o item favorito **acima do limiar** soma `favouriteMoodBonus` (`+1`) em `felicidade`, além
do que o `GiftReaction` já dá.

Aplicado na saída "comeu" da Task 3, depois do `reaction.applyTo(mood)`.

Isso não contradiz a regra de que a preferência não toca a matemática da barra: a regra existe
porque a **barra** é a mecânica que o jogador aprende a ler, e mexer nela por baixo a torna
ilegível. O humor é justamente onde "eu gosto disso" *deveria* aparecer.

## Linha no prompt — sem limiar

Entra no bloco do corpo da Task 8:

```
- your owner mostly feeds you apples
```

**Sempre o topo da lista, sem limiar nenhum**, some só quando o `PreferenceLog` está vazio.

Isso é deliberado e é o que salva o sistema de ser invisível. Com a curva escolhida, um jogador
que alimenta variado nunca chega ao limiar e nunca ouviria uma fala de preferência — mas a IA
está temperada com esse detalhe desde a terceira refeição e pode usá-lo do jeito que quiser. É
exatamente o que o `ideias_novas.md` pede: *"A IA então tem contexto para responder de forma
diferente."*

Custa uma linha de prompt e zero código além da leitura.

Diferente do resto do bloco do corpo, essa linha **não** some quando ele está saciado: o que ele
costuma comer é verdade o tempo todo, não só com fome.

**Como testar:** alimentar maçã até virar favorito e conferir no log do servidor que a linha
aparece no prompt já nas primeiras refeições, muito antes do limiar. Confirmar que ela continua
lá com a barra cheia, enquanto as outras duas linhas do bloco somem. Comparar o `/companion`
antes e depois de comer o favorito acima do limiar e ver a `felicidade` subir 1 a mais do que
sobe com um item qualquer de mesmo delta.
