# 02 — O segundo ato

**Depende de:** 01.

## Por que

A lista do primeiro ato diz **o quê**, e para o jogador isso já é o suficiente para sair
minerando. Mas quando ele volta com tudo na mão, ele tem nove itens e uma bancada vazia —
e nada no jogo diz que a linha vai nos cantos de cima. Sem o segundo ato, o primeiro é uma
provocação que não fecha.

O momento importa mais que o texto: a dica só é útil no instante em que o jogador
consegue agir sobre ela. Chegar antes é ruído; chegar depois é tarde.

## O que fazer

Continua na `MysteriousVoice` da task 01, com um segundo flag persistente
`companion:MysteriousActTwo` ao lado do primeiro.

**Quem está pendente.** Um jogador entra na vigília do segundo ato quando o primeiro já
saiu e o segundo ainda não — inclusive num login posterior, sem precisar refazer nada.
Sai da vigília para sempre, com o flag gravado, quando o ato acontece; e sai **sem** o ato
acontecer, também para sempre, se ele craftar a máscara antes (checar a máscara no
inventário, na mesma varredura) ou se ficar `isBound()`.

**A varredura.** Uma vez por segundo, só para quem está pendente. Passa o inventário
inteiro do jogador — incluindo a mão secundária — e conta os nove itens exatos da receita:
**4 `minecraft:iron_ingot`, 1 `minecraft:ender_pearl`, 2 `minecraft:bone_meal`, 2
`minecraft:string`**, todos ao mesmo tempo. Bloco de ferro não conta, osso não conta, baú
e ender chest não contam. Ninguém pendente, nenhuma varredura.

**O respiro.** O segundo ato não pode sair antes de 30 segundos depois da última linha do
primeiro, mesmo que o jogador já tivesse tudo no bolso ao entrar — o que acontece em mundo
onde o mod foi instalado depois. As falas nunca chegam coladas: são dois atos, e ator
nenhum emenda a deixa.

**O texto.** Duas chaves `message.companion.mysterious.act_two.0/1`, mesmo estilo e mesma
pausa de ~3s do primeiro ato. A primeira é a deixa — a voz percebe que ele conseguiu. A
segunda são as posições, em prosa e ainda na voz dela:

```
linha   ferro   linha
ferro    olho   ferro
farinha ferro  farinha
```

Linha nos dois cantos de cima, farinha nos dois de baixo, o olho no centro, e o ferro
cercando o olho — acima, dos dois lados e embaixo. A cruz de ferro em volta do olho é a
imagem que faz a frase caber numa linha só; escrever aproveitando ela, e não item por
item. Performativo, não legenda de receita.

Se a receita em `data/companion/recipes/jester_spawner.json` mudar um dia, este texto
mente. Deixar isso dito no javadoc da classe.

## Critério de aceite (QA)

1. O mod compila.
2. Mundo novo, receber o primeiro ato, e depois juntar 4 ferro, 1 ender pearl, 2 farinha
   de osso e 2 linha: as duas linhas do segundo ato aparecem em poucos segundos.
3. As posições descritas batem com a receita: montar a máscara seguindo **só** o texto,
   sem olhar o livro de receitas, funciona.
4. Com 3 ferro e o resto completo: nada aparece. Pegar o quarto ferro: aparece.
5. Com 1 farinha de osso em vez de 2: nada aparece.
6. Com um bloco de ferro em vez dos 4 ingots: nada aparece.
7. Os itens na mão secundária e no fim do inventário contam igual.
8. Guardar tudo num baú antes de completar: nada aparece. Tirar do baú: aparece.
9. Entrar num mundo já com os nove itens no bolso: o primeiro ato sai aos 5s e o segundo
   **não** sai junto — espera pelo menos 30s depois da última linha do primeiro.
10. Craftar a máscara sem nunca ter recebido o segundo ato: ele nunca mais aparece naquele
    mundo, nem se o jogador juntar os nove itens de novo.
11. Receber o segundo ato e depois juntar os itens outra vez: não repete.
12. Receber o primeiro ato, deslogar, e voltar dias depois com os itens: o segundo ato sai
    normalmente.
13. Morrer perdendo tudo entre os dois atos, e juntar os itens de novo: o segundo ato sai
    quando o inventário voltar a estar completo.
14. Idioma do mod em português: as duas linhas saem em português, e as posições continuam
    corretas.
