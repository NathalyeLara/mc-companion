# Task 1 — Config

Fase 1 — Fundação. Sem dependências. Contexto em `../especificacao.md`.

## O que fazer

Em `Config.java`, junto das outras opções de fala (perto de `speechCooldownTicks`,
`silenceFloorTicks`), seguindo o mesmo padrão (campo estático + `ForgeConfigSpec` builder +
leitura em `bake()`):

```java
public static int giftExchangeBudget = 2;
public static int giftLockoutSeconds = 180;
```

- `giftExchangeBudget`: quantas trocas completas de presente não-comestível o Jester aceita
  antes de precisar de uma pausa. Inteiro, mínimo razoável 1.
- `giftLockoutSeconds`: quanto tempo dura a pausa depois de esgotar o orçamento, em segundos —
  igual ao padrão de `speechCooldownTicks`/`silenceFloorTicks`, que são guardados em segundos no
  toml e convertidos para ticks em `bake()`.

Não precisa de campo `giftLockoutTicks` symmetrical aos outros — decidir na Task 3 se o
`GiftPacing` guarda o relógio em ticks (convertendo `giftLockoutSeconds * 20` uma vez) ou em
segundos comparados contra `System.currentTimeMillis()`/game time. Preferir ticks de game time,
como todo o resto do sistema de fala, para ficar consistente com pausa de jogo e mundo salvo.

## Como testar

Compilar; abrir a tela de config (ou o arquivo toml gerado) e confirmar que as duas opções novas
aparecem com os valores default 2 e 180, e que mudar o valor no toml + `/reload` (ou restart)
reflete no campo estático.
