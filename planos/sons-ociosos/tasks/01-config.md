# Task 1 — Bloco `idleSounds` no config

Fase 1 — Fundação. Sem dependências. Contexto em `../especificacao.md`.

Novo bloco `idleSounds` em `Config.java`, **separado** dos blocos `speech` e `localSpeech` — som
não tem nada a ver com fala e a separação deixa isso óbvio para quem for editar o TOML.

| Chave | Padrão | O que é |
|---|---|---|
| `enableIdleSounds` | `true` | Chave mestra: desliga o sistema inteiro |
| `checkSeconds` | 20 | Intervalo entre duas moedas |
| `chance` | 0.15 | Chance por moeda |
| `moodThresholdDeviation` | 35.0 | Desvio sobre a baseline para o eixo contar como destacado |
| `bellCooldownSeconds` | 45 | — |
| `sighCooldownMinutes` | 2 | — |
| `breathingCooldownMinutes` | 2 | — |
| `whistlingCooldownMinutes` | 4 | — |
| `hummingCooldownMinutes` | 4 | — |
| `bellVolume` | 1.0 | Também define o alcance (~16 blocos) |
| `sighVolume` | 0.5 | ~8 blocos |
| `breathingVolume` | 0.5 | ~8 blocos |
| `whistlingVolume` | 0.8 | ~13 blocos |
| `hummingVolume` | 0.8 | ~13 blocos |

- Campos `public static` espelhando o padrão do resto da classe, populados em `onLoad`.
- Converter para ticks onde fizer sentido, seguindo o `TICKS_PER_SECOND`/`TICKS_PER_MINUTE` que
  o arquivo já usa.
- `moodThresholdDeviation` é duplicado de propósito em vez de reusar o do `localSpeech`: aquele
  bloco ainda não existe em código, e acoplar os dois faria esta task depender de um sistema não
  implementado. Se os dois existirem e você quiser unificar depois, é um valor só para mudar.
- Nada consome esses valores ainda; esta task só os cria.

**Como testar:** rodar o jogo e conferir que o TOML gerado tem o bloco `idleSounds` com os 14
valores. Nenhum comportamento muda.
