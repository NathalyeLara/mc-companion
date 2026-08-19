# Fome e preferências — especificação

Duas coisas que nascem juntas: um **medidor de saciedade** que dá ao Jester um corpo com
necessidade, e um **registro de preferências** que faz a comida virar memória em vez de virar
barra.

Textos: [../falas_fome](../falas_fome) (56 falas escritas) mais dois pools de preferência ainda
por escrever (Task 0). Origem das ideias: [../ideias_novas.md](../ideias_novas.md).

## Princípio

> **A fome não pune o jogador. Ela dá assunto ao Jester.**

Nada de dano por inanição, nada de parar de seguir, nada de ficar lento. A punição real por
descuidar dele já existe e é o sistema de humor: `relacao` cai, ele fica distante, as falas
mudam. A fome entra no mesmo canal — ela empurra o humor e toma a boca dele, e é só.

E o corolário, que decide metade das perguntas de desenho:

> **A preferência aprendida nunca toca a matemática da barra.** Ela vive em fala, em prompt e
> em memória. A barra é a mecânica que o jogador aprende a ler; se o gosto dele a mexer por
> baixo, ela deixa de ser legível.

## Saciedade

Classe própria (`SatietyState`), **fora** de `MoodState`. Fome não é emoção, e `MoodState.tick()`
só sabe puxar eixos de volta para uma baseline — a saciedade não faz isso, ela cai numa direção
só e sobe quando alguém dá comida.

- Escala **0-100, onde 100 = cheio e 0 = faminto**. Nasce em 100.
- Cai `1,67/min` (config `satiety.dropPerMinute`), ou seja **100 → 0 em ~1 hora**.
- Cai sempre que o chunk roda, **independente do dono estar perto**. Fome é do corpo dele, não
  da relação; um Jester que só sente fome quando você olha é um Jester que só existe quando você
  olha. Entidade em chunk descarregado não tica, então deslogar não o deixa passando fome — isso
  vem de graça e é o comportamento certo.
- **A IA não pode mexer nela.** Se o modelo puder escrever `satiety: +30`, ele se alimenta na
  base da conversa.

### Estágios

| Estágio | Faixa | Comida cai no pool | Prompt | Humor |
|---|---|---|---|---|
| Saciado | 100-60 | `food_full` (recusa) | bloco some inteiro | nada |
| Com fome | 60-25 | `food` (come) | `getting hungry` | piso `irritacao` 25 |
| Faminto | 25-0 | `food` (come) | `painfully hungry` | piso `irritacao` 50 + `tristeza` 30 |

O bloco do prompt sumir quando saciado é a mesma regra do `describeNearestMonster` em
`SpeechContext`: quando não há nada, a linha some em vez de anunciar que não há nada. Dizer ao
modelo `fullness: 92/100` convida ele a comentar a barriga cheia toda vez.

### Piso de humor, não soma

`irritacao` volta a 0 sozinha a `2,0/min`, então qualquer empurrão fraco é engolido antes de
virar coisa alguma. E somar por minuto interage com tudo o mais que mexe no eixo — levar um
golpe do dono com fome estouraria a irritação.

Em vez disso: enquanto o estágio dura, o eixo **não decai abaixo do piso**. Não soma com nada,
não estoura, e no instante em que ele come o piso some e o decaimento normal resolve.

`tristeza` só ganha piso no estágio faminto. Ela decai a `0,5/min` — quatro vezes mais grudenta
que a irritação — então ele fica melancólico um bom tempo *depois* de já ter comido. É isso que
dá peso a tê-lo deixado passar fome.

Custo: `MoodState` ganha um conceito que hoje não tem. É a única exceção que a fome pede lá
dentro.

### Comer

```
pontos = nutrição vanilla × faixa de preferência × K
```

- `nutrição` = `FoodProperties.getNutrition()`. Pão 5, bife 8, biscoito 2, maçã dourada 4.
  Comida de outros mods funciona de graça, sem tabela nova para manter — mesma filosofia do
  `GiftTable`, que só lista o que o design nomeia.
- `faixa` vem do delta do `GiftTable`, **não** da preferência aprendida:

  | Grade no `GiftTable` | Faixa |
  |---|---|
  | delta ≤ -2 (detesta) | recusa |
  | delta 0-1 (neutro) | **1,0** |
  | delta 2-3 (gosta) | **1,25** |
  | delta ≥ 4 (adora) | **1,5** |

  O neutro vale cheio de propósito: batata e cenoura estão em `0` na tabela, e um multiplicador
  linear sobre o delta faria uma cenoura alimentar **zero**. Cenoura alimenta igual a pão, só
  sem alegria.
- `K` = 3 (config `satiety.nutritionMultiplier`). Pão 15 pts, bife 24, biscoito 6. Sair do
  faminto (25) até a recusa (60) são 35 pontos: **dois ou três itens**. O biscoito fica sendo um
  agrado que não é refeição, o que casa com ele ser um item de *diversão* (+2) no `GiftTable`.

### As três saídas de um item comestível

`CompanionEntity.receiveGift` já retorna `boolean` e o javadoc já diz que uma recusa deixa o item
na mão do jogador. Encaixa sem inventar nada.

| Situação | Come? | Pool | Humor | Memória | Preferência | Partícula |
|---|---|---|---|---|---|---|
| Detesta (delta ≤ -2) | não | `food_bad` | negativo, como hoje | como hoje | não conta | `ANGRY_VILLAGER` |
| Saciado (≥ 60) | não | `food_full` | **nada** | **nada** | **não conta** | `SMOKE` |
| Com fome / faminto | sim | `food` | positivo, como hoje | como hoje | **+1,5** | `HAPPY_VILLAGER` |

A distinção entre as duas recusas é intencional. Recusa por nojo continua custando humor porque
ali a intenção do jogador é legível como agressão ou desleixo. Recusa por saciedade não custa
nada — ele agradeceu e devolveu.

A recusa por saciedade emitir partícula é o que impede duas entregas seguidas de ficarem
indistinguíveis: o cooldown de comida é de 30s, então a segunda fala é engolida em silêncio, e
sem partícula o jogador não saberia se o item foi aceito ou devolvido.

### O medidor se auto-regula

Ele recusa acima de 60, então a saciedade nunca sobe muito além disso — come a 59, ganha os
pontos, fecha a porta. Não existe estocar, não existe engordar, e o jogador nunca precisa
perguntar "já dei comida demais?". A faixa "Saciado 100-60" passa a ser só o estado inicial e o
pós-refeição.

### O que muda no que já existe

- **Todo comestível é local. Zero chamada de API.** Hoje `FoodSpeech.covers` manda comida *ruim*
  para a IA (`&& !reaction.isNegative()`), justamente porque as 8 falas do `food.json` são todas
  alegres. Com `food_bad` escrito, essa exceção morre.
- **Bolo sai do sistema de comida.** Não tem `FoodProperties` — é um `BlockItem`. Passa a ser
  presente comum e vai para a IA como qualquer outro item.
- **A tag `companion:food` vira letra morta.** Ela existe só para o bolo; `#forge:foods` é
  redundante com `isEdible()`. O critério passa a ser `isEdible()` puro.
- **Ele não come do chão.** O `PickupItemGoal` continua pegando itens por curiosidade e
  segurando na mão, sem comer. Comer só do que a mão do jogador entrega é o que mantém a
  alimentação como um ato entre os dois.

## A voz da fome

Ele vai passar ~36 minutos de cada hora com fome. Se as falas de fome fossem um canal novo, o
volume de fala do mod quase dobraria — e o sistema inteiro é obsessivamente calibrado para ele
**não** falar demais (piso de 20s, cooldown de 4 min no ocioso, cota 2-em-5 na IA).

Então elas não são canal novo: **tomam a vaga do papo ocioso**.

- Com fome: **50%** de chance da linha ociosa vir de `hungry`, 50% do bloco de humor normal.
- Faminto: **80%** de `starving`, e o cooldown do papo ocioso cai pela metade (4 min → 2 min).

Fome moderada não custa volume nenhum — ele só troca de assunto. Fome extrema fica insistente,
que é o único momento em que insistir é o comportamento certo, e é finito, porque termina quando
o jogador dá comida.

O sorteio (em vez de preempção total) é o que impede as 108 falas de humor de ficarem mudas mais
da metade do tempo de jogo. E o bloco de humor que sair vai estar tingido de irritação de
qualquer jeito, porque o piso já garante `irritacao ≥ 25`.

## HUD

Barra de saciedade **e** barra de vida, visíveis só quando o jogador está perto e com a mira no
Jester. Client-side (`Minecraft.getInstance().crosshairPickEntity`) — não precisa do ray
server-side do `StareSpeech`, que resolve outro problema.

A saciedade vive no servidor, então precisa chegar ao cliente: `SynchedEntityData` resolve
sozinho, sem pacote novo. A vida já é sincronizada pela vanilla.

Sprites: `food_HUD.png` (16×16, pronto) e `health_HUD.png` (446×343, **precisa ser
redimensionado**).

Partículas próprias ficam **fora deste plano**: `showGiftReaction` é um método só usado por
todos os presentes, então trocá-las mexe no sistema de presentes inteiro e não tem dependência
nenhuma da fome. Plano de polimento visual à parte.

## Prompt

Bloco novo logo após o de humor, sumindo inteiro quando saciado:

```
What your body is telling you right now:
- fullness: 34/100 (getting hungry)
- you last ate about 40 minutes ago
- your owner mostly feeds you apples
```

O número é legítimo aqui, apesar da regra do `SpeechContext` (*"nada de interno chega ao modelo
como número"*), porque o critério dessa regra é **"coisas que o jogador consegue ler na própria
tela"** — e a barra do HUD põe a saciedade exatamente lá.

O tempo desde a última refeição é o que alimenta a ideia da comida virar memória, e o timestamp
precisa existir no NBT para as preferências de qualquer jeito.

A linha do favorito é **fato seco e sem limiar**: sai desde a terceira refeição, a IA usa como
quiser. É isso que garante que ninguém joga o mod sem o sistema fazer efeito nenhum, mesmo que
nunca chegue no limiar das falas escritas.

## Preferências

Um `PreferenceLog` espelhando o `MemoryLog`: peso `float` por item, decaimento por tick, teto de
entradas com descarte da mais fraca.

- **Por item**, não por categoria. Só assim a frase soa específica — e o Minecraft não tem tags
  de categoria de comida confiáveis (existe `minecraft:fishes`, e acaba), então categoria
  significaria manter a classificação do jogo inteiro à mão, que é o que o `GiftTable` se recusa
  a fazer.
- **Só refeição comida conta.** Recusa por saciedade não conta — senão o jogador constrói o
  gosto dele oferecendo a mesma maçã sem nunca perdê-la. Recusa por nojo também não conta.
- **Nunca fica negativo.** Enjoar de comer sempre a mesma coisa contradiz diretamente a fala que
  o sistema existe para produzir (*"I've grown rather fond of these"*). Enjoo tem sinal oposto e
  merece ser decidido por si, não de brinde.
- **Máximo 8 itens**, descartando o de menor peso quando estoura. Mesmo padrão do `MemoryLog`
  (64 entradas, descarta a mais fraca) — e resolve melhor que um cap seco, porque o que sobra é
  exatamente o que ele mais comeu, que é exatamente o que "preferência" quer dizer.

### Os números, e por que são esses

| Parâmetro | Valor | Config |
|---|---|---|
| Ganho por refeição | **+1,5** | `preference.gainPerMeal` |
| Decaimento | **0,056/min** | `preference.decayPerMinute` |
| Limiar do favorito | **10,0** | `preference.threshold` |
| Teto por item | **20,0** | `preference.maxWeight` |
| Máximo de itens | **8** | — |

A conta tem que fechar nos dois sentidos ao mesmo tempo, e é fácil errar:

- **Formando o gosto.** Com `K=3` e a recusa em 60, ele come ~5 itens/hora. Alimentando só maçã:
  ganho `5 × 1,5 = 7,5/h`, decaimento `3,33/h`, líquido **`+4,17/h`** → limiar 10 em **~2h24**
  de jogo.
- **Esquecendo.** Parou de dar maçã: de 10 a 0 em `10 / 3,33` = **3 horas**.

O decaimento é o que faz *"You used to give me apples"* existir. Sem ele não há passado, só um
placar.

Consequência aceita: quem alimenta variado **nunca** forma preferência nenhuma. É o
comportamento certo — quem alimenta de qualquer jeito recebe um Jester sem gostos — e a linha
do prompt sem limiar garante que a IA ainda tenha o que usar.

### O que a preferência faz

| Canal | Exige limiar? |
|---|---|
| Linha no prompt (`your owner mostly feeds you apples`) | **não** — sempre o topo da lista |
| Fala ao comer o favorito (`I've grown rather fond of these`) | sim |
| Fala de saudade (`No apple today?`) | sim |
| Bônus de `+1` em `felicidade` ao comer o favorito | sim |
| Saciedade | **nunca** |

O bônus de humor existe porque a P6 rejeitou a preferência mexer na **barra**, não no estado
interno. Sem ele, o gosto dele não tem consequência nenhuma — é só um adjetivo no prompt.

A fala de saudade **ocupa a vaga da fala de fome**: quando ele vai reclamar de fome *e* tem um
favorito acima do limiar que não come há um tempo, sai a saudade em vez da genérica. Nenhuma
cadência nova, nenhum canal novo — a fome já é o momento natural para sentir falta de uma
comida específica.

### O placeholder `{item}`

`LocalSpeech.deliver` manda a string do JSON **literal** para o chat; não existe substituição em
lugar nenhum do mod. A fala *"No apple today?"* precisa nomear o item, e é ela que paga o
sistema inteiro — contorná-la com *"the usual"* é construir o motor e não ligar.

Uma sobrecarga de `speak()` recebendo um `Map<String,String>` e um `replace` antes do
`sendSystemMessage`. Todos os call sites existentes ficam intactos.

Dois cuidados:

- **Plural.** Não existe pluralização automática, e *"You didn't bring apple today?"* está
  errado. Os pools são escritos em torno do **singular**: *"No apple today?"*, *"Where's my
  apple?"*, *"You forgot the apple."*
- **Localização.** O nome sai de `Items.APPLE.getDescription().getString()`, resolvido no
  servidor com o idioma do servidor. Como a config já fixa o idioma do Jester em inglês, bate —
  num servidor em outro idioma sairia misturado.

## Memória com assunto

`MemoryEntry` guarda hoje `tipo + timestamp + peso`. Uma memória `PRESENTE` sabe que ganhou
*algo*, nunca *o quê*.

Ganha um `String subject` opcional, salvo no NBT, usado por `SpeechContext.describeMemories`
quando existe:

- hoje: `- a gift your owner gave you, which still warms you quite a bit`
- depois: `- the apple your owner gave you, which still warms you quite a bit`

Saves antigos leem assunto vazio e continuam funcionando.

Isso **não** é o sistema de marcos (`FIRST_APPLE`, `FIRST_VILLAGE`, `FIRST_NETHER_VISIT`) — esse
é um plano próprio, e metade dele não tem relação nenhuma com comida. Mas o campo de assunto é a
peça que ele vai precisar de qualquer jeito, e tê-la pronta faz aquele plano virar só "quais
marcos" em vez de "como memórias guardam substantivos".

## Fora de escopo

Decidido explicitamente, para não voltar como dúvida:

- Dano por inanição, lentidão, recusa de seguir.
- Comer do chão.
- Enjoo (preferência negativa).
- Preferência por categoria.
- Preferência mexendo na saciedade.
- Partículas próprias.
- Sistema de marcos / primeiras vezes.
- Eventos espontâneos e micro-tarefas (ideias 2 e 3 do `ideias_novas.md`).
