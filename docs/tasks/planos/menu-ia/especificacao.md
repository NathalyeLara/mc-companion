# Menu de configuração de IA — especificação

Uma tela de mod onde o jogador cola sua própria API key da OpenRouter e escolhe qual modelo o
companion usa. Hoje as duas coisas vivem em `config/companion-common.toml`, o que significa
**uma key para o jogo inteiro** e uma edição de arquivo à mão antes do mod servir para alguma
coisa.

## Princípio

> **Quem paga a conta escolhe o modelo, e o segredo é dele.**

A key é credencial pessoal de terceiro. Ela nasce no disco do jogador, é ele quem a digita, e o
servidor só a segura enquanto ele está conectado. Nada de key de jogador em save, em backup ou
em world download.

E o corolário, que decide metade das perguntas de desenho:

> **O jogador digita a key uma vez na vida.**

Não uma vez por mundo, não uma vez por servidor. O arquivo local é a fonte da verdade e o
cliente reenvia sozinho a cada login. A tela existe para a primeira colagem e para trocar de
modelo — fora isso, ela é invisível.

## Onde a credencial vive

```
.minecraft/companion/credentials.json     ← digitado 1x, permanente, fonte da verdade
        ↓ packet, no login e a cada Salvar
Map<UUID, Credentials> no servidor        ← volátil, some no logout
        ↓
OpenRouterClient usa a credencial do dono do companion
```

**Arquivo próprio, fora do `config/`.** Não é preferência, é segredo — separar deixa isso óbvio
e permite ao jogador compartilhar o resto da config sem vazar a chave.

**Só memória no servidor.** Persistir no save daria acesso à key com o dono offline, mas
`CompanionSpeech.fire` aborta a fala inteira quando o dono não é um `ServerPlayer` online — o
companion nunca fala sem ele. A persistência não destravaria nada e colocaria segredo de
terceiro no arquivo de save. Se um dia o companion agir sozinho, a persistência entra junto com
o recurso que a justifica.

**O modelo acompanha a key.** Quem paga escolhe o que roda. Evita o caso absurdo de o admin
apontar um modelo que a conta do jogador não pode chamar.

## Segurança do packet

O handler grava sempre no UUID do **remetente** — um cliente não configura outro jogador. String
acima do cap é recusada. A key nunca é logada, nem em debug, nem em mensagem de erro.

## A tela

Aberta pelo botão **Config** da lista de mods (`ConfigScreenHandler.ConfigScreenFactory`), que
funciona também no menu principal — o jogador configura antes de o companion existir.

```
┌────────── Companion — IA ──────────────────────────────┐
│  API Key OpenRouter                                    │
│  [ sk-or-v1-••••••••••••••••a3f2 ]          [ Testar ] │
│  ✓ válida — crédito $4.12                              │
│                                                        │
│  Modelo      [x] Só gratuitos    [ buscar…          ]  │
│  ┌──────────────────────────────────────────────────┐  │
│  │ ▸ openrouter/free           roteador     200k  ▲ │  │
│  │ ▸ minimax/minimax-m3:free   MiniMax        1M    │  │
│  │ ▸ nvidia/nemotron-3-ultra…  NVIDIA         1M  ▼ │  │
│  └──────────────────────────────────────────────────┘  │
│                                                        │
│              [ Salvar ]         [ Cancelar ]           │
└────────────────────────────────────────────────────────┘
```

Escopo: **só key e modelo.** As outras ~80 opções do `Config` continuam no toml — elas têm
padrão razoável e quem mexe nelas já abre o arquivo. O que trava o jogador hoje é a key.

**Key mascarada mostrando os últimos 4 caracteres.** Dá para reconhecer qual chave está lá sem
expô-la num print ou numa live.

**Lista buscada ao vivo.** `GET /api/v1/models` é público, sem key. O catálogo da OpenRouter
muda toda semana; uma lista fixa envelheceria em um mês. Se a rede falhar, cai numa lista
embutida no jar. Hoje são 430 modelos, 21 gratuitos — daí o checkbox "Só gratuitos" **ligado por
padrão** mais um campo de busca.

**Botão Testar.** `GET /api/v1/key` responde 200 com nome/crédito ou 401. Não gasta token, e o
jogador descobre a key errada na tela em vez de descobrir 40 minutos depois no meio de uma
caverna.

## O corte do COMMON

`openrouterApiKey` e `openrouterModel` saem do `Config`. Sem fallback de servidor: uma fonte da
verdade só, sem precedência para explicar.

Mas **o corte é a última task, não a primeira.** Cortar antes de a tela existir deixa o mod mudo
no meio da implementação e nada testável. Construindo o caminho novo primeiro, cada fase é
testável no jogo com o mod funcionando.

Sem key, o companion fica mudo — então todo login sem credencial ganha uma linha no chat
apontando a tela. Some no instante em que ele configura: quem está certo nunca vê, quem está
errado não esquece.

## Fora de escopo

- Persistência da key no save do mundo.
- Companion agindo com o dono offline.
- Allowlist de modelos por admin.
- As demais opções do `Config` na GUI — isso é reimplementar o Cloth Config à mão.
