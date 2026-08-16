# Fala Reativa — Backlog

Itens deliberadamente adiados durante o `/grill-me`, para implementação separada e futura. Não fazem parte das tasks em `tasks.md`.

## Construções feitas pelo jogador

A spec cobre só **estruturas geradas pelo mundo**, que o `structureManager` sabe responder. Reconhecer "a casa que o jogador construiu" não tem API: exigiria heurística de espaço fechado (teto, luz artificial, blocos colocados por jogador), cara em tick e cheia de falso positivo e falso negativo. Foi avaliada e descartada.

Um meio-termo barato também considerado e adiado: um sinal de "entrou em ambiente fechado" (sem céu acima + luz artificial), que pega caverna e interior sem saber de quem é a casa.

## Gatilhos de fala para os eventos de memória já existentes

`MemoryTriggers` já detecta ATAQUE, PROTECAO, ABANDONO e CONVIVENCIA, e todos continuam mexendo no humor em silêncio. Fazê-los falar é barato — o gate, a cota e o cooldown da Fase 1 já servem — mas ficou fora do escopo pedido:

- **ATAQUE**: o companion reclama na hora que o dono bate nele. Já tem cooldown de 5s.
- **PROTECAO**: agradece por ser defendido.
- **ABANDONO / CONVIVENCIA**: falas cadenciadas por tempo, com os timers já prontos.

## Deltas de humor na primeira call

A call do gatilho não aplica delta nenhum: o humor é movido só pela `GiftTable` e pelas memórias. Deixar a IA mexer no humor já na reação ao evento faria o presente contar duas vezes (tabela + IA). Se um dia a `GiftTable` deixar de aplicar emoções diretamente, isso pode ser revisto.

## Tabela determinística de deltas por tom

Alternativa avaliada para a Fase 2: em vez de a IA devolver deltas, o mod aplicaria uma tabela fixa por tom da opção escolhida (positivo/negativo/neutro), escalada pelo humor atual — igual a `GiftTable` já faz. Seria previsível, testável e imune a parse ruim.

Foi descartada em favor da IA decidir, porque a tabela não consegue julgar que uma resposta "positiva" foi na verdade condescendente. Se o humor começar a oscilar de forma incoerente na prática, esta é a primeira coisa a reconsiderar — possivelmente na variante híbrida (base por tom + ajuste pequeno da IA, com clamp apertado de ±2).

## Fila de gatilhos

Gatilho que chega durante uma call em voo ou um diálogo aberto é simplesmente descartado. Enfileirar (para o companion comentar depois o bioma que ele "perdeu") foi considerado e descartado: o comentário chegaria fora de contexto, e o custo de API não é o gargalo — a atenção do jogador é.

## Retry ao OpenRouter quando o formato vem malformado

Herdado do backlog do sistema de humor e ainda válido: o fallback ignora os deltas e usa o texto cru como fala. Retry automático custa uma chamada extra a cada falha.

## Teto de chamadas por hora

Além do cooldown global, foi considerado um limite de N chamadas por hora de jogo por companion, como teto de gasto real. Adiado por ser mais um contador para manter e persistir — o cooldown de 90s já dá um teto implícito de ~40 falas/hora.
