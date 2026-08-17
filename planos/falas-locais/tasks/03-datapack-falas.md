# Task 3 — Falas como datapack recarregável

Fase 1 — Fundação. Depende da Task 2 (esqueleto) e da **Task 0** (textos finais).
Contexto em `../especificacao.md`.

- Falas em `data/companion/speech/*.json`, um arquivo por poço: os 9 blocos de humor, o bloco
  neutro, e um por ocasião (primeiro encontro, encarado, ataque do jogador, ataque de mob,
  morte do jogador, comida, arma, vilarejo).
- Reload listener registrado, para que **`/reload` dentro do jogo** recarregue as falas sem
  rebuild. Esse é o motivo inteiro de ser datapack: são ~300 falas que vão ser ajustadas de
  ouvido depois de ouvidas no jogo.
- Padrões embarcados no jar; sobrescrevíveis por mundo.
- **Arquivo malformado não pode derrubar o mundo:** JSON inválido ou poço vazio vira log de
  aviso e mantém o que estava carregado. Poço vazio pedido em runtime = silêncio, nunca crash.
- `LocalSpeech` passa a ler daqui em vez do poço hardcoded.

**Como testar:** `/companion say` funciona com as falas reais; editar um `.json`, dar `/reload`
e ouvir a fala nova sem sair do mundo; quebrar o JSON de propósito e confirmar que o mundo
continua de pé.
