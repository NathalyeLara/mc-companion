# 05 — Botão no Editar Mundo

**Depende de:** 01, 04.

## Por que

Trocar a personalidade de um Jester que já existe tem que acontecer fora do mundo. Em singleplayer,
o lugar natural é a tela "Editar Mundo" do vanilla, aberta na seleção de mundos, que já mexe nos
arquivos de um mundo fechado (backup, otimizar). Servidor usa o comando de op da 01.

## O que fazer

**O botão.** Em `ScreenEvent.Init.Post` (forge bus, só cliente), quando a tela for a
`EditWorldScreen`, acrescente o botão "Personalidade do Jester" junto dos botões existentes.
Confira nas fontes descompiladas do 1.20.1:

- como chegar ao `LevelStorageSource.LevelStorageAccess` da tela. Provavelmente um campo privado,
  e aí um access transformer resolve (o ModDevGradle Legacy suporta);
- o layout atual dos botões, para o novo não ficar por cima de nenhum.

**De quem é o Jester.** Só o do jogador local: o UUID da conta logada
(`Minecraft.getInstance().getUser()`, confira o método que devolve o UUID no 1.20.1). Os Jesters de
outros jogadores (LAN) não aparecem; para eles existe o comando.

**Ler e gravar com o mundo fechado.** O `PersonalityStore` é o arquivo
`<mundo>/data/companion_personality.dat`. O botão:

1. Lê o arquivo (NBT comprimido, o mesmo formato que o `SavedData` grava) pelo caminho do
   `LevelStorageAccess`.
2. **Sem registro para o UUID local, botão desabilitado,** com a dica "Invoque o Jester neste mundo
   primeiro". Não há o que editar, e o carimbo da 02 cuida do nascimento.
3. Com registro, abre a `PersonalityScreen` (04) com a personalidade atual selecionada e o título
   "Personalidade do seu Jester".
4. Ao confirmar, grava o arquivo com o novo id. Grave num arquivo temporário e renomeie, para não
   corromper o `.dat` se algo falhar no meio. Se falhar, mostre um toast de erro e deixe o arquivo
   como estava.

Leitura e gravação acontecem com o mundo fechado. A própria `EditWorldScreen` já garante isso
(o `LevelStorageAccess` dela segura o lock do mundo).

Lembre que a lista de personalidades da tela é a do jar (task 03). Um mundo com datapack próprio
pode ter mais ou menos falas, mas o Editar Mundo não tem como saber disso.

**Traduções** (en_us e pt_br): botão, dica de desabilitado e mensagem de erro.

## Critério de aceite (QA)

1. O mod compila.
2. Seleção de mundos → Editar, num mundo onde você invocou o Jester: o botão existe e abre a tela
   com a personalidade atual marcada.
3. Trocar para Rabugento, confirmar, entrar no mundo: o Jester é rabugento (comando sem tipo
   confirma), e humor, memórias, bond e skin continuam iguais.
4. Num mundo sem Jester: botão desabilitado, com dica.
5. Save antigo (de antes das personalidades), com Jester: depois de entrar e sair do mundo uma vez
   com esta versão, o botão fica habilitado e mostra Debochado (registro criado na 01). Um save
   antigo que nunca foi aberto nesta versão ainda mostra o botão desabilitado.
6. Cancelar não grava nada.
7. O botão não aparece em nenhuma outra tela, e o `runServer` continua subindo.
