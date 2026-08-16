# Task 9 — Parse de resposta estruturada

Fase 3 — Integração com OpenRouter. Depende da Task 8 e da Task 3 (config, para o clamp). Contexto completo em `../especificacao.md`.

- Instruir a IA (via prompt de sistema) a responder no formato:

```json
{
  "fala": "texto que a IA realmente diz (só fala, sem ações/asteriscos)",
  "deltas": {
    "afeto": 2, "confianca": 0, "irritacao": -1, "raiva": 0,
    "tristeza": 0, "felicidade": 3, "frustracao": 0, "ressentimento": 0
  }
}
```

- Fazer o parse dessa resposta em `OpenRouterClient`.
- Aplicar os deltas **só** nos 8 eixos sociais (`Afeto`, `Confiança`, `Irritação`, `Frustração`, `Ressentimento`, `Felicidade`, `Raiva`, `Tristeza`) no `MoodState` do companion, com **clamp ±5** (valor vindo da config da Task 3) antes de aplicar.
- **Fallback**: se o JSON vier malformado ou faltando campos, usar o texto bruto da resposta como fala e não aplicar nenhum delta — sem lançar exceção.
