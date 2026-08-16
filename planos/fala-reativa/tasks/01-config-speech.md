# Task 1 — Config do grupo `speech`

Fase 1 — Infraestrutura. Sem dependências. Contexto completo em `../especificacao.md`.

Adicionar um grupo `speech` ao `Config.java`, seguindo o padrão já usado pelos grupos `mood` e `memory` (constante `ForgeConfigSpec` privada + campo estático público + leitura em `onLoad`, com conversão de segundos/minutos para ticks onde fizer sentido).

| Opção | Tipo | Default | Faixa | Comentário |
|---|---|---|---|---|
| `speechCooldownSeconds` | int | 90 | 0–3600 | Mínimo entre duas falas do mesmo companion, seja qual for o gatilho |
| `biomeDwellSeconds` | int | 5 | 0–300 | Tempo dentro de um bioma novo antes de contar como "entrou" |
| `biomeRevisitMinutes` | int | 30 | 1–600 | Antes disso, um bioma já comentado não volta a ser gatilho |
| `structureRevisitMinutes` | int | 30 | 1–600 | Idem para estruturas |
| `speechQuotaSize` | int | 5 | 1–50 | Tamanho do saco de fichas da cota |
| `speechQuotaHits` | int | 2 | 0–50 | Quantas fichas do saco são "fala" |
| `dialogueTimeoutSeconds` | int | 60 | 5–600 | Prazo do diálogo aberto (só usado na Fase 2) |

`aiDeltaClamp` já existe e não muda.

## Pronto quando

- As sete opções aparecem em `config/companion-common.toml` sob `[speech]`, com comentário.
- Os campos estáticos correspondentes existem em `Config.java`, já em ticks onde aplicável (`speechCooldownTicks`, `biomeDwellTicks`, …), com o mesmo default do spec caso o config não tenha carregado ainda.
- `speechQuotaHits` maior que `speechQuotaSize` não quebra nada — clampar na leitura.
- Compila.
