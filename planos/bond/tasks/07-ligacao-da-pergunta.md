# Task 7 — Ligação da pergunta

Fase 3. Depende das **Tasks 5 e 6**. Última task do escopo. Contexto em `../especificacao.md`.

Fecha o circuito: o clique vira fala e vira bond.

## `network/AskQuestionPacket`

Cliente → servidor. Payload: o **id da pergunta** (uma string, ou o ordinal do enum). Registrar no
`ModNetwork` como os outros.

O pacote **não carrega a fala nem o índice da corrente**. Quem decide o que sai é o servidor, com o
bond e as correntes que só ele tem. Um cliente que mandasse a fala escolheria as próprias respostas
do Jester.

### O que o servidor faz ao receber

1. `QnaQuestion.byId` — id desconhecido é **descartado em silêncio**, não uma exceção no thread do
   servidor. Cliente modificado existe.
2. Procurar a `CompanionEntity` do jogador num raio de **16 blocos**. Nenhuma → não faz nada.
   A tela já desabilita os botões nesse caso; isto é a revalidação, e ela é obrigatória — o
   desabilitar do cliente é dica visual, não segurança.
3. `QnaResponse` resolve a fala e diz se ela dá bond (Task 5).
4. `LocalSpeech.say` com a fala.
5. Se der bond, `Bond.add(player, 1)` — o pacote de sincronia da Task 2 sai sozinho daí.

Nessa ordem: a fala primeiro. Se algo der errado na soma do bond, o jogador ao menos ouviu a
resposta.

## Do lado do cliente

Cada linha da lista da Task 6, ao ser clicada: manda o pacote e **fecha a tela**
(`onClose()`), sem esperar resposta. É exatamente o que o botão de presente já faz, e pelo mesmo
motivo — esperar deixaria o painel pendurado sobre um Jester que já reagiu.

Não desabilitar o botão nem aplicar cooldown no cliente. Insistir é **permitido e premiado** com
falas novas; o cliente não sabe onde a corrente está e não deveria adivinhar.

## Como testar

Com `/companion bond set` para posicionar o tier. Estes testes repetem os da Task 5, agora pela
interface — o ponto é confirmar que o caminho inteiro está ligado.

1. `bond set 0`. Abrir, clicar *"Who are you?"* → a tela fecha e a fala do bloco BOND BAIXO aparece
   no chat, com o mesmo prefixo `<Jester>` das outras falas locais.
2. `/companion bond` depois desse clique → **+1**.
3. Clicar a **mesma** pergunta de novo → fala da corrente (ou do genérico, se ela não tiver corrente)
   e o bond **não** sobe.
4. Esperar 5 minutos, clicar de novo → volta a responder do tier e volta a dar `+1`.
5. Clicar 19 perguntas **diferentes** em sequência → 19 falas do tier, `+19` de bond, nenhuma
   travada.
6. `bond set 900`, clicar *"Can I see your face?"* → *"...Yes."* ou outra do bloco BOND MÁXIMO.
7. Clicar *"I love you"* 18 vezes seguidas, reabrindo a tela a cada vez → a escalada inteira, na
   ordem, terminando no genérico. Bond subiu **1** no total, não 18.
8. Afastar-se mais de 16 blocos: os botões estão cinzas e nada é enviado. Com um cliente forçando o
   pacote de longe, o servidor ignora.
9. As perguntas com efeito declarado (`Come to me`, `Save me`, `Sit down`, `Calm down`) **só falam** —
   nenhuma mudança de comportamento. É o esperado nesta entrega.
10. Servidor dedicado, dois jogadores com Jesters próprios: o clique de um não fala para o outro nem
    move o bond do outro.
11. `bond set 999`, clicar uma pergunta → `1000`, e não `1001`. Clicar mais → continua `1000`.
