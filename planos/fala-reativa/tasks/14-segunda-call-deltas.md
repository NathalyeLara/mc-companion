# Task 14 — Segunda call e deltas de humor

Fase 2 — Diálogo. Depende da Task 13. Contexto completo em `../especificacao.md`.

Fechar o loop: o jogador escolheu, a IA reage à escolha e o humor do Jester muda de acordo.

Esta task absorve a **Task 9 do sistema de humor** (`../sistema-humor/tasks/09-parse-resposta.md`), agora com formato de texto em vez de JSON e disparada pela escolha em vez de por uma mensagem digitada.

## A chamada

Disparada pelo `/companion reply <n>` da Task 12. Leva:

- A personalidade, o humor e o idioma, como na 1ª call.
- **O contexto anterior**: o evento que originou o diálogo e a fala que o Jester disse.
- **A escolha do jogador**: o texto da opção e o tom dela.
- A instrução de reagir à escolha mantendo a personalidade.

Vale todo o resto do ciclo de vida da Task 11: uma call em voo por companion, erro só no log, resposta tardia descartada, flag desligada em todo caminho de saída.

## O formato de resposta

```
FALA:
...

DELTAS:
afeto: +2
confianca: 0
irritacao: -1
raiva: 0
tristeza: 0
felicidade: +3
frustracao: 0
ressentimento: 0
```

Sem novas opções: a 2ª call encerra o diálogo. Uma cadeia infinita de escolhas está fora de escopo.

## Aplicação dos deltas

- **Só os 8 eixos sociais**: `Afeto`, `Confiança`, `Irritação`, `Frustração`, `Ressentimento`, `Felicidade`, `Raiva`, `Tristeza`.
- Os outros 4 (`Medo`, `Ansiedade`, `Tédio`, `Curiosidade`) continuam sendo só por gatilho de jogo — a IA não vê o mundo o suficiente para justificá-los.
- `Relação` **nunca** é escrita pela IA: só por memória.
- Cada delta é clampado por `Config.aiDeltaClamp` (±5, já existente) **antes** de aplicar, independente do que a IA mandar.
- Eixo desconhecido no bloco `DELTAS` é ignorado, não é erro.

**Fallback**: bloco `DELTAS` ausente ou malformado → usa a fala e **não aplica delta nenhum**, sem exceção.

## Trade-off registrado

Deixar a IA decidir os deltas torna o humor não determinístico e impossível de testar de forma exata, e todo parse malformado perde os deltas em silêncio. Foi escolhido conscientemente sobre uma tabela fixa por tom, porque a tabela não consegue julgar que uma resposta "positiva" foi na verdade condescendente.

Se o humor começar a oscilar de forma incoerente na prática, a alternativa está em `../backlog.md`.

## Pronto quando

- Clicar numa opção produz uma fala de reação coerente com a escolha.
- O humor visível em `/companion mood` muda depois da reação, e a mudança bate com os deltas logados.
- Nenhum delta ultrapassa `aiDeltaClamp`.
- `Relação`, `Medo`, `Ansiedade`, `Tédio` e `Curiosidade` não são tocados.
- Resposta sem bloco `DELTAS` ainda produz fala, sem mexer no humor.
- O diálogo é fechado e o companion volta a aceitar gatilhos.
- Compila.
