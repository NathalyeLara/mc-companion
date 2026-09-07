# Task 6 — Tecla e tela

Fase 3. Depende das **Tasks 2 e 4**. Contexto em `../especificacao.md`.

A interface. Nesta task os botões das perguntas **não fazem nada ao serem clicados** — a ligação com
o servidor é a Task 7. O que se testa aqui é o que se vê: a tecla abre, a barra mostra o bond certo,
as 19 perguntas estão na ordem certa e rolam.

## Keybind

A primeira do mod. Registrar em `RegisterKeyMappingsEvent`, na categoria própria do mod
(`key.categories.companion`, com tradução nos dois lang files).

Tecla padrão: sugerir `B`, que está livre no vanilla. Se colidir com algo, qualquer letra livre
serve — o jogador pode remapear.

Ler no `ClientTickEvent`, no fim do tick (`Phase.END`) e só quando não há tela aberta, que é o
padrão do Forge para não disparar dentro de um menu. `ClientForgeEvents` já existe e é o lugar.

**Abre sempre.** Não checar distância, não checar se existe Jester, não mandar nada ao servidor para
abrir. O bond vem do `ClientBond` da Task 2. Este é o motivo pelo qual o bond foi para o jogador em
vez da entidade — não desfazer isso aqui.

## `client/screen/CompanionBondScreen`

Painel centrado, no molde do `CompanionActionScreen`: `Panel.draw` para o fundo, título centrado,
`isPauseScreen()` **false** (é um menu sobre um mob que continua vivo no mundo).

Layout na especificação, em "O que mostra".

### A barra

Trilho + preenchimento proporcional a `bond / 1000`. Abaixo dela, numa linha:

```
Bond 342 / 1000 — Familiar
```

O rótulo do tier vem da chave de tradução do `BondTier` (Task 1). Uma chave nova para a linha
inteira, com os três valores como argumentos, para que o `pt_br` possa reordená-la.

Bond 0 desenha a barra vazia, não some com ela.

### A lista

As 19 perguntas na **ordem do enum**, roláveis. Reaproveitar o `ModelList` de
`client/screen/ModelList.java` se ele já for uma lista rolável genérica; se for específico demais
para modelos de IA, uma `ObjectSelectionList` própria sai mais barato do que generalizá-lo.

Rótulo de cada linha: a chave de tradução da `QnaQuestion`.

### Sem Jester por perto

As perguntas ficam **desabilitadas**, com tooltip dizendo o motivo. A barra continua funcionando
normalmente.

Como o cliente sabe? Procurando uma `CompanionEntity` do dono num raio de **16 blocos** no nível do
cliente — o mesmo raio que o `DialogueChat` e os comandos usam. Não vale a pena um pacote para isso:
é uma dica visual, e o servidor revalida na Task 7 de qualquer jeito.

## Traduções

`key.categories.companion`, `key.companion.bond_screen`, o título da tela, a linha da barra e a
tooltip de "sem Jester por perto" — nos dois lang files.

## Como testar

1. Apertar a tecla no mundo → a tela abre. Apertar de novo / `Esc` → fecha.
2. O jogo **não pausa** em single player enquanto a tela está aberta (o Jester continua andando).
3. `/companion bond set 0` → barra vazia, `Bond 0 / 1000 — Distant`.
4. `set 342` → barra em ~34%, `Familiar`. `set 500` → `Close`. `set 1000` → barra cheia, `Devoted`.
5. Com a tela aberta, `/companion bond set` num outro cliente ou via comando → conferir que reabrir
   mostra o valor novo.
6. As 19 perguntas aparecem, na ordem da especificação, com os rótulos traduzidos. Trocar o idioma
   para pt_br → rótulos em português.
7. A lista rola e nenhuma pergunta fica inacessível ou cortada.
8. Afastar-se mais de 16 blocos do Jester e abrir → perguntas cinzas com tooltip; barra intacta.
9. Num mundo **sem nenhum Jester** → a tela abre normalmente, perguntas desabilitadas.
10. A tecla **não** dispara enquanto o chat, o inventário ou a própria tela estão abertos.
11. A HUD de vida e fome ao encarar o Jester continua igual.
