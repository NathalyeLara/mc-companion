# Task 4 — Piso de silêncio compartilhado

Fase 1 — Fundação. Depende da Task 2. Contexto em `../especificacao.md`.

O único ponto onde os dois sistemas de fala se encostam. Sem isso, o jogador vê a fala local e
a fala da IA saírem coladas, sem relação uma com a outra, e parece bug.

- Um carimbo de tempo por companion: **qualquer** fala — local ou IA — o arma.
- Nada fala enquanto o piso (`silenceFloorSeconds`, 20s) estiver correndo.
- **Não é o cooldown de 90s da IA.** Aquele continua existindo, só dela, e serve para segurar
  custo de API. Este é mais curto e mais burro: *o Jester não fala por cima de si mesmo.*
- `CompanionSpeech.deliver`/`deliverReaction` e `LocalSpeech.speak` armam o mesmo carimbo;
  `CompanionEventLog.isReady` e `LocalSpeech` consultam o mesmo carimbo.
- Tolerar carimbo no futuro, como `isOnCooldown` já faz — mundo restaurado de backup não pode
  mutar o companion.
- Não persiste.

**Como testar:** forçar uma fala local e imediatamente um gatilho de IA (`/companion` debug);
a segunda deve ser engolida em silêncio, com log, e voltar a funcionar depois de 20s.
