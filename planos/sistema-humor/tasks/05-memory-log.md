# Task 5 — `MemoryLog` / `MemoryEntry`

Fase 2 — Memórias e presentes. Depende da Task 2 (persistência na entidade). Contexto completo em `../especificacao.md`.

Criar a estrutura de memórias:

- `MemoryEntry`: tipo (enum — presente, proteção, ataque, abandono, convivência), timestamp, peso inicial, taxa de decaimento de peso (varia por tipo — algumas memórias decaem rápido, outras quase nada).
- `MemoryLog`: lista de `MemoryEntry` ativas na `CompanionEntity`, com `tick()` que decai o peso de cada entrada e remove as que chegam a zero — exceto memórias muito fortes, que são ~permanentes (não decaem).
- Persistir o `MemoryLog` em NBT junto com o resto do estado da entidade.

Não incluir nesta task: os gatilhos que efetivamente criam memórias (Task 6) nem o gatilho de presente (Task 7) — aqui só a estrutura de dados e persistência.
