# Task 13 — Comida e vilarejo passam para o local

Fase 4 — Integração com a IA. Depende da Fase 3 estar em pé e testada. Contexto em
`../especificacao.md`.

**Esta task muda comportamento que hoje já funciona.** Por isso vem depois de o sistema local
estar todo testado — se algo quebrar, dá para isolar de que lado veio.

Regra: **tem fala escrita para isso? usa a fala. senão, chama a IA.** Estreita de propósito —
a `GiftTable` cobre dezenas de itens e o `StructureTrigger` cobre qualquer estrutura registrada,
e a lista local só tem falas para comida, espada, arco e vilarejo. Suprimir mais que isso
deixaria buracos mudos (entregar TNT e ouvir "Looks tasty.").

- **Comida de presente** → fala local (poço da comida), `foodCooldownSeconds` (30s), IA
  suprimida **só neste caso**. Qualquer outro item continua indo para a IA como hoje.
  - As falas de "after receiving food" existem no texto: decidir se saem junto ou se são um
    segundo momento.
- **Vilarejo** → fala local, IA suprimida **só para vilarejo**. Qualquer outra estrutura
  (fortaleza, mansão, cidade antiga, estruturas de outros mods) continua na IA.
  - Reusar o `VisitLog` que já existe: o revisit de 30 min continua valendo, então nenhum
    cooldown novo é necessário aqui.
- A supressão tem que acontecer **antes** de a cota ser gasta — um evento que vai para o local
  não pode queimar token da sacola da IA.
- O humor continua sendo movido pelo `MemoryTriggers`/`GiftTable` como hoje. A fala mudou de
  boca; o efeito no humor não muda em nada.

**Como testar:** entregar bolo → fala local instantânea, e **nenhuma** fala da IA depois.
Entregar TNT → fala da IA como antes. Entrar num vilarejo → fala local. Entrar numa fortaleza
do Nether → fala da IA.
