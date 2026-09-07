# Menu de IA — Índice de Tasks

Cada task está em um arquivo separado em `tasks/`, para implementar uma de cada vez. Contexto
completo em [especificacao.md](especificacao.md).

Uma task por fase: cada uma é um bloco coerente que se testa sozinho no jogo, e o mod continua
funcionando ao fim de qualquer uma delas.

## Fase 1 — Credencial por jogador
1. [tasks/01-credencial-por-jogador.md](tasks/01-credencial-por-jogador.md) — arquivo do cliente,
   packet, store e `OpenRouterClient` por jogador. **Invisível para quem joga.**

## Fase 2 — A tela
2. [tasks/02-tela-e-campo-da-key.md](tasks/02-tela-e-campo-da-key.md) — botão Config na lista de
   mods, campo mascarado, salvar com envio na hora.

## Fase 3 — A escolha de modelo
3. [tasks/03-escolha-de-modelo.md](tasks/03-escolha-de-modelo.md) — catálogo ao vivo, lista com
   filtro e busca, botão Testar.

## Fase 4 — O corte
4. [tasks/04-corte-do-common.md](tasks/04-corte-do-common.md) — remove a key do COMMON e avisa
   quem está sem. **Ponto de não-retorno.**

## Ordem sugerida

A **Fase 1 é obrigatória primeiro** e é onde mora o risco: ela muda a assinatura de tudo que
fala (`CompanionSpeech`, `CompanionCommand`). O fallback no COMMON é o que mantém o mod
funcionando enquanto isso.

A **Fase 4 é a última, de propósito.** Cortar o COMMON antes de a tela existir deixaria o mod
mudo no meio da implementação, sem nada testável no jogo.

Onde dá para parar:

- **Parando na Fase 2** você já tem a maior parte do valor: key por jogador, tela para colar,
  e o COMMON ainda ali como rede de segurança. Só a escolha de modelo continua no toml.
- **Parando na Fase 3** a feature está completa do ponto de vista do jogador; o COMMON apenas
  convive, sem atrapalhar.
- A **Fase 4** é limpeza e pode esperar o quanto você quiser — mas é ela que torna a key do
  jogador a única verdade.

Dentro da Fase 3, o **botão Testar é independente** do catálogo e da lista: se quiser fatiar
mais, ele sai sozinho.
