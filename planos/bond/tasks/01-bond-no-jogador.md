# Task 1 — Bond no jogador

Fase 1. Sem dependências. **Base de tudo.** Contexto em `../especificacao.md`.

O número e onde ele vive. Nada ainda o faz subir sozinho; o comando de debug entra junto para que a
task seja testável no jogo em vez de só compilar.

## `bond/BondTier`

Enum com os quatro tiers da especificação:

| Constante | `min` | Chave de tradução |
|---|---|---|
| `LOW` | 0 | `gui.companion.bond.tier.low` |
| `MID` | 150 | `gui.companion.bond.tier.mid` |
| `HIGH` | 450 | `gui.companion.bond.tier.high` |
| `MAX` | 850 | `gui.companion.bond.tier.max` |

Mais um `static BondTier of(int bond)`, que devolve o tier mais alto cujo `min` o valor alcança, e
um `boolean isHighBond()` verdadeiro em `HIGH` e `MAX` — a especificação usa exatamente esse corte
para as falas de bond alto, e ele merece um nome em vez de um `ordinal() >= 2` espalhado.

Documentar no javadoc que a chave de datapack de cada tier (`low`/`mid`/`high`/`max`) é o nome em
minúsculas, e expor isso como método em vez de deixar a Task 5 chamar `name().toLowerCase()` no
lugar certo por acidente.

## `bond/Bond`

O acesso ao número, todo estático, servidor apenas.

```java
public static int get(ServerPlayer player)
public static void set(ServerPlayer player, int bond)   // clampa a 0..MAX
public static void add(ServerPlayer player, int delta)  // nunca abaixo do valor atual
```

`MAX = 1000` como constante pública.

**`add` nunca desce.** Um delta negativo é ignorado, não subtraído. Isso não é defensividade: é a
regra do sistema, e deixar a assinatura aceitar negativos sem honrá-los seria pior do que não
aceitar. Recusar no `add` e documentar por quê é mais barato do que caçar depois quem chamou com
sinal trocado — mas `set` **pode** descer, porque `/companion bond set 0` é a única forma de testar
o tier `LOW` de novo.

## Onde persistir

`player.getPersistentData()`, dentro da subtag `Player.PERSISTED_NBT_TAG`.

O Forge copia essa subtag no `PlayerEvent.Clone`, então o bond sobrevive à morte e à volta do End
sem nenhum handler nosso. Uma capability daria o mesmo resultado com um provider, um registro de
attach, um handler de clone e serialização própria — quatro peças para guardar um `int`.

Guardar sob uma chave própria (`companion:Bond` ou `CompanionBond`) para não colidir com outros
mods na mesma subtag.

**Ausente lê como 0**, que é onde todo jogador começa. Um save de antes deste sistema é indistinguível
de um jogador novo, que é o correto.

## `/companion bond`

Pendurar na estrutura de subcomandos que o `CompanionCommand` já tem, no mesmo nível de permissão
dos outros de debug:

| Subcomando | O que faz |
|---|---|
| `/companion bond` | mostra o valor e o tier atual |
| `/companion bond set <n>` | força o valor, clampado a 0..1000 |
| `/companion bond add <n>` | soma; negativo é recusado com mensagem, não silenciosamente |

Age sobre quem executou. Não precisa do Jester por perto — o bond é do jogador.

## Como testar

1. `/companion bond` num mundo novo → `0`, tier `LOW`.
2. `/companion bond set 500` → `500`, tier `HIGH`. `set 850` → `MAX`. `set 149` → `LOW`.
3. `/companion bond set 2000` → clampa em `1000`. `set -5` → clampa em `0`.
4. `/companion bond add -10` → recusa com mensagem, valor intacto.
5. `set 300`, sair do mundo, entrar de novo → ainda `300`.
6. `set 300`, morrer, respawnar → ainda `300`.
7. `set 300`, ir ao Nether e voltar → ainda `300`.
