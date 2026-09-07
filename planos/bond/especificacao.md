# Bond — especificação

Sistema de **vínculo** entre o jogador e o Jester: um número de 0 a 1000 que sobe devagar com o
convívio e decide o **tom** das respostas a um menu de 19 perguntas.

Textos: [falasErespostas.md](../especificações/QnA%20jester/falasErespostas.md) (19 perguntas × 4
tiers × 4 respostas) e [tooMuchQuestions.md](../especificações/QnA%20jester/tooMuchQuestions.md)
(pool genérico de insistência + correntes de repetição por pergunta).

## Princípio

> **O bond é a história acumulada. O humor é o clima de agora.**

São dois sistemas separados de propósito. `MoodAxis.RELACAO` continua sendo o eixo volátil que
alimenta prompts, falas ociosas e o `Acquaintance` — ele sobe e desce com o memory log. O bond
nunca desce: registra o que os dois já viveram juntos, e é a única coisa que escolhe o tier das
respostas do menu.

Bater no Jester ou deixá-lo passar fome **não tira bond**. Isso já é punido em
`IRRITACAO`/`RESSENTIMENTO`/`RELACAO`, que é o sistema feito para isso. Um bond que descesse viraria
um segundo medidor de humor, e o jogador não conseguiria distinguir os dois.

---

## O número

| | |
|---|---|
| Faixa | 0 a 1000 |
| Início | 0 |
| Direção | só sobe |
| Onde vive | dados persistentes do `ServerPlayer` |

**Não fica na entidade.** O bond é do relacionamento, não do corpo: se o Jester morrer e for
reinvocado, o vínculo não deveria zerar. E a tela precisa abrir com o Jester longe ou em chunk
descarregado — o que só é possível se o valor não depender da entidade estar viva.

Um jogador tem no máximo um Companion. Nenhum código trata multiplicidade.

### Tiers

| Tier | Faixa | Rótulo (en_us) | Rótulo (pt_br) | Bloco no falasErespostas.md |
|---|---|---|---|---|
| `LOW` | 0 – 149 | Distant | Distante | BOND BAIXO |
| `MID` | 150 – 449 | Familiar | Familiar | BOND MÉDIO |
| `HIGH` | 450 – 849 | Close | Próximo | BOND MÉDIO-ALTO |
| `MAX` | 850 – 1000 | Devoted | Devoto | BOND MÁXIMO |

Curva acelerada no começo de propósito. O tier `LOW` é o mais hostil (*"Why do you care?"*,
*"I'm not your pet."*) e prender o jogador nele por muito tempo cansa; sair dele leva ~6h. O `MAX`
continua sendo o fim da jornada.

### Ganhos

| Fonte | Bond | Quando |
|---|---|---|
| Pergunta do menu | **+1** | só na primeira resposta da corrente (índice 0) |
| Comida aceita | **+2** | em `receiveGift`, ramo comestível, só quando ele engole |
| Presente não-comestível | **+3** | em `receiveGift`, ramo de presente |
| Convivência | **+1** | a cada 5 min contínuos de `isOwnerNear()` |

**A conta que precisa fechar** — mudar um desses números sozinho quebra o ritmo em silêncio:

- convivência sozinha: `12/h` → **~83h** para 1000. Ficar parado ao lado dele **não** é caminho.
- jogando de verdade e interagindo, `~40/h` no total → **~25h**, que é o alvo.
- perguntas têm teto natural de **19 bond a cada 5 min** (as 19 perguntas, cada uma no índice 0,
  e cada corrente só zera após 5 min de silêncio). Não existe contador global anti-farm: o freio
  sai de graça do sistema de correntes.
- sair do tier `LOW` (150): **~6h**.

Os valores são **constantes em Java**, documentadas nas classes de bond. Não vão para o `Config`.
O caso caro de calibração — ver como o tier `MAX` soa — é resolvido por `/companion bond set`, não
por editar um TOML.

### O que o bond afeta

**Só o tier das respostas do menu e a barra na tela.** Humor, falas ociosas, sons ociosos e os
prompts da IA continuam na `RELACAO`, exatamente como hoje. Ampliar depois é barato; ampliar agora
tornaria impossível dizer se uma regressão veio do bond ou do humor.

---

## As 19 perguntas

Ordem do arquivo, que é a ordem da lista na tela:

| # | id | Pergunta | Efeito declarado |
|---|---|---|---|
| 1 | `who_are_you` | Who are you? | — |
| 2 | `what_are_you` | What are you? | — |
| 3 | `i_love_you` | I love you | — |
| 4 | `hello` | Hello | — |
| 5 | `come_to_me` | Come to me | `COME` |
| 6 | `good_boy` | Good boy | — |
| 7 | `sorry` | Sorry | — |
| 8 | `do_something_cool` | Do something cool | — |
| 9 | `are_you_hungry` | Are you hungry? | — |
| 10 | `save_me` | Save me | `DEFEND_MODE` |
| 11 | `im_scared` | I'm scared | — |
| 12 | `is_the_mask_important` | Is the mask important? | — |
| 13 | `tell_me_a_joke` | Tell me a joke | — |
| 14 | `sit_down` | Sit down | `SIT` |
| 15 | `thank_you` | Thank you | — |
| 16 | `youre_funny` | You're funny | — |
| 17 | `goodbye` | Goodbye | — |
| 18 | `calm_down` | Calm down | `CALM` |
| 19 | `can_i_see_your_face` | Can I see your face? | — |

**As 19 aparecem desde o começo, nenhuma travada por bond.** A graça é perguntar *"Can I see your
face?"* cedo e levar um *"You'll have to earn that."*, e muito depois um *"Come closer. I trust
you."* — esconder a pergunta mata essa piada, e descartaria as respostas frias que já estão
escritas para ela.

### Os efeitos são só um campo

`COME`, `DEFEND_MODE`, `SIT` e `CALM` são declarados no enum e **não fazem nada nesta entrega**.
Cada um mexe na árvore de goals, precisa de NBT próprio e de sincronia para animação; o `SIT` ainda
depende de uma pose sentada que não existe. São uma task própria, depois. O campo existe agora para
que a lista de perguntas já saiba quais delas terão comportamento, e para que adicioná-lo não
signifique mexer no enum inteiro de novo.

### Onde cada coisa mora

| O quê | Onde | Por quê |
|---|---|---|
| id, ordem, chave de tradução, efeito | enum `QnaQuestion` em Java | a tela é cliente; datapack é servidor |
| rótulo visível | `lang/en_us.json`, `lang/pt_br.json` | tradução é o mecanismo do jogo para isso |
| todas as falas | `data/companion/qna/` | tuning de ouvido com `/reload`, sem rebuild |

Uma lista de perguntas em datapack precisaria de um pacote de sincronia no login só para desenhar
botões, e de tratar mismatch cliente/servidor. O texto — que é o que vai ser ajustado de ouvido —
continua em datapack, como todo o resto da fala local.

---

## Correntes de repetição

Insistir na mesma pergunta **não é bloqueado, é premiado com fala nova**. As correntes do
`tooMuchQuestions.md` são a melhor parte do texto e só funcionam assim.

### A regra

Cada pergunta tem um índice próprio, começando em 0.

| Índice | O que sai | Bond |
|---|---|---|
| 0 | uma das 4 falas do tier de bond atual, sorteada | **+1** |
| 1 … n | a fala naquela posição da corrente escrita, **em ordem** | 0 |
| depois de n | o pool genérico de insistência, também em ordem, travando na última | 0 |

Cada clique avança o índice em 1. Determinístico: *"toda vez que o player aperta na opção, o código
manda o próximo da corrente."*

**Índice 0 é sorteado, o resto não.** O caso comum é perguntar uma vez — sortear ali preserva a
variedade das 4 respostas escritas por tier. A escalada, ao contrário, é uma progressão emocional:
*"You said that already."* precisa vir antes de *"Fine! I love you! Happy now?"*, ou o arco se perde.

### Reset

**5 minutos sem clicar naquela pergunta zeram o índice dela.** Relógio por pergunta, não global.

"Perguntou demais" é sobre insistir *agora*. Ninguém deveria carregar um Jester irritado por uma
sessão inteira porque brincou de spam três horas atrás. O estado das correntes não é persistido em
NBT — morre com a sessão, o que só antecipa o reset.

Sem limite global de perguntas por minuto. Dois cooldowns sobrepostos ficam impossíveis de prever:
o jogador não entenderia por que o Jester ficou seco numa pergunta que ele nunca fez.

### Quem tem corrente escrita

Oito perguntas têm corrente própria no `tooMuchQuestions.md`:

| Pergunta | Corrente | Observação |
|---|---|---|
| `i_love_you` | 16 falas | 4 estágios; a mais longa e a melhor |
| `sorry` | 8 + 1 de bond alto | |
| `sit_down` | 9 falas | |
| `tell_me_a_joke` | 8 + 4 de bond alto | |
| `hello` | 8 + 1 | |
| `goodbye` | 4 + 1 de bond alto | |
| `come_to_me` | 4 + 1 + 1 de bond alto | |
| `save_me` | 4 + 1 | |

As outras **onze não têm corrente escrita**. Elas usam o pool genérico direto a partir do índice 1.
Uma única regra cobre os dois buracos — corrente esgotada e corrente inexistente — e as falas
genéricas já estão escritas em dois estágios exatamente para isso.

### Falas de bond alto

Várias correntes terminam com uma fala marcada "Bond alto" (*"...You missed me that much?"*,
*"You don't have to keep proving that you're sorry. I believe you."*). Elas ficam no fim da lista,
mas **só entram na corrente nos tiers `HIGH` e `MAX`**. Abaixo disso a corrente acaba antes e cai no
genérico.

Um *"...You missed me that much?"* na boca de um Jester com bond 20 destrói o arco inteiro que o
`falasErespostas.md` constrói.

---

## Interface

### Como abre

**Uma tecla dedicada** — a primeira keybind do mod. Abre **sempre**, esteja o Jester perto, longe,
morto ou em chunk descarregado: o bond vem do cache do cliente, não da entidade.

Sem Jester ao alcance, a tela abre mostrando o bond e com as 19 perguntas **desabilitadas**, com
tooltip dizendo o motivo.

A HUD de vida e fome ao encarar o Jester (`CompanionHudOverlay`) **não muda**. A tela nova mostra
só o bond.

### O que mostra

```
        +------------------------------+
        |            Jester            |
        |                              |
        |  ############................|
        |  Bond 342 / 1000 - Familiar  |
        |                              |
        |  +------------------------+  |
        |  | Who are you?         ^ |  |
        |  | What are you?          |  |
        |  | I love you             |  |
        |  | Hello                  |  |
        |  | Come to me             |  |
        |  | ...                  v |  |
        |  +------------------------+  |
        +------------------------------+
```

Barra preenchida + número + rótulo do tier. O número sozinho não diz o que está mudando na
conversa; o tier é a única coisa que o jogador sente na prática.

Lista rolável com as 19 perguntas na ordem do arquivo.

### O que acontece ao clicar

**A tela fecha** e a fala sai pelo mesmo caminho de todas as falas locais — chat do dono, prefixo
`<Jester>`, via `LocalSpeech`. Para insistir, o jogador reabre com a tecla.

Isso reaproveita o pipeline inteiro e o jogador vê o Jester reagindo no mundo, não um texto numa
caixa. É o mesmo padrão do botão de presente hoje.

**Custo conhecido:** esgotar a corrente de `i_love_you` (17 falas) custa 17 aberturas — 2 ações por
fala com a keybind. Aceitável. Se incomodar na prática, o conserto é a variante "a tela fica aberta
e a fala sai por trás", não mexer nas correntes.

---

## Formato do datapack

Um arquivo por pergunta em `data/companion/qna/<id>.json`, mais `_generic.json`. Dezenove arquivos
em vez de setenta e seis: o schema por pergunta mantém junto tudo que muda junto.

```json
{
  "comment": "I love you - a corrente mais longa, o Jester ficando flustered.",
  "tiers": {
    "low":  ["You barely know me.", "That's a little premature.", "You don't mean that.", "...Strange thing to say."],
    "mid":  ["..."],
    "high": ["..."],
    "max":  ["..."]
  },
  "chain": [
    "You said that already.",
    "I heard you."
  ],
  "chain_high_bond": [
    "..."
  ]
}
```

| Chave | Obrigatória | O que é |
|---|---|---|
| `comment` | não | nota para quem edita; ignorada |
| `tiers` | sim | as 4 respostas de cada tier. Chaves `low`/`mid`/`high`/`max` |
| `chain` | não | a corrente, na ordem. Ausente = usa o genérico direto |
| `chain_high_bond` | não | acrescentado ao fim de `chain` só em `HIGH` e `MAX` |

`_generic.json` usa só `chain` — as 15 falas de insistência do topo do `tooMuchQuestions.md`, na
ordem dos dois estágios.

O loader segue o `SpeechPools`: JSON quebrado nunca chega a ele, um arquivo malformado é avisado no
log e deixa o anterior no lugar, e uma pergunta desconhecida em runtime é silêncio, não exceção. Um
`/reload` só pode melhorar o que está carregado.

---

## Ferramentas

`/companion bond` — `get`, `set <n>`, `add <n>`. Sem isso, testar o tier `MAX` custa 25h de jogo.
Pendura na estrutura de subcomandos de debug que o `CompanionCommand` já tem.

Nada vai para o `Config`.

---

## Pontos de engate no código existente

| O quê | Onde |
|---|---|
| comida e presente | `CompanionEntity.receiveGift`, um único lugar cobre os dois ramos |
| convivência | `CompanionEntity.isOwnerNear()`, contador próprio no tick do servidor |
| dizer uma fala exata | `LocalSpeech` precisa de um `say(companion, line)` novo — hoje tudo passa pelo sorteio de pool |
| registro de pacote | `ModNetwork`, mesmo padrão do `GiveGiftPacket` |
| painel da tela | `client/screen/Panel.java`, já usado pelas telas existentes |
| subcomando de debug | `CompanionCommand` |

---

## Fora de escopo

- **Efeitos de comportamento** (`SIT`, `DEFEND_MODE`, `CALM`, `COME`) e a **pose sentada**. Tasks
  próprias, depois. O enum já declara o campo.
- Bond influenciando humor, falas ociosas ou o prompt da IA.
- Fala ao cruzar um tier — exigiria um pool novo que não está escrito.
- Bond descendo, por qualquer motivo.
- Suporte a mais de um Companion por jogador.
