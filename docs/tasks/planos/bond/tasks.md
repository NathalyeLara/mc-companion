# Bond — Índice de Tasks

Cada task está em um arquivo separado em `tasks/`, para implementar uma de cada vez. Contexto
completo em [especificacao.md](especificacao.md); os textos estão em
[../especificações/QnA jester](../especificações/QnA%20jester).

## Fase 0 — Texto (não é código)
0. [tasks/00-arquivos-de-qna.md](tasks/00-arquivos-de-qna.md) — **bloqueia as Tasks 5 e 6.**

## Fase 1 — O número
1. [tasks/01-bond-no-jogador.md](tasks/01-bond-no-jogador.md)
2. [tasks/02-sincronia-com-o-cliente.md](tasks/02-sincronia-com-o-cliente.md)
3. [tasks/03-fontes-de-bond.md](tasks/03-fontes-de-bond.md)

## Fase 2 — As perguntas
4. [tasks/04-enum-das-perguntas.md](tasks/04-enum-das-perguntas.md)
5. [tasks/05-loader-e-correntes.md](tasks/05-loader-e-correntes.md)

## Fase 3 — A interface
6. [tasks/06-tecla-e-tela.md](tasks/06-tecla-e-tela.md)
7. [tasks/07-ligacao-da-pergunta.md](tasks/07-ligacao-da-pergunta.md)

## Fase 4 — Futuro, fora do escopo
8. [tasks/08-efeitos-de-comportamento.md](tasks/08-efeitos-de-comportamento.md) — **não implementar
   junto.** É o registro do que ficou de fora, junto com a pose sentada.

## Dependências

```
0 (texto) ────────────────┐
                          ├──> 5 ──┐
1 ──> 2 ──────────┐       │        ├──> 7 ──> [8, futuro]
│                 ├──> 6 ─┘        │
├──> 3            │                │
│                 │                │
4 ────────────────┴────────────────┘
```

| Task | Precisa de |
|---|---|
| 0 | — |
| 1 | — |
| 2 | 1 |
| 3 | 1 |
| 4 | — |
| 5 | 0, 1, 4 |
| 6 | 2, 4 |
| 7 | 5, 6 |

## Ordem sugerida

**A Task 1 primeiro**, sempre: ela traz o `/companion bond set`, e sem esse comando testar qualquer
coisa ligada a tier custa horas de jogo.

Depois, a ordem numérica funciona. Duas observações:

- A **Task 0** é longa e chata (304 falas transcritas à mão) e não depende de nada. Dá para fazê-la
  em paralelo, ou antes de tudo, ou entre duas tasks de código quando bater o cansaço.
- A **Task 5** é onde mora o risco. É ela que decide qual fala sai a cada clique, e é a única cuja
  lógica não é óbvia lendo o código — a tabela de índices da especificação é a referência. Ela traz
  o `/companion qna`, que testa a regra inteira antes de existir interface. Fazê-la **antes** da
  tela é deliberado: se a regra estiver errada, o sintoma na tela seria "o Jester falou uma coisa
  esquisita", que é indistinguível de um typo no datapack.

As Tasks 6 e 7 poderiam ser uma só. Estão separadas porque a tela tem muito o que conferir a olho
(ordem, rolagem, tradução, barra em cada tier) e misturar isso com o caminho de rede daria uma
revisão em que os dois problemas se escondem um atrás do outro.

## O que fica de fora

Está na especificação, em "Fora de escopo". O resumo: os quatro efeitos de comportamento e a pose
sentada (Task 8), bond influenciando humor ou o prompt da IA, fala ao cruzar um tier, bond descendo,
e mais de um Companion por jogador.

Nada vai para o `Config` — os números são constantes em Java e a calibração é feita com
`/companion bond set`.
