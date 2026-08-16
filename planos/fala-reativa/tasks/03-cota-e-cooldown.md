# Task 3 — Cota 2/5 e cooldown global

Fase 1 — Infraestrutura. Depende das Tasks 1 e 2. Contexto completo em `../especificacao.md`.

Implementar a cadeia de filtros que decide se um evento oferecido ao `CompanionEventLog` vira chamada de IA. **A ordem importa** — cada gate cedo evita gastar recurso dos gates seguintes.

## A cadeia

Um método `boolean offer(SpeechEvent event)` no `CompanionEventLog`, aplicando em ordem:

1. **Gate de contexto** (Task 2). Falhou → descarta.
2. **Call em voo**: existe chamada pendente para este companion? Descarta **sem** consumir ficha nem tocar no cooldown.
3. **Cooldown global**: passaram menos de `speechCooldownTicks` desde a última fala? Descarta **sem** consumir ficha.
4. **Filtro do gatilho**: já resolvido por quem chamou (Tasks 4–6); o evento só chega aqui se passou.
5. **Cota**: só para `BIOMA` e `ESTRUTURA`. `PRESENTE` pula direto.

Passou tudo → registra no buffer, marca a call como em voo, arma o cooldown e devolve `true`. O disparo da chamada em si é da Task 11.

## O saco de fichas

Classe pequena, própria, testável isoladamente:

- Monta uma lista de `speechQuotaSize` booleanos, com `speechQuotaHits` `true`, e embaralha com o `RandomSource` do level.
- Cada consumo tira a próxima ficha; saco vazio reembaralha.
- Expõe o estado interno (ficha atual e o que resta) para salvar/carregar na Task 7.

Garante exatamente 2 falas a cada 5 gatilhos elegíveis — nunca 5 silêncios nem 5 falas seguidas. É o ponto do desenho: previsível para o custo, imprevisível para o jogador.

## Call em voo

Um booleano `pendingCall` no log, ligado quando a chamada dispara e desligado quando ela resolve **ou** falha. Precisa desligar em todo caminho de saída do `CompletableFuture`, inclusive `exceptionally`, senão o companion emudece para sempre depois de um erro de rede.

## Pronto quando

- Oferecer 10 eventos de bioma elegíveis, com cooldown zerado no config, produz exatamente 4 `true`.
- Um evento oferecido com call em voo devolve `false` e **não** move o saco (verificável pelo evento seguinte).
- Um evento oferecido dentro do cooldown devolve `false` e não move o saco.
- Um `PRESENTE` elegível devolve `true` mesmo com o saco cheio de fichas de silêncio.
- Compila.
