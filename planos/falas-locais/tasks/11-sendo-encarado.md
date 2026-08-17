# Task 11 — Sendo encarado

Fase 3 — Ocasiões reativas. Depende das Tasks 2-4. Contexto em `../especificacao.md`.

A ocasião mais ambígua do sistema, e a que mais depende de afinação.

- Condição: o dono com a **mira no Jester**, a menos de `stareRange` (8 blocos), por
  `stareSeconds` (4s) **contínuos**. Sem os 4 segundos, qualquer varredura de mouse dispara.
- Ao completar os 4s: `stareChance` (35%) de falar, e cooldown de `stareCooldownSeconds` (90s)
  ganhe ou perca — senão o jogador que continua encarando recebe uma moeda nova a cada tick.
- A chance baixa é de propósito: faz o Jester parecer que às vezes **nota**, o que é melhor
  que sempre notar. Encarar é ambíguo — o jogador pode só estar mirando em algo atrás dele.
- Não entra no log de eventos.
- Detecção: ângulo entre o olhar do dono e a direção do companion, ou raycast — o que der menos
  falso positivo com o companion parcialmente atrás de um bloco. O timer zera assim que a mira
  sai.

**Como testar:** encarar por 2s e desviar → nada. Encarar 4s várias vezes → fala em ~1 de cada
3 tentativas, nunca duas em menos de 90s. Mirar num bloco logo atrás dele → não deve contar.
