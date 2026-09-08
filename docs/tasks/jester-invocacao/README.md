# Invocação única do Jester

O Jester deixa de nascer de spawn egg e passa a ser invocado uma única vez por jogador,
jogando a **Jester Mask** no chão. A partir daí ele é impossível de perder: teleporta
sozinho quando fica para trás, e volta da morte lembrando de tudo.

O acesso ao QnA sai da tecla B e passa para o **Small Bell**, que o próprio Jester entrega.

## Ordem

| # | Task | Depende de |
|---|------|-----------|
| 01 | [Itens novos e assets](01-itens-e-assets.md) | — |
| 02 | [Vínculo e invocação pela máscara](02-vinculo-e-invocacao.md) | 01 |
| 03 | [Teleporte automático estilo lobo](03-teleporte-automatico.md) | — |
| 04 | [Morte e renascimento](04-morte-e-renascimento.md) | 02, 03 |
| 05 | [Feedback da morte: falas e HUD](05-feedback-da-morte.md) | 04 |
| 06 | [Reposição do guizo](06-reposicao-do-guizo.md) | 02 |
| 07 | [Guizo substitui a tecla B](07-guizo-substitui-tecla-b.md) | 01 |

A 01 é pré-requisito de quase tudo. A 03 é independente e pode ser feita a qualquer
momento, mas precisa estar pronta antes da 04 — a 04 depende do estado "se recompondo"
que suspende o teleporte da 03.

## Decisões já fechadas

- **Uma invocação por jogador, para sempre.** Flag no NBT persistente do dono, ao lado do bond.
- **Só o drop deliberado (Q) invoca.** Morte, funil e dispenser não.
- **A receita continua craftável.** A segunda máscara é inerte e o tooltip avisa.
- **A morte não gasta máscara.** Ele volta com humor, memórias, preferências e saciedade intactos.
- **Volta no spawnpoint do dono na hora; teleporta para o lado dele 1 minuto depois.**
- **A contagem só corre com o dono online.** Congela ao deslogar, começa no login se morreu offline.
- **O guizo não tem receita.** Vem na invocação, e o Jester repõe se o dono ficar sem.

## Fora de escopo

O `companion_spawn_egg` continua existindo e funcionando como está — invocar por ovo
ignora o vínculo. É ferramenta de debug, não caminho de jogador.
