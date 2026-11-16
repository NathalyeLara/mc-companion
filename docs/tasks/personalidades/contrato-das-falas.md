# Contrato de escrita das falas

Como escrever o arquivo `falas-<personalidade>.md` de uma personalidade nova. Se o arquivo seguir
este contrato, a conversão para JSON é mecânica: nada precisa ser adivinhado, e nada se perde.

A referência é o [falas-debochado.md](falas-debochado.md). A personalidade de cada voz está descrita em
[prompts.md](prompts.md). Leia o bloco da personalidade antes de escrever, porque as falas locais e a IA
precisam soar como o mesmo personagem.

---

## 1. O arquivo

1. Copie o `falas-debochado.md` e salve como `falas-<id>.md` nesta mesma pasta:
   `falas-carinhoso.md`, `falas-timido.md`, `falas-rabugento.md`, `falas-caotico.md`, `falas-nobre.md`.
2. Troque o título da primeira linha para o nome da personalidade.
3. **Não mude nenhum título de pool.** `#### \`food\``, `### \`hello\``, `**low**`, `**chain**`... A
   conversão se guia pelo nome entre crases para saber em que arquivo cada fala entra. Se o título
   mudar, as falas vão para um arquivo que o jogo não lê.
4. Apague as falas do Debochado e escreva as suas no lugar. **Não deixe nenhuma fala do Debochado
   para trás.** Uma fala que sobrou vai para o jogo como se fosse da personalidade nova.
5. As citações (`> ...`) são o comentário original da pool, explicando quando ela toca. Pode deixá-las
   como estão; elas não viram fala.

## 2. Formato de cada fala

- **Uma fala por linha, começando com `- `** (hífen e espaço). Qualquer outra linha é ignorada.
- **Só en_us.** Eu gero o pt_br na conversão.
- **Sem aspas em volta.** Escreva `- Oh. You brought food.`, não `- "Oh. You brought food."`.
- **No máximo duas frases curtas**, a mesma regra que a IA segue. A fala aparece no chat e na
  legenda, e uma fala longa vira parágrafo.
- **Só palavras faladas.** Nada de ação, emote ou asterisco: `*looks away*`, `(sighs)`,
  `*really* good`. O texto é mostrado exatamente como foi escrito.
- **Reticências e travessões podem**, com moderação: `...`, `—`. São o que dá ritmo à voz.
- Apóstrofo reto (`'`) ou curvo (`’`), tanto faz.

## 3. Placeholders

Algumas pools recebem o nome de algo do mundo. O código troca o marcador pelo nome real.

| Marcador | Onde aparece | Chega como |
|---|---|---|
| `{name}` | `biome_first`, `biome_return`, `structure_first`, `structure_return`, `gift_liked`, `gift_disliked`, `gift_neutral` | Nome legível do bioma, da estrutura ou do item ("Dark Forest", "Diamond") |
| `{item}` | `favourite_eaten`, `favourite_missing` | Nome do item **no singular**, sem artigo ("Bread", "Golden Carrot") |

- Escreva o marcador exatamente assim, com chaves e em minúsculas.
- Nas pools com marcador, **pelo menos metade das falas deve usá-lo**. As que não usam são as
  genéricas ("Somewhere new. Huh.").
- `{item}` não tem plural automático. "I want more {item}s" sai errado; prefira "I want {item}. Now."
  ou "Where's my {item}?".
- O nome pode começar com maiúscula no meio da frase ("I like the Dark Forest"). Evite construções
  que dependam de artigo ou gênero.

## 4. Quantidade

As falas são sorteadas, e o jogo evita repetir uma fala dita há pouco. Pool pequena repete muito.

- **Speech:** pelo menos **tantas falas quanto o Debochado tem naquela pool**. Pode ter mais.
- **Q&A, tiers:** exatamente **4 falas por tier** (`low`, `mid`, `high`, `max`), como hoje.
- **Q&A, chains:** veja a seção 6.
- **A personalidade só aparece na tela de escolha quando todas as 59 pools existem.** Uma seção vazia
  conta como pool faltando.

## 5. O que cada fala pode dizer

Estas regras valem para todas as personalidades, porque protegem o jogo, não a voz.

1. **Nada inventado.** Nada de aventuras passadas, pessoas, lugares ou eventos que o jogador não viveu,
   nem história de vida do Jester. A fala reage ao que está acontecendo. Uma personalidade pode
   *ter jeito* de quem lembra ("I've had worse days"), mas não pode *contar* uma memória
   ("Remember when we fought that dragon?").
2. **Nada de picadeiro.** Ele parece um palhaço, mas não trabalha num circo: sem plateia, show ou
   aplausos. Isso vale para as personalidades novas também. Alguns `first_meeting` do Debochado
   quebram essa regra; não os use como modelo nesse ponto.
3. **Implicar, nunca insultar.** Nem o Rabugento nem o Nobre podem ser cruéis de verdade. Xingamento,
   humilhação ou ataque a quem o jogador é ficam de fora. A raiva de verdade só aparece nas pools de
   raiva (`player_attack`, `mood_irritated`) e, mesmo ali, é a versão daquela personalidade da raiva.
4. **Romance só leve e só no bond máximo.** Flerte leve, ciúme fofo, "eu gosto de você mais do que
   deveria" podem aparecer **apenas no tier `max` e na `chain_max_bond` do Q&A**, os únicos lugares
   das falas locais que só tocam com bond máximo. Em todas as outras pools (incluindo a `chain`, que
   toca em qualquer bond, a `chain_high_bond`, que já toca no `high`, e
   `mood_attached`, que depende do humor e não do bond), o afeto é de companheiro. Nada sexual em
   lugar nenhum.
5. **A fala tem que funcionar sozinha.** Ela pode aparecer depois de minutos de silêncio, sem nenhuma
   conversa antes.
6. **Respeite o momento descrito no comentário.** `food_bad` é **sempre** recusa, mesmo com fome.
   `food_full` admite que gosta **e** recusa. `gift_refused` não é sobre o item. Se o comentário da
   pool define o que a fala precisa fazer, a voz muda, mas a função não.

## 6. Regras específicas do Q&A

### Tiers de bond

O tier é sorteado pela relação com o jogador. A mesma pergunta precisa soar diferente em cada degrau:

| Tier | Momento da relação | O que a fala faz |
|---|---|---|
| `low` | Recém-conhecidos | Defensivo, curto, distante (no jeito da personalidade) |
| `mid` | Já se acostumou | Mais solto, começa a brincar |
| `high` | Confia | Calor aparece, mesmo que disfarçado |
| `max` | Ligação máxima | Afeto aberto: a única hora em que até o Rabugento e o Nobre admitem que gostam |

A diferença entre `low` e `max` é o que faz o bond valer a pena. Não escreva quatro tiers iguais.

### Chains (repetir a mesma opção)

- Na primeira vez que o jogador escolhe uma opção, sai uma fala sorteada do tier. **Da segunda em
  diante, a chain é dita em ordem**, uma fala por clique. A contagem zera após 5 minutos sem
  repetir aquela opção.
- **A ordem importa:** escreva a chain como uma escalada. Primeiro um "de novo?", depois impaciência
  crescente, depois a reação final da personalidade. A última fala deve soar como um fecho.
- `chain_high_bond` é anexada **depois** da chain, só nos tiers `high` e `max`. É o "você só quer a
  minha atenção, né?": a versão carinhosa do fim da paciência.
- `chain_max_bond` é anexada depois dessas duas, **só no tier `max`**. É o único lugar de uma chain
  onde cabe romance (hoje só o `i_love_you` usa, para a confissão).
- **A `chain` toca em qualquer bond**, inclusive no `low`. Nada nela pode supor intimidade: um "eu já
  disse que te amo" na chain sai de um Jester que acabou de responder "você mal me conhece".
- Nas ordens `sit_down` e `come_to_me` a chain recomeça quando a ordem deixou de valer (ele levantou,
  ele está longe): escreva-a como insistência numa ordem já cumprida.
- O tier `low` de `come_to_me`, `save_me` e `sit_down` **nunca toca**: essas três ordens só liberam a
  partir do `mid`. O arquivo ainda precisa das quatro falas (o loader exige os quatro tiers), mas não
  gaste esforço nelas.
- `are_you_hungry` só usa os tiers com o Jester **saciado**; com fome ou faminto a resposta sai de
  `hungry`/`starving`. Escreva os quatro tiers como variações de "não estou com fome".
- `do_something_cool` toca a animação de performance na primeira resposta do `mid` para cima: esses
  tiers anunciam o número, e o `low` recusa.
- Quando a chain acaba (ou se a opção não tem chain), o jogo cai no `_generic`.
- **O `_generic` é sobre perguntar demais**, porque cobre as perguntas sem chain própria (`who_are_you`,
  `what_are_you`, `are_you_hungry`, `can_i_see_your_face`, `is_the_mask_important`). Escreva-o pensando
  em perguntas.
- As opções que **não são perguntas** têm chain própria: `good_boy`, `calm_down`, `thank_you`,
  `youre_funny`, `im_scared`, `do_something_cool` (no master estão marcadas como "A ESCREVER") e as que
  já tinham (`come_to_me`, `goodbye`, `hello`, `i_love_you`, `save_me`, `sit_down`, `sorry`,
  `tell_me_a_joke`).
- Chain com pelo menos **4 falas**. `chain_high_bond` e `chain_max_bond` são opcionais; se existirem,
  de 1 a 4 falas (a `chain_max_bond` do `i_love_you` do Debochado tem 8, por ser a confissão inteira).

## 7. As pools de humor

Os 9 `mood_*` tocam sozinhos quando um humor está em destaque. Eles são o que mais mostra a diferença
entre as personalidades, porque é a mesma emoção dita por pessoas diferentes:

| Pool | Emoção | Exemplo: Debochado → Tímido |
|---|---|---|
| `mood_afraid` | Medo | Humor como escudo → pânico sussurrado |
| `mood_anxious` | Ansiedade | Pensa alto e se contradiz → pede desculpas por existir |
| `mood_irritated` | Irritação | Curto e com farpa → emburrado, quieto |
| `mood_downcast` | Tristeza | Piadas que não pegam → "tudo bem... eu acho" |
| `mood_happy` | Felicidade | Exibido, quase insuportável → alegria tímida e surpresa |
| `mood_bored` | Tédio | Inventa um problema → pergunta baixinho se dá para fazer algo |
| `mood_curious` | Curiosidade | Repara no que ninguém pediu → curioso, mas com medo de perguntar |
| `mood_attached` | Apego | Carinhoso e ainda irritante → grudado, agradecido |
| `mood_distant` | Distância | Frio, sem graça → evita o jogador, com medo |

## 8. Checklist antes de me entregar

- [ ] O arquivo é `falas-<id>.md`, e nenhum título de pool foi alterado.
- [ ] As 39 pools de speech e as 20 de Q&A estão preenchidas (as chains "A ESCREVER" também).
- [ ] Não sobrou nenhuma fala do Debochado.
- [ ] Cada fala é uma linha `- `, em inglês, sem aspas, sem asterisco, com no máximo duas frases.
- [ ] `{name}` e `{item}` estão escritos certo, e `{item}` sempre no singular.
- [ ] Os tiers de Q&A têm 4 falas cada e soam diferentes de `low` para `max`.
- [ ] As chains estão em ordem de escalada e terminam num fecho.
- [ ] Lendo 10 falas aleatórias, dá para dizer qual é a personalidade sem olhar o título.
