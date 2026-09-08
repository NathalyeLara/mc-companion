# 01 — Itens novos e assets

**Depende de:** nada. É pré-requisito de 02, 06 e 07.

## Objetivo

Colocar a Jester Mask e o Small Bell no jogo como itens sem comportamento nenhum:
registrados, com textura, receita e nome. Nada invoca, nada abre tela. Só existem.

## Origem

O jar `items-1.0.0-neoforge-26.1.2.jar` (MCreator/NeoForge, MC 1.21) tem os assets.
**Todo o Java dele é descartado** — não roda em Forge 1.20.1. Aproveitar apenas:

- `assets/companion/textures/item/chatgpt_image_7_de_set._de_2026_21_40_25.png` → renomear para `jester_spawner.png`
- `assets/companion/textures/item/chatgpt_image_7_de_set._de_2026_21_40_16.png` → renomear para `small_bell.png`
- `data/companion/recipe/jester_spawner_rec.json` → portar (formato e caminho mudam, ver abaixo)

**Descartar:** `assets/companion/items/` (formato 1.21, não existe em 1.20.1),
`data/minecraft/tags/item/pickaxes.json` (essa tag não existe em 1.20.1) e
`data/companion/tags/item/rubber_hammer_repair_items.json` (o projeto já tem a sua,
em `tags/items/` no plural; a do jar aponta para `#minecraft:bell`, que também não é
tag de item nessa versão).

## O que fazer

**Classes** em `src/main/java/com/aikostar/companion/item/`, no estilo do `RubberHammerItem`:

- `JesterMaskItem extends Item` — `stacksTo(1)`, `rarity(Rarity.EPIC)`, tooltip da lang.
  Sem comportamento; a invocação entra na task 02.
  O `stacksTo(1)` não é cosmético: um stack caído no chão é **um** `ItemEntity`, e sem
  isso a task 02 consumiria o stack inteiro numa invocação só.
- `SmallBellItem extends Item` — `stacksTo(1)`, tooltip da lang. Sem comportamento; a
  tela entra na task 07.

**Registro** em `registry/ModItems.java`, ids `jester_spawner` e `small_bell` (mantidos
para casar com os assets e a receita que já vieram prontos).

**Creative tab:** adicionar os dois ao `displayItems` de `registry/ModCreativeTabs.java`.

**Modelos** em `assets/companion/models/item/`: `jester_spawner.json` e `small_bell.json`,
`parent: item/generated`, apontando para as texturas renomeadas.

**Receita** em `data/companion/recipes/jester_spawner.json` (plural — em 1.20.1 é
`recipes/`, o jar veio com `recipe/` que é 1.21). O padrão do jar é mantido:

```
aba   a = minecraft:string
bcb   b = minecraft:iron_ingot
dbd   c = minecraft:ender_pearl
      d = minecraft:bone_meal
```

O `result` precisa virar o formato 1.20.1 — `{"item": "companion:jester_spawner", "count": 1}`.
O jar usa `{"id": ...}`, que é sintaxe 1.21 e falha silenciosamente aqui.

**Lang** em `en_us.json` e `pt_br.json`: nome e tooltip dos dois itens.
O `en_us` do jar já tem os textos em inglês, aproveitar.

## Critério de aceite (QA)

1. O mod compila.
2. Os dois itens aparecem na aba criativa do Companion, com a textura certa (não o
   quadriculado roxo/preto de textura faltando).
3. O nome aparece como "Jester Mask" e "Small Bell", não como `item.companion.jester_spawner`.
4. O tooltip de cada um aparece traduzido, em inglês e em português.
5. Na sobrevivência, a receita da máscara funciona na bancada: 4 string em cruz, 4 ferro,
   1 pérola do end, 2 farinha de osso.
6. Jogar a máscara no chão **não faz nada** — ela só cai. (O comportamento é da task 02.)
7. Clicar com o guizo **não faz nada**. (É da task 07.)
