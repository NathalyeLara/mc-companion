# Task 7 — Interação de presente

Fase 2 — Memórias e presentes. Depende da Task 5 (`MemoryLog`) e da Task 1 (`MoodState`). Contexto completo em `../especificacao.md`.

- Right-click no companion segurando um item → consome o item da mão do player.
- Consultar a tabela de `planos/itens.md` para o item dado. As emoções da tabela original (Diversão, Excitação, Ego, Nojo, Desconfiança, Neutralidade) devem ser mapeadas para os 12 eixos existentes (mapeamento completo em `../especificacao.md`, seção Presentes) — não criar eixos novos.
- Aplicar:
  - **Peso do item** (-5 a +5) → peso de uma nova `MemoryEntry` do tipo "presente" + pequeno delta proporcional em **Relação**.
  - **Emoção afetada** da tabela (já mapeada) → delta no eixo específico do `MoodState`.
- Itens fora da tabela: usar um peso genérico pequeno/neutro (não travar em uma tabela exaustiva de todos os itens do jogo).
