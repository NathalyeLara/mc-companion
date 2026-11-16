# 01 — Registro, armazenamento e prompt

**Depende de:** —.

## Por que

É a base de tudo: saber quais personalidades existem, onde fica a de cada Jester e fazer a IA
falar com a personalidade certa. Quando esta task terminar, as 6 personalidades já funcionam na IA,
trocadas pelo comando de op. As tasks seguintes só acrescentam como a escolha chega ali.

## O que fazer

**O registro.** `com.aikostar.companion.personality.Personality`, um enum comum aos dois lados (sem
`client.*`) com `SASSY`, `SWEET`, `SHY`, `GRUMPY`, `HYPER`, `SNOB`. Cada constante tem:

- `id()`: `"sassy"`, `"sweet"`... É o que vai para o `settings.json`, o `SavedData`, o comando e o
  nome das pastas de falas.
- Chaves de tradução do nome, da descrição e da fala de exemplo (`personality.companion.<id>.name`,
  `.description`, `.sample`).
- `byId(String)`: devolve `SASSY` para null, vazio ou um id desconhecido. Nunca dá crash.
- `DEFAULT = SASSY`.

**O texto do prompt.** `com.aikostar.companion.ai.PersonalityPrompt`, que entrega para cada
personalidade:

- o bloco `PERSONALITY`;
- as 6 atitudes (`reading` e `order`, as mesmas do enum `Attitude` de hoje);
- o trecho final da regra "Never invent" (ver abaixo).

Os textos vêm de [prompts.md](prompts.md), depois de você revisar. O `MoodPrompt` passa a receber a
`Personality` em `build`, `buildSpeech` e `buildReaction` e a puxar dali o bloco e as atitudes. O
cálculo de **qual** atitude vale (`attitude(mood)`, com os limites de hostilidade e calor) continua
igual e compartilhado; só o texto muda por personalidade.

Na regra "Never invent", a frase "being annoying about something real lands, being annoying about
something you made up does not" sai das RULES e vira o trecho que o Debochado fornece. As outras usam
"reacting to something real lands, reacting to something you made up does not".

**Garantia do Debochado.** O prompt do `SASSY` precisa sair idêntico ao de hoje, exceto pela linha de
bond abaixo. Antes de mexer, salve o prompt atual gerado por `/companion debug` com um humor fixo.
Depois, gere de novo com o mesmo humor e compare o texto. A única diferença permitida é a linha de
bond.

**Linha de bond (todas as personalidades).** O prompt ganha uma linha depois do bloco de humor,
montada a partir do `Bond.tier(owner)`:

- `MAX`: `"You and your owner are as close as you can be. Light, playful romance is allowed — a
  shy compliment, a little jealousy, admitting you like them more than you should. Never anything
  sexual."`
- Qualquer outro tier: `"Your affection for your owner is that of a companion, never romantic."`

Com o dono offline (falas sem dono por perto), use o tier mais baixo.

**Onde a personalidade é guardada.** `com.aikostar.companion.personality.PersonalityStore extends
SavedData`, no overworld, como o `JesterGraveyard`. Arquivo `data/companion_personality.dat`, mapa
UUID do dono → id.

- `get(ServerLevel, UUID)`: devolve a `Personality`, com `DEFAULT` se não houver registro.
- `set(ServerLevel, UUID, Personality)`: grava e marca o arquivo como alterado (`setDirty`).
- **Saves antigos:** quando um `CompanionEntity` com dono é carregado no servidor e o dono ainda
  não tem registro, grave `sassy` para ele. É o que esse Jester já é, e o registro faz o botão do
  Editar Mundo (05) funcionar com ele. Jester sem dono não gera registro.

**Ligação nas chamadas.** Todo lugar que monta prompt passa a personalidade do dono do Jester:
`CompanionSpeech` (linhas ~97 e ~144), `OpenRouterClient.chat` e os dois `buildSpeech` do
`CompanionCommand`. O mais limpo é um `CompanionEntity.getPersonality()` que lê o `PersonalityStore`
pelo `ownerUUID`.

**Comando.** `/companion personality <jogador> <tipo>`, só para op (como os outros com
`OP_PERMISSION_LEVEL`), com sugestão dos 6 ids no `<tipo>`. Grava no `PersonalityStore` e responde
com uma mensagem traduzida. Também `/companion personality <jogador>` sem tipo, que mostra a atual.

**Traduções** (en_us e pt_br): nome, descrição e fala de exemplo das 6 (textos em
[prompts.md](prompts.md)), mais as mensagens do comando.

## Critério de aceite (QA)

1. O mod compila.
2. Num mundo existente, o Jester continua Debochado e soa igual. `/companion personality <você>`
   mostra `sassy` (o registro foi criado ao carregar).
3. O prompt do Debochado gerado pelo debug é idêntico ao de antes, exceto pela linha de bond.
4. `/companion personality <você> shy`: a próxima fala de IA já soa tímida. Repita com as 6.
5. `/companion personality <você>` mostra a personalidade atual.
6. Sair e entrar no mundo: a personalidade continua.
7. O Jester morre e renasce: volta com a mesma personalidade.
8. `/companion personality <você> xyz` dá erro, e um jogador sem op não consegue usar o comando.
9. Com bond `MAX` e o Carinhoso, um "I love you" no chat pode receber flerte leve. Com bond `LOW`,
   não recebe.
10. `runServer` sobe sem `NoClassDefFoundError`.
