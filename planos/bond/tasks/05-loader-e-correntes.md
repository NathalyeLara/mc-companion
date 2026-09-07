# Task 5 — Loader e correntes

Fase 2. Depende das **Tasks 0, 1 e 4**. Contexto em `../especificacao.md`.

O coração do sistema: ler os arquivos de QnA e decidir qual fala sai a cada clique. Nesta task nada
ainda chama isso — a ligação com a tela é a Task 7. O comando de debug no fim serve para conseguir
testar tudo aqui, antes de existir interface.

## `qna/QnaPools`

`SimpleJsonResourceReloadListener` sobre `data/companion/qna`, no molde do `SpeechPools`. Registrar
junto com ele.

Guarda, por pergunta, um `QnaEntry` com: as 4 listas de tier, a `chain`, e a `chain_high_bond`.
Mais a entrada `_generic`, que só tem `chain`.

Herdar do `SpeechPools` a postura inteira, que já está justificada no javadoc dele: um arquivo
malformado é avisado no log e **deixa no lugar o que já estava carregado**, e uma pergunta
desconhecida em runtime é silêncio, não exceção. Um `/reload` só pode melhorar o que está carregado.

Avisar no log, no fim do `apply`, qualquer `QnaQuestion` do enum sem arquivo carregado. É o único
sintoma que um typo de id da Task 4 produz, e sem esse aviso ele vira uma pergunta que simplesmente
não faz nada.

## `qna/QnaChains`

O estado das correntes. **Servidor apenas, nunca persistido.**

Por jogador, um mapa `QnaQuestion → (índice, instante do último clique)`.

| Operação | O que faz |
|---|---|
| `next(player, question, now)` | devolve o índice a usar e o incrementa |
| reset | se `now - último > 5 minutos`, o índice volta a 0 **antes** de ser devolvido |

Cinco minutos em ticks, como constante documentada.

**Relógio por pergunta, não global.** Insistir em `i_love_you` não pode esfriar `hello`.

O mapa morre com a sessão — nem NBT nem `persistentData`. Ver a especificação, em "Reset": isso só
antecipa um reset que ia acontecer de qualquer jeito. Limpar a entrada do jogador no logout para
não vazar em servidor de longa duração.

## `qna/QnaResponse` — a regra

Dado jogador, pergunta e o bond atual, devolve **a fala** e **se ela dá bond**:

```
tier  = BondTier.of(bond)
index = QnaChains.next(player, question, now)

se index == 0:
    fala = sorteio entre entry.tiers[tier]
    bond = sim (+1)
senão:
    corrente = entry.chain
    se tier.isHighBond():  corrente += entry.chain_high_bond
    se index-1 < corrente.tamanho:
        fala = corrente[index-1]
    senão:
        g = generic.chain
        fala = g[min(index-1 - corrente.tamanho, g.tamanho-1)]   // trava na última
    bond = não
```

Três pontos que a especificação decide e que é fácil errar aqui:

- **Índice 0 é sorteado; do 1 em diante é ordem fixa.** O caso comum é perguntar uma vez, e sortear
  ali preserva as 4 respostas escritas por tier. A escalada, ao contrário, é uma progressão
  emocional que se perde fora de ordem.
- **`chain_high_bond` só entra em `HIGH` e `MAX`.** Abaixo disso a corrente acaba antes e cai no
  genérico. Um *"...You missed me that much?"* com bond 20 destrói o arco do `falasErespostas.md`.
- **O genérico trava na última fala**, não cicla nem volta ao começo.

Passar pelo `RandomSource` da entidade no sorteio do índice 0, e usar o `RecentLines` que já existe
para não repetir a fala imediatamente anterior daquela pergunta, se o encaixe for barato. Se não
for, sorteio simples serve — são 4 falas.

## `LocalSpeech.say`

O `LocalSpeech` hoje só sabe sortear de um pool; aqui a fala **já está escolhida**. Acrescentar uma
entrada que recebe a linha pronta e compartilha todo o resto do caminho com o `deliver` existente:
mesmo prefixo `<Jester>`, mesmo destinatário, mesmo gancho de som, mesmo armar do piso de silêncio.

O jogador não pode conseguir distinguir uma resposta do menu de qualquer outra fala local — é a
premissa do sistema de falas inteiro.

**Passa pelo piso de silêncio ou não?** Passa a **armar**, mas não a **respeitar**: o clique é uma
ação explícita do jogador, e um menu que às vezes não responde lê como bug. Mesma lógica do
`force`, e vale um comentário dizendo isso.

## Debug

`/companion qna <pergunta>` — resolve e fala, exatamente como o menu fará, incluindo avançar a
corrente. É o que torna esta task testável antes da interface existir, e continua útil depois.

## Como testar

Com `/companion bond set` para posicionar o tier.

1. `bond set 0`, `/companion qna who_are_you` → uma das 4 falas do bloco BOND BAIXO. Repetir depois
   de 5 min → outra vez do bloco baixo (pode repetir a mesma; são 4).
2. `bond set 900`, `/companion qna who_are_you` → uma do bloco BOND MÁXIMO.
3. **Corrente**: `bond set 0`, `qna i_love_you` 18 vezes seguidas → 1ª do tier, depois as 16 da
   corrente **na ordem**, terminando em *"You're enjoying watching me squirm, aren't you?"*, e da
   17ª em diante o genérico *"You ask a lot of questions."*, também em ordem.
4. **Bond alto**: `bond set 900`, `qna goodbye` até esgotar → a fala *"You just want me to ask you to
   stay."* aparece no fim. Com `bond set 0`, ela **não** aparece; a corrente cai direto no genérico.
5. **Sem corrente escrita**: `qna good_boy` duas vezes → a 2ª já vem do genérico.
6. **Trava do genérico**: continuar clicando muito depois do fim → repete a última fala genérica,
   sem erro no log e sem ciclar.
7. **Reset**: `qna hello` 3 vezes, esperar 5 minutos, `qna hello` → volta a responder do tier.
8. **Relógio por pergunta**: `qna hello` 3 vezes e em seguida `qna sorry` → `sorry` responde do
   tier, não do genérico.
9. **`/reload`** com um arquivo de QnA quebrado de propósito → aviso no log, o conteúdo anterior
   continua funcionando, nada quebra em jogo.
10. Renomear um arquivo de QnA para um id errado e `/reload` → aviso nomeando a pergunta sem arquivo.
