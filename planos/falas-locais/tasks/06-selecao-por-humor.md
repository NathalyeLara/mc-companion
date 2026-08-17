# Task 6 — Seleção do bloco por humor

Fase 2 — Papo ocioso. Depende da Task 5. Contexto em `../especificacao.md` e nos textos de
`../falas-ociosas.md`.

Troca "sempre o bloco neutro" por "o bloco do humor destacado".

- **O limiar é desvio sobre a baseline do próprio eixo**, nunca valor absoluto:
  `valor - axis.getBaseline() >= moodThresholdDeviation` (35). `felicidade`, `afeto` e
  `confianca` repousam em 50 e o resto em 0 — um limiar absoluto único faria o bloco Feliz
  disparar quase sempre e o bloco Medo quase nunca.
- Mapeamento eixo → bloco (fusões já decididas):
  - 1 Medo: `medo`
  - 2 Ansiedade: `ansiedade`
  - 3 Irritado: `irritacao`, `raiva`, `frustracao`
  - 4 Abatido: `tristeza`, `ressentimento`
  - 5 Feliz: `felicidade`
  - 6 Entediado: `tedio`
  - 7 Curioso: `curiosidade`
  - 8 Apegado: `afeto`, `confianca`, `relacao`
  - 9 Distante: fica para a Task 7
- Vence o eixo com **maior desvio**; empate resolve por sorteio entre os empatados.
- Nenhum eixo destacado → bloco neutro. **O neutro não tem proteção nenhuma**: humor destacado
  sempre vence. Se na calibração (Task 16) o neutro sumir, o conserto é exigir desvio maior
  para calar o neutro — não uma chance fixa, que faria o Jester aterrorizado soltar
  "Is my hat crooked?".

**Como testar:** com o comando de debug de humor já existente, forçar `medo` para 40 e
confirmar que só saem falas do bloco 1; zerar e confirmar que volta ao neutro; subir
`felicidade` para 80 e confirmar que **não** dispara (precisa de 85).
