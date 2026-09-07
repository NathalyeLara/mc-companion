# Task 2 — Sincronia com o cliente

Fase 1. Depende da **Task 1**. Contexto em `../especificacao.md`.

O bond vive no servidor; a tela é cliente e precisa abrir **mesmo sem o Jester por perto**. Um
pacote de servidor para cliente e um cache resolvem isso. Sem esta task a tela da Task 6 não tem o
que desenhar.

## `network/BondPacket`

Servidor → cliente, um `int`. Registrar no `ModNetwork` seguindo o padrão do `GiveGiftPacket` —
`registerMessage` com o `id++` já usado ali, e o handler enfileirando no `Minecraft` como
`enqueueWork`.

O handler não pode tocar em classe de cliente diretamente: usar `DistExecutor.unsafeRunWhenOn` ou
uma classe `ClientHooks` (o mod já tem uma), pelo mesmo motivo de sempre — a classe do pacote é
carregada nos dois lados.

## `client/ClientBond`

O cache. Um `int` estático, o último valor recebido, e os derivados que a tela precisa (`tier()`).

Zerar no logout, e não só no login: sem isso, entrar num segundo mundo mostra o bond do primeiro
até o pacote chegar, e a tela pode abrir nessa janela. O gancho é
`ClientPlayerNetworkEvent.LoggingOut`.

## Quando mandar

| Quando | Gancho |
|---|---|
| entrada no mundo | `PlayerEvent.PlayerLoggedInEvent` |
| troca de dimensão | `PlayerEvent.PlayerChangedDimensionEvent` |
| respawn | `PlayerEvent.PlayerRespawnEvent` |
| a cada mudança de valor | dentro de `Bond.set`/`Bond.add` |

Os três primeiros existem porque o cliente reconstrói o jogador nessas transições e o cache morre
junto. O quarto é a atualização normal.

**Mandar de dentro do `Bond.set`/`Bond.add`, não de cada chamador.** É um pacote por ganho — no
máximo alguns por minuto, com um `int` de payload — e a alternativa é toda fonte de bond futura
lembrar de sincronizar. Esquecer isso daria uma barra que só atualiza no relog, que é o tipo de bug
que ninguém reproduz.

Não mandar quando o valor não mudou (`add` recusado, `set` para o mesmo número).

## Como testar

1. Entrar no mundo → nenhum erro no log, cache preenchido.
2. `/companion bond set 500`, e um jeito temporário de imprimir o cache no cliente (uma linha no
   log de debug, ou já a tela da Task 6 se ela vier antes) → `500` do lado do cliente.
3. Ir ao Nether → cache ainda `500`.
4. Morrer e respawnar → cache ainda `500`.
5. Sair para o menu e entrar num **outro** mundo, sem bond → mostra `0`, nunca o `500` do anterior.
6. Em servidor dedicado, com dois jogadores: `set` num deles não mexe no cache do outro.
