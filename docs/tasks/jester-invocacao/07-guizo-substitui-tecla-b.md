# 07 — Guizo substitui a tecla B

**Depende de:** 01. Faz mais sentido entregar junto com a 06, senão dá para perder o
acesso ao QnA perdendo o guizo.

## O estado atual

- A tecla **B** abre a `CompanionBondScreen` — a barra de bond **e** a lista de perguntas
  do QnA. Registrada em `client/CompanionKeys.java:30`, tratada em
  `client/ClientForgeEvents.java:122`.
- O clique-direito **no Jester** abre outra coisa, o `CompanionActionScreen`
  (`entity/CompanionEntity.java:789`, via `ClientHooks.openActionMenu`). **Esse não muda.**

## O que fazer

**Remover a keybind.** Tirar o `BOND_SCREEN` do `CompanionKeys` e o trecho que o consome
no `ClientForgeEvents`. Tirar também a entrada de lang da keybind nos dois idiomas. Se a
categoria `key.categories.companion` ficar sem nenhuma tecla, ela sai junto — o comentário
da classe diz que a categoria existe "para o dia em que houver uma segunda tecla", e agora
não há nenhuma.

**Abrir pelo guizo.** `SmallBellItem.use(Level, Player, InteractionHand)` → clique-direito
no ar (ou em qualquer coisa) abre a `CompanionBondScreen`.

A tela é client-only, então o caminho é o mesmo que o `CompanionActionScreen` já usa:
`DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...)` chamando um método novo no
`client/ClientHooks.java`. Não referenciar `net.minecraft.client` direto do item, senão o
servidor dedicado carrega classe de cliente e explode.

**O alcance continua como está.** A `CompanionBondScreen` já acinzenta as perguntas se
não houver Jester dentro de 16 blocos (`SEARCH_RANGE`, `screen/CompanionBondScreen.java:27`),
e o `AskQuestionPacket` usa o mesmo raio (`REACH`, `network/AskQuestionPacket.java:32`).
Com o teleporte automático da task 03 o Jester está sempre perto, então isso deixa de ser
um problema na prática — mas não precisa mudar.

## Critério de aceite (QA)

1. O mod compila.
2. Apertar **B** no jogo: não acontece mais nada.
3. A tela de controles do Minecraft não lista mais nenhuma tecla do Companion.
4. Clique-direito com o guizo na mão: abre a tela de bond com a barra e a lista de perguntas.
5. Clicar numa pergunta na tela aberta pelo guizo: o Jester responde normalmente e o bond
   sobe, igual a antes.
6. Usar o guizo com o Jester a mais de 16 blocos: a tela abre, mas as perguntas aparecem
   acinzentadas — o mesmo comportamento de antes.
7. Clique-direito **no Jester**: continua abrindo o menu de ações, sem interferência do guizo.
8. Clique-direito com o guizo apontando para um bloco (baú, mesa de trabalho): decidir e
   testar qual ganha. Recomendado: o bloco ganha, para o guizo na hotbar não atrapalhar
   quem está construindo.
9. Num servidor dedicado, entrar no mundo e usar o guizo: nada de crash de classe de cliente.
