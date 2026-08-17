# Task 14 — Ocasiões locais no log de eventos

Fase 4 — Integração com a IA. Depende da Fase 3. Contexto em `../especificacao.md`.

Faz a IA saber o que aconteceu no mundo enquanto a boca local falava — sem saber **o que** foi
dito.

- Novos valores em `SpeechEventType`, seguindo o padrão de `key` + `labelPrefix`:
  - `ARMA` — o dono sacou uma arma
  - `MORTE` — o dono morreu
  - `ATAQUE` — o dono bateu no companion
- Ocasiões que **respondem ao mundo** gravam um evento no `CompanionEventLog` via `record(...)`
  — **sem passar pelos gates e sem chamar a IA**. `offer(...)` não serve aqui: ele arma cooldown
  e gasta cota, que é exatamente o que uma fala local não deve fazer.
- **Não entram no log:** papo ocioso (responde a nada), ser encarado, primeiro encontro, e
  ataque de mob (a 25%/60s encheria as 8 entradas numa noite só).
- **O texto da fala nunca vai para o log.** Só o rótulo curto ("ganhou" + "bolo"). Mandar as
  falas locais para o modelo o faria imitar o estilo telegráfico delas ("Ew.", "Hmm.") — e o
  piso baixo dessas falas é deliberado, enquanto a IA existe justamente para superá-lo.

**Como testar:** entregar comida, esperar, e entrar num bioma novo; conferir no log de debug do
prompt que o histórico enviado contém "ganhou bolo" e **não** contém "Looks tasty.".
