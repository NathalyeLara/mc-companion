# Task 5 — Seleção do grupo por humor

Fase 3 — Humor. Depende da Task 4. Contexto em `../especificacao.md`.

Troca o sorteio cego da Task 4 pela escolha por humor. Só isso muda — cadência, cooldowns,
volumes e alcance ficam exatamente como estão.

Regra, idêntica à do `falas-locais`: **desvio de `moodThresholdDeviation` (35) sobre a baseline
do próprio eixo**, nunca valor absoluto. Afeto, confiança e felicidade repousam em 50 e o resto
em 0 — comparar contra um número fixo diria que um Jester recém-invocado já está destacadamente
feliz. O eixo mais destacado manda; empate, sorteio entre eles; nenhum destacado, neutro.

| Eixo destacado | Grupo |
|---|---|
| `tristeza`, `tedio`, `frustracao`, `ressentimento` | `sigh` |
| `irritacao`, `raiva` | `sigh` |
| `medo`, `ansiedade` | `breathing` |
| `felicidade`, `afeto` | `whistling` ou `humming` (sorteio) |
| `confianca`, `curiosidade`, `relacao` | *nenhum* — não movem áudio, caem no neutro |
| nada destacado | neutro: `bell` ou `breathing` (sorteio) |

Duas linhas que vão parecer erradas na revisão e não são:

**Irritação e raiva vão para `sigh`.** Respiração ofegante seria a leitura óbvia, mas dos dois
arquivos de respiração um é `soft_breathing`. Mapear raiva para respiração daria um Jester
furioso respirando suavemente. O bufar do `big_sigh` transmite melhor com o material gravado.

**Confiança, curiosidade e relação ficam sem grupo.** Não há som que diga "confiante". Forçar um
mapeamento só faria o Jester assobiar por motivos que o jogador nunca ligaria ao que aconteceu.

O grupo escolhido continua sujeito ao **próprio cooldown**, e continua engolindo em silêncio se
estiver travado. Um Jester profundamente triste não suspira a cada 20 segundos.

**Como testar:** empurrar um eixo com `/companion mood set <eixo> <valor>` acima do limiar e
esperar o som — mas o teste barato de verdade é a Task 6, que reporta a decisão sem cronômetro.
Vale um teste manual por grupo: `tristeza 40` deve dar suspiro, `medo 40` respiração,
`felicidade 90` assobio ou cantarolar, tudo em 0 deve dar sino ou respiração.
