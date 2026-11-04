# 01 — Skins prontas e a tela

**Depende de:** —.

## Por que

O pedido foi estético: o mesmo Jester, com outra cara, dentro da estética de circo. Esta
task entrega isso com skins que vêm no jar e uma tela para escolher entre elas — e monta a
estrutura (como a skin é guardada, sincronizada e desenhada) que a task 02 vai reaproveitar
para skins enviadas pelo jogador.

## O que fazer

**Representação na entidade.** Dois `EntityDataAccessor` novos no `CompanionEntity`, ao lado
dos existentes (`DATA_SITTING` etc.):

- `DATA_SKIN` (`String`) — o id da skin. Nesta task, só presets: `"preset:<nome>"`, com
  `"preset:default"` como padrão. A 02 vai acrescentar `"custom:<hash>"`; o formato com
  prefixo é para ela não precisar mudar nada aqui.
- `DATA_SKIN_SLIM` (`Boolean`) — qual modelo usar.

Os dois são gravados em `addAdditionalSaveData` / lidos em `readAdditionalSaveData`. Um id
de preset que não existe mais (skin removida numa versão nova) cai para o padrão na leitura,
sem crash.

**Registro dos presets.** Uma classe `com.aikostar.companion.skin.JesterSkins` (comum aos
dois lados — só ids e flags, nada de `client.*`) com a lista ordenada: id, `ResourceLocation`
da textura, se é slim, chave de tradução do nome. Adicionar uma skin = um PNG + uma linha.

Presets desta rodada:

| id | arquivo | slim |
|---|---|---|
| `default` | `companion.png` (o atual) | não |
| `black_and_blue_jester` | `skins/black_and_blue_jester.png` | não |
| `black_and_red_cross_clown` | `skins/black_and_red_cross_clown.png` | não |
| `horn_jester` | `skins/horn_jester.png` | não |
| `colorful_clown` | `skins/colorful_clown.png` | **sim** |
| `visible_face_jester` | `skins/visible_face_jester.png` | **sim** |

Os cinco PNGs novos estão em `C:\Users\AikoStar\Desktop\preset skins jester` e vão para
`assets/companion/textures/entity/skins/`. Todos são 64×64 no layout de skin de jogador; a
coluna de slim foi conferida pela transparência em x=54–55, y=20–31.

> ⚠️ **Skins de teste.** Essas cinco vieram de sites públicos, sem licença verificada.
> Servem para testar localmente e **não podem ir para um release** — antes de publicar,
> trocar por skins próprias ou autorizadas (item no backlog). Deixe um comentário
> `// TEST ONLY — replace before release` na lista de presets.

**Modelo slim.** `geo/companion_slim.geo.json`: cópia do `companion.geo.json` com os dois
braços (cubo base e camada 0.25) de largura 3 em vez de 4, ajustando a origem para o braço
continuar colado ao ombro. Os UVs ficam onde estão — o layout slim usa as mesmas origens de
UV, só com 3 px de largura. **Nenhum nome de bone muda**, senão a animação perde o bone e o
Jester fica em T-pose.

**Model.** `CompanionModel.getModelResource` devolve o slim ou o clássico pelo
`DATA_SKIN_SLIM`; `getTextureResource` resolve o `DATA_SKIN` pelo `JesterSkins`. A animação
continua a mesma para os dois.

**Botão no painel.** `CompanionActionScreen.init` ganha "Personalizar" abaixo de "Presente"
(`buttons = 2`). Ativo só se o jogador local for o dono do Jester; senão desativado com
tooltip `gui.companion.menu.customize.not_owner`. O clique abre a tela nova.

**A tela.** `client/screen/CompanionSkinScreen`, não pausa (como o `CompanionActionScreen`),
desenhada com o mesmo `Panel` das outras telas:

```
┌──────────────────────────────────────────────┐
│               Personalizar Jester            │
│  ┌────────────┐   ┌──────┐┌──────┐┌──────┐   │
│  │            │   │Padrão││ ...  ││ ...  │   │
│  │  Jester 3D │   └──────┘└──────┘└──────┘   │
│  │  (preview) │   ┌──────┐┌──────┐┌──────┐   │
│  │            │   │ ...  ││ ...  ││ ...  │   │
│  └────────────┘   └──────┘└──────┘└──────┘   │
│          [ Cancelar ]   [ Aplicar ]          │
└──────────────────────────────────────────────┘
```

- **Preview:** o Jester renderizado em 3D acompanhando o mouse
  (`InventoryScreen.renderEntityInInventoryFollowsMouse` ou equivalente), mostrando a skin
  **selecionada**, não a aplicada. O jeito mais limpo é o preview consultar um override da
  tela em vez de mexer no `DATA_SKIN` do cliente — mexer no data local vazaria para o mundo
  se a tela fechar de um jeito inesperado.
- **Cartões:** um por preset, com o nome traduzido; o selecionado tem destaque, o aplicado
  tem uma marca discreta. Se houver mais cartões do que cabem, rolagem — a 02 acrescenta até
  4 cartões.
- **Aplicar:** manda `SetSkinPacket(entityId, skinId)` ao servidor e fecha. **Cancelar** /
  Esc fecha sem mandar nada.

**Pacote.** `network/SetSkinPacket`, cliente → servidor, registrado no `ModNetwork` como os
outros. O servidor confere tudo de novo — nunca confia no cliente: a entidade existe, é um
`CompanionEntity`, o remetente é o dono e está a uma distância razoável, o id existe no
`JesterSkins`. Aí grava `DATA_SKIN` e `DATA_SKIN_SLIM` (o slim sai do registro, não do
pacote). Qualquer falha: ignora em silêncio.

**Traduções** (en_us e pt_br, sincronizados): botão, tooltip de não-dono, título da tela,
Aplicar/Cancelar, nome de cada preset.

## Critério de aceite (QA)

1. O mod compila.
2. Clique direito no próprio Jester: o painel tem "Presente" e "Personalizar".
3. "Personalizar" abre a tela com o Jester em 3D e seis cartões; o "Padrão" vem marcado
   como aplicado.
4. Clicar num cartão troca a skin **só no preview**; o Jester no mundo, atrás da tela,
   continua igual.
5. "Cancelar" e Esc fecham sem mudar o Jester.
6. "Aplicar": o Jester no mundo troca de skin na hora.
7. `colorful_clown` e `visible_face_jester`: os braços aparecem inteiros, sem faixa
   transparente nem textura deslocada. As skins clássicas continuam com braço de 4 px.
8. Com uma skin slim aplicada, todas as animações tocam normalmente: andar, sentar, golpe,
   golpe pesado, performance, hitkill. Nenhuma T-pose.
9. Sair e entrar no mundo: a skin continua.
10. O Jester morre e renasce: volta com a mesma skin.
11. Multiplayer: o amigo vê a skin nova sem fazer nada, e ela aparece certa para quem entra
    no servidor depois da troca.
12. Multiplayer: clique direito no Jester de outro jogador — "Personalizar" desativado, com
    tooltip.
13. Idioma do mod em português: botão, título, nomes das skins e tooltip em português.
14. `runServer` sobe sem `NoClassDefFoundError` (o `JesterSkins` e o pacote são comuns; a
    tela é só cliente).
