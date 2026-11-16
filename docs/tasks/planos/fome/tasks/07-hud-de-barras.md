# Task 7 — HUD de barras

Fase 3. Depende da Task 2. Contexto em `../especificacao.md`.

Duas barras — saciedade e vida — visíveis só quando o jogador está perto e com a mira no Jester.

Independente das Fases 2, 4, 5 e 6: dá para fazer antes ou depois delas sem conflito.

## Antes de começar — os PNGs

Estão em `C:\Users\AikoStar\Desktop\imagens`:

| Arquivo | Tamanho | Ação |
|---|---|---|
| `food_HUD.png` | 16×16 | pronto |
| `health_HUD.png` | 446×343 | **redimensionar para 16×16** |

Vão para `assets/companion/textures/gui/`.

## Visibilidade

Client-side, no `RenderGuiOverlayEvent`. A condição é
`Minecraft.getInstance().crosshairPickEntity instanceof CompanionEntity` mais um teste de
distância.

**Não** usar o ray do `StareSpeech`: aquilo é server-side e resolve outro problema (decidir se um
olhar sustentado merece resposta, com três portões e uma moeda). Aqui a pergunta é só "a mira
está nele agora", e o cliente já respondeu isso sozinho para desenhar o próprio crosshair.

Vale um fade curto ao aparecer e sumir — sem ele, virar a câmera de leve faz as barras piscarem.

## Dados

- **Saciedade**: vem do `SynchedEntityData` da Task 2. Nada a fazer aqui além de ler.
- **Vida**: `entity.getHealth()` / `getMaxHealth()`, já sincronizados pela vanilla. Nenhuma
  infraestrutura nova.

É por isso que as duas barras vêm juntas: o trabalho caro é o overlay — detecção, posição, fade,
render — e ele é o mesmo para as duas. Fazer só a de comida agora e voltar depois é pagar o
contexto duas vezes.

## Render

Ícone à esquerda, barra à direita, as duas empilhadas, centralizadas horizontalmente e acima da
hotbar. Cor da barra de saciedade acompanhando o estágio (cheia / com fome / faminto) dá ao
jogador o mesmo vocabulário de três degraus que o resto do sistema usa.

**Como testar:** mirar no Jester de perto e ver as duas barras; desviar a mira e vê-las sumir;
afastar-se e confirmar que somem mesmo com a mira nele; mirar em outro mob e confirmar que não
aparecem. Com `dropPerMinute` alto, ver a barra de saciedade esvaziar em tempo real e mudar de
cor nos limiares. Bater no Jester e ver a barra de vida cair. Em servidor dedicado, confirmar
que a saciedade chega ao cliente e não fica travada em 100.
