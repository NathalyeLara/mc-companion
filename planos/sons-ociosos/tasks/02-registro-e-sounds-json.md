# Task 2 — Registro dos 5 eventos, `sounds.json` e legendas

Fase 1 — Fundação. Depende da Task 0. Contexto em `../especificacao.md`.

Faz os 19 arquivos existirem para o jogo. Nada toca sozinho ainda.

## `ModSounds.java`

Cinco eventos, substituindo o comentário de exemplo que está lá hoje:

`bell`, `sigh`, `breathing`, `whistling`, `humming`

Todos com `SoundEvent.createVariableRangeEvent` — é o que faz o alcance ser derivado do volume
passado no `playSound`, que é como a Task 4 controla distância por grupo. Com
`createFixedRangeEvent` o volume por grupo mudaria a intensidade mas não o alcance, e metade da
especificação morreria em silêncio.

O `SOUND_EVENTS` já é registrado no construtor do mod? Conferir; se não for, registrar.

## `sounds.json`

Novo arquivo em `src/main/resources/assets/companion/sounds.json`. Cinco entradas, cada uma
listando suas variantes — o motor do Minecraft sorteia qual toca, o Java só escolhe o grupo.

- `bell`: as 8 variantes `bell_sound`..`bell_sound8`
- `sigh`: `big_sigh`, `sigh`, `sigh2`, `soft_sigh`, `soft_sigh2`
- `breathing`: `breathing_sound1`, `soft_breathing`
- `whistling`: `whistling`, `whistling2`, `whistling3`
- `humming`: `humming`

Cada entrada com seu `subtitle` apontando para a chave de legenda.

**Não** colocar volume nas variantes. O volume vive na config, por grupo, aplicado no
`playSound`. O campo de volume da variante fica reservado para o caso de um arquivo específico
sair desbalanceado em relação aos irmãos do mesmo grupo — se `big_sigh` estiver gritando ao lado
de `soft_sigh`, é ali que se conserta, não na config.

## Legendas

Nos dois arquivos de idioma:

| Chave | `en_us` | `pt_br` |
|---|---|---|
| `subtitles.companion.bell` | Jester's bells jingle | Sinos do Jester tilintam |
| `subtitles.companion.sigh` | Jester sighs | Jester suspira |
| `subtitles.companion.breathing` | Jester breathes | Jester respira |
| `subtitles.companion.whistling` | Jester whistles | Jester assobia |
| `subtitles.companion.humming` | Jester hums | Jester cantarola |

Traduzir para pt_br **não** quebra a regra "o Jester fala inglês em tudo" do `falas-locais`:
legenda não é fala dele, é texto de interface.

**Como testar:** só com a Task 3. Sozinha, esta task não tem como ser verificada em jogo além de
o mod continuar iniciando sem erro de registro — o que já vale rodar.
