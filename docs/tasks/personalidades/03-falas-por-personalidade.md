# 03 — Falas locais por personalidade

**Depende de:** 01.

## Por que

Sem isso, um Jester tímido fala tímido pela IA e debochado em todo o resto: comida, presente, humor,
Q&A. Quem joga sem IA não perceberia diferença nenhuma. Esta task faz o `SpeechPools` e o `QnaPools`
lerem as falas da personalidade do Jester e define quando uma personalidade está completa.

## O que fazer

**Layout das pastas.** O Debochado fica onde está, sem mover nenhum arquivo. As outras personalidades
ganham uma subpasta com o próprio id, e o idioma vai dentro dela:

```
data/companion/speech/food.json              ← sassy, en_us (como hoje)
data/companion/speech/pt_br/food.json        ← sassy, pt_br (como hoje)
data/companion/speech/shy/food.json          ← shy, en_us
data/companion/speech/shy/pt_br/food.json    ← shy, pt_br
data/companion/qna/shy/hello.json            ← idem para o Q&A
```

**Leitura.** Hoje o primeiro segmento do caminho pode ser o idioma. Ele passa a poder ser também um
id de `Personality` (o conjunto é fechado, então não há ambiguidade com `pt_br`). A chave interna
ganha a personalidade: `personality:language:name`.

**Busca com fallback**, nesta ordem:

1. personalidade + idioma do dono;
2. personalidade + en_us;
3. `sassy` + idioma do dono;
4. `sassy` + en_us.

Com a regra de completude abaixo, só os passos 1 e 3 acontecem em jogo normal. Os outros são rede
de segurança para um datapack quebrado.

**Chamadas.** Todo lugar que pede uma pool (`LocalSpeech`, `QnaResponse`, `QnaPools.generic` e os
demais usos de `SpeechPools`) passa a personalidade do Jester, via `companion.getPersonality()`.

**Completude.** `PersonalityPools.isComplete(Personality)` (servidor) diz se existem, para aquela
personalidade, **todas** as pools que o `sassy` tem em `speech/` e `qna/`, **em en_us e em pt_br**.
A lista de referência é a do próprio `sassy` carregado, não uma lista fixa no código. Assim uma pool
nova do Debochado passa a ser exigida automaticamente. O `sassy` é sempre completo.

Uma personalidade incompleta:

- não pode ser carimbada (02) nem escolhida no Editar Mundo (05);
- pelo comando de op (01) **pode** ser aplicada, com um aviso "incompleta, usando falas do
  Debochado onde faltar", para você testar enquanto escreve;
- loga, uma vez por reload, quais pools faltam. É a lista de tarefas de quem está escrevendo.

Para o cliente (tela de escolha, task 04), a mesma checagem roda sobre os arquivos **dentro do jar
do mod**, já que no menu principal não existe servidor nem datapack. Coloque a lógica de "quais
caminhos existem" num lugar comum aos dois lados e deixe só a origem dos arquivos diferente.
Confira nas fontes da Forge 47 como listar recursos do próprio mod file (`ModList` → `IModFile`).

**Reload.** `/reload` continua funcionando: editar uma pool de personalidade e dar `/reload` já
muda a fala, como hoje.

## Critério de aceite (QA)

1. O mod compila.
2. Sem nenhuma pasta de personalidade: o jogo funciona exatamente como antes, e o log lista o que
   falta para as 5 personalidades.
3. Copiar `speech/food.json` para `speech/shy/food.json`, mudar uma fala para "SHY TEST", aplicar
   `shy` pelo comando e dar comida com fome: a fala de teste pode sair. O comando avisa que o
   Tímido está incompleto.
4. Com o idioma em pt_br e só o `shy/food.json` (sem `shy/pt_br/food.json`): sai a fala em inglês do
   Tímido, não a do Debochado.
5. Uma pool que o Tímido não tem cai no Debochado, sem crash e sem silêncio.
6. Q&A: o mesmo teste com `qna/shy/hello.json`, incluindo a chain.
7. `/reload` depois de editar a fala de teste: a nova versão vale sem reiniciar.
8. `PersonalityPools.isComplete(SHY)` só fica verdadeiro com as 59 pools nos dois idiomas.
