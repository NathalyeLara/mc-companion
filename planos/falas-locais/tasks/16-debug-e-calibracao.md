# Task 16 — Debug e calibração

Fase 5. Depende de tudo. Contexto em `../especificacao.md`.

Todos os números deste sistema foram escolhidos no papel. Esta task existe para trocá-los por
números escolhidos jogando.

- Estender o comando de debug em `CompanionCommand` com um `/companion speech` que mostre:
  - qual bloco de humor está ativo agora e **por qual eixo** (com o desvio, para ver o quão
    perto do limiar ele está);
  - quanto falta do piso de silêncio, do cooldown ocioso e de cada cooldown de ocasião;
  - as últimas falas de cada poço (as que a anti-repetição está segurando).
- Jogar uma sessão longa e responder às perguntas que ficaram abertas de propósito:
  1. **O bloco neutro ainda aparece?** Foi decidido não protegê-lo. Se ele tiver sumido, o
     conserto é exigir um desvio maior (ex.: +50) para o humor calar o neutro — **não** uma
     chance fixa de neutro, que faria o Jester aterrorizado soltar "Is my hat crooked?".
  2. **O bloco Feliz aparece alguma vez?** `felicidade` repousa em 50 e precisa chegar a 85 com
     o desvio de 35. Se nunca disparar, baixar `moodThresholdDeviation` para 25-30 — sem trocar
     o modelo de desvio por valor absoluto.
  3. **Irritado dispara em rajada e some?** `irritacao` e `raiva` decaem a 2.0 e 3.0 por minuto,
     as mais voláteis da tabela. Isso é o comportamento esperado; confirmar que parece raiva
     passando e não um bug.
  4. **A cadência ociosa incomoda ou passa despercebida?** Se passar despercebida, o conserto
     provavelmente é o som (Task 2 deixou o gancho pronto), não mais falas.
- Ajustar os valores no config, e **registrar os finais** em `../especificacao.md` para o
  documento não continuar descrevendo os chutes iniciais.
