# Task 7 — Bloco 9 (Distante)

Fase 2 — Papo ocioso. Depende da Task 6. Contexto em `../especificacao.md`.

O único bloco que dispara com eixo **baixo**, e por isso precisa de uma trava própria.

- Dispara com `relacao` ou `confianca` **abaixo** do limiar (desvio negativo).
- **Só se habilita depois que a relação já subiu alguma vez.** `relacao` nasce em 0 e nunca
  decai; sem essa trava, um Jester recém-invocado seria permanentemente distante e o jogador
  novo nunca ouviria as falas neutras — só "Have we met before?" por horas.
- A trava é uma flag persistida em NBT no companion: marcada na primeira vez que `relacao`
  passa de um ponto de "já nos conhecemos" (sugestão: metade do limiar), nunca desmarcada.
- É o que dá peso às falas: "Interesting. You stayed." e "I remember less than I should." só
  significam alguma coisa se houve um antes.

**Como testar:** companion novo com `relacao` em 0 → nunca sai fala do bloco 9. Subir `relacao`
via debug até passar o ponto, depois derrubar → o bloco 9 passa a sair. Restart do mundo
mantém a flag.
