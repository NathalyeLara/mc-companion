# Task 4 — O corte do COMMON

Fase 4. **Depende das Tasks 1 e 2** (a 3 é opcional). Contexto em `../especificacao.md`.

Tira a key do config compartilhado e deixa a credencial do jogador como única fonte da verdade.
É o **ponto de não-retorno** do plano: depois desta task, uma instalação sem `credentials.json`
fica muda até alguém colar a key na tela.

⚠️ Isso inclui a instância do CurseForge. Depois do deploy, colar a key uma vez em
Mods > Companion > Config.

Deixar por último é de propósito: cortar antes de a tela existir deixaria o mod mudo no meio da
implementação, sem nada testável.

## 1. Remover do `Config`

Saem `openrouterApiKey` e `openrouterModel` — a definição no builder (`Config.java:33-39`), os
campos `public static` e as linhas do `onLoad`.

O `companion-common.toml` do jogador continua com as chaves órfãs; o Forge as ignora. Não vale
código de limpeza.

## 2. Tirar o fallback

A resolução da credencial escrita na Task 1 para de cair no `Config`. Credencial vazia agora é
um caminho de erro, não um caminho alternativo.

## 3. Mensagem de erro nova

`OpenRouterClient:90` hoje diz `"no API key configured — set openrouterApiKey in
config/companion-common.toml"` — um caminho que deixa de existir. Passa a apontar a tela:

> `no API key — set one in Mods > Companion > Config`

Vale traduzir se ela chega ao chat do jogador; se só vai ao log, inglês serve.

## 4. Aviso a cada entrada no mundo

`ClientPlayerNetworkEvent.LoggingIn` (Forge bus, client): sem key no `credentials.json`, uma
linha no chat.

- **Client-side puro** — o cliente já sabe se tem key, sem packet nenhum.
- Todo login sem key, sempre. Some no instante em que o jogador configura: quem está certo nunca
  vê, quem está errado não esquece.
- Uma linha só, não repete durante a sessão.
- Não depende de existir companion no mundo — perguntar isso ao servidor exigiria um packet e a
  resposta seria pouco confiável com o companion num chunk descarregado.

| Chave | en_us | pt_br |
|---|---|---|
| `message.companion.no_api_key` | Companion has no API key — set one in Mods > Companion > Config | Companion sem API key — configure em Mods > Companion > Config |

## Testes de QA

1. **Toml não manda mais**: com a key só no `companion-common.toml` e `credentials.json`
   ausente, o companion fica mudo e o aviso aparece.
2. **Arquivo manda**: com o `credentials.json` preenchido, tudo funciona normal e **nenhum**
   aviso aparece.
3. **Aviso em todo login**: sem key, sai e entra no mundo três vezes — o aviso aparece nas três.
4. **Aviso some**: cola a key na tela, sai e entra — sem aviso.
5. **Uma vez por sessão**: o aviso não repete a cada tentativa de fala nem a cada tick.
6. **Erro certo**: sem key, `/companion say` responde apontando a tela, não o toml.
7. **Config limpo**: um `companion-common.toml` novo (arquivo apagado) não regenera as duas
   chaves, e o mod sobe sem erro.
8. **Deploy real**: instala na instância do CurseForge, cola a key, joga uma sessão inteira.
