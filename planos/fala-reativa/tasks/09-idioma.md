# Task 9 — Idioma pelo cliente do dono

Fase 1 — Prompt e entrega. Sem dependências. Contexto completo em `../especificacao.md`.

Fazer o Jester falar no idioma do jogo do dono, em vez do inglês fixo de hoje.

## De onde vem

Forge adiciona `ServerPlayer#getLanguage()` (`ServerPlayer.java:1552` no 1.20.1), que devolve o código reportado pelo cliente — `pt_br`, `en_us`, `es_es`, … — com `en_us` de default. É server-side, sem packet novo e sem código de cliente.

## O que fazer

Substituir a regra fixa `Always reply in English` de `MoodPrompt.RULES` por uma instrução derivada do idioma do dono, injetada no fim do prompt.

- Mapa pequeno de código → nome do idioma em inglês (`pt_br` → `Brazilian Portuguese`, `es_es` → `Spanish`, …), cobrindo os mais comuns.
- Código desconhecido cai em inglês.
- A instrução precisa ser tão enfática quanto a atual: os modelos pequenos escorregam de volta para o inglês quando a mensagem é curta ou ambígua, e o prompt inteiro ao redor está em inglês.

O bloco de personalidade **continua em inglês**. Só a instrução de saída muda de idioma. Isso é deliberado: o texto de personalidade foi calibrado em inglês, e traduzi-lo mudaria o comportamento do modelo por motivos que não têm nada a ver com esta task.

## Ressalva conhecida

O modelo default (`nvidia/nemotron-nano-9b-v2:free`) entrega sarcasmo visivelmente mais fraco fora do inglês. Se a qualidade em pt-BR não servir, a solução é trocar `openrouterModel` no config — não mexer neste código.

## Pronto quando

- Com o jogo em português, a fala sai em português.
- Com o jogo em inglês, sai em inglês.
- Um código de idioma não mapeado sai em inglês em vez de quebrar.
- Compila.
