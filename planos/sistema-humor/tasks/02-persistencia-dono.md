# Task 2 — Persistência e dono

Fase 1 — Fundação de dados. Depende da Task 1 (`MoodState`). Contexto completo em `../especificacao.md`.

- Adicionar `ownerUUID` (`UUID`, nullable) à `CompanionEntity`.
- Adicionar o `MoodState` (Task 1) como campo da `CompanionEntity`.
- Serializar ambos em `addAdditionalSaveData` / desserializar em `readAdditionalSaveData`.
- Atualizar `getOwner()` para retornar o player correspondente ao `ownerUUID` salvo (ou `null` se ainda não houver dono), em vez do comportamento atual de "jogador mais próximo dentro de 32 blocos".

Não incluir nesta task: a mecânica de "ativação" que define o `ownerUUID` pela primeira vez — está fora de escopo (ver `../backlog.md`). Para efeito desta task, pode-se assumir um método simples tipo `setOwner(UUID)` chamável externamente (ex.: via comando de debug ou hardcoded em teste), sem construir o fluxo de ativação completo.
