# Task 2 — A tela e o campo da key

Fase 2. **Depende da Task 1.** Contexto em `../especificacao.md`.

A partir daqui o jogador cola a key sem abrir arquivo nenhum. A tela nasce com um campo só — a
lista de modelos é a Task 3, e até lá o modelo salvo passa intacto.

## 1. Registrar o botão Config

No client setup (`FMLClientSetupEvent` em `ClientModEvents`):

```java
ModLoadingContext.get().registerExtensionPoint(
        ConfigScreenHandler.ConfigScreenFactory.class,
        () -> new ConfigScreenHandler.ConfigScreenFactory(
                (mc, parent) -> new CompanionConfigScreen(parent)));
```

São ~5 linhas e o botão **Config** aparece no menu Mods, funcionando também no menu principal —
antes de existir mundo, que é onde o jogador deveria configurar.

## 2. `CompanionConfigScreen`

Novo `client.screen.CompanionConfigScreen extends Screen`. Guarda o `parent` e volta para ele no
`onClose`.

Layout centrado, seguindo o espaçamento do `CompanionActionScreen` que já existe:

| Widget | Comportamento |
|---|---|
| Título | `Component.translatable("gui.companion.config.title")` |
| Label "API Key" | acima do campo |
| `EditBox` da key | mascarado, ver abaixo |
| `Button` Salvar | grava e fecha |
| `Button` Cancelar | fecha sem gravar |

**O mascaramento**: o campo mostra `sk-or-v1-••••••••••••••••a3f2` — prefixo e os **últimos 4
caracteres** legíveis, o miolo em `•`. Chave curta demais para isso vira tudo `•`.

Jeito mais simples de fazer sem reimplementar o `EditBox`: `setFormatter((text, offset) ->
FormattedCharSequence...)` mascarando na renderização, com o valor real intacto no campo. Assim
copiar/colar, cursor e seleção continuam funcionando de graça.

O campo abre preenchido com a key salva (mascarada). Se o jogador começar a digitar, o conteúdo
antigo é substituído normalmente — sem tratamento especial.

## 3. Salvar

Salvar escreve `apiKey` no `credentials.json`, **preservando o `model` que já estava lá**, e
fecha a tela. Cancelar não toca no arquivo.

Se houver mundo aberto no momento do Salvar, dispara o `CredentialsPacket` da Task 1 na hora —
trocar a key vale imediatamente, sem precisar sair e voltar. É o mesmo packet do login, sem
código novo.

## 4. Textos

Chaves novas em `en_us.json` e `pt_br.json`. Sem string crua no código.

| Chave | en_us | pt_br |
|---|---|---|
| `gui.companion.config.title` | Companion — AI | Companion — IA |
| `gui.companion.config.api_key` | OpenRouter API key | API key da OpenRouter |
| `gui.companion.config.api_key.hint` | Get one at openrouter.ai/settings/keys | Pegue a sua em openrouter.ai/settings/keys |
| `gui.companion.config.save` | Save | Salvar |
| `gui.companion.config.cancel` | Cancel | Cancelar |

(`pt_br.json` do mod não usa acento nas chaves existentes — seguir o padrão do arquivo.)

## Testes de QA

1. **Menu principal**: Mods > Companion > Config abre a tela; Cancelar volta para a lista de mods.
2. **Dentro do jogo**: mesmo caminho, Esc volta ao jogo sem pausar errado.
3. **Colar funciona**: Ctrl+V no campo cola a key; ela aparece mascarada, com os 4 finais certos.
4. **Salvar grava**: fecha, reabre a tela — a key está lá. Confere o `credentials.json` no disco.
5. **Cancelar não grava**: digita lixo, Cancela, reabre — a key antiga continua.
6. **Vale na hora**: com o mundo aberto, troca de uma key inválida para uma válida, salva e fala
   com o companion sem sair do mundo — funciona.
7. **Modelo preservado**: com um `model` custom no arquivo, salvar pela tela não o apaga.
8. **Print seguro**: a tela nunca mostra a key inteira em momento nenhum.
