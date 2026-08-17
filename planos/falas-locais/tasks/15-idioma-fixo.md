# Task 15 — Idioma fixo em inglês

Fase 4 — Integração com a IA. Independente das outras da fase. Contexto em `../especificacao.md`.

As falas locais são inglês fixo. Hoje a IA responde no idioma do cliente do dono
(`SpeechLanguage.of(player)`, 30 idiomas), então num cliente `pt_br` o Jester sairia bilíngue,
alternando idioma entre uma fala e outra sem razão nenhuma.

- Nova opção de config `speechLanguage`, padrão `"English"`.
- `CompanionSpeech.fire` e `CompanionSpeech.react` passam esse valor para o `MoodPrompt` em vez
  de `SpeechLanguage.of(player)`.
- **`SpeechLanguage` continua no código**, não deletar: se um dia a decisão mudar (falas locais
  traduzidas por `lang`, que já existe em `assets/companion/lang/`), é só voltar a chamá-lo.
  Uma opção de config vale mais que código apagado.

**Como testar:** com o cliente em `pt_br`, disparar uma fala da IA e confirmar que ela vem em
inglês, igual às locais.
