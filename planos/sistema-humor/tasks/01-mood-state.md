# Task 1 — Classe `MoodState`

Fase 1 — Fundação de dados. Contexto completo em `../especificacao.md`.

Criar a classe de estado dos 13 marcadores (12 voláteis + Relação), com:

- Clamp de valor entre 0 e 100.
- Baseline de repouso configurável por eixo (ex.: Afeto/Confiança ~50, Raiva/Medo/Tédio ~0).
- Método `tick()` que aplica decaimento **linear**, por tick, em direção ao baseline, com taxa por eixo (a taxa em si vem da Task 3 / config; aqui pode usar um valor default hardcoded temporário se a Task 3 ainda não existir).

Os 13 marcadores: `Afeto`, `Confiança`, `Irritação`, `Raiva`, `Medo`, `Tristeza`, `Felicidade`, `Ansiedade`, `Tédio`, `Curiosidade`, `Frustração`, `Ressentimento`, `Relação`.

Não incluir nesta task: persistência NBT (Task 2), integração com config (Task 3), comando de debug (Task 4).
