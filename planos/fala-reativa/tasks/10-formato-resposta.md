# Task 10 — Formato de resposta e parser

Fase 1 — Prompt e entrega. Depende da Task 8. Contexto completo em `../especificacao.md`.

Instruir a IA a devolver a fala **mais** três respostas possíveis do jogador, com tons definidos, e fazer o parse disso.

## O formato

```
FALA:
...

RESPOSTA_POSITIVA:
...

RESPOSTA_NEUTRA:
...

RESPOSTA_NEGATIVA:
...
```

As opções são **rotuladas pelo tom**, não numeradas. Isso é o que permite a Fase 2 embaralhar a ordem de exibição e ainda saber qual tom o jogador escolheu.

Instruções que precisam ir junto no prompt:

- As três respostas são falas **do jogador**, na primeira pessoa dele, não do Jester.
- Curtas, uma frase.
- Positiva e negativa de verdade, não duas neutras com adjetivos diferentes — o contraste é o que dá sentido à escolha.
- As regras que já existem valem: só fala, sem asteriscos, sem descrição de ação.

## O parser

Um record `SpeechResponse(String fala, Map<Tone, String> options)`, com `Tone` sendo `POSITIVO`/`NEUTRO`/`NEGATIVO`.

O parse precisa ser tolerante: o modelo vai variar espaçamento, vai às vezes pôr a fala na mesma linha do rótulo, e vai ocasionalmente envolver tudo em aspas ou em bloco de código. Casar os rótulos e pegar o que vem entre eles é mais robusto que assumir a formatação exata.

**Fallback**: se `FALA:` não for encontrado, usar o texto cru inteiro como fala, com zero opções, sem exceção. Se a fala for encontrada mas faltar alguma opção, aceitar assim mesmo — a Fase 1 não usa as opções, e a Fase 2 pode decidir por si o que fazer com um conjunto incompleto.

## Na Fase 1

O parser roda e devolve tudo, mas **só a `fala` é usada**. As opções são descartadas.

Isso é deliberado: pagar os tokens agora garante que o formato, o parser e a qualidade das opções já estão validados quando a Fase 2 chegar, em vez de descobrir problemas de formato junto com problemas de UI.

## Pronto quando

- Uma resposta bem formada é parseada nas quatro partes.
- Uma resposta sem os rótulos vira fala crua, sem lançar exceção.
- Rótulos com espaçamento estranho ou fala na mesma linha ainda são parseados.
- Nenhum delta de humor é aplicado nesta call.
- Compila.
