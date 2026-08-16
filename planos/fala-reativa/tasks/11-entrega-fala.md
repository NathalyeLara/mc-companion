# Task 11 — Entrega da fala e `/companion debug say`

Fase 1 — Prompt e entrega. Depende da Task 10. Contexto completo em `../especificacao.md`.

Fechar o ciclo da Fase 1: o evento que passou por todos os gates dispara a chamada, e a fala chega no chat do dono.

## Disparo

Quando `CompanionEventLog.offer` devolve `true`, montar o prompt (Tasks 8 e 9) e chamar o `OpenRouterClient` de forma assíncrona, como o código atual já faz.

## Entrega

`sendSystemMessage` no `ServerPlayer` dono: `<Jester> …`. Só o dono vê. Volta para a thread do servidor com `server.execute(...)`, como `CompanionCommand.say` já faz hoje.

## Falhas e ciclo de vida

Este é o ponto onde o sistema automático se diferencia do comando manual, e onde ele quebra se for tratado igual:

- **Sem API key ou erro da API** → só `LOGGER`, **nunca** mensagem no chat. As mensagens de erro que `OpenRouterClient` devolve hoje (`(couldn't reach OpenRouter)`, `(no API key configured …)`) servem para um comando digitado; num gatilho automático viram spam. O caminho automático precisa distinguir erro de fala e engolir o erro.
- **Resposta que chega tarde demais** — companion morto, descarregado, ou dono desconectado — é descartada em silêncio.
- **O flag de call em voo** desliga em **todo** caminho de saída: sucesso, erro da API, exceção de rede, resposta descartada. Se ficar ligado, o companion emudece para sempre.

## `/companion debug say`

`/companion say` sai da experiência do jogador. No lugar, uma versão OP-only sob `debug`, que monta o prompt do mesmo jeito (com um evento sintético) e imprime a resposta.

É a única forma de exercitar a rota da API sem sair procurando bioma inédito, e de testar chave e modelo depois de mexer no config. Diferente do caminho automático, **este** deve mostrar os erros no chat — é para isso que ele existe.

Vale imprimir também, em nível debug, o prompt montado e a resposta crua antes do parse.

## Pronto quando

- Dar um item ao companion faz uma fala aparecer no chat em poucos segundos.
- Entrar num bioma inédito e esperar 5s faz o mesmo, ~2 vezes a cada 5.
- Com a API key vazia, nenhum gatilho produz mensagem no chat, e o console registra o motivo.
- Derrubar a rede no meio de uma chamada não impede a próxima fala.
- `/companion debug say <texto>` responde e mostra erros.
- Compila.
