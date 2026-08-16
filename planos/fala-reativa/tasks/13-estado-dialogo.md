# Task 13 — Estado do diálogo e expiração

Fase 2 — Diálogo. Depende da Task 12. Contexto completo em `../especificacao.md`.

Guardar o diálogo aberto e definir o que acontece quando o jogador ignora, ou quando o mundo continua acontecendo enquanto ele decide.

## O estado

**Um diálogo aberto por companion.** Guarda:

- A fala que o Jester acabou de dizer (vira contexto da 2ª call).
- O evento que originou o diálogo.
- O mapa `índice exibido → tom → texto da opção`.
- O tick de abertura.

Não é persistido: um diálogo pendurado atravessando um restart responderia a um momento que já passou.

## Expiração

Passados `dialogueTimeoutSeconds` (default 60), o diálogo morre **em silêncio** — sem mensagem de "acabou o tempo", que só chamaria atenção para uma mecânica que o desenho prefere invisível.

Clicar numa opção de um diálogo já expirado responde algo curto e no tom do mod ("esse momento já passou"), não um erro de comando.

As opções continuam visíveis no histórico do chat depois de expirar — não há como apagá-las. É aceito.

## Gatilho novo com diálogo aberto

**Descartado, sem consumir ficha da cota nem armar cooldown.** É o mesmo tratamento do gate de call em voo da Task 3, e provavelmente o mesmo código.

Duas alternativas foram consideradas e descartadas:

- **Substituir o diálogo aberto** pelo evento novo: o jogador veria as opções sumirem debaixo do dedo.
- **Enfileirar** para comentar depois: o comentário chegaria fora de contexto, e o gargalo não é o custo de API, é a atenção do jogador.

## Pronto quando

- Ignorar as opções por 60s: elas param de funcionar, sem mensagem.
- Clicar depois de expirado: mensagem curta, sem erro de comando.
- Entrar num bioma inédito com diálogo aberto: nada acontece, e a ficha da cota não é consumida (verificável pelo gatilho seguinte).
- Responder ao diálogo libera o companion para o próximo gatilho.
- Compila.
