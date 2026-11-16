# Task 5 — Falas de comida

Fase 2 — A voz da fome. Depende das Tasks 0 e 3. Contexto em `../especificacao.md`.

Liga as três saídas do `receiveGift` (Task 3) aos três pools escritos (Task 0). Curta: a decisão
de qual pool já foi tomada na Task 3, aqui é só dar voz a ela.

`FoodSpeech` passa a escolher entre três pools em vez de sempre `food`:

| Saída da Task 3 | Pool |
|---|---|
| recusa por nojo | `food_bad` |
| recusa por saciedade | `food_full` |
| comeu | `food` |

## O cooldown vale para os três, compartilhado

Uma só marca de tempo (`foodCooldownTicks`, 30s), não uma por pool. O motivo é o mesmo que o
javadoc do `FoodSpeech` já defende: alimentar é algo que o jogador faz dez vezes em três
segundos, e os 30s existem para fazer daquilo **um** momento em vez de dez. Cooldowns separados
deixariam o jogador alternar pão e carne podre para ouvir duas falas seguidas.

E como na Task 3 as partículas passaram a sair também na recusa, uma fala engolida pelo cooldown
ainda tem retorno visual — o jogador nunca fica sem saber o que aconteceu.

## O log de eventos

Continua como hoje: `record`, não `offer`. A ocasião é filada para que o modelo saiba, na próxima
vez que ele falar, que uma maçã mudou de mãos — mas nunca arma o cooldown da IA nem gasta cota,
porque a boca local está tomando a ocasião.

**A recusa por saciedade não entra no log.** Ela não é um evento no mundo, é uma não-ação; e
gastar uma das 8 entradas de contexto com "meu dono me ofereceu comida e eu disse não" é caro
para o que informa. A recusa por nojo **entra**, porque ali algo aconteceu de verdade.

**Como testar:** dar pão com fome (ouve `food`), encher e dar mais pão (ouve `food_full`, item
volta), dar carne podre (ouve `food_bad`). Entre cada um, esperar os 30s. Depois repetir sem
esperar e confirmar que a segunda fala é engolida mas a partícula ainda sai. Conferir no log do
servidor que nenhuma chamada de API saiu em nenhum dos três casos.
