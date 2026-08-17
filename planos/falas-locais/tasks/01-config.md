# Task 1 — Bloco `localSpeech` no config

Fase 1 — Fundação. Sem dependências. Contexto em `../especificacao.md`.

Novo bloco `localSpeech` em `Config.java`, **separado** do bloco `speech` existente — o `speech`
mexe em custo de API, este não mexe em nada, e a separação deixa isso óbvio para quem edita.

Valores (todos com o padrão indicado, convertidos para ticks onde fizer sentido, seguindo o
padrão de `TICKS_PER_SECOND`/`TICKS_PER_MINUTE` já usado no arquivo):

| Chave | Padrão | O que é |
|---|---|---|
| `silenceFloorSeconds` | 20 | Piso entre **qualquer** duas falas, local ou IA |
| `idleCheckSeconds` | 20 | Intervalo entre duas moedas do papo ocioso |
| `idleChance` | 0.08 | Chance por moeda |
| `idleCooldownMinutes` | 4 | Gap mínimo entre duas falas ociosas |
| `moodThresholdDeviation` | 35.0 | Desvio sobre a baseline do eixo para ele contar como destacado |
| `mobAttackChance` | 0.25 | — |
| `mobAttackCooldownSeconds` | 60 | — |
| `playerAttackCooldownSeconds` | 30 | A chance é 100%, só o cooldown existe |
| `stareChance` | 0.35 | — |
| `stareCooldownSeconds` | 90 | — |
| `stareRange` | 8.0 | Distância máxima para a encarada contar |
| `stareSeconds` | 4 | Tempo contínuo de mira antes de disparar |
| `weaponChance` | 0.60 | — |
| `weaponCooldownMinutes` | 5 | Por tipo de arma |
| `foodCooldownSeconds` | 30 | — |
| `speechSoundEnabled` | false | Gancho de som, desligado até existir arquivo |

- Campos `public static` espelhando o padrão do resto da classe, populados em `onLoad`.
- Nada consome esses valores ainda; esta task só os cria.
