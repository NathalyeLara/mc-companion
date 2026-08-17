# Task 5 — Cadência do papo ocioso

Fase 2 — Papo ocioso. Depende das Tasks 2-4. Contexto em `../especificacao.md`.

Faz o Jester falar sozinho, **usando só o bloco neutro** — a seleção por humor é a Task 6, e
manter as duas separadas deixa a cadência calibrável sem nenhum humor no caminho.

- No tick do companion (server side), a cada `idleCheckSeconds` (20s), jogar uma moeda de
  `idleChance` (8%).
- Cooldown próprio de `idleCooldownMinutes` (4 min) entre duas falas ociosas — **separado** do
  piso de silêncio e do cooldown da IA.
- Só fala com o dono por perto: reusar a checagem de `CompanionEventLog.canSpeak()`. Fala
  ociosa sem ninguém para ouvir é só um cooldown queimado à toa.
- Não gasta cota da IA, não arma o cooldown de 90s, **não entra no log de eventos** — papo
  ocioso responde a nada, e encheria as 8 entradas de contexto com tagarelice.
- Nada disso persiste no restart.

Média esperada: ~1 fala a cada 5 minutos, nunca duas em menos de 4.

**Como testar:** ficar parado perto do companion por ~15 minutos e contar as falas; baixar
`idleCooldownMinutes` e subir `idleChance` no config para acelerar o teste.
