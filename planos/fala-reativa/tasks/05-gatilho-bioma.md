# Task 5 — Gatilho de bioma

Fase 1 — Gatilhos. Depende das Tasks 2 e 3. Contexto completo em `../especificacao.md`.

Detectar que o companion entrou num bioma e oferecer o evento ao log.

## Detecção

Na posição do **companion**, não do jogador — é ele quem reage, e ele segue o dono de qualquer forma.

Ler o bioma com `level().getBiome(blockPosition())` e comparar a `ResourceKey`/`ResourceLocation` com a do tick anterior. Checar a cada 20 ticks basta; não precisa ser todo tick.

## Dwell

Mudou o bioma → começa a contar. O evento só é oferecido depois de `biomeDwellTicks` (default 5s) **contínuos** dentro do bioma novo. Voltou para o anterior antes disso, o contador zera.

Isso mata o zigue-zague de fronteira, que sem filtro consegue disparar dezenas de eventos por minuto numa costa recortada.

## Filtro de inédito e revisita

O companion guarda um mapa `bioma → timestamp do último comentário` (persistido na Task 7).

- Bioma que não está no mapa → **inédito**, sempre é gatilho.
- Bioma no mapa → só volta a ser gatilho se passou mais de `biomeRevisitMinutes` (default 30) desde o último comentário.

O timestamp só é gravado quando o evento efetivamente **vira fala** (ou seja, quando `offer` devolve `true`). Gravar no momento do gatilho faria um bioma perdido para a cota 2/5 ficar bloqueado por 30 minutos sem nunca ter sido comentado.

## `detail`

Nome legível do bioma, e se é a primeira vez que ele vê aquele bioma. Rótulo curto: `entrou no <bioma>`.

## Pronto quando

- Atravessar para um bioma inédito e ficar parado 5s oferece o evento; atravessar e voltar em 2s não oferece nada.
- Voltar ao mesmo bioma 1 minuto depois não oferece nada; 31 minutos depois oferece.
- Um bioma cuja ficha caiu em silêncio continua elegível na próxima entrada, sem esperar os 30 minutos.
- Sem dono, nada é oferecido nem gravado.
- Compila.
