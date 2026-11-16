# 04 — Tela de escolha

**Depende de:** 02, 03.

## Por que

As personalidades são estereotipadas de propósito, e o estereótipo se vende pelo exemplo: ver o
Tímido dizendo "Oh— for me? Thank you... sorry." explica mais do que qualquer descrição. Esta task
faz a tela que mostra isso e a coloca nos três pontos de entrada: boas-vindas, config e (na 05)
Editar Mundo.

## O que fazer

**A tela.** `client/screen/PersonalityScreen`, desenhada com o mesmo `Panel` das outras telas:

```
┌──────────────────────────────────────────────┐
│         Personalidade do próximo Jester      │
│  ┌──────────────┐  ┌───────────────────────┐ │
│  │ ▸ Debochado  │  │ Debochado              │ │
│  │   Carinhoso  │  │ Implicante, sarcástico,│ │
│  │   Tímido     │  │ veio para te irritar.  │ │
│  │   Rabugento  │  │                        │ │
│  │   Caótico    │  │ "Finalmente. Algo que  │ │
│  │   Nobre      │  │  vale a pena ficar     │ │
│  │              │  │  acordado."            │ │
│  └──────────────┘  └───────────────────────┘ │
│          [ Cancelar ]   [ Confirmar ]        │
└──────────────────────────────────────────────┘
```

- À esquerda, só as personalidades **completas** (checagem do cliente, task 03). O Debochado sempre
  aparece.
- À direita, o nome, a descrição e a fala de exemplo da selecionada, no idioma da interface do mod.
- A tela recebe a seleção inicial e um callback de confirmação. Ela não sabe onde a escolha vai ser
  gravada, e é isso que permite reaproveitá-la na 05.
- O título varia conforme quem abriu a tela: "Personalidade do próximo Jester" (boas-vindas e
  config) ou "Personalidade do seu Jester" (Editar Mundo).

**Boas-vindas.** A `CompanionWelcomeScreen` ganha um botão "Personalidade: <nome>" que abre a tela.
Confirmar volta para as boas-vindas com o botão atualizado. A escolha é gravada no `settings.json`
junto com o resto, no "Start".

**Config.** A `CompanionConfigScreen` ganha o mesmo botão. Uma dica embaixo explica que a escolha
"vale para o próximo Jester que você invocar; para trocar a de um Jester existente, use Editar Mundo".

**Apresentação para quem já tinha o mod.** O `CompanionSettings` ganha `personalityIntroSeen`. No
boot, se `welcomeSeen` for verdadeiro e `personalityIntroSeen` for falso, abre uma vez a
`PersonalityScreen` sobre o menu principal, com o título "Novo: escolha a personalidade do seu
próximo Jester" e o Debochado selecionado. Confirmar ou cancelar marca a flag. Quem passa pelas
boas-vindas pela primeira vez já marca a flag ali, para não ver a apresentação duas vezes.

Siga o mesmo gancho que o `WelcomeScreenHook` usa.

**Traduções** (en_us e pt_br): títulos, botão, dica da config, Confirmar e Cancelar.

## Critério de aceite (QA)

1. O mod compila.
2. Instalação nova (apague o `settings.json`): as boas-vindas têm o botão de personalidade. Escolher
   Tímido, Start, mundo novo, jogar a máscara: o Jester é tímido.
3. Instalação existente (`welcomeSeen: true`, sem `personalityIntroSeen`): no boot aparece a tela de
   apresentação, uma vez. No boot seguinte, não aparece.
4. A lista mostra só as personalidades completas. Com nenhuma escrita, só o Debochado.
5. Trocar na config com um Jester já existente: o Jester não muda, e o próximo mundo usa a nova.
6. Selecionar cada personalidade troca a descrição e o exemplo na hora, no idioma do mod.
7. Cancelar ou Esc não muda nada.
8. Interface em português: todos os textos em português, incluindo os exemplos.
