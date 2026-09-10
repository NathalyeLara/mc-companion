# A voz misteriosa

Ninguém nasce sabendo que existe uma máscara. Hoje o `jester_spawner` tem receita
craftável e nada no jogo aponta para ela — o jogador só descobre o Jester se abrir o livro
de receitas por acaso ou ler uma página de wiki. O mod inteiro começa atrás de uma porta
que não tem maçaneta.

Uma voz passa a abrir essa porta. Alguém que já esteve aqui antes fala com o jogador no
chat quando ele entra no mundo, cita os quatro ingredientes sem citar nomes de item, e
volta uma segunda vez — quando o jogador já tem tudo na mão — para dizer onde cada coisa
vai na bancada. Dois atos, uma vez por mundo, e nunca mais.

## Ordem

| # | Task | Depende de |
|---|------|-----------|
| 01 | [O primeiro ato](01-o-primeiro-ato.md) | — |
| 02 | [O segundo ato](02-o-segundo-ato.md) | 01 |

A 01 traz a classe, os flags persistentes, o agendamento e a voz. A 02 é só o gatilho de
inventário e o segundo texto — ela não existe sem a infraestrutura da 01.

## Decisões já fechadas

- **A voz não é o Jester.** Ele nasce sem conhecer o jogador — *"então é este que me
  chamou"*, em `speech/jester_summon.json` — então quem fala antes da invocação é um
  terceiro. Nunca identificado, nunca nomeado, e nada no mod explica quem é.
- **Sem nome e sem prefixo.** Itálico cinza-escuro, só o texto. Nada de `[???]`, que lê
  como placeholder e não como mistério.
- **Tom performativo.** A voz atua, não instrui. A chave é *"so you're new to this world,
  I see..."*: observadora, já esteve aqui, levemente divertida. Até a descrição das
  posições na bancada tem que soar como parte do número.
- **Texto fixo nas chaves de tradução**, não pool sorteado em `data/companion/speech/`. A
  fala acontece uma vez na vida de um mundo, então variante nenhuma seria vista duas vezes
  pelo mesmo jogador — e o texto do segundo ato é instrução de crafting, que precisa ser
  exata, não variada.
- **O idioma sai de graça.** O servidor manda `Component.translatable` e o `ModLanguage`
  do cliente sobrepõe nossas chaves com o idioma escolhido **no mod**. Zero código de
  idioma nestas duas tasks.
- **Uma vez por jogador, por mundo.** Flags no `getPersistentData()` sob
  `PERSISTED_NBT_TAG`, como `JesterBind` e `Bond` — sobrevivem à morte e à volta do End sem
  handler nosso. Mundo novo, história nova.
- **Linhas curtas com pausa entre elas** — 3 no primeiro ato, 2 no segundo, ~3s entre
  cada. Performance é ritmo; o mesmo texto num parágrafo só lê como tooltip.
- **Sem toggle de config.** São no máximo cinco linhas na vida de um mundo. Um toggle no
  `companion-common.toml` é meia hora de trabalho no dia em que um servidor pedir, e não
  quebra nada retroativamente.

## Fora de escopo

- **Componente clicável que abre o livro de receitas.** A receita já aparece lá sozinha; o
  clique só adianta um caminho que o jogador tem de qualquer jeito, e quebra a voz.
- **Grade 3x3 desenhada no chat.** A cruz de ferro em volta do olho é descritível sem
  ambiguidade em uma frase — o desenho seria o momento em que o misterioso vira manual.
- **Terceiro ato depois do crafting.** O tooltip da máscara já pergunta *"o que será que
  acontece se você jogar ela no chão?"*. A voz não precisa repetir.
