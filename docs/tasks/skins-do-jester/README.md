# Skins do Jester

Um jogador comentou no CurseForge que jogou o mod com amigos e adorou — e que seria legal
poder trocar a skin ou a cor do Jester mantendo a estética de circo. Hoje existe uma única
textura, `textures/entity/companion.png`, e o `CompanionModel` devolve sempre ela.

Esta pasta dá ao dono do Jester uma tela de personalização: escolher entre skins prontas e,
na segunda task, enviar um PNG próprio que os outros jogadores do servidor também veem.

## Ordem

| # | Task | Depende de |
|---|------|-----------|
| 01 | [Skins prontas e a tela](01-skins-prontas-e-tela.md) | — |
| 02 | [Upload de skin](02-upload-de-skin.md) | 01 |

A 01 traz a representação da skin na entidade, o modelo slim, o botão e a tela inteira. A
02 só acrescenta uma segunda origem de skin (enviada pelo jogador) e o cartão "+ Enviar" —
ela encaixa na estrutura da 01 sem refazê-la.

## Decisões já fechadas

- **Skin é só textura.** Mesmo `.geo.json`, mesmas animações. Geometria diferente
  (chapéus, golas) fica fora — risco de T-pose e trabalho de arte por skin.
- **O modelo já é o layout de skin de jogador.** O `companion.geo.json` é 64×64 com cabeça
  em 0,0, camadas de chapéu/jaqueta e braços de 4 px (formato "Steve"). Qualquer skin de
  jogador do Minecraft encaixa — preset ou enviada.
- **Dois modelos: clássico e slim.** Skins de braço fino ("Alex", 3 px) no braço de 4 px
  ficam com uma faixa transparente. Um `companion_slim.geo.json` com braços de 3 px e **os
  mesmos nomes de bones** resolve sem tocar nas animações. Cada skin diz se é slim.
- **Todas livres.** Nada de desbloqueio nesta rodada.
- **Só o dono troca.** Quem não é dono vê o botão desativado com tooltip. Sem exceção para
  op — o admin tem a config e a pasta de arquivos.
- **Entrada pelo painel do clique direito.** Botão "Personalizar" no
  `CompanionActionScreen`, que já foi feito para receber um segundo botão e já sabe *qual*
  Jester está em jogo.
- **Preview antes de aplicar.** A tela mostra o Jester em 3D com a skin selecionada; nada
  vai ao servidor até "Aplicar". Sem abas de "em breve".
- **A skin vive no NBT da entidade.** O `JesterRevival` salva e restaura o NBT inteiro,
  então a skin sobrevive à morte sem código extra.

## Fora de escopo (vai para o [backlog](../../backlog.md))

- Tinta por regiões (máscara + `GeoRenderLayer`).
- Skins desbloqueadas por nível de amizade.
- Figurinos desbloqueáveis por item.
- Resistência do Jester — está sendo tratada em outra conversa.
