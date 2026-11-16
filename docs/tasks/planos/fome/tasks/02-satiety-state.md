# Task 2 — `SatietyState`

Fase 1 — Saciedade. Depende da Task 1. Contexto em `../especificacao.md`.

O medidor em si. Ele cai, persiste, chega ao cliente e aparece no debug — **e mais nada**. Comer
é a Task 3, humor é a Task 4, falas são a Fase 2. Manter isso isolado é o que permite calibrar a
queda no jogo sem nenhum outro sistema no caminho.

## `com.aikostar.companion.satiety.SatietyState`

Espelha `MoodState`, que tem 89 linhas — este é menor.

- `float value`, clamp 0-100, nasce em **100**.
- `tick()`: subtrai `Config.satietyDropPerTick`. Nunca abaixo de 0.
- `add(float)` / `set(float)` / `get()`.
- `save(CompoundTag)` / `load(CompoundTag)` sob a chave `satiety`. **Tag ausente = 100**, para
  que um companion de save antigo nasça cheio em vez de faminto.
- `SatietyStage stage()` — enum `SACIADO` / `COM_FOME` / `FAMINTO`, decidido pelos dois limiares
  da config. O enum carrega também o nome que vai para o prompt (`"getting hungry"`,
  `"painfully hungry"`) e o nome do pool (`hungry`, `starving`), pelo mesmo motivo que
  `MoodAxis` carrega `promptName`: quem consome não precisa manter uma tabela paralela.

## Ligação no `CompanionEntity`

- Campo `satiety`, getter `getSatiety()`.
- `this.satiety.tick()` dentro do bloco server-side de `tick()`, junto com `mood.tick()`.
  **Sem checar `isOwnerNear()`** — a fome é do corpo dele, não da relação.
- `addAdditionalSaveData` / `readAdditionalSaveData`, no mesmo padrão do mood.

## Sincronização para o cliente

`SynchedEntityData` com um `EntityDataAccessor<Float>`. A barra do HUD (Task 7) é client-side e
precisa do valor; `SynchedEntityData` já resolve o envio, o re-envio a quem entra no alcance e o
save/restore de sessão sozinho. **Não** criar pacote no `ModNetwork` para isto.

Atualizar o accessor só quando o valor mudar de forma perceptível — sincronizar um `float` que
muda `0,0014` por tick manda um pacote por tick por jogador. Arredondar para inteiro antes de
comparar e só empurrar quando o inteiro mudar (~1 pacote a cada 36 segundos).

## Debug

`/companion` ganha a leitura: valor atual, estágio, e quanto falta em minutos para o próximo
estágio. Sem isso não há como testar a queda sem cronômetro na mão.

**Como testar:** invocar o Jester, rodar `/companion` e ver 100. Subir `dropPerMinute` para
`50.0` na config, recarregar, e ver o medidor cair a olho nu passando pelos três estágios em
~2 minutos. Sair e voltar do mundo para confirmar que o valor persistiu. Andar para longe até o
chunk descarregar, voltar, e confirmar que ele **não** ficou com fome no intervalo.
