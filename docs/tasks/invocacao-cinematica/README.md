# A invocação cinematográfica

A invocação pela **Jester Mask** deixa de ser uma máscara flutuando quarenta ticks e
vira uma cena: a máscara **cai no chão**, a tela do dono **fecha em preto**, o Jester
nasce dentro do escuro, a tela abre nele já em cena, ele faz o **número** com a câmera
do jogador presa nele, e só então fala — uma de três aberturas — e entrega o sininho
com uma fala própria.

O que muda em relação ao que existe hoje ([02-vinculo-e-invocacao.md](../jester-invocacao/02-vinculo-e-invocacao.md)):
o `hover()` congelado sai, o gatilho passa a ser o **pouso**, e o sininho deixa de cair
calado no inventário no mesmo tick do spawn.

## A linha do tempo

`t` conta ticks a partir do instante em que a máscara encosta no chão.

| t | o que acontece |
|---|---|
| — | o jogador joga a máscara com **Q**; ela cai com gravidade normal, invulnerável e impossível de pegar |
| **0** | **pousa** → badalada de sino → blindness **só no dono** → dono e Jester invulneráveis e não-alvejáveis |
| 20 | o Jester nasce **na posição da máscara**, **virado de frente pro dono**, em silêncio e sem partículas; a máscara some; `JesterBind` marcado; `FirstMeeting` travado; flag de desfecho pendente criada |
| 40 | blindness removido → ~1s de clareada natural |
| **60** | tela limpa → **performance** (5,08s) com a **câmera do dono travada no Jester** |
| **162** | performance acaba → câmera solta → invulnerabilidade acaba → **fala sorteada (1 de 3)** |
| **222** | **fala do sininho** + o sininho no inventário + sino; flag de pendência limpa |

## Ordem

| # | Task | Depende de |
|---|------|-----------|
| 01 | [A máscara cai](01-a-mascara-cai.md) | — |
| 02 | [A cena: escuro e nascimento](02-escuro-e-nascimento.md) | 01 |
| 03 | [Performance e trava de câmera](03-performance-e-camera.md) | 02 |
| 04 | [As falas e o sininho](04-falas-e-sininho.md) | 03 |
| 05 | [Pendência e casos feios](05-pendencia-e-casos-feios.md) | 04 |

A ordem é estritamente sequencial: cada task deixa a invocação inteira funcionando de
ponta a ponta, só que menos encenada que a seguinte. Nenhuma delas deixa o mod num
estado em que a máscara não invoca.

## Decisões já fechadas

- **O pouso é o que COMEÇA a invocação**, não o que termina. A máscara cai de verdade.
- **A máscara é invulnerável durante a queda** — fogo, lava, explosão e despawn não a
  tocam, e ela não pode ser pega de volta. Uma invocação por jogador para sempre não
  pode ser perdida por um erro de mira.
- **Trava de 100 ticks:** se ela não pousar (água funda, void), a invocação dispara onde
  ela estiver. A tela preta nunca fica presa.
- **A máscara some no fim.** Nada de lembrança gasta no chão.
- **Blindness só no dono.** Outros jogadores no servidor assistem de fora, com a tela
  normal. Blindness sozinho — nada de `Darkness`, que pulsa e estragaria o timing.
- **O preto acaba no instante em que a performance começa.** O jogador nunca vê o Jester
  aparecer; ele abre os olhos com o número já em cena.
- **Trava de câmera dura, só a câmera.** O mouse fica inerte, o WASD continua livre, e a
  trava **nunca solta por distância** — só pelo fim da performance.
- **Ele nasce virado de frente pro dono.** Com a câmera presa nele, nascer com o yaw do
  jogador seria cinco segundos de nuca.
- **Dono e Jester invulneráveis do pouso ao fim da performance** (~8s). São oito segundos
  em que o jogador não vê perigo nem mira; morrer neles é frustração sem leitura.
- **As três falas de abertura substituem a apresentação antiga.** `first_meeting.json`
  fica no repositório, intocado, e **nunca dispara**.
- **A fala do sininho é fixa**, uma frase só, e o sininho chega **no mesmo instante** dela.
- **O desfecho nunca se perde.** Deslogar, trocar de dimensão ou morrer no meio da cena e
  voltar entrega as duas falas e o sininho, sem repetir performance nem escuro.
- **Só o arremesso deliberado com Q conta.** O gate `TAG_TOSSED` continua exatamente como está.
- **Uma invocação por jogador, para sempre.** Quem já tem Jester joga a máscara e ela cai
  no chão como item morto.

## Fora de escopo

As seis falas antigas de `first_meeting.json` ficam guardadas sem uso. Reaproveitá-las em
outro pool (fala de performance, por exemplo) é assunto de outra hora.
