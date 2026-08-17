# Task 2 — Esqueleto da fala local

Fase 1 — Fundação. Depende da Task 1 (config). Contexto em `../especificacao.md`.

A classe que **fala**, sem ainda saber quando falar. Um ponto único por onde toda fala local
passa, para que as tasks seguintes só precisem escolher o poço e chamar.

- Nova classe `LocalSpeech` em `speech/`, com um `speak(companion, pool)` que:
  1. sorteia uma fala do poço;
  2. aplica a anti-repetição (abaixo);
  3. entrega no chat do dono via `CompanionSpeech.line(...)` — **prefixo `<Jester> `, idêntico
     à fala da IA**, e só para o dono. O jogador não pode aprender a distinguir fala pronta de
     fala gerada;
  4. arma o piso de silêncio (Task 4);
  5. toca o som, se `speechSoundEnabled` — o gancho fica escrito e desligado, já que
     `ModSounds` está vazio.
- **Anti-repetição por poço:** guarda as últimas faladas e re-sorteia se cair numa delas.
  `N = min(3, tamanho/3)` — listas curtas (vilarejo tem 5 falas) não podem ficar engessadas.
  Estado **em memória, não persistido**: ninguém percebe que o Jester repetiu uma fala de três
  sessões atrás.
- Um poço de teste hardcoded basta nesta task; a Task 3 troca pela carga real.
- Um comando de debug que force uma fala local (`/companion say <poço>`) ajuda a testar esta
  task e todas as seguintes.

**Como testar:** o comando de debug entrega a fala no chat com o prefixo certo, e chamá-lo
repetidamente nunca repete a mesma fala duas vezes seguidas.
