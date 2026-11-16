# Task 1 — Credencial por jogador

Fase 1 — Fundação. Sem dependências. Contexto em `../especificacao.md`.

Todo o encanamento da key por jogador, **sem nenhuma GUI**. Ao fim desta task nada muda para
quem joga: o mod continua lendo `Config.openrouterApiKey` como fallback e falando igual. O que
existe de novo é um caminho paralelo, testável editando um arquivo à mão.

É a task de maior risco do plano, porque o passo 3 muda a assinatura de tudo que fala.

## 1. `CompanionCredentials` — o arquivo do cliente

Novo pacote `client.config` (ou `credentials`, se preferir fora de `client`).

- `record CompanionCredentials(String apiKey, String model)`, com um `EMPTY` para "nada
  configurado" e um `hasKey()` que checa `null`/branco.
- Grava e lê `.minecraft/companion/credentials.json` via Gson, que já é dependência do
  `OpenRouterClient`. Caminho a partir de `Minecraft.getInstance().gameDirectory`.
- Arquivo ausente, ilegível ou com JSON quebrado → `EMPTY` e um `warn` no log. **Nunca** derruba
  o cliente e **nunca** loga o conteúdo da key.
- Cache em memória: lê uma vez, grava quando a tela salvar.

`model` nasce com o padrão que hoje está no `Config`: `nvidia/nemotron-3-super-120b-a12b:free`.

## 2. `CredentialsPacket` + `CredentialStore`

**Packet** em `network/`, no mesmo formato do `GiveGiftPacket` (encode/decode/handle estáticos),
registrado no `ModNetwork.register()` — id posicional novo, **ao final**, sem reordenar o
existente.

- Carrega `apiKey` e `model` como string.
- O handler grava sempre no UUID de `context.getSender()`. Nunca aceita UUID vindo do corpo do
  packet — um cliente não configura outro jogador.
- Cap de tamanho nas duas strings (ex.: 256 e 128); acima disso, descarta e loga o **UUID**, não
  o conteúdo.

**`CredentialStore`** server-side: `Map<UUID, CompanionCredentials>` volátil (concorrente, porque
o handler roda via `enqueueWork` mas a leitura vem do thread do servidor).

- `put(UUID, credentials)` pelo handler.
- `get(UUID)` devolvendo `EMPTY` quando não há nada.
- `remove(UUID)` no `PlayerEvent.PlayerLoggedOut`.

**Envio no login**: `ClientPlayerNetworkEvent.LoggingIn` (Forge bus, client) manda o packet se
houver key. Sem key, não manda nada — o aviso ao jogador é a Task 4.

## 3. `OpenRouterClient` deixa de ler estático

Hoje `request()` lê `Config.openrouterApiKey` e `Config.openrouterModel` direto. Isso vira
parâmetro.

- `speak`, `react` e `chat` passam a receber a credencial (ou o `UUID` do dono e resolvem pelo
  store — escolha do implementador, desde que a resolução fique num lugar só).
- **Fallback nesta fase**: credencial do jogador vazia → cai em `Config.openrouterApiKey` /
  `Config.openrouterModel`. É o que mantém o mod funcionando até a Task 4 cortar o COMMON.
- Call sites a ajustar: `CompanionSpeech.fire`, `CompanionSpeech` (reação),
  `CompanionCommand:256`. Todos já têm o `ServerPlayer` do dono em mãos, então o UUID está
  disponível sem carregar contexto novo.

## Testes de QA

1. **Nada muda**: com `credentials.json` inexistente e a key no toml, o companion fala como
   antes.
2. **Arquivo vence o toml**: cria o `credentials.json` à mão com uma key válida e um modelo
   diferente; entra no mundo; `/companion say` responde. Confirma no log da OpenRouter (ou por um
   modelo visivelmente diferente) que foi a key nova.
3. **Key inválida no arquivo**: o erro que chega no chat é o da OpenRouter, não um crash.
4. **JSON quebrado**: cliente sobe normal, `warn` no log, cai no fallback do toml.
5. **Logout limpa**: sai e volta ao mundo — continua funcionando (o cliente reenviou sozinho).
6. **Nada de key no log**: `grep` no `latest.log` pelos primeiros caracteres da key não acha nada.
