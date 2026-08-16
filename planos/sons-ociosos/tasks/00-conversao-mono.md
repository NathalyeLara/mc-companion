# Task 0 — Conversão para mono e entrada dos assets

Fase 0 — Assets. Sem dependências. **Bloqueia todas as outras.** Contexto em `../especificacao.md`.

Não é código. É converter os 19 `.ogg` de estéreo para mono e colocá-los no lugar certo.

**Por que é obrigatório:** o Minecraft só aplica áudio posicional em arquivos mono. Um `.ogg`
estéreo toca em 2D — volume cheio, sem direção, igual no mundo inteiro. Se esta task for pulada,
todas as outras "funcionam" e o resultado está errado de um jeito difícil de diagnosticar.

- Origem: `C:\Users\AikoStar\Desktop\Audios Jester` (19 arquivos, estéreo, 44.1kHz exceto
  `breathing_sound1.ogg` que é 48kHz — o Minecraft aceita as duas taxas, não precisa uniformizar).
- Destino: `src/main/resources/assets/companion/sounds/`, **mesmos nomes**.
- Downmix com `ffmpeg -ac 1`, mantendo vorbis.
- Os originais no Desktop ficam **intactos** — a conversão é destrutiva e não dá para desfazer.

Os 19 nomes já são caminhos de recurso válidos (minúsculas, só letras/números/underscore), então
nenhum precisa ser renomeado.

**Como testar:** `ffprobe` em cada arquivo do destino deve reportar `channels=1`. Contar 19
arquivos na pasta. Nenhum código consome isso ainda.
