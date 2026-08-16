# Task 6 — `/companion debug sound` sem argumento

Fase 3 — Humor. Depende da Task 5. Contexto em `../especificacao.md`.

Torna a Task 5 verificável sem cronômetro. É a diferença entre "ouvi um suspiro" e "sei **por
que** ouvi um suspiro".

- `/companion debug sound` sem argumento roda a **seleção real por humor** — a mesma da Task 5,
  sem duplicar a lógica — e toca o que sair.
- Ignora chance e cooldown (senão o comando não responde e você não sabe se falhou ou se engoliu).
- Reporta no chat qual grupo ganhou e **por causa de qual eixo**, com o valor e o desvio sobre a
  baseline. Quando cai no neutro, dizer que caiu no neutro e que nenhum eixo passou do limiar.
- Quando houve empate e sorteio, dizer que houve empate e entre quais eixos — senão duas chamadas
  seguidas dão respostas diferentes e parecem bug.
- Manter a forma `<grupo>` da Task 3 funcionando.

**Como testar:** com todos os eixos na baseline, deve reportar neutro. `/companion mood set
tristeza 40` e o comando deve reportar `sigh` por tristeza com desvio +40. Subir dois eixos de
grupos diferentes ao mesmo desvio e confirmar que ele reporta empate e alterna entre chamadas.
Subir `confianca` a 90 e confirmar que ele **continua** reportando neutro — é o mapeamento vazio
funcionando, não uma falha.
