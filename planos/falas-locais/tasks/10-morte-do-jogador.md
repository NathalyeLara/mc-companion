# Task 10 — Morte do jogador

Fase 3 — Ocasiões reativas. Depende das Tasks 2-4 e da **Task 0** (as duas listas de morte
precisam já estar fundidas). Contexto em `../especificacao.md`.

- Dispara **100%**, sem cooldown. É raro e dramático; silêncio aqui parece bug.
- Fala local e não IA justamente por causa do tempo cômico: a tela de morte já vai aparecer e
  o jogador quer voltar ao jogo. Esperar 2s por uma chamada de rede que pode falhar estraga um
  "Oh." seco.
- Só se o companion estava por perto — ele comenta o que viu. Reusar `canSpeak()`.
- A fala precisa chegar ao chat **depois** da tela de morte, não junto com ela; conferir no
  jogo se a ordem fica legível ou se precisa de um atraso de alguns ticks.
- Entra no log de eventos (Task 14, tipo `MORTE`).
- Ignora o piso de silêncio? **Não** — se ele acabou de dizer outra coisa, o silêncio é aceitável
  aqui. Diferente do primeiro encontro, morrer vai acontecer de novo.

**Como testar:** morrer perto do companion e ler a fala no chat depois de respawnar; morrer
longe dele e não ouvir nada.
