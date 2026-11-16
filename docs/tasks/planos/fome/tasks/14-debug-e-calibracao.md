# Task 14 — Debug e calibração

Fase 7. Depende de tudo. Contexto em `../especificacao.md`.

Fechar o `/companion` e depois **jogar de verdade** com os valores de produção.

## O readout completo

As tasks anteriores já pedem cada pedaço; aqui é garantir que tudo esteja lá e legível junto:

- saciedade: valor, estágio, e minutos até o próximo estágio;
- minutos desde a última refeição;
- pisos de humor ativos no momento (e em quais eixos);
- cooldown de comida restante;
- preferências: itens com peso, ordenados, marcando quem passou o limiar e há quanto tempo cada
  um não é comido;
- qual pool a próxima fala ociosa usaria, e por quê.

O último item é o que mais economiza tempo: sem ele, "por que ele falou de humor em vez de fome"
só se responde esperando a próxima fala.

## A calibração de verdade

Devolver **todos** os valores da Task 1 aos defaults e jogar uma sessão longa e normal, sem
acelerar nada. As perguntas:

1. Uma hora de jogo passa por fome **uma vez**, ou ele vive faminto?
2. Dois ou três itens realmente fecham a conta, ou o jogador acaba despejando meia pilha?
3. As falas de fome sufocam os blocos de humor, ou o sorteio 50/80 está equilibrado?
4. O cooldown pela metade no faminto insiste o suficiente para o jogador reagir, sem virar
   ladainha?
5. Alimentando o mesmo item de propósito, o limiar cai perto das ~2h24 previstas?
6. Alimentando variado, o topo do `PreferenceLog` fica instável a ponto de a linha do prompt
   trocar de item toda hora?

A pergunta 6 é a que tem mais chance de dar errado e é a mais difícil de prever no papel: com
pesos parecidos, `favourite()` pode alternar entre dois itens entre uma fala e outra, e a IA
receberia `mostly feeds you apples` e `mostly feeds you bread` em minutos consecutivos. Se
acontecer, o conserto é uma margem — o topo só troca quando ultrapassa o atual por alguma folga
— e não mudar os pesos.

## Documentar o que mudou

Os defaults finais voltam para a tabela da `especificacao.md`. Um número calibrado no jogo e não
registrado aqui é um número que a próxima sessão de planejamento vai recalcular do zero.
