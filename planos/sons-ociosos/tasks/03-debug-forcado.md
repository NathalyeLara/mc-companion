# Task 3 — `/companion debug sound <grupo>`

Fase 1 — Fundação. Depende das Tasks 0 e 2. Contexto em `../especificacao.md`.

Vem **antes** da cadência de propósito. É o que transforma "registrei os sons e espero que
funcione" em "ouvi os arquivos e sei o alcance de cada grupo". Sem ela, um caminho de arquivo
errado na Task 2 só apareceria minutos depois na Task 4, disfarçado de "a moeda não está caindo".

- Novo ramo no `CompanionCommand`, ao lado do `debug say` que já existe.
- `/companion debug sound <grupo>` toca o grupo **na hora**, ignorando chance, cooldown e a
  chave mestra `enableIdleSounds`.
- Argumento aceita `bell`, `sigh`, `breathing`, `whistling`, `humming`. Usar sugestões no
  autocomplete; grupo inválido responde com a lista dos válidos.
- Toca no companion mais próximo, com o volume de config daquele grupo — é o volume real, não
  1.0, senão o comando testa uma coisa e o jogo faz outra.
- Sem argumento: por enquanto, erro pedindo o grupo. A forma sem argumento é a Task 6.

**Como testar:** chamar o comando para cada um dos 5 grupos várias vezes seguidas e confirmar
que dá para ouvir variantes diferentes dentro do mesmo grupo (os 8 sinos, os 5 suspiros).
Afastar-se do Jester e repetir para sentir o alcance: sinos devem sumir por volta de 16 blocos,
suspiro por volta de 8. Ligar legendas nas opções e conferir os cinco textos.

Confirmar também que o som **vem da direção do Jester** — andar em volta dele enquanto toca. Se
soar igual dos dois lados, a Task 0 falhou e algum arquivo ficou estéreo.
