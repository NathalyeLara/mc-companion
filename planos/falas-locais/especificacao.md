# Falas locais — especificação

Sistema de fala **fechado, sem nenhuma chamada de API**. Roda em paralelo ao sistema de fala
reativa por IA, que continua existindo com os gatilhos que já tem.

Textos: [falas-ociosas.md](falas-ociosas.md) (108 falas de humor) e [falas.md](../sistema-humor/falas.md)
(bloco neutro + falas de ocasião).

## Princípio

> **A chance controla ambiguidade. O cooldown controla frequência.**

Onde a intenção do jogador é clara (deu comida, morreu, bateu no Jester), a fala é certa e o
cooldown segura o volume. Onde é ambígua ou automática (mob mordendo, olhar que talvez nem
seja para ele), entra a chance.

## Divisão com a IA

Regra em uma frase: **tem fala escrita para isso? usa a fala. senão, chama a IA.**

| Ocasião | Quem fala |
|---|---|
| Comida recebida de presente | local (IA suprimida) |
| Qualquer outro item de presente | IA, como hoje |
| Vilarejo | local (IA suprimida) |
| Qualquer outra estrutura | IA, como hoje |
| Bioma | IA, como hoje |
| Papo ocioso, primeiro encontro, ser encarado, ataques, morte do jogador, arma empunhada | local |

**Idioma:** o Jester fala inglês em tudo. O idioma da IA fica fixo em `English` via config
`speechLanguage`; o `SpeechLanguage` permanece no código para poder voltar atrás.

## Papo ocioso

Cadência: moeda a cada **20s**, chance de **8%**, cooldown próprio de **4 min**. Média de
~1 fala a cada 5 minutos, nunca duas em menos de 4.

Seleção do bloco:

1. limiar é **desvio de +35 sobre a baseline do próprio eixo** — nunca valor absoluto, porque
   `felicidade`/`afeto`/`confianca` repousam em 50 e o resto em 0;
2. o eixo mais destacado acima do limiar escolhe o bloco; empate, sorteio entre eles;
3. nenhum eixo destacado → **bloco neutro** ([falas.md](../sistema-humor/falas.md));
4. o bloco neutro **não tem proteção** — humor destacado sempre vence. Se na prática o neutro
   sumir, o conserto é exigir desvio maior (ex.: +50) para calar o neutro, não uma chance fixa.

**Bloco 9 (Distante)** dispara com `relacao`/`confianca` **baixas**, e só se habilita depois
que a relação já subiu alguma vez. Sem isso ele seria o estado permanente de um Jester
recém-invocado, que nasce com `relacao` em 0.

## Ocasiões reativas

| Ocasião | Chance | Cooldown | Entra no log? |
|---|---|---|---|
| Primeiro encontro | 100% | uma vez, para sempre (NBT) | não |
| Jogador morre | 100% | — | sim (`MORTE`) |
| Recebe comida | 100% | 30s | sim (`PRESENTE`) |
| Entra em vilarejo | 100% | revisit de 30min já existente | sim (`ESTRUTURA`) |
| Jogador ataca o Jester | 100% no primeiro golpe | 30s | sim (`ATAQUE`) |
| Mob ataca o Jester | 25% | 60s | **não** — encheria as 8 entradas numa noite |
| Sendo encarado | 35% | 90s | não |
| Empunhando arma | 60% | 5 min por tipo | sim (`ARMA`) |

**Sendo encarado** = dono com a mira no Jester, a menos de **8 blocos**, por **4 segundos**
contínuos. Os três números vão para o config.

## Regras transversais

- **Piso de silêncio compartilhado: 20s.** Qualquer fala, local ou IA, arma o mesmo relógio.
  O Jester nunca fala por cima de si mesmo. É separado do cooldown de 90s da IA, que continua
  existindo só para segurar custo de API.
- **Anti-repetição:** sorteia de novo se cair numa das últimas **N = min(3, tamanho/3)**
  faladas daquele poço. Listas curtas não ficam engessadas. **Não persiste.**
- **Nenhuma fala local mexe no humor.** Ela é sintoma, não causa — o humor de levar um golpe
  já é movido pelo `MemoryTriggers`, e mexer aqui contaria o mesmo golpe duas vezes.
- **Contexto para a IA:** ocasiões que respondem ao mundo entram no `CompanionEventLog` como
  evento (`"ganhou"` + `"bolo"`), **sem o texto da fala**. Mandar as falas locais para o modelo
  o faria imitar o estilo telegráfico delas ("Ew.", "Hmm."), que é justamente o piso que a IA
  existe para superar. Papo ocioso não entra no log.
- **Entrega:** chat do dono, prefixo `<Jester> `, idêntico à IA — o jogador não pode aprender
  a distinguir fala pronta de fala gerada. Só o dono vê. Gancho de som pronto e **desligado**
  até existir um arquivo de som (`ModSounds` está vazio).
- **Persistência:** só a flag do primeiro encontro. Cooldowns, últimas falas e a moeda do papo
  ocioso morrem no restart, igual ao histórico de eventos.

## Armazenamento

Datapack em `data/companion/speech/*.json`, com os padrões embarcados no jar e um reload
listener — falas ajustáveis com **`/reload`** dentro do jogo, sem rebuild, e sobrescrevíveis
por mundo. Custo: esquema JSON e tratar arquivo malformado sem derrubar o mundo.

## Config

Bloco `localSpeech`, separado do bloco `speech` (que é da IA), para ficar óbvio o que mexe em
custo de API e o que não mexe: cadência e cooldown do papo ocioso, desvio do limiar de humor,
chance e cooldown de cada ocasião, distância/tempo da encarada, piso de silêncio.

## Limpeza pendente em falas.md

- As duas seções "When the player dies" ([linha 131](../sistema-humor/falas.md#L131), 11 falas, e
  [linha 230](../sistema-humor/falas.md#L230), 35 falas) viram **uma** lista, sem as repetidas
  ("Oh.", "Well…", "I told you.", "What a shame.") → ~40 falas.
- As 9 falas 🃏 Bobo restantes: migram para o bloco 6 (Entediado) ou ficam no neutro.
