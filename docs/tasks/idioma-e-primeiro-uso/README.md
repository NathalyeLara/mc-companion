# Idioma do Jester e primeiro uso

O Jester passa a falar em inglês ou português por escolha do jogador — não do cliente
Minecraft, não do mundo — e o mod passa a funcionar de ponta a ponta sem nenhuma API key,
para quem preferir só as falas escritas. Uma tela de boas-vindas no menu principal reúne
as duas decisões antes que qualquer mundo exista, valida a key na hora e garante que
ninguém entra num mundo sem saber que está sem IA.

## Ordem

| # | Task | Depende de |
|---|------|-----------|
| 01 | [settings.json do cliente](01-settings-do-cliente.md) | — |
| 02 | [Idioma chega ao servidor](02-idioma-chega-ao-servidor.md) | 01 |
| 03 | [Carregador bilíngue](03-carregador-bilingue.md) | — |
| 04 | [Falas dos pools em português](04-falas-dos-pools-em-portugues.md) | 03 |
| 05 | [Falas do Q&A em português](05-falas-do-qna-em-portugues.md) | 03 |
| 06 | [Modo sem IA: os três gatilhos mudos](06-modo-sem-ia.md) | 03, 04 |
| 07 | [Checkbox de idioma na tela de Config](07-checkbox-de-idioma.md) | 01, 02 |
| 08 | [Tela de boas-vindas](08-tela-de-boas-vindas.md) | 01, 02, 07 |
| 09 | [Botões do Q&A seguem o idioma do mod](09-qna-segue-o-idioma-do-mod.md) | 01 |
| 10 | [Aviso de "sem key" respeita o modo escolhido](10-aviso-respeita-o-modo.md) | 01, 08 |

01–03 são a base e podem ser feitas em qualquer ordem entre si, mas tudo o resto depende
de pelo menos uma delas. 04 e 05 são o grosso do trabalho (as 811 falas existentes — 429
nos pools de `speech/`, 382 no Q&A — traduzidas) e não têm código algum — só datapack.
06 é o único ponto que precisa de falas **novas**, não traduzidas: os três gatilhos que
hoje só falam via IA, ~72 falas por idioma.

## Decisões já fechadas

- **Idioma é preferência do jogador**, guardada em `.minecraft/companion/settings.json`
  (novo arquivo), não no `credentials.json` (que continua sendo só o segredo: key e
  modelo) e não no `companion-common.toml` do mundo.
- **Códigos usados no disco e nas pastas: `en_us` e `pt_br`** — os mesmos que
  `SpeechLanguage.byCode` já reconhece.
- **Falas em português ficam em subpasta `pt_br/`** dentro de `data/companion/speech/` e
  `data/companion/qna/`, ao lado dos arquivos em inglês. Mesmo schema, mesmo carregador,
  mesmo `/reload`. Um arquivo PT ausente cai sozinho no inglês.
- **Com acento.** Voz teatral neutra brasileira, tratamento "você", sem gíria regional —
  recriação da fala em inglês, não tradução literal.
- **Checkboxes de idioma ficam cinzas com mundo/servidor carregado.** Só mudam no menu
  principal. Nada é gravado no save; a troca no meio do jogo não corrompe nada tecnicamente
  (nenhuma fala é persistida), é travada por design para o Jester nunca mudar de língua no
  meio de uma sessão.
- **"Jogar sem IA" é um interruptor de verdade**, independente de ter ou não uma key
  guardada. Dá para guardar a key e desligar a IA por uma sessão, e religar sem colar a
  key de novo.
- **Modo sem IA cobre os três gatilhos que hoje ficam mudos sem key**: comentário de
  bioma, de estrutura (a vila já tem pool escrito) e de presente não comestível. Precisa
  de 7 pools novos (~144 falas nos dois idiomas, ver task 06) — o resto do mod já é local.
- **Toda a interface do mod segue o idioma escolhido no mod**, não o idioma do cliente
  Minecraft. A regra nasceu dos 19 botões do Q&A — o botão é a fala do próprio jogador
  dentro da mesma conversa, então pergunta e resposta têm que estar na mesma língua — e
  acabou valendo para o mod inteiro: nome de item, tooltip, tela de vínculo, HUD.
  `ModLanguage` sobrepõe o `Language` do cliente com as chaves do nosso próprio
  `assets/companion/lang/<idioma do mod>.json` e passa todo o resto adiante, então nada de
  vanilla nem de outro mod muda de língua. Ver "Fora de escopo" para o que ficou de fora
  de propósito.
- **Tela de boas-vindas no menu principal, na primeira execução.** Aparece também para
  quem já tinha o mod instalado — pré-preenchida com a key do disco (se houver) e o
  idioma pré-marcado pelo idioma do Minecraft — porque ninguém, novo ou antigo, jamais
  escolheu idioma ainda. Grava um flag em `settings.json` e nunca mais sobe sozinha; dá
  para reabri-la pela tela de Config.
- **Começar exige decisão explícita**: só acende com a key testada e válida, ou com
  "jogar sem IA" marcado. Escapatória obrigatória — um teste que volta "sem conexão" (não
  "recusada") libera o Começar do mesmo jeito, senão um jogador offline fica preso na tela
  para sempre.
- **O packet de credenciais passa a ser enviado sempre no login**, mesmo sem key — hoje
  ele só sai quando há key (`ClientForgeEvents.onLoggingIn`), e o idioma precisa chegar ao
  servidor de qualquer forma. Ver task 02.

## Fora de escopo

- Português de Portugal (`pt_pt`). `SpeechLanguage` já distingue os dois códigos; um dia
  dá para somar um terceiro conjunto de falas, mas não faz parte deste trabalho.
- Três textos continuam seguindo o idioma do cliente Minecraft, por serem dele e não
  nossos: as legendas de som, a mensagem de morte, e as duas linhas de chat que o
  **servidor** monta (`message.companion.gift_busy` e `message.companion.not_owner`) — um
  servidor dedicado não tem assets para ler tradução nenhuma, então essas viajam como
  chave e quem resolve é o cliente que recebe.
- Migrar instalações com `speechLanguage` setado à mão no `companion-common.toml`. A opção
  foi **removida** do Config: nada lia o campo desde que o idioma passou para o
  `settings.json`, e o comentário dela no toml ainda prometia que as falas locais eram só
  em inglês. Um toml antigo mantém a linha órfã, que o Forge ignora sozinho.
