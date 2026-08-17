# Task 9 — Ataques (jogador e mob)

Fase 3 — Ocasiões reativas. Depende das Tasks 2-4. Contexto em `../especificacao.md`.

Duas ocasiões na mesma task porque saem do mesmo evento de dano, mas com regras opostas.

**Jogador bate no Jester** (30 falas + as "stranger ones"):
- **100% no primeiro golpe**, depois `playerAttackCooldownSeconds` (30s).
- A chance não entra aqui: o jogador bateu de propósito, silêncio parece bug. É o **cooldown**
  que faz uma surra de 12 golpes dar **uma** fala, não doze.
- Entra no log de eventos (Task 14, tipo `ATAQUE`).

**Mob bate no Jester** (20 falas):
- **25%** de chance, cooldown de `mobAttackCooldownSeconds` (60s).
- Aqui a chance é necessária: uma noite normal são dezenas de golpes, e 100% deixaria ele
  comentando a noite inteira.
- **Não entra no log** — encheria as 8 entradas com "mordido por zumbi" numa noite só.

Comum aos dois:
- **Nenhuma das duas mexe no humor.** O `MemoryTriggers` já move o humor de levar um golpe do
  dono; mexer aqui contaria o mesmo golpe duas vezes. A fala é sintoma, não causa.
- Reusar o `LivingDamageEvent`/`LivingHurtEvent` que o `MemoryEventHandler` já escuta, em vez
  de registrar um handler novo.

**Como testar:** bater no companion 10 vezes seguidas → uma fala só; esperar 30s, bater de
novo → segunda fala. Deixar um zumbi bater nele à noite e confirmar que ele comenta às vezes,
não sempre.
