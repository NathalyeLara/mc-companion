# 02 — Upload de skin

**Depende de:** 01.

## Por que

As skins prontas são as que a gente escolheu. O jogador quer a dele — e quem comentou joga
em grupo, então uma skin que só o dono enxerga não serve. O PNG precisa sair do PC do dono,
passar pelo servidor e chegar a todo mundo que vê aquele Jester, inclusive quem entrar
depois. Por isso é pela rede, e não por resource pack (que exigiria o mesmo pack em todos os
PCs).

## O que fazer

**Formato aceito.** PNG, **exatamente 64×64**, no máximo **32 KB**. Um 64×64 nem no pior
caso passa de ~17 KB e o limite de payload cliente → servidor no 1.20.1 é 32 KB, então o
arquivo vai **num pacote só** — sem fatiar. Qualquer outro tamanho de imagem desalinha com o
UV e é recusado.

**Detecção de slim.** Automática, nos dois lados: se os pixels de x=54–55, y=20–31 forem todos
transparentes, a skin é slim. (Foi esse o teste usado para classificar os presets da 01.) O
servidor decide; o cliente só usa para o preview antes de enviar.

**Config de servidor.** `ModConfig.Type.SERVER` nova (hoje só existe a `COMMON` do
`Config.java`), com `allowCustomSkins = true`. Ela é por mundo e a Forge a sincroniza com os
clientes no login — a tela lê dali se mostra o cartão "+ Enviar". Com ela desligada, o
servidor também recusa uploads e o `SetSkinPacket` com `custom:`; skins custom já aplicadas
aparecem como o padrão.

**Armazenamento no servidor.** `world/companion_skins/<uuid-do-dono>/<sha1>.png`. Pasta por
dono, de propósito: apagar uma skin é apagar o arquivo, sem contar referências entre
jogadores (inclusive offline). A deduplicação entre jogadores que isso perde é irrelevante
com arquivos desse tamanho.

**A coleção.** Cada dono guarda **até 3** skins enviadas: lista de `{hash, nome, slim}` nos
dados persistentes do jogador sob `PERSISTED_NBT_TAG`, como `Bond` e `JesterBind` fazem — e
sincronizada para o cliente nos mesmos três momentos (login, troca de dimensão, respawn) e a
cada mudança. O **nome** é o nome do arquivo sem `.png`, limpo pelo servidor (só caracteres
imprimíveis, cortado em ~24).

**Fluxo de envio** (cartão "+ Enviar" da tela da 01):

1. Clique → `TinyFileDialogs.tinyfd_openFileDialog` (já vem na LWJGL do jogo) filtrando
   `*.png`. Roda fora da render thread se bloquear a tela.
2. O cliente valida (PNG, 64×64, ≤32 KB). Falhou: mensagem na tela, nada é enviado.
3. `UploadSkinPacket(bytes, nome)` → servidor. O servidor **revalida tudo** (decodifica a
   imagem de verdade, confere tamanho, dono, vaga livre, config), grava o arquivo, adiciona à
   coleção e responde com a coleção atualizada — ou com um código de erro traduzível.
4. A skin sobe **na hora**: vira cartão na coleção e fica selecionada no preview. O
   "Aplicar" continua sendo só "qual skin o Jester veste". Cancelar a tela **não** desfaz o
   upload — a lixeira desfaz.

Um cooldown curto por jogador no servidor (alguns segundos) contra spam de pacotes.

**Coleção cheia.** Com 3 skins, o cartão "+ Enviar" fica desativado com tooltip *"Apague
uma skin para enviar outra"*. Nunca substitui nada sozinho.

**Lixeira.** Cada cartão de skin enviada tem uma. `DeleteSkinPacket(hash)` → o servidor
apaga arquivo e entrada. A lixeira da skin **aplicada** no Jester fica desativada, com
tooltip — o Jester nunca aponta para um arquivo que não existe.

**Aplicar uma skin enviada.** O `SetSkinPacket` da 01 passa a aceitar `custom:<hash>`; o
servidor confere que o hash está na coleção do **remetente** e tira o slim da coleção.

**Distribuição para os outros clientes.**

- O cliente que precisa desenhar `custom:<hash>` e não tem a imagem manda
  `RequestSkinPacket(entityId)`; o servidor responde `SkinDataPacket(hash, bytes)` lendo da
  pasta do dono daquele Jester.
- O cliente valida de novo (é dado vindo da rede), guarda em cache local
  (`<gameDir>/companion_skin_cache/<hash>.png`), registra uma `DynamicTexture` no
  `TextureManager` e o `getTextureResource` passa a devolvê-la.
- **Enquanto não chega, o Jester aparece com a skin padrão.** Um pedido por hash por vez —
  nada de pedir de novo a cada frame.
- Arquivo sumiu no servidor (admin apagou a pasta): o servidor responde "não existe" e a
  entidade volta para `preset:default`.

Tudo que toca `DynamicTexture`, `TextureManager` e `TinyFileDialogs` fica em `client/`.

**Traduções** (en_us e pt_br): cartão "+ Enviar", tooltip de coleção cheia, tooltip da
lixeira bloqueada, e uma mensagem por erro (não é PNG, tamanho errado, arquivo grande demais,
upload desativado no servidor, aguarde para enviar de novo).

## Critério de aceite (QA)

1. O mod compila.
2. A tela mostra o cartão "+ Enviar"; ele abre o seletor de arquivo do sistema.
3. Enviar uma skin clássica 64×64: vira cartão com o nome do arquivo, já selecionada no
   preview. "Aplicar": o Jester veste.
4. Enviar uma skin slim (por exemplo `colorful_clown.png` da pasta de testes): o preview e o
   Jester usam o braço de 3 px, sem faixa transparente.
5. Enviar um PNG 128×128, um 64×32 e um `.jpg` renomeado para `.png`: cada um recusado com a
   mensagem certa, nada enviado.
6. Enviar uma skin e clicar "Cancelar": o Jester não muda, mas a skin está na coleção na
   próxima vez que a tela abrir.
7. Com 3 skins enviadas: "+ Enviar" desativado com tooltip.
8. Lixeira numa skin não aplicada: some da tela e o arquivo some de
   `world/companion_skins/<uuid>/`. A vaga volta.
9. Lixeira da skin aplicada: desativada, com tooltip.
10. Sair e entrar: a coleção e a skin aplicada continuam.
11. O Jester morre e renasce com a skin enviada.
12. Multiplayer: o amigo vê a skin enviada sem instalar nada. Um terceiro que entra depois
    também vê.
13. Multiplayer: o amigo não vê a coleção do dono nem consegue aplicar uma skin dela no
    próprio Jester.
14. `allowCustomSkins = false` no `serverconfig`: o "+ Enviar" some, e um Jester que vestia
    skin enviada aparece com a padrão.
15. Apagar à mão a pasta `world/companion_skins/<uuid>/` com o servidor parado: ao voltar, o
    Jester aparece com a skin padrão, sem crash.
16. Idioma do mod em português: todas as mensagens e tooltips em português.
17. `runServer` sobe sem `NoClassDefFoundError`.
