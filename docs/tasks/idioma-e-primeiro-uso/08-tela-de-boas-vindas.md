# 08 — Tela de boas-vindas

**Depende de:** 01 (settings.json do cliente), 02 (idioma chega ao servidor), 07
(checkbox de idioma — a nova tela reaproveita o layout de idioma e key dela).

## Objetivo

Na primeira vez que o jogo abre com o mod (`welcomeSeen == false` em `settings.json`),
uma tela sobe sozinha por cima do menu principal com: escolha de idioma, campo de key
com Testar, e "Jogar sem IA". O botão Começar só acende com uma decisão de IA válida
tomada. Depois de salvar uma vez, nunca mais aparece sozinha — mas continua acessível
a partir da tela de Config, para quem quiser rever.

## Origem

Não existe hoje nenhum gancho de "menu principal abriu" no mod — é gancho novo. Forge
oferece `net.minecraftforge.client.event.ScreenEvent.Init.Post`, disparado depois que
qualquer `Screen.init()` termina; filtrando por `event.getScreen() instanceof
net.minecraft.client.gui.screens.TitleScreen` (a classe vanilla do menu principal) é
o ponto certo — os widgets do menu já existem, então sobrepor uma nova tela por cima
(`Minecraft.getInstance().setScreen(...)`) não briga com nada sendo construído.

O corpo da tela é, quase inteiro, o que a task 07 já construiu para
`CompanionConfigScreen` (as duas checkboxes de idioma) mais o que a tela de Config já
tem para a key (`keyBox`, `testButton`, `test()`, `showVerdict`,
`KeyCheck.run(...)` — ver [client/screen/CompanionConfigScreen.java](../../../src/main/java/com/aikostar/companion/client/screen/CompanionConfigScreen.java)).
Não há necessidade de reescrever esse pedaço — é o mesmo componente reaproveitado numa
tela nova, com um botão a mais.

## O que fazer

**Gancho**: em `ClientForgeEvents` (ou uma classe nova, `WelcomeScreenHook`, se o arquivo
crescer demais), um `@SubscribeEvent` em `ScreenEvent.Init.Post` que, ao ver a
`TitleScreen`, checa `SettingsFile.load().welcomeSeen()`. Se `false`, chama
`Minecraft.getInstance().setScreen(new CompanionWelcomeScreen(event.getScreen()))` —
o `parent` é a própria `TitleScreen`, para onde o `onClose()`/Começar volta.

**`client/screen/CompanionWelcomeScreen.java`**, um `Screen` novo:

- Bloco de idioma: as duas checkboxes da task 07, aqui sempre ativas (não há mundo
  carregado possível nesta tela).
- Bloco de IA: campo de key (mascarado, igual `CompanionConfigScreen.maskVisible`),
  botão Testar (`KeyCheck.run`, igual `test()`/`showVerdict`), e uma checkbox "Jogar sem
  IA" — marcá-la desabilita o campo de key e o botão Testar (`.active = false`), e
  desmarcá-la reabilita os dois.
- **Botão Começar**: `.active` só é `true` quando (a) "Jogar sem IA" está marcado, ou
  (b) o último teste da key voltou `VALID`. Um teste que volta `OFFLINE` (não
  `REJECTED`) também libera o Começar — critério explícito, é a escapatória para quem
  está sem internet nesse momento não ficar preso na tela; um `REJECTED` continua
  bloqueando.
- **Começar**: grava `SettingsFile.save(new CompanionSettings(language, aiEnabled,
  true))` (o `true` final é `welcomeSeen`), grava `CredentialsFile.save(...)` se havia
  key digitada, e chama `this.minecraft.setScreen(this.parent)` — volta para a
  `TitleScreen` original, não fecha o jogo nem recarrega o menu.
- Pré-preenchimento: o construtor lê `CredentialsFile.load()` e `SettingsFile.load()`
  como `CompanionConfigScreen` já faz, e usa `SpeechLanguage.byCode(Minecraft
  .getInstance().getLanguageManager().getSelected().getCode())` (ou o equivalente que
  já resolve o idioma do cliente) para pré-marcar English/Português mesmo em quem nunca
  abriu a tela — em vez de sempre cair em English por padrão.
- Botão secundário "Agora não" (opcional, mas recomendado): fecha a tela sem marcar
  `welcomeSeen`, então ela volta a aparecer na próxima abertura do jogo — cobre quem
  não quer decidir nesse instante sem forçar a mão.

**Reabertura pela tela de Config**: um botão pequeno em `CompanionConfigScreen` ("Rever
tutorial" ou ícone equivalente) que chama `new CompanionWelcomeScreen(this)` — a mesma
tela, sem tocar no flag `welcomeSeen` de novo (ela já é `true`; reabrir manualmente não
deve resetar nada).

## Critério de aceite (QA)

1. O mod compila.
2. Apagar `.minecraft/companion/settings.json` (ou usar uma pasta `.minecraft` nova) e
   abrir o jogo: a tela de boas-vindas sobe sozinha sobre o menu principal.
3. Sem digitar nada e sem marcar "Jogar sem IA": Começar está apagado.
4. Marcar "Jogar sem IA": Começar acende sem precisar de key nenhuma.
5. Colar uma key inválida e testar: Começar continua apagado até um teste válido ou até
   marcar "Jogar sem IA".
6. Colar uma key válida, testar (`✓ válida`), clicar Começar: volta para o menu
   principal, e reabrir o jogo não mostra a tela de novo.
7. Simular "sem internet" (ex.: desligar a rede) e testar uma key: o veredito volta
   offline, e Começar acende mesmo assim.
8. Com `credentials.json` e `settings.json` já existentes de uma sessão anterior sem
   `welcomeSeen`, abrir o jogo: a tela aparece com a key mascarada já preenchida e o
   idioma pré-marcado pelo idioma do Minecraft.
9. Na tela de Config (task 07), o botão de reabrir o tutorial funciona, e fechá-la sem
   mudar nada não altera o `settings.json` gravado.
