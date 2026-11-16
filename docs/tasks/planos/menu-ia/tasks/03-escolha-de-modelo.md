# Task 3 — A escolha de modelo

Fase 3. **Depende da Task 2.** Contexto em `../especificacao.md`.

A metade de baixo da tela: a lista de modelos buscada ao vivo, os filtros que a tornam usável, e
o botão que valida a key. Nada aqui muda o servidor — é tudo cliente.

## 1. `ModelCatalog` — a fonte de dados

Novo `client.config.ModelCatalog`. Sem GUI: só busca, parseia e entrega.

- `GET https://openrouter.ai/api/v1/models` — **endpoint público, sem key**. Usa o mesmo
  `HttpClient` assíncrono do `OpenRouterClient` e o Gson que já é dependência.
- `record ModelInfo(String id, String name, int contextLength, boolean free)`.
- **Gratuito** = `pricing.prompt == 0 && pricing.completion == 0`. Hoje isso dá 21 de 430. Dois
  falsos positivos conhecidos (`google/lyria-3-*`, modelos de áudio que cobram por outra
  unidade) — filtrar também por id terminando em `:free` ou pelo id do roteador
  `openrouter/free` resolve, se aparecerem na lista.
- A resposta tem ~700 KB. Buscar **uma vez ao abrir a tela**, guardar em memória enquanto o jogo
  roda, e nunca no thread de render.
- **Fallback embutido no jar**: uma lista curta dos gratuitos conhecidos, usada quando a busca
  falha ou demora. O modelo atualmente salvo entra na lista mesmo que não esteja no catálogo —
  senão a tela some com a escolha do jogador.

Estados que a tela precisa distinguir: `CARREGANDO`, `PRONTO`, `FALHOU` (usando fallback).

## 2. A lista na tela

`ObjectSelectionList` — a lista rolável de linhas selecionáveis do vanilla, a mesma da seleção
de mundos. **Não existe combo-box dropdown no Minecraft vanilla**; `CycleButton` cicla valor por
clique e é inviável com 21 opções, quanto mais 430.

Cada linha: id do modelo, provedor e contexto. A linha selecionada fica destacada e é a que o
Salvar grava.

**Checkbox "Só gratuitos", ligado por padrão** — abre mostrando os 21 gratuitos, que é o que o
mod já usa por padrão e o que a maioria quer. Desmarcar revela os 430.

**Campo de busca** filtrando por id e nome enquanto digita, aplicado *depois* do checkbox.

Enquanto `CARREGANDO`, a lista mostra uma linha de status em vez de ficar vazia. Em `FALHOU`,
uma linha discreta avisa que é a lista offline — sem popup, sem bloquear nada.

## 3. Botão Testar

Ao lado do campo da key. Dispara `GET https://openrouter.ai/api/v1/key` com a chave **que está
no campo agora** (não a salva), assíncrono.

| Resultado | Mostra |
|---|---|
| 200 | `✓ válida — crédito $X.XX` (ou só `✓ válida` se a resposta não trouxer crédito) |
| 401 | `✗ recusada` |
| rede caiu | `✗ sem conexão` |

Não gasta token, então pode ser apertado à vontade. O botão desabilita enquanto a chamada está
em voo. A resposta **nunca** é logada crua — ela contém dados da conta.

Independente das partes 1 e 2 desta task; se quiser fatiar, dá para entregar sozinho.

## 4. Salvar

Passa a gravar `apiKey` **e** `model` no `credentials.json`, e o packet enviado ao salvar leva os
dois.

## 5. Textos

| Chave | en_us | pt_br |
|---|---|---|
| `gui.companion.config.model` | Model | Modelo |
| `gui.companion.config.free_only` | Free only | Só gratuitos |
| `gui.companion.config.search` | Search… | Buscar… |
| `gui.companion.config.loading` | Loading models… | Carregando modelos… |
| `gui.companion.config.offline` | Offline list — couldn't reach OpenRouter | Lista offline — não deu para acessar a OpenRouter |
| `gui.companion.config.test` | Test | Testar |
| `gui.companion.config.test.valid` | ✓ valid — credit $%s | ✓ válida — crédito $%s |
| `gui.companion.config.test.rejected` | ✗ rejected | ✗ recusada |
| `gui.companion.config.test.offline` | ✗ no connection | ✗ sem conexão |

## Testes de QA

1. **Lista carrega**: abre a tela, a lista popula em segundos com os gratuitos.
2. **Checkbox**: desmarcar "Só gratuitos" faz a lista crescer para centenas de entradas.
3. **Busca**: digitar `nemotron` filtra; apagar restaura; busca + checkbox combinam.
4. **Offline**: desliga a internet, abre a tela — aparece a lista embutida com o aviso, sem
   travar a UI nem soltar exception.
5. **Escolha persiste**: seleciona um modelo, Salva, reabre — ele está selecionado. Confere no
   `credentials.json`.
6. **O modelo vale**: escolhe um modelo visivelmente diferente e conversa com o companion no
   mundo aberto; o comportamento muda sem sair do mundo.
7. **Modelo desconhecido**: põe um id inexistente no arquivo à mão — a tela ainda o mostra
   selecionado em vez de perder a escolha.
8. **Testar com key boa** → `✓`. **Com key errada** → `✗ recusada`. **Sem internet** → `✗ sem
   conexão`. Nenhum dos três trava a tela.
9. **Testar usa o campo**: cola uma key nova sem salvar e aperta Testar — ele valida a nova.
