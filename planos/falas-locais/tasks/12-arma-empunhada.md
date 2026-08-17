# Task 12 — Arma empunhada

Fase 3 — Ocasiões reativas. Depende das Tasks 2-4. Contexto em `../especificacao.md`.

Ocasião nova: as falas de espada e arco de `falas.md` **não são reação a ganhar de presente**,
são reação a ver o dono empunhando ("I hope you know how to use that.", "Keep that pointed away
from me."). Não colidem com o gatilho `PRESENTE` da IA.

- Dispara quando o item na mão principal do dono passa a ser uma arma: espada (poço da espada)
  ou arco/besta (poço do arco).
- **60%** de chance, cooldown de `weaponCooldownMinutes` (5 min) **por tipo de arma** — trocar
  espada→picareta→espada não pode virar metralhadora de falas. Cooldowns separados por tipo,
  para que sacar o arco logo depois da espada ainda possa render uma fala.
- Só com o dono por perto (`canSpeak()`).
- Entra no log de eventos (Task 14, tipo `ARMA`).
- Detecção por tag de item, não por lista fixa — armas de outros mods entram de graça, no mesmo
  espírito do `StructureTrigger`, que não hardcoda estruturas vanilla.

**Como testar:** sacar uma espada perto dele algumas vezes → fala em ~3 de cada 5, nunca duas
em menos de 5 min. Sacar o arco logo depois de uma fala de espada → pode falar.
