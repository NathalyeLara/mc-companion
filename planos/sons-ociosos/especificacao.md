# Sons ociosos — especificação

Sistema de **áudio ambiente do Jester**. Sons corporais (sinos, suspiros, respiração, assobio,
cantarolar) que tocam sozinhos, em cadência própria, **sem ligação com nenhuma interação, dano
ou fala**. Roda em paralelo aos sistemas de fala (IA e local) e não conversa com eles.

Arquivos de origem: 19 `.ogg` em `C:\Users\AikoStar\Desktop\Audios Jester`.

## Princípio

> **O humor escolhe o quê. O cooldown escolhe o quanto.**

Uma moeda única decide *se* sai som. O humor decide *qual grupo*. O cooldown do grupo decide se
aquele grupo específico ainda tem direito de falar. Grupo em cooldown engole o som em silêncio —
não cai para outro grupo, senão a raridade do assobio vira mentira.

## Grupos

Cinco grupos, cinco eventos de som registrados. Os 19 arquivos entram como **variantes** dentro
do `sounds.json`; o motor do Minecraft sorteia qual toca. O código Java só decide o grupo.

| Grupo | Arquivos | Volume | Alcance |
|---|---|---|---|
| `bell` | `bell_sound`, `bell_sound2`..`bell_sound8` (8) | 1.0 | ~16 blocos |
| `sigh` | `big_sigh`, `sigh`, `sigh2`, `soft_sigh`, `soft_sigh2` (5) | 0.5 | ~8 blocos |
| `breathing` | `breathing_sound1`, `soft_breathing` (2) | 0.5 | ~8 blocos |
| `whistling` | `whistling`, `whistling2`, `whistling3` (3) | 0.8 | ~13 blocos |
| `humming` | `humming` (1) | 0.8 | ~13 blocos |

Volume e alcance são a **mesma decisão** no Minecraft: o alcance de um som posicional é derivado
do volume, com 1.0 valendo ~16 blocos. Suspiro e respiração são íntimos de propósito — ouvir o
Jester respirar de 16 blocos é filme de terror, não companheiro.

Categoria: **`NEUTRAL`** (slider "Criaturas amigáveis"). Não `AMBIENT`, porque quem baixa
ambiente para se livrar de ruído de caverna calaria o Jester junto, sem querer.

Pitch fixo em 1.0. Variação aleatória de pitch para disfarçar repetição é uma não-decisão
consciente: se os 8 sinos cansarem, isso vira a primeira coisa a tentar.

## Mono é obrigatório

Todos os 19 arquivos estão em **estéreo**. O Minecraft só aplica áudio posicional (distância e
direção) em arquivos **mono** — um `.ogg` estéreo toca em 2D, volume cheio, igual no mundo
inteiro. Sem a conversão, nada nesta especificação funciona.

## Cadência

| O quê | Valor |
|---|---|
| Intervalo entre moedas | 20s |
| Chance por moeda | 15% |
| Cooldown `bell` | 45s |
| Cooldown `sigh` | 2 min |
| Cooldown `breathing` | 2 min |
| Cooldown `whistling` | 4 min |
| Cooldown `humming` | 4 min |

Resultado esperado: ~1 som a cada 2 minutos, sinos dominando o bolo, assobio aparecendo poucas
vezes por sessão. Números conservadores de propósito — som repetitivo cansa muito mais rápido
que texto repetitivo.

Nada disso persiste no restart.

## Seleção por humor

Mesma regra do `falas-locais`: **desvio de +35 sobre a baseline do próprio eixo**, nunca valor
absoluto (afeto/confiança/felicidade repousam em 50, o resto em 0). O eixo mais destacado manda;
empate, sorteio entre eles; nenhum destacado, cai no neutro.

| Eixo destacado | Grupo |
|---|---|
| `tristeza`, `tedio`, `frustracao`, `ressentimento` | `sigh` |
| `irritacao`, `raiva` | `sigh` |
| `medo`, `ansiedade` | `breathing` |
| `felicidade`, `afeto` | `whistling` ou `humming` (sorteio) |
| `confianca`, `curiosidade`, `relacao` | *nenhum* — cai no neutro |
| nada destacado | neutro: `bell` ou `breathing` (sorteio) |

Duas escolhas que precisam de justificativa, porque a leitura óbvia é outra:

**Irritação e raiva vão para `sigh`, não para `breathing`.** Respiração ofegante seria a leitura
natural de raiva, mas dos dois arquivos de respiração um é `soft_breathing` — som calmo. Mapear
raiva para respiração daria um Jester furioso respirando suavemente. O bufar do `big_sigh`
transmite melhor com o material que existe.

**Confiança, curiosidade e relação não ganham grupo.** Não há som gravado que diga "confiante"
ou "curioso". Forçar um mapeamento aí só faria o Jester assobiar por motivos que o jogador nunca
conseguiria ligar ao que aconteceu.

## Independência dos sistemas de fala

Os sons **não olham nem armam** o piso de silêncio do `falas-locais`. São canais sensoriais
diferentes: fala é texto na tela, som é áudio, e não competem por atenção como duas falas de
texto competem. Um suspiro logo depois de uma frase é expressivo de graça.

Consequência prática, e é o motivo real da decisão: o sistema de som funciona **hoje**, sem
depender do `falas-locais` existir, e continua correto depois que ele existir.

## Quem ouve

Som tocado pelo servidor via `level.playSound`, então **todos os jogadores no alcance ouvem**,
não só o dono. Um Jester que só faz barulho para o dono soaria como alucinação, não como bicho.

A moeda só é jogada com alguém por perto para ouvir — reusar a checagem de proximidade que o
`CompanionEventLog` já usa. Som ocioso sem plateia é só um cooldown queimado à toa.
