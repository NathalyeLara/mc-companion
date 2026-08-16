# Task 7 — Persistência em NBT

Fase 1 — Gatilhos. Depende das Tasks 3, 5 e 6. Contexto completo em `../especificacao.md`.

Fazer o estado de longo prazo do sistema de fala sobreviver a um restart, seguindo o padrão de `save`/`load` que `MoodState`, `MemoryLog` e `MemoryTriggers` já usam em `CompanionEntity.addAdditionalSaveData` / `readAdditionalSaveData`.

## O que persiste

Sob uma tag `Speech`:

| Dado | Formato |
|---|---|
| Biomas já comentados | Lista de `{ id, timestamp }` |
| Estruturas já comentadas | Lista de `{ id, timestamp }` |
| Saco de fichas da cota | As fichas restantes, na ordem embaralhada |
| Timestamp da última fala | `long` (cooldown global) |

## O que **não** persiste

- O histórico recente do `CompanionEventLog` — contexto de curto prazo, sem sentido atravessando restart.
- O flag de call em voo — precisa ser **explicitamente zerado** no `load`, como `MemoryTriggers.load` já faz com seus cooldowns. Um `pendingCall` salvo como `true` deixaria o companion mudo para sempre.
- O bioma e a estrutura atuais, e o contador de dwell — recalculados no primeiro tick.
- O diálogo aberto (Fase 2).

## Cuidado com o game time

Todos os timestamps são `level().getGameTime()`, que não anda com o mundo descarregado. Isso é o comportamento desejado: 30 minutos de revisita são 30 minutos de jogo, não de calendário. Mas o `load` precisa tolerar um timestamp **maior** que o game time atual (mundo restaurado de backup) sem travar o gatilho para sempre — tratar como "já passou".

## Pronto quando

- Comentar um bioma, salvar, sair e voltar: o bioma continua no mapa e ainda em cooldown.
- Consumir 3 fichas, sair e voltar: as 2 fichas restantes continuam as mesmas.
- Sair durante uma chamada pendente e voltar: o companion volta a falar normalmente.
- NBT com a tag `Speech` ausente (mundo antigo) carrega sem erro, com estado zerado.
- Compila.
