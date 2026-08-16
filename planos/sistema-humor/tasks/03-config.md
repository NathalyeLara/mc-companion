# Task 3 — Config

Fase 1 — Fundação de dados. Depende da Task 1 (`MoodState`). Contexto completo em `../especificacao.md`.

Adicionar ao `Config.java` um novo grupo de opções:

- Taxa de decaimento por eixo (13 valores — os 12 marcadores voláteis + Relação, embora Relação praticamente não decaia por tick).
- Thresholds dos 4 goals de comportamento da Fase 4 (Medo, Felicidade, Tédio, Curiosidade).
- Clamp de delta da IA por resposta (padrão ±5).

Depois de adicionar, ligar `MoodState.tick()` (Task 1) para ler as taxas daqui em vez de valores hardcoded.
