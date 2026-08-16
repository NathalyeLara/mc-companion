# Task 6 — Gatilho de estrutura

Fase 1 — Gatilhos. Depende das Tasks 2 e 3. Contexto completo em `../especificacao.md`.

Detectar que o companion entrou numa estrutura **gerada pelo mundo** — vila, fortaleza do Nether, mansão, templo, monumento, cidade antiga, ruínas, e estruturas de outros mods de graça.

Construções feitas pelo jogador estão fora de escopo e explicadas em `../backlog.md`.

## Detecção

Só faz sentido no servidor, com `ServerLevel`:

```java
StructureManager manager = serverLevel.structureManager();
// peça a estrutura cuja *peça* contém a posição — não só o bounding box da estrutura inteira
```

Usar a variante que considera as peças (`getStructureWithPieceAt`), não a que só testa o retângulo geral: uma vila tem um bounding box enorme e o companion estaria "na vila" a 80 blocos da casa mais próxima.

Checar a cada 40 ticks (2s). É a consulta mais cara dos três gatilhos; não colocar no tick cru.

## Estado

Guardar a estrutura da checagem anterior. Evento só quando muda de "nenhuma" (ou de outra) para uma estrutura. Sair da estrutura não gera evento.

Sem dwell: entrar numa estrutura já é um ato mais deliberado que atravessar uma fronteira de bioma, e a checagem de 2s já filtra o roçar de borda.

## Filtro de inédito e revisita

Igual ao bioma: mapa `estrutura → timestamp do último comentário`, inédito sempre conta, repetida só após `structureRevisitMinutes` (default 30). O timestamp é gravado só quando o evento vira fala.

## `detail`

Nome legível da estrutura (a partir da `ResourceLocation`, ou da chave de tradução se houver), e se é a primeira vez. Rótulo curto: `entrou em <estrutura>`.

## Pronto quando

- Entrar numa vila oferece um evento de `ESTRUTURA` com o nome certo.
- Andar 100 blocos dentro da mesma vila não oferece um segundo evento.
- Sair e voltar 1 minuto depois não oferece nada; 31 minutos depois oferece.
- A checagem não roda no cliente e não roda todo tick.
- Compila.
