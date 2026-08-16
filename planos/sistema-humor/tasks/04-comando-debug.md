# Task 4 — Comando de debug

Fase 1 — Fundação de dados. Depende das Tasks 1 e 2. Contexto completo em `../especificacao.md`.

Adicionar `/companion mood` (ou `/companion status`) ao `CompanionCommand.java` existente, OP-only, que imprime no chat:

- Os 13 valores atuais do `MoodState` do companion mais próximo (ou do companion do dono que executou o comando).
- As memórias ativas do LOG (quando a Task 5 existir — até lá, pode ficar vazio/placeholder nessa seção).

Esse comando é só para teste/debug, não faz parte da experiência "real" do jogo (o design evita mostrar números ao jogador comum).
