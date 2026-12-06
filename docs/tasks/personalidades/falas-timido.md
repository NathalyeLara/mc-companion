# Falas — Tímido (`shy`)

Todas as falas locais atuais do Jester, em en_us, tiradas de `src/main/resources/data/companion/speech/` e `qna/`.
Base para escrever as outras personalidades: copie este arquivo como `falas-<personalidade>.md` e reescreva as falas, mantendo os títulos das pools.

Regras: mantenha `{name}` e `{item}` onde aparecem; no Q&A mantenha os 4 tiers (low/mid/high/max) e as seções de chain. O texto em citação (>) é o comentário original da pool, explicando quando ela toca — não é fala.

---

## Falas do mundo (`speech/`)

### Primeiro encontro

#### `first_meeting`

> First meeting. 100% chance, once ever — the flag is the only thing this system persists.

- ...Oh. So this is the one who called me. I-I hope I'm not in the way.
- ...Oh. You're the one who called me? It's nice to meet you... sorry, I'm a little nervous.
- You called me? Oh. Um... hello. I'll try to be a good companion.
- Oh... hello. I hope we get along.
- I'm a little nervous, but I'll try my best.
- Thank you for calling me. I-I'll stay close.

#### `food`

> Food he likes, handed over while he's hungry. Local, and the AI is suppressed for it — this is the one gift that has written lines.

- Oh... food? For me? Thank you.
- I-is this alright for me to eat?
- Thank you. I was getting a little hungry.
- Oh, you didn't have to... but thank you.
- That's very kind of you.
- I... I like this. Thank you.
- You remembered to feed me? That's... nice.
- May I have it? Please?
- Oh. I didn't expect that. Thank you.
- I'll eat it. Thank you for sharing.
#### `food_bad`

> Food he refuses. Dramatic, but the answer is always no — hunger doesn't change it.

- Oh... no, thank you. I don't think I can eat this.
- S-sorry. I don't like this one.
- Could I have something else, please?
- I appreciate it, but... no. Sorry.
- Um... I don't think this is for me.
- No, thank you. Please don't be upset.
- I can't eat this. I'm sorry.
- Could you keep it? I don't want to waste it.
- Oh... that's not quite right for me.
- I'm sorry. I really can't.
- I'm sorry... I really don't want this.
- Could I please have something different?

#### `food_full`

> Food he likes, offered when he isn't hungry. He admits he likes it and turns it down anyway.

- Oh, thank you... but I'm full.
- It looks nice. I just can't eat another bite.
- Maybe later? I'm quite full right now.
- You can keep it. Thank you for offering.
- I don't want to be rude, but... no more, please.
- That's kind of you. I'm full, though.
- I like it, but I really can't eat more.
- Could we save it for later?
- Oh... you already gave me enough. Thank you.
- No, thank you. My stomach needs a rest.
#### `hungry`

> Complaining about hunger to nobody in particular. Noticeable, but he's still calm about it.

- Um... do you have anything to eat?
- I'm getting a little hungry. Sorry to bother you.
- Could I have some food, please?
- I don't want to complain, but... I'm hungry.
- Is it alright if I ask for something to eat?
- My stomach is making noises again...
- I think I need food. If that's okay.
- Sorry... have you got anything?
- I'm trying not to ask, but I'm quite hungry.
- Could we stop for a little food?
- I don't want to complain again, but I'm hungry.
- Could we find a little food soon?

#### `starving`

> The same complaint one stage further down. Dramatic, impatient, and running out of composure.

- I... I'm really hungry. Please.
- Sorry, but I need food. Soon.
- I don't feel very well... could I eat something?
- Please? Anything would help.
- I'm trying to be patient, but I'm so hungry.
- Could you help me find something to eat?
- I can't think straight when I'm this hungry.
- I'm sorry to ask again. I really need food.
- Please don't forget me... I'm starving.
- I need something to eat. Please.
- Please... I really need something to eat.
- I'm too hungry to keep going. Could we stop?

#### `gift_liked`

> An inedible present the companion enjoyed, with the AI off. {name} is the item's hover name, singular.

- Oh! {name}? For me? Thank you!
- You chose {name} for me? That's very kind.
- I... I really like {name}. Thank you.
- This is lovely. Thank you for thinking of me.
- {name}! Oh, I wasn't expecting a gift.
- Are you sure I can keep {name}? Thank you.
- That's so thoughtful of you.
- I like it. I really do.
- You didn't have to give me {name}... but I'm glad you did.
- Oh. A gift. Thank you... really.
#### `gift_disliked`

> An inedible present the companion took badly, with the AI off. {name} is the item's hover name.

- Oh... {name}. I'm sorry, I don't think I like it.
- Thank you, but... could I give {name} back?
- I don't know what to do with {name}. Sorry.
- That's kind of you. It's just not for me.
- Um... I appreciate it, but I don't want {name}.
- I'm sorry. I don't think I'll use this.
- Could you keep {name}? Please don't be offended.
- Oh. That's... not quite what I like.
- Thank you for trying. I don't think this suits me.
- I feel bad saying this, but I don't like {name}.
#### `gift_neutral`

> An inedible present that stirred nothing either way (weight 0), with the AI off. {name} is the item's hover name.

- Oh... {name}. Thank you.
- Is {name} for me? That's kind.
- I suppose I can keep {name}. Thank you.
- Oh, a gift. I wasn't expecting one.
- Thank you. I'm not sure what to say.
- {name}? That's thoughtful of you.
- I appreciate it. Really.
- You brought me something... thank you.
- I'll take good care of it.
- That's very nice of you.
- {name}? Oh... thank you.
- I can keep {name}? That's kind.
- Thank you for bringing {name}.
- I'll look after {name}.
- Oh, {name}. I appreciate it.

#### `gift_refused`
> Gift refused during the lockout after the trade budget runs out. Not about the item — it's about the pace.

- Oh... wait, please. One at a time.
- I am still taking in the last gift. Could we pause?
- Um... just a little slower, please.
- Please give me a moment before another one.
- I do appreciate it. I just cannot keep up right now.
- Oh, that is very kind... but one at a time, alright?
- Could we wait a little? I do not want to rush through them.
- I am still holding the last one. Just a second...
- Please, a small pause. I promise I am not upset.
- That is a lot all at once... may we slow down?
- I want to give each present proper attention.
- Um... later? Just until I have had a moment.
- You are being so generous. I just need a little time.

#### `mood_afraid`

> Block 1 — Afraid. Fires on high fear. Humour as a shield, eyes on the exits.

- I-is that close? Please tell me it isn't.
- Could we go somewhere safer?
- I don't like that sound...
- Please stay where I can see you.
- I think something is nearby. I hope I'm wrong.
- Um... maybe we should leave.
- I'm scared. Sorry.
- Could you... stand a little closer?
- I don't think I can go first...
- Could we wait until it's quiet?
- I wish I weren't so easily frightened.
- Please don't make me look in there.

#### `mood_anxious`

> Block 2 — Anxious. Fires on high anxiety. Won't sit down, thinks out loud, contradicts himself.

- Sorry. Am I doing something wrong?
- I can't quite settle down...
- What if something goes wrong? No, that's silly.
- I should be calmer. I'm trying.
- Um... are we alright?
- I keep worrying. Sorry.
- Maybe I should stop talking...
- I hope I'm not bothering you.
- I keep thinking I did something wrong.
- Could you tell me if everything is alright?
- I should stop worrying... sorry.
- I don't know where to put all these thoughts.

#### `mood_attached`

> Block 8 — Attached. Fires on high affection, trust or relationship. Warm and still somehow wrong.

- It's nice when you're nearby...
- I feel safer with you here.
- Could I stay close? Please?
- Thank you for not leaving me behind.
- I don't mind being quiet together.
- I'm glad you're here. I mean... if that's alright.
- I like having you around.
- Please don't wander too far.
- It's easier to be brave when you're here.
- I hope I can keep travelling with you.
- I don't feel so alone beside you.
- Thank you for making room for me.

#### `mood_bored`

> Block 6 — Bored. Fires on high boredom. Has to invent a problem, because no stimulus is intolerable.

- Um... could we do something?
- Is there anything interesting nearby?
- I don't want to bother you, but I'm bored.
- Maybe we could look around?
- It's very quiet... not that quiet is bad.
- Could we go somewhere else?
- I wonder what there is to see.
- Sorry. I'm not very good at waiting.
- Maybe we could gather something together?
- Would you like to show me around?
- I could watch you build, if that's alright.
- I wonder if there's somewhere peaceful nearby.

#### `mood_curious`

> Block 7 — Curious. Fires on high curiosity. Asks, and notices things nobody asked him to notice.

- What's that? May I ask?
- I wonder how it works...
- Would it be alright if I looked closer?
- I've never seen that before. I think.
- Um... can I ask you something?
- That's interesting. A little scary, too.
- I want to know, but I'm nervous to touch it.
- Do you think it's safe to look?
- What's that little shape over there?
- Do you think it has a purpose?
- I want to look, but I'm a little afraid.
- Would you mind explaining it to me?

#### `mood_distant`

> Block 9 — Distant. The only low-axis block: fires on low relationship or low trust. Not anger; a wall put back up. Colder than block 3.

- You don't have to talk to me.
- I'll stay over here...
- Sorry. I just need a little space.
- It's alright. You can go ahead.
- I don't know what to say right now.
- Please don't worry about me.
- Maybe I'll feel better in a moment.
- I'll be quiet.
- I think I'll stay a little behind.
- I'm not ready to talk much.
- It's nothing you did. I just feel quiet.
- Please give me a little time.

#### `mood_downcast`

> Block 4 — Downcast. Fires on high sadness or resentment. Low, dragging, jokes that don't reach the end.

- It's alright... I think.
- Sorry. I'm feeling a little low.
- Could we sit quietly for a moment?
- I don't want to be a bother.
- I wish I felt braver.
- Maybe tomorrow will be easier.
- I'm trying not to feel sad.
- It's nothing... probably.
- I don't feel very brave today.
- Could you stay for a little while?
- I'm sorry I'm so quiet.
- I hope this feeling passes soon.

#### `mood_happy`

> Block 5 — Happy. Fires on high happiness. Showman off the leash, generous, nearly unbearable.

- Oh! I'm... I'm happy. That's all.
- This is nice! Sorry, I got excited.
- I didn't expect today to feel this good.
- Could we keep going? I'm enjoying this.
- Oh, that's wonderful!
- I feel brave today. A little.
- You're here, and... that's nice.
- I think I'm smiling. Is that alright?
- Oh! I think I did something right!
- I'm having a lovely time. Really.
- I didn't know I could feel this cheerful.
- Would it be silly to say I'm excited?

#### `mood_irritated`

> Block 3 — Irritated. Fires on high irritation, anger or frustration. Short, with the wire showing.

- Please stop. I don't like that.
- I'm not angry... just upset.
- Could you give me a moment?
- That wasn't very nice.
- I said no. Please listen.
- I'm trying to stay calm.
- I don't want to argue with you.
- Please don't do that again.
- I... I really don't like that.
- Please listen. I'm trying to be clear.
- I'm upset, even if I don't sound angry.
- Could you stop doing that, please?

#### `jester_summon`

> The three openings, one drawn at the end of the summoning performance. This is the Jester's first line in a player's life, and it replaces first_meeting.json for good: FirstMeeting is latched as done at birth, so the old introduction never runs. The first two open almost alike on purpose — 'this is the one' sizes you up in the third person, 'you're the one' speaks straight at you — and that difference has to survive translation.

- You... called me? Oh. Hello. I hope I'm not interrupting.
- Oh! You're the one who summoned me. Um... it's nice to meet you.
- I'm here. Sorry, I'm a little nervous. I'll do my best.
#### `jester_summon_bell`

> The line the Jester hands the Small Bell over with, three seconds after the opening. One line, fixed: it explains an item that appears in the same tick, so there is nothing to vary. Named apart from jester_bell.json, which is the replacement-bell pool, and from the ringing lines.

- Here... this little bell will let you call me. Just ring it whenever you'd like me nearby.
#### `jester_bell`

> The Jester hands the owner a replacement Small Bell after the old one is lost or thrown away. Rare and only fires when a bound owner has none, so it can afford to be a little pointed about it.

- Oh... you lost your bell. Here, take this one.
- I brought you another bell. Please be careful with it.
- Um, here's a replacement. It's alright, accidents happen.
- You need a new bell? I have one.
- Here you go. I hope this one stays safe.
- I thought you might need this.
- Please don't worry. You can use this one.
- A new bell... there. You can call me again.
- I found a spare. Well... here it is.
- Try to keep this one somewhere safe, alright?
- Oh, you don't have your bell. Take mine—no, wait, this one's for you.
- Here. I hope you didn't need to look for it for long.
- It's okay. I have another one.
- Please take this. You shouldn't be without a way to call me.
- There you are. A replacement bell.
#### `jester_death`

> The Jester's own death. 100% chance, no cooldown, past the silence floor. Two jobs at once: sell the moment, and tell the player he is coming back — a minute of silence reads as 'I lost him forever'. So the lines are light and none of them are goodbyes.

- Ow...
- Oh. That was unpleasant.
- I... need a minute.
- Please don't worry. I'll be back.
- That startled me.
- Um... is everything alright?
- I'll return soon. I promise.
- I don't like that happening.
- Just a little while...
- I'm not gone. Just... wait a moment.
- Oh dear.
- That was frightening.
- I'll be alright. I think.
- Please wait for me.
- I should be back soon.
- That wasn't very nice.
- I feel a little strange.
- One moment, please.
- I hope you aren't worried.
- I'll come back. I will.
- Sorry to disappear like that.
- It's only temporary.
- I need to put myself back together.
- Please don't leave yet.
- I'll find my way back.
- That was a lot.
- Oh... I don't like being away.
- Just sixty seconds. I can manage that.
- I think I'm okay.
- See you in a moment.
#### `jester_return`

> The Jester teleports back to the owner at the end of the minute. 100% chance, no cooldown, past the silence floor. Paired with the sound and the particles: the line is what makes the materialising read as him and not as a spawn.

- Oh! There you are. I'm back.
- I made it... are you alright?
- Sorry I took a moment.
- I'm here again. That's good, isn't it?
- Did you wait long?
- Oh, good. You're still here.
- I'm back. I think everything is alright.
- There you are... I was hoping you'd be here.
- I came back. Um... hello again.
- It's nice to see you.
- I hope you weren't worried.
- I'm alright. Really.
- Can we stay together now?
- Oh. Everything looks familiar.
- I'm here. Thank you for waiting.
- That was scary. I'm okay now.
- I found you again.
- Sorry. I didn't mean to worry you.
- I'm back... please don't go too far.
- H-hello again.
- I think I'm all in one piece.
- There. I'm here.
- I hope that doesn't happen again.
- You waited? Thank you.
- I'm glad to be back.
- Um... did you miss me?
- I came as quickly as I could.
- It's alright now.
- Shall we keep going?
- I'm here. It's okay.
#### `player_attack`

> The owner hits the Jester. 100% on the first blow, then a cooldown — the intent is unmistakable, so nothing is left to chance.

- Ow! What did I do?
- P-please don't hit me.
- That hurt...
- I'm sorry! Was it my fault?
- Please stop. I don't like that.
- Oh... why would you do that?
- I was only standing here.
- Could you be careful?
- I don't want to fight you.
- Please don't swing at me.
- Did I upset you?
- I'm trying to stay out of the way.
- That was frightening.
- I wish you wouldn't do that.
- Please... I'm not your enemy.
- I don't understand.
- Could we not do that again?
- I'm sorry, but that wasn't okay.
- Please listen when I say stop.
- I need a little space.
- That really hurt.
- I'm not going to hit you back.
- Why are you angry with me?
- I thought we were alright.
- Please put that away.
- I don't feel safe right now.
- Stop. Please.
- I mean it. Don't hit me again.
- I can't pretend that didn't hurt.
- I'm going to stay away for a bit.
#### `mob_attack`

> A mob hits the Jester. Only a 25% chance, because nothing chose to do it — a zombie gnawing on him all night is not twenty things worth saying.

- Ah! Get away!
- Oh no...
- Please don't bite me.
- I don't like that creature.
- Help? Please?
- Why is it coming closer?
- Go away!
- That startled me.
- I wish it would leave us alone.
- Please be careful.
- It's still there...
- I don't want it near me.
- Could we move away?
- Oh dear. Not again.
- I think it sees us.
- Please don't let it get closer.
- That was too close.
- I don't like its sound.
- Can we go now?
- I'm trying not to panic.
- It's following us.
- I don't think it likes me.
- Please stay nearby.
- I just want it to go away.
- That was frightening.
- Um... is it gone?
- I hope there aren't more.
- I can't look at it.
- Let's leave. Please.
- I feel even less safe with it so close.
#### `player_death`
> The owner dies. 100% chance, no cooldown. Merged from the two draft lists, minus the four lines they had in common.

- Oh... are you alright?
- Please come back soon.
- That looked painful.
- Oh no. I am sorry.
- I hope you can get back safely.
- Um... that did not go well.
- Are you okay? I know you cannot answer.
- I will wait here.
- Please be careful next time.
- That was scary to watch.
- I wish I could help more.
- Oh dear...
- I hope your things are safe.
- You will be alright. I think.
- I hope you can return safely.
- That was a close one... was it not?
- I was worried.
- It is okay. Try again when you are ready.
- I will not go far.
- Take your time.
- Oh... I hope you are somewhere safe.
- I hope that does not happen again.
- I did not know what to do.
- Please do not give up.
- I will stay here.
- That startled me.
- I hope you are not too upset.
- We can try again.
- I am worried about you.
- I will be waiting here.
- It is alright. Really.
- I believe you can do it.
- Maybe take a breath first.
- I will stay nearby.
- That was frightening.
- I hope you find your way back safely.
- Please be safe.
- I do not like when that happens.
- We will be alright.
- I will wait right here.
- Oh... I hope you are okay.
- I am here. Take all the time you need.

#### `ignored`

> His line went unanswered until the dialogue timed out. Sulking about being ignored — short, and never actually hurt.

- Um... did you hear me?
- It's alright if you're busy.
- Sorry. I'll be quiet.
- Oh... maybe not now.
- I can wait.
- Was that a bad time?
- You don't have to answer.
- I'll just stay here.
- Sorry for bothering you.
- Are you still there?
- I suppose you're busy.
- It's okay. Really.
#### `stared_at`

> The owner holds their crosshair on him, up close, for a few seconds. Only a 35% chance — a look might not have been meant for him at all.

- Oh... is something wrong?
- Um, can I help you?
- Why are you looking at me?
- Is there something on my face?
- Please don't stare too long.
- I... can see you looking.
- Did you need something?
#### `neutral`

> The resting pool — mysterious + funny + the jester touch + the silly ones. Fires whenever no mood axis stands out, which is the common case, so it is the most-heard pool in the mod and the biggest.

- Um... hello.
- Is it always this quiet?
- I thought I heard something.
- Could we stay near the light?
- Do you think it's safe here?
- I don't mind walking slowly.
- That sound was probably nothing.
- Are you sure we're going the right way?
- I have a question... never mind.
- It's nice when nothing is chasing us.
- Could we take a little break?
- I hope the weather stays like this.
- Was that supposed to move?
- I don't want to be in the way.
- Do you think that tree is safe?
- I wonder what's over there.
- Maybe we should be careful.
- I like this spot. It's quiet.
- Sorry. I was thinking.
- Are we lost? A little?
- I don't know what to say.
- Would you like me to stay here?
- I hope nothing surprises us.
- That looks... interesting.
- Can I ask you something?
- I think I heard footsteps.
- Maybe it was the wind.
- I don't really like caves.
- It's alright. I'm right here.
- Do you think it's going to rain?
- I hope we find somewhere safe.
- Oh. A flower.
- I wonder if it's dangerous.
- Could you walk a little slower?
- I don't want to get separated.
- This place is rather pretty.
- I think I'm getting used to this.
- Was that a chicken? Oh.
- I should probably say something.
- Um... never mind.
- It's okay to be quiet, isn't it?
- I like hearing the world around us.
- Please tell me if I'm in your way.
- I think we're doing alright.
- That was a very loud noise.
- I hope you're not cold.
- Could we look over there?
- I don't want to bother you.
- Maybe there's something nice nearby.
- I'll follow your lead.
- I feel a little braver today.
- Is it alright if I stay close?
- I think I saw something move.
- Let's be careful, please.
- Oh... that's a pretty colour.
- I don't know much about this place.
- I hope you're having a good day.
- Thank you for letting me come along.
- I think I heard a bird.
- We can take our time.
- I don't mind waiting with you.
- Everything seems alright for now.
- ...Hello?
- Hmm...
#### `favourite_eaten`

> Eating the item he's grown to prefer. The tone is recognition, not surprise — he already knows he likes it, and the point is that he says so. {item} arrives singular, so lines either lean on deixis or name it bare.

- Oh... {item}. Thank you. I really like this one.
- You remembered {item}? That's so kind.
- I was hoping for {item}. Thank you.
- {item}... I like it very much.
- Could I have another {item} sometime? Please?
- This is my favourite. Thank you.
- I'm glad it's {item}.
- You chose well. Um... thank you.
- {item} makes me feel better.
- I never get tired of {item}.
#### `favourite_missing`

> Hungry, and it's been a while since his preferred item. Takes the hunger line's slot. {item} arrives singular and there is no automatic pluralisation, so every line is built around the singular.

- Um... do we have any {item}?
- I could really use {item} right now.
- Sorry to ask, but... is there {item}?
- I've been thinking about {item}.
- I don't suppose you brought {item}?
- I'm hungry. {item} would be nice.
- Could we find some {item}, please?
- I miss having {item}.
- Would it be alright to look for {item}?
- I would feel better with {item}.
#### `biome_first`

> Walking into a biome for the first time, with the AI off. {name} is the readable biome name the prompt would have received ("Plains", "Snowy Taiga"), so the lines carry it as a proper noun.

- {name}... I've never been here. Is it safe?
- Oh. {name}. It's rather pretty, isn't it?
- This is {name}? I hope nothing scary lives here.
- {name}... should we look around?
- I've never seen {name} before.
- It's new to me. {name}, you said?
- Um... is {name} dangerous?
- {name}. I'll stay close.
- This place is unfamiliar. I hope that's alright.
- Oh, {name}. It's nice to see something new.
- I wonder what lives in {name}.
- Could we explore {name} carefully?
#### `biome_return`

> Walking back into a biome already spoken about, with the AI off. {name} is the readable biome name.

- {name} again... I know this place a little.
- We're back in {name}. That's comforting.
- Oh, {name}. I think I recognise it.
- It's {name} again. Maybe it'll be less scary now.
- I remember the way... I think.
- {name}. It's not so unfamiliar anymore.
- Back here? Alright. I'll follow you.
- {name} again. I hope it's quiet.
- I know this place a little better now.
- Oh... we're in {name} again.
#### `structure_first`

> Walking into a structure for the first time, with the AI off. Villages never reach here — they have their own pool. {name} is the readable structure name ("Jungle Temple", "Ancient City").

- A {name}? Um... should we go inside?
- I've never seen a {name} before.
- {name}... let's be careful, please.
- Is it safe to enter? I hope so.
- A new place. I wonder what's inside.
- Could you check for danger first?
- Oh. A {name}. I'll stay close.
- I don't know what to expect here.
- Maybe there's something useful inside.
- Let's not rush into the {name}.
- It's rather quiet here... too quiet?
- If you go in, I'll come too.
- A {name}... I hope it's safe.
- Is this {name}? It looks interesting.
- We found {name}. Should we look carefully?

#### `structure_return`

> Walking back into a structure already spoken about, with the AI off. {name} is the readable structure name.

- A {name} again. I think I know this place.
- We're back at the {name}. Is that alright?
- Oh... this place looks familiar.
- I hope it's safe this time.
- Back here? I'll stay close.
- The {name} again. Let's be careful.
- I think I know where to go.
- It's less frightening when it's familiar.
- Shall we look around again?
- Oh, it's this place. Alright.
- Back at {name}. I think I know it.
- {name} again... let's be careful.
- {name} again. I feel a little less nervous here.
- I think {name} is less frightening this time.

#### `village`

> Entering a village. Local, and the AI is suppressed for it — every other structure still goes to the model.

- Oh... people. That's nice.
- The villagers seem friendly. I hope.
- Could we be polite to them?
- I like how peaceful this place feels.
- Maybe we can rest here.
#### `weapon_sword`

> The owner draws a melee weapon. Split from the bow because the cooldown is per weapon type — drawing a sword after a bow should get its own line, not silence.

- Oh. A sword... are we in danger?
- Please be careful with that.
- I hope you know what you're doing.
- Um... should I stand back?
- That looks rather sharp.
#### `weapon_bow`

> The owner draws a ranged weapon. See weapon_sword — one pool per weapon type, matching the per-type cooldown.

- A bow? Please aim carefully.
- I hope you don't miss.
- Um... don't point that near me, please.
- Are you good at using that?
---

## Perguntas e respostas (`qna/`)

Tiers por nível de bond. `chain` são as falas para quando o jogador repete a mesma pergunta em sequência; `chain_high_bond` é anexada depois da chain com bond alto (high e max), e `chain_max_bond` depois dela só no bond máximo.

### `_generic`

> Pool generico de insistencia. Usado quando a corrente da pergunta acaba, ou quando ela nao tem corrente escrita. Trava na ultima fala.


**chain**

- Um... you have another question?
- I-I'll try to answer, but one at a time, please.
- You're very curious about me...
- I'm getting a little nervous. Could we stop for now?
- Please... that's enough questions.
### `are_you_hungry`


**low**

- A little...
- Um, maybe.
- I don't want to bother you.
- Do you have something?

**mid**

- Actually, yes. A little.
- I could eat, if that's alright.
- My stomach is a little empty.
- Do you have food with you?

**high**

- A little. Would you share something with me?
- I was hoping you'd ask...
- Yes, but please don't go out of your way.
- I feel better when we eat together.

**max**

- A little. Could we share some food?
- I like when you check on me.
- I'm alright. Thank you for worrying.
- Maybe just a little snack... with you nearby.
### `calm_down`


**low**

- I am calm... sorry.
- I'll try.
- Please give me a moment.
- I didn't mean to get upset.

**mid**

- Okay. I'll take a breath.
- I'm trying to calm down.
- Alright... I don't want to argue.
- Thank you for asking gently.

**high**

- I'll calm down. I trust you.
- Okay... I don't want to upset you.
- You're right. I need a moment.
- I'll try to settle down now.

**max**

- Alright. I'll listen to you.
- I feel calmer when you're here.
- Okay... thank you for being patient.
- I'll be alright. Stay nearby?

**chain**

- I'm trying...
- I heard you. Sorry.
- I know, I know. I just need a second.
- Please don't keep asking. I'm doing my best.
### `can_i_see_your_face`


**low**

- Oh... I'd rather not.
- Please don't ask me that.
- N-not yet.
- I'm sorry. No.

**mid**

- Maybe someday...
- I'm still nervous about that.
- Could we wait a little?
- I don't think I'm ready.

**high**

- I trust you, but... I'm still shy.
- Maybe if you ask gently.
- I'm thinking about it.
- Not yet. Please understand.

**max**

- ...Alright. I trust you.
- If it's you, I think I can.
- Okay... but please be gentle.
- I'm still nervous. But yes.
### `come_to_me`

> Come to me - ele ja esta ali; no bond alto a reclamacao vira promessa.


**low**

- Oh... alright.
- I'm coming. Please wait.
- D-do you need me?
- Okay. I'll be there.

**mid**

- I'm coming. Just a moment.
- You could come here too... but alright.
- Oh, you want me nearby?
- Alright. I'll follow you.

**high**

- Of course. I'm coming.
- I like being near you.
- You only have to ask... I'll come.
- I'm right here. Is this close enough?

**max**

- Always. I'll come when you call.
- I'm here. You don't have to ask twice.
- I feel better beside you.
- Coming... I'm glad you called.

**chain**

- I'm already coming...
- I-I heard you. The first time, too.
- You don't have to call so many times.
- I'm right here. Please stop worrying.
### `do_something_cool`


**low**

- M-me? I don't know how.
- Could you show me first?
- I'm not very good at that.
- Maybe... something small?

**mid**

- I'll try. Please don't laugh.
- Um... watch this, I guess.
- I can do something little.
- I hope this is alright.

**high**

- Alright... I'll try to be brave.
- I practiced? No— I mean, I'll try.
- Please look. I don't want to mess it up.
- I hope you think it's cool.

**max**

- For you? I'll do my best.
- Okay... I'm a little excited.
- I can try if you stay close.
- I hope I make you proud.

**chain**

- Another one? Oh...
- I don't have many tricks.
- I'm getting nervous with you watching.
- Please, that's all I can do for now.
### `good_boy`


**low**

- O-oh. Thank you...
- Y-you think so?
- I was just trying to help.
- Please don't tease me.

**mid**

- You really think so?
- That's... nice of you to say.
- I don't know what to answer.
- Um. Thank you.

**high**

- ...That makes me happy.
- You don't have to say that, but... thank you.
- I'm glad you're pleased with me.
- I-I'll try to keep doing well.

**max**

- Thank you. That means a lot coming from you.
- I feel a little braver when you say that.
- ...Could you say it again? Please?
- I'm glad I can make you happy.

**chain**

- A-again? Thank you.
- You're making me blush...
- I heard you. I really did.
- Please... you're going to make me hide.
### `goodbye`

> Goodbye - o jogador que se despede e nao vai a lugar nenhum.


**low**

- Oh. Goodbye, then.
- Please be careful.
- See you later...
- Alright. Take care.

**mid**

- Goodbye. I'll be here.
- Don't get lost, alright?
- See you soon, I hope.
- Take care of yourself.

**high**

- I'll miss having you nearby.
- Come back when you can.
- I'll be alright here. I think.
- Goodbye... be safe, please.

**max**

- I'll be waiting. Please come back safely.
- Goodbye. I'm glad we had this time.
- I'll be here when you return.
- Take care. You matter to me.

**chain**

- You're leaving already?
- Oh... alright. Goodbye again.
- I know, I know. You have to go.
- Please go safely. That's all I ask.
### `hello`

> Hello - para o jogador que aperta o botao trinta vezes. A fala normal 'Hello.' que abre o bloco no tooMuchQuestions.md ja esta no tier LOW e por isso nao se repete aqui.


**low**

- Oh. Hello.
- H-hi.
- Um... hello there.
- I wasn't expecting you.

**mid**

- Hello again. It's nice to see you.
- Oh, hi! Sorry, I got startled.
- Hello. How are you?
- I'm glad you're here.

**high**

- Oh! Hello. I was hoping you'd come by.
- It's nice to see you again.
- Hi... may I stay with you?
- Hello. You make things feel less scary.

**max**

- There you are! I'm happy you're here.
- Hello... I missed your company.
- Oh, good. We can be together.
- Hi. I'm always glad to see you.

**chain**

- H-hello again.
- You keep saying hello...
- I don't mind. I'm just shy.
- Hello. I'm still here, you know.
### `i_love_you`

> A corrente mais longa: quatro estagios do Jester ficando flustered ate entregar o jogo.


**low**

- Oh... that's kind of you.
- I... don't know what to say.
- Thank you. That's a lot.
- Um. I appreciate you.

**mid**

- You mean that? Thank you.
- That's very sweet of you to say.
- I care about you too... as my friend.
- I'm glad we're companions.

**high**

- I care about you too. I'm just shy saying it.
- You're important to me.
- Thank you for staying by my side.
- I feel safe with you.

**max**

- I care about you so much, as a friend.
- You're my closest companion.
- I'm not afraid to say it now. You're dear to me.
- Thank you for making me feel wanted.

**chain**

- Y-you said that again...
- I heard you. I really did.
- I don't know how to answer every time.
- Please... I care about you too. That's all I can say.
### `im_scared`


**low**

- I'm scared...
- Could you stay close?
- I don't like this.
- Please don't leave me here.

**mid**

- I feel safer when you're nearby.
- Could we go somewhere else?
- I'm trying not to panic.
- Please tell me it's alright.

**high**

- I'm frightened, but I trust you.
- Could I stay beside you?
- I know. I'm trying to be brave.
- Thank you for staying with me.

**max**

- I'm still scared, but I'm not alone.
- Please stay close until it passes.
- I trust you. I can do this.
- Thank you... I feel safer with you.

**chain**

- I know... I'm sorry.
- I'm trying to calm down.
- Please don't be upset with me for being scared.
- I just need you nearby. Please.
### `is_the_mask_important`


**low**

- Oh... yes.
- Please don't touch it.
- I'd rather not talk about it.
- It's important to me.

**mid**

- It is. I'm sorry, that's all I can say.
- Please don't take it off.
- I get nervous when people ask.
- Maybe I'll explain someday.

**high**

- Yes. I feel safer with it on.
- I trust you, but it's difficult to explain.
- Please be gentle about it.
- It means a lot to me.

**max**

- Yes... and I hope you can respect that.
- I might tell you more when I'm ready.
- I trust you not to take it from me.
- Thank you for understanding.
### `save_me`

> Save me - o Jester se irritando com o comando usado como botao de panico infinito.


**low**

- Please help me!
- I'm scared!
- Could you get me out of here?
- I don't know what to do!

**mid**

- Please... I need your help.
- Could you stay with me?
- I'm trying to get away.
- Thank you. I was frightened.

**high**

- I knew I could call you.
- Please help me. I trust you.
- I'm glad you're here.
- Could we leave together?

**max**

- Thank you for coming. I feel safe now.
- I knew you'd help me.
- Please stay until I'm alright.
- I'm okay... because you're here.

**chain**

- I'm sorry to ask again...
- I still need help.
- I don't think I can manage alone.
- Please, let's get somewhere safe.
### `sit_down`

> Sit down - o Jester reclamando de ser mandado sentar e conferido a toda hora.


**low**

- Oh... alright.
- Should I sit here?
- Okay. Sorry.
- I won't move.

**mid**

- Alright. I'll sit for a bit.
- Is this spot okay?
- I'll wait here, then.
- Please tell me when you're ready.

**high**

- Of course. I'll stay nearby.
- It's nice to rest with you.
- I'll wait right here.
- Take your time. I'm comfortable here.

**max**

- I'll wait as long as you need.
- I like being here with you.
- No rush. I'm not going anywhere.
- Just let me know when you're ready.

**chain**

- I'm still sitting...
- I haven't moved, I promise.
- You don't need to check on me.
- I'm right here. Really.
### `sorry`

> Sorry - a corrente perde a paciencia com o excesso de desculpas e termina emocional no bond alto.


**low**

- Oh... alright.
- It's okay. I think.
- Please don't worry.
- I forgive you.

**mid**

- You don't have to keep apologising.
- It's alright. Thank you for saying so.
- I was a little upset, but it's okay.
- We can move on.

**high**

- I forgive you. Please don't worry so much.
- It's alright. I know you didn't mean it.
- Thank you for caring enough to say sorry.
- We're okay. Really.

**max**

- You don't have to be afraid of making mistakes with me.
- I forgive you. You're important to me.
- It's alright. I trust you.
- Please don't carry that worry around.

**chain**

- It's okay...
- I know... you said it already.
- You really don't have to say sorry again.
- Please believe me. We're alright.
### `tell_me_a_joke`

> Tell me a joke - o repertorio esgotando; o estagio de bond alto vira carinho disfarcado.


**low**

- Um... why did the chicken cross the road? I-I don't know. To get to the other side.
- What do you call a sleeping bull? A bulldozer... sorry.
- Why was the math book sad? It had too many problems.
- What do you call a bear with no teeth? A gummy bear.

**mid**

- Why did the scarecrow win an award? Because he was outstanding in his field.
- What did one wall say to the other? I'll meet you at the corner.
- Why did the bicycle fall over? It was two-tired.
- What do you call cheese that isn't yours? Nacho cheese.

**high**

- Why did the computer get cold? It left its Windows open.
- What do you call a fish wearing a crown? A king fish.
- Why did the mushroom get invited? Because he was a fungi.
- What did the ocean say to the beach? Nothing. It just waved.

**max**

- Why did the moon skip dinner? It was already full.
- What do you call a pile of cats? A meowtain.
- Why did the book join the police? It wanted to go undercover.
- What's a skeleton's least favourite room? The living room.

**chain**

- A-another one? Alright...
- Um... why don't eggs tell jokes? They'd crack each other up.
- I hope that one was funny. Sorry if it wasn't.
- That's all I can think of. Please don't make me do another.
### `thank_you`


**low**

- Oh... you're welcome.
- It was nothing.
- Oh... you don't have to thank me.
- I'm glad I could help.

**mid**

- You're welcome. I'm happy to help.
- Oh, thank you for saying that.
- It really wasn't any trouble.
- I'm glad it helped.

**high**

- You're welcome. I like helping you.
- You don't need to thank me, but... I like hearing it.
- I'm glad I could do something right.
- Anytime. If you need me.

**max**

- You're very welcome. I'm glad I can be here.
- Helping you makes me feel useful.
- You matter to me. Of course I'd help.
- I'm happy I could make things easier.

**chain**

- You already thanked me...
- Really, it was alright.
- You're making me feel shy again.
- Please, you don't owe me thanks.
### `what_are_you`


**low**

- I'm... Jester.
- I don't really know how to explain.
- Something small, I think.
- Please don't be upset with me.

**mid**

- I'm your companion. I think.
- A Jester... that's what I'm called.
- I'm still figuring it out.
- Is that an alright answer?

**high**

- I'm Jester. I'm glad you asked gently.
- I'm your little companion.
- I suppose I'm someone who likes staying near you.
- I don't know everything about myself yet.

**max**

- I'm Jester, and I'm glad I get to be your companion.
- I'm someone who trusts you.
- I may be strange, but I'm still me.
- I'm your friend. I hope that's enough.
### `who_are_you`


**low**

- Oh... I'm Jester.
- Just... someone who was summoned.
- I don't know what else to say.
- Please don't make me explain.

**mid**

- I'm Jester. It's nice to meet you properly.
- Your companion, if you'll have me.
- I'm a little shy. Sorry.
- I suppose we'll get to know each other.

**high**

- I'm Jester. I like being around you.
- I'm your companion, and I trust you.
- Someone who feels safer with you nearby.
- I think... I can call you a friend.

**max**

- I'm Jester. Your friend, if you'll let me be.
- I'm someone who feels at home beside you.
- I trust you more than I thought I could.
- I'm glad you know me. Really.
### `youre_funny`


**low**

- I am? Oh... thank you.
- I-I wasn't trying to be...
- R-really? You think so?
- Sorry. I don't know what to say.

**mid**

- Oh, good. I'm glad you laughed.
- Really? That's nice of you.
- I was hoping that would be funny.
- Thank you... I think.

**high**

- You really think I'm funny?
- That makes me happy.
- I'm glad I made you laugh.
- Maybe I can try another one.

**max**

- I like making you laugh.
- Your laugh makes me feel brave.
- I'm glad you enjoy my little jokes.
- Maybe I'm not so bad at this after all.

**chain**

- Again? You really think so?
- Oh... thank you.
- I'm glad you laughed.
- Please don't make me tell another one right away.
