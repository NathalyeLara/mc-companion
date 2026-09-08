# Task 6 — Debug e calibração

Fase 4. Depende de tudo anterior estar rodando. Contexto em `../especificacao.md`.

## O que fazer

Em `CompanionCommand.sendLocalSpeech` (ou bloco equivalente do `/companion debug`), seguindo o
padrão já existente (ver `floor`/`idleLine` acima na mesma função): imprimir o estado do
`GiftPacing`.

```java
GiftPacing pacing = companion.getGiftPacing();
String giftLine;
if (pacing.isLocked()) {
    giftLine = String.format("gifts: locked, %.1f/%.0f s left",
            pacing.lockRemaining() / 20.0F, Config.giftLockoutSeconds * 1.0F);
} else {
    giftLine = "gifts: " + pacing.exchangesLeft() + "/" + Config.giftExchangeBudget + " left";
}
source.sendSuccess(() -> Component.literal(giftLine)
        .withStyle(pacing.isLocked() ? ChatFormatting.RED : ChatFormatting.GRAY), false);
```

Colocar perto da linha do `silence floor`, já que é outro portão do mesmo tipo (distância até o
gate reabrir, não um booleano cru) — mesma filosofia descrita no javadoc de `sendLocalSpeech`.

## Calibração em jogo

Sem números fixos a testar — isto é o "ouvido" mencionado na especificação. Usar
`/companion debug` para observar `gifts: N/2 left` e `gifts: locked, Xs left` enquanto joga, e
ajustar `Config.giftExchangeBudget`/`Config.giftLockoutSeconds` no toml se 2 trocas / 3 minutos
se provarem curtos ou longos demais na prática — sem precisar recompilar.

Conferir também, jogando de fato, os dois pontos mais fáceis de sair errado silenciosamente:
- Se o `GiftPacing.tick()` alguma vez fica com `exchangeOpen = true` para sempre (trava o
  orçamento) — sintoma: `gifts: N/2 left` nunca desce depois de um presente respondido.
  Verificar principalmente o caso do diálogo caducado, que depende de `hasOpenDialogue()` cair
  sozinho.
- Se duas trocas rápidas (dentro do cooldown de 90s da IA, furado pela Task 5) de fato aparecem
  como "custaram algo" no `/companion debug` de fala geral (`lastSpeechTime`/cooldown de 90s
  ainda avança normalmente por causa delas, mesmo furando o próprio gate).

## Como testar

1. `/companion debug` mostra `gifts: 2/2 left` num Jester recém-criado.
2. Depois de uma troca completa, `1/2 left`.
3. Depois da segunda, `locked, ~180.0/180 s left`, contando para baixo.
4. Ao zerar, volta para `2/2 left` sozinho, sem comando nenhum.
