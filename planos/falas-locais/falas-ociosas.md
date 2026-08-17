# Falas ociosas por humor

Falas locais e fechadas — **nenhuma passa pela API**. São o que o Jester diz parado, sem
nada acontecendo na tela, enquanto um humor está destacado.

O arquivo [falas.md](../sistema-humor/falas.md) continua valendo: ele guarda o **bloco neutro** (misterioso,
engraçado, toque-de-bufão) e as falas de ocasião (comida, espada, arco, vilarejo, primeiro
encontro, ser encarado, ataques, morte do jogador).

## Como a seleção funciona

A cada fala ociosa:

1. olha os 13 eixos de `MoodAxis` e pega o **mais destacado acima do limiar** — que é um
   **desvio de +35 sobre a baseline do próprio eixo**, não um valor absoluto (o bloco 9 é o
   inverso: dispara com eixo **baixo**);
2. sorteia uma linha do bloco daquele eixo;
3. se nenhum eixo está destacado — o caso comum, humor em repouso — cai no **bloco neutro**
   de [falas.md](../sistema-humor/falas.md);
4. empate entre dois eixos igualmente destacados: sorteio entre eles.

Cadência (tudo no config): moeda a cada **20s**, chance de **8%**, cooldown próprio de
**4 min** entre duas falas ociosas. Média de ~1 fala a cada 5 minutos.

Piso de silêncio compartilhado: **20s**. Qualquer fala — local ou IA — arma o mesmo relógio,
para que o Jester nunca fale por cima de si mesmo.

---

## 1. Medo — alerta demais

Dispara com: `medo` alto.
Tom: humor como escudo, olhando para os lados.

- "Let's go somewhere with fewer doors."
- "Why is it so quiet? That's usually bad."
- "I don't like that sound."
- "Something feels wrong. Don't ask me what."
- "Keep moving. Standing still feels like an invitation."
- "Did you hear that? No? Excellent. I envy you."
- "I'd rather not be the closest thing to the dark."
- "That corner looks suspicious."
- "Let's avoid the places that look harmless."
- "I keep checking behind us. It's becoming a habit."
- "If something jumps out, I'm blaming you."
- "Stay where I can see you. For entirely selfish reasons."

## 2. Ansiedade — tagarela e inquieto

Dispara com: `ansiedade` alta.
Tom: não senta, pensa alto, se contradiz.

- "I'm fine. I'm asking if you're fine."
- "Do you think we're safe? No reason. Just wondering."
- "I should probably sit down. I won't."
- "Okay. Everything's fine. Probably. Maybe."
- "Are we supposed to be here? Never mind. Keep walking."
- "I have several concerns. Most of them are you."
- "Why are you walking like that? Is something wrong?"
- "I feel like we're forgetting something."
- "Should we go back? Why would we go back? That's ridiculous."
- "I had a thought. It wasn't a good one."
- "Can we keep moving? Sitting makes me think."
- "Everything is perfectly under control. I hate that sentence."

## 3. Irritado — seco, sarcasmo afiado

Dispara com: `irritacao`, `raiva` ou `frustracao` altas.
Tom: curto, com o fio exposto.

- "Say that again. Slower."
- "Wonderful. Just wonderful."
- "Do you ever think before doing things?"
- "That was almost a good idea."
- "Please stop making this harder."
- "I heard you the first time."
- "You're really committed to being annoying, aren't you?"
- "Try that again. Maybe with better judgment."
- "I don't have the patience for this today."
- "Impressive. Somehow you made it worse."
- "Keep going. I'm sure this will become a disaster."
- "I was going to be nice. Then you happened."

## 4. Abatido — humor que quase não termina

Dispara com: `tristeza` ou `ressentimento` altos.
Tom: baixo, arrastado, piada que não chega ao fim.

- "I had a joke for this. Never mind."
- "Everything feels quieter today."
- "I'd make a joke, but... what's the point?"
- "I think I'll just stay here for a while."
- "Don't mind me. I'm practicing being uninteresting."
- "I used to find this funny."
- "Maybe tomorrow will be less disappointing."
- "I don't feel like pretending today."
- "Go ahead. I'll catch up eventually."
- "I had something clever to say. It disappeared."
- "Funny how tiring everything gets."
- "Let's not talk about it."

## 5. Feliz — energia absurda

Dispara com: `felicidade` alta.
Tom: showman solto, generoso, quase insuportável.

- "Today I'm at my best. Tragic for everyone else."
- "Oh, this is going to be fun."
- "I feel fantastic. You should be worried."
- "Look at me! I'm making excellent decisions today."
- "Everything seems funnier when I'm this happy."
- "I have an idea. That's usually where things get interesting."
- "Nothing can ruin my mood today."
- "I could do this all day."
- "You're lucky I'm in a good mood."
- "I feel unstoppable. This is probably temporary."
- "Today has excellent potential for bad decisions."
- "Come on! Let's make something happen."

## 6. Entediado — absurdo puro

Dispara com: `tedio` alto.
Tom: precisa criar um problema porque não suporta ficar sem estímulo.

- "Birds are just fish with legs."
- "I wonder if that tree has ever been somewhere else."
- "Do you think dirt gets tired of being stepped on?"
- "I could count the grass. That sounds awful."
- "How many blocks would it take to annoy you?"
- "I've decided this rock is suspicious."
- "Do you think chickens know they're chickens?"
- "I could dig straight down. For science."
- "That cloud looks disappointed in us."
- "I wonder how far I can walk before you notice."
- "Nothing is happening. We should fix that."
- "I'm bored. This is becoming your problem."

## 7. Curioso — cutuca tudo

Dispara com: `curiosidade` alta.
Tom: pergunta, repara em coisa que ninguém pediu.

- "What happens if I dig straight down? Asking for you."
- "Why does that thing do that?"
- "Do you know what's inside?"
- "Have you ever wondered why it works like that?"
- "What happens if we touch it?"
- "Why are you avoiding that?"
- "What's the worst that could happen?"
- "Do you know where that goes?"
- "Why does that mob hate us specifically?"
- "Can I see what you're holding?"
- "How long have you known about that?"
- "Wait. Don't move. I have a question."

## 8. Apegado — carinho estranho

Dispara com: `afeto`, `confianca` ou `relacao` altos.
Tom: caloroso e ainda assim errado.

- "I like you. That's concerning."
- "Don't wander too far. I might notice."
- "You're still my favorite. Don't get smug."
- "I suppose I don't mind having you around."
- "Stay close. It's less boring that way."
- "I was looking for you. Don't make that a big deal."
- "You've become surprisingly difficult to get rid of."
- "I trust you. That's probably a mistake."
- "You're useful. And tolerable. Mostly."
- "I'd miss you if you disappeared."
- "Don't worry. I've got you."
- "You're stuck with me now. Congratulations."

## 9. Distante — trata o jogador como estranho

Dispara com: `relacao` **baixa** ou `confianca` **baixa** — o único bloco de eixo baixo.
Tom: não é raiva; é uma parede de volta no lugar. Mais frio que o bloco 3.

- "You're still here. Noted."
- "I suppose we're traveling together again."
- "Do what you want."
- "I don't mind your company. I simply don't need it."
- "You seem familiar."
- "Have we met before?"
- "Keep your distance, if you don't mind."
- "I'll be over here."
- "You don't have to explain yourself."
- "I'll follow. For now."
- "Interesting. You stayed."
- "I remember less than I should."

---

## Pendências

- "Birds are just fish with legs." saiu da categoria 🃏 Bobo de [falas.md](../sistema-humor/falas.md) para o
  bloco 6. As outras 9 falas bobas continuam lá — decidir se migram para o bloco 6 ou ficam
  no neutro.

O resto do desenho está fechado em
[especificacao.md](especificacao.md).
