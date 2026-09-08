# 07 — Checkbox de idioma na tela de Config

**Depende de:** 01 (settings.json do cliente), 02 (idioma chega ao servidor).

## Objetivo

Duas checkboxes — English / Português — na tela `CompanionConfigScreen`, mutuamente
exclusivas, cinzas (desabilitadas) enquanto houver mundo ou servidor carregado. É onde o
jogador muda de ideia depois da tela de boas-vindas (task 08).

## Origem

`CompanionConfigScreen` ([client/screen/CompanionConfigScreen.java](../../../src/main/java/com/aikostar/companion/client/screen/CompanionConfigScreen.java))
já tem o padrão exato a seguir — o `freeOnlyBox` (linhas 143-152) é uma `Checkbox`
anônima que sobrescreve `onPress()` para atualizar um campo e disparar um efeito
colateral. As duas novas checkboxes de idioma seguem o mesmo molde, mas em par: marcar
uma desmarca a outra (não há terceiro estado).

O layout do painel (`PANEL_WIDTH`, `PANEL_HEIGHT` e as constantes `*_Y`) precisa crescer
uma linha para caber a nova fileira de controles — mesma technique de constantes
somando-se em cascata que o arquivo já usa (`BUTTONS_Y = LIST_Y + LIST_HEIGHT +
BUTTON_GAP`, etc.).

**Como saber se há mundo/servidor carregado**, para decidir se as checkboxes ficam
ativas: `Minecraft.getInstance().level != null` cobre os dois casos (mundo local e
conectado a um servidor) — é a mesma pergunta que qualquer tela que só faz sentido no
menu principal já precisa responder.

## O que fazer

**Estado**: a tela já carrega `CompanionCredentials saved = CredentialsFile.load()` no
construtor; soma `CompanionSettings settings = SettingsFile.load()` do mesmo jeito, e um
campo `String language` inicializado a partir dele (mesma razão dos outros campos do
construtor — sobreviver a um resize/fullscreen que refaz `init()`).

**Duas `Checkbox`** lado a lado, abaixo do bloco de modelo, com os textos
`gui.companion.config.language.en` ("English") e `gui.companion.config.language.pt`
("Português"). `onPress()` de cada uma seta `this.language` para o código
correspondente e desmarca a outra explicitamente (`Checkbox` não tem grupo nativo de
rádio — é código manual, como o `freeOnlyBox` já mostra que a tela lida com estado
próprio em vez de depender do widget).

**Estado desabilitado**: antes de `addRenderableWidget`, se
`Minecraft.getInstance().level != null`, marca `.active = false` nas duas (propriedade
que `AbstractWidget`/`Checkbox` já expõe — outras telas do mod usam `.active` da mesma
forma, ex. `testButton.active` em `test()`/`showVerdict`). Uma linha de texto no lugar
do hint (`gui.companion.config.language.locked`, algo como "O idioma só muda no menu
principal") aparece só quando estiverem desabilitadas.

**Save**: `save()` monta `CompanionSettings` com o idioma escolhido (mais `aiEnabled` —
ver como essa tela e a task 08 dividem esse campo; se a 08 ainda não existir quando esta
task for feita, preservar o `aiEnabled` que já estava salvo, nunca sobrescrevê-lo aqui),
grava com `SettingsFile.save(...)`, e o `CredentialsPacket` enviado ao servidor já leva
os campos novos (task 02).

## Critério de aceite (QA)

1. O mod compila.
2. No menu principal, abrir Config: as duas checkboxes aparecem ativas, com a que bate
   com `settings.json` marcada (ou English, se não houver arquivo ainda).
3. Marcar Português, Salvar, reabrir a tela: Português continua marcado.
4. Entrar num mundo e abrir a tela pelo mod list (se acessível durante o jogo) ou por um
   comando de debug: as duas checkboxes aparecem cinzas, com a legenda explicando por
   quê, e clicar nelas não muda nada.
5. Trocar de English para Português no menu principal e entrar num mundo: as falas locais
   (comida, humor) saem em português (task 04 já deve estar pronta para este teste valer).
