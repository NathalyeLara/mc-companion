# Task 12 — Exibição embaralhada e clicável

Fase 2 — Diálogo. Depende das Tasks 10 e 11. Contexto completo em `../especificacao.md`.

**Só começar depois da Fase 1 estar rodando no jogo e o custo real de API estar medido.**

Mostrar as três opções que o parser já lê desde a Task 10, embaralhadas e clicáveis.

## Exibição

Depois da fala do Jester, três linhas no chat do dono, cada uma um `Component` clicável:

```
<Jester> Você sabe que aquela coisa ali é conhecida por matar pessoas, né?
 [1] Eu consigo lidar com isso.
 [2] Que coisa?
 [3] Vamos embora.
```

A **ordem é embaralhada** a cada diálogo, para o jogador não aprender que "a primeira é sempre a positiva". A ordem no protocolo com a IA é fixa (positiva, neutra, negativa); só a apresentação muda.

## Clique

`ClickEvent.RUN_COMMAND` apontando para `/companion reply <n>`, com `n` sendo o índice **exibido**. O caminho padrão na 1.20.1, sem código de cliente e sem packet novo.

O comando `/companion reply` não aparece na ajuda e não é para ser digitado à mão. Ele precisa mapear o índice exibido de volta para o **tom** da opção — é esse mapa que o estado do diálogo (Task 13) guarda.

Vale um `HoverEvent` com o texto completo, para opções que fiquem longas no chat.

## Cuidados

- O `RUN_COMMAND` executa como o jogador que clicou. Validar que quem clicou é o dono daquele companion, e não outro jogador que viu o comando.
- Índice fora do intervalo, ou diálogo que não existe mais, responde com a mensagem de expirado da Task 13 em vez de erro de comando.
- Se o parser devolveu menos de três opções, exibir as que vieram. Zero opções → só a fala, como na Fase 1.

## Pronto quando

- Um gatilho produz fala mais três linhas clicáveis.
- A ordem varia entre diálogos.
- Clicar registra o tom correto no servidor (verificável por log).
- Outro jogador clicando não faz nada.
- Compila.
