# Personalidades do Jester

Hoje o Jester tem uma única personalidade, o Debochado, fixa em duas camadas: o bloco
`PERSONALITY` + as atitudes por humor em `ai/MoodPrompt.java` (o que a IA ouve) e as pools de
`data/companion/speech/` e `qna/` (as falas locais). Esta pasta transforma isso em personalidades
prontas e estereotipadas, escolhidas pelo jogador.

Material de apoio nesta pasta:

- [prompts.md](prompts.md): rascunho dos blocos de prompt, atitudes e textos de tela de cada
  personalidade.
- [contrato-das-falas.md](contrato-das-falas.md): como escrever o `falas-<id>.md` de uma personalidade.
- [falas-debochado.md](falas-debochado.md): master com as falas atuais, base para as outras.

## Ordem

| # | Task | Depende de |
|---|------|-----------|
| 01 | [Registro, armazenamento e prompt](01-registro-e-prompt.md) | — |
| 02 | [Escolha no menu e carimbo na invocação](02-escolha-e-carimbo.md) | 01 |
| 03 | [Falas locais por personalidade](03-falas-por-personalidade.md) | 01 |
| 04 | [Tela de escolha](04-tela-de-escolha.md) | 02, 03 |
| 05 | [Botão no Editar Mundo](05-editar-mundo.md) | 01, 04 |
| 06 | [Chains que faltam no Debochado](06-chains-do-debochado.md) | as chains escritas no master |
| 07 | [Converter as falas de uma personalidade](07-converter-personalidade.md) | 03 + `falas-<id>.md` entregue (repete uma vez por personalidade) |

A 01 já deixa as personalidades jogáveis pela IA, trocadas pelo comando de op. A 03 faz as falas
locais seguirem a personalidade. A 04 e a 05 são as telas. A 06 e a 07 são conversão de conteúdo
e acontecem quando você entregar as falas.

## Decisões já fechadas

- **Seis personalidades:** `sassy` Debochado (padrão, o atual), `sweet` Carinhoso, `shy` Tímido,
  `grumpy` Rabugento, `hyper` Caótico, `snob` Nobre.
- **Uma por Jester.** Fica num `SavedData` do mundo indexado pelo UUID do dono, como o
  `JesterGraveyard`, e não no NBT da entidade, para poder ser editada com o mundo fechado.
  Sobrevive à morte e ao renascimento sem código extra.
- **Escolha inicial no menu e carimbo no nascimento.** A preferência fica no `settings.json`, vai ao
  servidor junto com o idioma e é gravada quando a máscara invoca o Jester. Mudar a preferência
  depois só vale para Jesters futuros.
- **Troca posterior fora do mundo:** botão no Editar Mundo (só o Jester do jogador local) e o comando
  de op `/companion personality <jogador> <tipo>` para servidor.
- **Trocar muda só o temperamento.** Humor, memórias, bond, comida e skin ficam como estão.
- **Uma tela de escolha** (lista, descrição, fala de exemplo) usada nas boas-vindas, na config e no
  Editar Mundo. Quem já tinha o mod vê essa tela uma vez no próximo boot.
- **Uma personalidade só aparece para escolha quando está completa:** as 59 pools (39 de speech e
  20 de Q&A) em en_us e pt_br. O fallback para o Debochado existe só como rede de segurança.
- **A personalidade muda o prompt e as falas locais, não as mecânicas.**
- **O Debochado não muda,** com duas exceções: a linha de bond da task 01 e o cabeçalho do prompt (palco e déjà-vu, para a IA bater com as falas locais), que valem para todas.
- **Romance só leve e só no bond máximo:** no tier `max` do Q&A e, na IA, só quando o bond do dono
  é `MAX`.

## Fora de escopo

- Personalidade mexendo em números do jogo (humor base, combate, presentes).
- Nomes diferentes por personalidade (todas continuam se chamando Jester).
- Enigmático e Preguiçoso, que ficaram para depois.
