# Task 4 — Cadência ociosa, sem humor

Fase 2 — Cadência. Depende das Tasks 1, 2 e 3. Contexto em `../especificacao.md`.

Faz o Jester emitir som sozinho, **usando só o grupo neutro** (`bell` e `breathing`, sorteio
entre os dois). A seleção por humor é a Task 5; manter as duas separadas deixa a cadência
calibrável sem nenhum humor no caminho — se o volume de sons ficar errado aqui, o problema é a
moeda ou o cooldown, e não uma regra de eixo mal mapeada.

- Nova classe no pacote de som, instanciada por companion, com `tick()` chamado no tick do
  `CompanionEntity` (server side) ao lado dos outros — `mood`, `memories`, `eventLog`, etc.
- A cada `checkSeconds` (20s), jogar uma moeda de `chance` (15%).
- Cara → escolher o grupo (nesta task: sorteio entre `bell` e `breathing`) → se aquele grupo
  estiver em cooldown, **engolir em silêncio**. Não cair para outro grupo: seria isso que
  transformaria a raridade dos grupos caros em mentira, e o efeito só apareceria na Task 5.
- Cooldown **por grupo**, não global, com os valores da config.
- Tocar via `level.playSound` com o volume de config do grupo e pitch 1.0, de forma que todos os
  jogadores no alcance ouçam — não só o dono.
- Só jogar a moeda com alguém por perto para ouvir: reusar a checagem de proximidade do
  `CompanionEventLog`. Som ocioso sem plateia é cooldown queimado à toa.
- Respeitar `enableIdleSounds`.
- Nada persiste no restart.

Não toca no piso de silêncio do `falas-locais` — nem consulta, nem arma. Os dois sistemas se
ignoram.

**Como testar:** ficar parado perto do companion por ~10 minutos e contar os sons; esperado é
algo em torno de um a cada 2 minutos, com sino dominando. Baixar os cooldowns e subir `chance` no
config para acelerar. Afastar-se além de ~20 blocos e confirmar que o Jester não gasta cooldown
sozinho no vazio. Desligar `enableIdleSounds` e confirmar silêncio total, com o comando da Task 3
ainda funcionando.
