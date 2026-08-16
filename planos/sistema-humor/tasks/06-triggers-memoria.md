# Task 6 — Triggers de memória

Fase 2 — Memórias e presentes. Depende da Task 5 (`MemoryLog`). Contexto completo em `../especificacao.md`.

Implementar os 4 gatilhos de memória que não são o presente (presente é a Task 7):

1. **Proteção** — companion toma dano lutando perto do player, ou o player mata um mob que estava atacando o companion.
2. **Ataque do player** — dano causado pelo player diretamente no companion.
3. **Abandono** — player fica muito longe / desconectado por um tempo configurável enquanto o companion "esperava".
4. **Convivência prolongada** — X minutos seguidos com o player por perto.

Cada gatilho cria uma `MemoryEntry` (Task 5) com peso e tipo apropriados, e aplica o pequeno delta correspondente em **Relação**.

Usar os hooks de dano já existentes na entidade onde possível; os gatilhos de tempo/distância (abandono, convivência) podem ser avaliados dentro do `tick()` já usado para decaimento de humor.
