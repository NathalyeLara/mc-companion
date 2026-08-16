# Sistema de Humor — Backlog

Itens deliberadamente adiados durante o `/grill-me`, para implementação separada e futura. Não fazem parte das tasks em `tasks.md`.

## Tabela completa de comportamento por emoção (4 níveis)

A v1 (`tasks.md`, Fase 4) implementa só um limiar único por eixo, para 4 das 12 emoções (Medo, Felicidade, Tédio, Curiosidade), porque os demais comportamentos abaixo dependem de sistemas que ainda não existem no mod: sistema de comandos obedecidos, sistema de tarefas, targeting/combate do companion.

Quando esses sistemas de base existirem, retomar esta tabela completa:

| Emoção | Baixa | Média | Alta | Muito alta |
|---|---|---|---|---|
| Confiança | Comportamento normal | Fica mais próximo do player | Prioriza ajudar/proteger | Ignora pequenas situações perigosas para ajudar o player |
| Irritação | Pequenas provocações | Responde menos aos comandos | Demora para obedecer | Ignora comandos simples temporariamente |
| Raiva | Respostas agressivas | Fica mais inquieto | Pode confrontar a fonte da raiva | Recusa comandos e procura a fonte da irritação |
| Medo | Observa ameaças | Mantém distância de mobs perigosos | Evita áreas perigosas | Foge da ameaça e procura o player |
| Tristeza | Fica mais quieto | Anda mais devagar | Se afasta e permanece parado | Recusa algumas interações por um período |
| Felicidade | Mais falante | Aproxima-se do player | Interage espontaneamente | Procura o player e inicia interações |
| Ansiedade | Olha ao redor | Muda de direção frequentemente | Evita ficar parado | Procura um local seguro e permanece alerta |
| Tédio | Olha ao redor | Vaga sem objetivo | Se afasta do player | Procura coisas para fazer/interagir |
| Curiosidade | Observa coisas incomuns | Aproxima-se de novidades | Investiga estruturas/mobs/itens | Abandona temporariamente o player para investigar algo |
| Frustração | Reclama | Repetição de tentativa | Abandona tarefas difíceis | Ignora a tarefa e faz outra coisa |
| Ressentimento | Pequenas provocações | Evita o player | Recusa alguns comandos | Pode deliberadamente contrariar o player |

## Outros itens adiados

- **Mecânica de "ativação"** do companion por um player após tarefas in-game — ainda não especificada, é o que define o `ownerUUID` usado pelo sistema de humor.
- **Itens favoritos com peso individual** além da tabela genérica de presentes — não bloqueante, mas mencionado como possível refinamento futuro ligado à personalidade do Jester.
- **Retry ao OpenRouter quando o JSON vem malformado** — v1 apenas ignora os deltas e usa o texto bruto; um retry automático foi considerado e descartado por enquanto (custo de chamada extra à API).
