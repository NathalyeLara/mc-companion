# Task 8 — Prompt com estado atual

Fase 3 — Integração com OpenRouter. Depende da Task 1 (`MoodState`). Contexto completo em `../especificacao.md`.

Atualizar `OpenRouterClient.java` para injetar, no prompt de sistema mandado ao OpenRouter:

- Os 13 marcadores atuais do `MoodState` (valores ou uma descrição textual derivada deles).
- A personalidade do Jester, a partir de `planos/personalidade.md`.

O objetivo é que a IA ajuste o tom da fala de acordo com o estado emocional atual — sem ainda mudar o formato de resposta esperado (isso é a Task 9).
