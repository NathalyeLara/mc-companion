# 06 — Chains que faltam no Debochado

**Depende de:** as 6 seções "A ESCREVER" do [falas-debochado.md](falas-debochado.md) preenchidas.

## Por que

Seis opções do Q&A não são perguntas e não têm chain própria: `good_boy`, `calm_down`, `thank_you`,
`youre_funny`, `im_scared` e `do_something_cool`. Na segunda vez que o jogador escolhe uma delas, o
Jester cai direto no `_generic`, que é todo sobre "perguntar demais". "Good boy" → "You ask a lot of
questions." não faz sentido. Isso vale para o Debochado de hoje e entra antes de qualquer outra
personalidade, porque elas copiam este master.

## O que fazer

1. Leia as 6 seções `**chain**` do master e confira cada uma contra o
   [contrato](contrato-das-falas.md) (seções 2 e 6): pelo menos 4 falas, em ordem de escalada, sem
   aspas nem asterisco.
2. Acrescente `"chain": [...]` a cada um dos 6 JSONs em `qna/`, mantendo os tiers. Aproveite para
   colocar um `"comment"` no `good_boy.json`, que é o único sem comentário.
3. Traduza para pt_br e acrescente a chain nos 6 arquivos de `qna/pt_br/`. Mantenha a ordem: a fala N
   em português é a tradução da fala N em inglês.
4. Gere o master de novo com [gerar-master.ps1](gerar-master.ps1)
   (`-Base src\main\resources\data\companion -Out docs\tasks\personalidades\falas-debochado.md`),
   para as seções deixarem de dizer "A ESCREVER". Antes, tire os 6 nomes da lista `$needsChain` do
   script.

## Critério de aceite (QA)

1. `/reload` sem erro no log.
2. Escolher "Good boy" duas vezes seguidas: a segunda resposta é a primeira fala da chain nova, não
   uma fala do `_generic`.
3. Continuar clicando: as falas saem em ordem e, quando a chain acaba, entra o `_generic`.
4. Esperar 5 minutos e clicar de novo: volta para uma fala do tier.
5. O mesmo para as outras 5 opções.
6. Em pt_br, as chains saem em português.
