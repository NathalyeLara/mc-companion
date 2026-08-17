# Task 8 — Primeiro encontro

Fase 3 — Ocasiões reativas. Depende das Tasks 2-4. Contexto em `../especificacao.md`.

- Dispara **100%**, uma vez só, na primeira vez que o dono chega perto do companion.
- Flag persistida em NBT no companion — é a **única** coisa do sistema local que persiste,
  fora a flag da Task 7. Momento único não pode ser perdido num restart.
- Sem sorteio: chance aqui só criaria jogador que nunca viu as 6 falas de abertura.
- Não entra no log de eventos da IA.
- Respeita o piso de silêncio, mas não deve ser engolido por ele na prática — se for, vale
  deixar o primeiro encontro **ignorar** o piso, já que acontece uma vez na vida do companion.

**Como testar:** invocar um companion novo, aproximar, ouvir uma das falas de "🎪 first
encounter"; sair e voltar do mundo, aproximar de novo, e não ouvir nada.
