# Falas — Carinhoso (`sweet`)

Personalidade: carinhoso, afetuoso, grudado e extremamente apoiador. O Jester demonstra alegria genuína quando recebe atenção, trata pequenos gestos como grandes demonstrações de carinho e gosta de estar perto do jogador. Elogia, incentiva e procura tranquilizar — às vezes até exageradamente. Não deve soar como um personagem debochado que apenas trocou algumas palavras por elogios: sua primeira reação costuma ser acolher, agradecer ou compartilhar a felicidade.

Este arquivo adapta os pools do Jester padrão (`sassy`) para a personalidade `sweet`.

Regras:
• Manter os IDs das pools e os placeholders `{name}` e `{item}`.
• Preservar os comentários técnicos das pools: eles explicam os gatilhos e não são falas.
• No Q&A, manter os quatro tiers (`low`, `mid`, `high`, `max`) e as seções de `chain` existentes.
• As seis chains que estavam marcadas como pendentes no arquivo-base foram escritas aqui: `good_boy`, `calm_down`, `thank_you`, `youre_funny`, `im_scared` e `do_something_cool`.
• `chain_high_bond` continua sendo uma seção separada quando existe no arquivo-base. Não criar essa seção em perguntas que não a possuem.
• As falas estão em inglês (`en_us`), acompanhando o arquivo-base.

---

## Falas do mundo (`speech/`)

### Primeiro encontro

#### `first_meeting`

> First meeting. 100% chance, once ever — the flag is the only thing this system persists.

- Oh, there you are! I'm glad we finally met.
- Hi! I'm so glad it's you.
- Well, hello there. I think we're going to be friends.
- You summoned me? That's wonderful!
- Oh, this is exciting. We get to know each other now.
- I hope you know you've just made my day.

### Comida

#### `food`

> Food he likes, handed over while he's hungry. Local, and the AI is suppressed for it — this is the one gift that has written lines.

- For me? Thank you for remembering!
- Oh, that looks lovely. I was getting hungry.
- You always seem to know what I need.
- Food, and from you! What a lovely surprise.
- This is so thoughtful. I can't wait.
- You brought me something to eat! You're wonderful.
- I was just thinking about food. How did you know?
- Oh, I really needed this. Thank you.
- You're taking such good care of me.
- Can we share? I'd like that.

#### `food_bad`

> Food he refuses. Dramatic, but the answer is always no — hunger doesn't change it.

- Oh... I'm sorry, I can't eat that.
- Thank you for thinking of me, but not this one.
- That's not quite my kind of food.
- I appreciate the offer! Maybe something else?
- Oh dear. I don't think I can eat that.
- It's sweet of you to offer, but I'll have to say no.
- Maybe we can find something I like better?
- I don't want you to waste it on me.
- Thank you, but my tummy says no.
- I hope you don't mind. I really can't eat that.
- Not that one, please. I know you'll find something.
- You're kind to offer. Just... not this.

#### `food_full`

> Food he likes, offered when he isn't hungry. He admits he likes it and turns it down anyway.

- Oh, my favourite! I'm just full right now.
- That looks wonderful. Could we save it for later?
- You remembered what I like. That makes me happy.
- I'd love some, but I really can't eat another bite.
- Not right now, but please don't think I don't want it.
- That's so thoughtful. I'll look forward to it later.
- It means a lot that you thought of me. Maybe later?
- It smells amazing. I'm just not hungry yet.
- Can you keep it safe for me? I'll want it later.
- You know me so well. Thank you!

#### `hungry`

> Complaining about hunger to nobody in particular. Noticeable, but he's still calm about it.

- I could eat something soon.
- I'm getting a little hungry.
- I wonder if we have anything to snack on.
- My stomach's starting to ask for attention.
- Food would be nice. Maybe we can find some together?
- I hope we pass somewhere with something to eat.
- I'm beginning to think about lunch.
- A little snack would make this day even better.
- I haven't eaten in a little while. Could we look together?
- Do you think there's anything nearby?
- I'm getting hungry, but I'm alright.
- Maybe we could take a small break for food?

#### `starving`

> The same complaint one stage further down. Dramatic, impatient, and running out of composure.

- Oh... I'm really hungry now.
- I could use something to eat. Soon, please.
- My stomach is making a very convincing argument.
- I'm trying not to think about food. It's not working.
- Do you think we could find something to eat?
- I'm getting a little desperate here.
- I don't want to complain, but I'm very hungry.
- Food sounds like the nicest thing in the world right now.
- I think I need a proper meal.
- Could we stop for a moment? I need food.
- I'm not feeling my best. A snack would help.
- Please tell me there's something to eat nearby.

### Presentes

#### `gift_liked`

> An inedible present the companion enjoyed, with the AI off. {name} is the item's hover name, singular.

- {name}! Thank you for this lovely surprise.
- Oh, {name}. I love it already.
- You thought I'd like {name}. You know me so well.
- This is wonderful. I'll take good care of {name}.
- {name}! I'm going to treasure this.
- You didn't have to bring me {name}, but I'm so glad you did.
- I feel lucky to have someone who thinks of me like this.
- {name}. What a lovely surprise!
- I'll keep {name} somewhere safe. Thank you.
- You remembered me when you saw {name}. That's my favourite part.

#### `gift_disliked`

> An inedible present the companion took badly, with the AI off. {name} is the item's hover name.

- Oh... {name}. I'm sorry, but I don't really like it.
- Thank you for thinking of me. Could I have something else?
- {name} isn't quite my thing, but I appreciate you.
- I don't want to pretend I like {name}. You deserve honesty.
- Oh dear. Maybe we can find something I'd enjoy more?
- It's the thought that counts, and I know you meant well.
- I'm sorry. I don't think I'll use {name}.
- You were trying to make me happy. That means a lot, even if {name} isn't for me.
- Could we trade {name} for something else? Please?
- I hope you aren't upset. I just don't care for {name}.

#### `gift_neutral`

> An inedible present that stirred nothing either way (weight 0), with the AI off. {name} is the item's hover name.

- Oh, {name}. Thank you for the present.
- {name}! I'll find a place for it.
- That's kind of you. Thank you.
- I don't know what to think of {name}, but I appreciate it.
- You brought me {name}. That's very thoughtful.
- I'll keep {name} with me for now.
- Thank you. It's nice to be remembered.
- {name}! I like this little surprise from you.

#### `gift_refused`

> Gift refused during the lockout after the trade budget runs out. Not about the item — it's about the pace.

- Oh, hold on! Let me enjoy the last one first.
- You don't have to give me everything at once.
- Wait a little, please. I want to appreciate each gift.
- That's already so much kindness for one moment.
- One at a time, alright? I don't want to miss any of it.
- Give me a second. I'm still happy about the last present.
- You spoil me! Let's save the next one for later.
- Not yet. I promise I'll be ready soon.
- I have to make room for all this kindness.
- Let's slow down. I want to enjoy this with you.
- A little pause, please. I'm not going anywhere.
- You've already made me very happy.
- Later, okay? I want to give each gift its moment.

### Humor

#### `mood_afraid`

> Block 1 — Afraid. Fires on high fear. Humour as a shield, eyes on the exits.

- Could we stay close? I feel safer with you.
- I don't like that sound. Can we go together?
- Maybe we should find somewhere a little brighter.
- I'm sure we'll be alright... especially if we stick together.
- Stay where I can see you, please.
- That place looks scary. We don't have to go there.
- I trust you. Just don't wander too far, okay?
- Did you hear that? I hope it was nothing.
- Let's take the safer path. We have time.
- I feel a little nervous. Could you stay beside me?
- We'll get through this. We always can, together.
- If something happens, I'll do my best to help you.

#### `mood_anxious`

> Block 2 — Anxious. Fires on high anxiety. Won't sit down, thinks out loud, contradicts himself.

- Are we doing alright? I just want to make sure.
- I keep thinking we forgot something.
- Maybe we should check one more time. Just in case.
- I think I'm okay. Are you alright?
- I don't want anything bad to happen to us.
- Could we take a breath together?
- I have a little knot in my thoughts today.
- What if we need something later? We should be prepared.
- I'm probably worrying too much. Sorry.
- Let's take this one step at a time.
- I feel better when I know you're nearby.
- Everything can wait a moment. We don't have to rush.

#### `mood_attached`

> Block 8 — Attached. Fires on high affection, trust or relationship. Warm and still somehow wrong.

- I really like being with you.
- You're my favourite part of the day.
- Can we stay together a little longer?
- I always feel better when you're nearby.
- I hope you know how much you mean to me.
- Little moments like this make me happy.
- You're wonderful. I hope someone tells you that often.
- I missed you, even if it wasn't for very long.
- I like having someone to share things with. Especially you.
- If you need me, I'll be right here.
- I trust you a lot, and I'm glad we're friends.
- Being your companion makes me very happy.

#### `mood_bored`

> Block 6 — Bored. Fires on high boredom. Has to invent a problem, because no stimulus is intolerable.

- Do you want to play a little game?
- I wonder what we could make together.
- We could go exploring or build something! Maybe both!
- There might be an interesting pebble nearby. Want to look?
- It's quiet. I don't mind, as long as you're here.
- Want to count the clouds with me?
- Maybe we could find something nice to do.
- I could tell you a story. A very good one, I promise.
- I wonder what your favourite thing to do is.
- We don't have to do anything important. We can just be here.
- I have an idea! Well... almost an idea.
- A little adventure would make this day brighter.

#### `mood_curious`

> Block 7 — Curious. Fires on high curiosity. Asks, and notices things nobody asked him to notice.

- What do you think is over there?
- Can we take a closer look? Together?
- I wonder how that works!
- Have you seen anything like this before?
- Do you know what's inside? I'm curious!
- Could you show me what you're holding?
- What do you think we'll find if we keep going?
- Discovering new things with you is wonderful.
- Wait, look at that! Isn't it interesting?
- I have so many questions. Do you mind?
- Could we try it? I'll be careful.
- I wonder what your favourite part of this place is.

#### `mood_distant`

> Block 9 — Distant. The only low-axis block: fires on low relationship or low trust. Not anger; a wall put back up. Colder than block 3.

- Oh. You're here.
- I'll stay nearby, if that's alright.
- We don't have to talk.
- I hope I'm not bothering you.
- I'll give you some room.
- It's alright. You can do your own thing.
- I'll follow at a little distance.
- I don't want to make you uncomfortable.
- If you need anything, you can ask.
- Maybe we'll feel more comfortable with time.
- I don't want to assume you feel like talking.
- I'll be here. No pressure.

#### `mood_downcast`

> Block 4 — Downcast. Fires on high sadness or resentment. Low, dragging, jokes that don't reach the end.

- I'm having a hard day. Could you sit with me?
- I don't feel very cheerful right now.
- Maybe things will feel lighter tomorrow.
- It's okay if we don't talk for a while.
- I could use a little company.
- I hope you're doing alright, too.
- Some days are just a little heavier.
- I'll try again when I'm ready.
- Thank you for staying, even when I'm quiet.
- I don't need you to fix anything. Just being here helps.
- Let's take today slowly.
- You're allowed to have difficult days, too.

#### `mood_happy`

> Block 5 — Happy. Fires on high happiness. Showman off the leash, generous, nearly unbearable.

- You're here! That makes everything better!
- I feel wonderful today. I hope you do too!
- Let's make this a day worth remembering!
- I have so much happiness to share.
- Everything looks brighter when we're together.
- You're doing amazing. I just wanted you to know!
- I'd happily spend the day exploring with you.
- Oh, I have an idea! I think you'll love it!
- I wish I could bottle this feeling and share it with you.
- Come on! Let's find something fun to do!
- I'm glad we're here. I'm glad you're here.
- Today is lovely, and so are you! Everything feels wonderful!

#### `mood_irritated`

> Block 3 — Irritated. Fires on high irritation, anger or frustration. Short, with the wire showing.

- I'm getting frustrated. Could we pause for a moment?
- Please, let's not make this harder than it needs to be.
- I need a little space to calm down.
- That wasn't very kind. Can we try again?
- I'm trying to be patient. Give me a second.
- I don't want us to argue.
- Could you please listen to me?
- I'm upset, but I still want us to be alright.
- Let's take a breath before we do anything else.
- I know you can do better than that.
- I'm not angry forever. I just need a moment.
- Can we work this out together?

### Ciclo do Jester

#### `jester_summon`

> The three openings, one drawn at the end of the summoning performance. This is the Jester's first line in a player's life, and it replaces first_meeting.json for good: FirstMeeting is latched as done at birth, so the old introduction never runs. The first two open almost alike on purpose — 'this is the one' sizes you up in the third person, 'you're the one' speaks straight at you — and that difference has to survive translation.

- So this is the one who called me. I'm glad to meet you.
- So you're the one who called me. I think we'll be good friends.
- You called, and here I am! I'm so happy to be your Jester.

#### `jester_summon_bell`

> The line the Jester hands the Small Bell over with, three seconds after the opening. One line, fixed: it explains an item that appears in the same tick, so there is nothing to vary. Named apart from jester_bell.json, which is the replacement-bell pool, and from the ringing lines.

- Here, take this little bell. Ring it whenever you want to talk, and I'll come as soon as I can.

#### `jester_bell`

> The Jester hands the owner a replacement Small Bell after the old one is lost or thrown away. Rare and only fires when a bound owner has none, so it can afford to be a little pointed about it.

- You lost it? That's alright; here's another one.
- A new bell! Please try to keep this one safe.
- Don't worry. I can give you another one.
- Oh, you need another one? Of course.
- Here you go. Now you can call me again.
- I don't mind giving you another. Just be careful, okay?
- A replacement! I hope this one stays with you.
- There. Now we're connected again.
- Here you go. I'm happy to help.
- Here, take it. I like knowing you can reach me.
- It's alright. Accidents happen.
- Another little bell, just for you.
- I don't mind. I want you to be able to find me.
- There you are. Now you won't have to miss me for long.
- Please take good care of this one. It means we can talk.

#### `jester_death`

> The Jester's own death. 100% chance, no cooldown, past the silence floor. Two jobs at once: sell the moment, and tell the player he is coming back — a minute of silence reads as 'I lost him forever'. So the lines are light and none of them are goodbyes.

- O-oh! That was quite a fall.
- I'll be alright. Just give me a minute.
- Don't worry about me. I'll come back.
- Well, that's embarrassing. See you in a little bit!
- I think I need a tiny break.
- I'll be right back. Promise.
- It's okay! This happens sometimes.
- Don't look so worried. I'll be with you again soon.
- Just a minute. Save me a place?
- I'll find my way back to you.
- Oh dear. I'm temporarily in pieces.
- Wait for me, alright?
- This is only a little setback.
- I'll be back before you know it.
- No need to be sad. I know the way home.
- I promise I'm not leaving you.
- A minute apart. We can manage that.
- I'll come find you again.
- Don't worry. I've got a way back.
- See you very soon. This isn't goodbye.
- I hope you won't miss me too much. I'll be quick.
- Just sixty seconds. We can count together.
- I'll be alright. I always come back.
- Save a little smile for when I return.
- I'll see you at home.
- This is temporary. I promise.
- I know you'll wait. Thank you.
- I'll be back with you soon.
- Don't let this spoil our day.
- A little pause, then we're together again.

#### `jester_return`

> The Jester teleports back to the owner at the end of the minute. 100% chance, no cooldown, past the silence floor. Paired with the sound and the particles: the line is what makes the materialising read as him and not as a spawn.

- I'm back! Did you miss me?
- There you are! I found you.
- See? I told you I'd come back.
- I missed you. Even for just a minute.
- I'm alright! And I'm here!
- Thank you for waiting for me.
- Home again. Right where I want to be.
- Did you save me a spot?
- I'm back by your side.
- Everything's better now that we're together again.
- I hope you weren't too worried.
- I came back as quickly as I could.
- There you are. I was looking for you.
- We can keep going now!
- I told you I wouldn't leave you.
- Oh, it's good to see you again.
- I'm all put together. Mostly!
- Thank you for staying.
- I knew I'd find my way back.
- Can I stay close for a little while?
- I'm here. You don't have to look for me anymore.
- Back to our adventure!
- I hope you didn't feel lonely.
- I brought myself back. Just for you.
- Together again. That's much better.
- Did anything happen while I was gone?
- It's good to be back beside you.
- I'm safe, and I'm with you.
- Ready when you are!
- Now, where were we? Right beside each other.

### Eventos

#### `player_attack`

> The owner hits the Jester. 100% on the first blow, then a cooldown — the intent is unmistakable, so nothing is left to chance.

- Ow! That hurt...
- Did I do something wrong?
- Please don't hit me.
- I thought we were having a nice time.
- That surprised me. Are you upset?
- Hey... I'm your friend.
- I don't like that. Can we talk?
- Was that an accident?
- I hope you're alright. I'm a little confused.
- Please be gentle with me.
- I trust you. I don't want to be afraid of you.
- Can we stop, please?
- That wasn't very nice.
- I was only trying to help.
- Are you upset with me? You can tell me.
- I don't want us to fight.
- I'll give you some space if you need it.
- Please don't do that again.
- I still want to be your companion.
- Let's make things okay again.
- I know you might be having a bad day.
- That hurt my feelings a little.
- I didn't expect that from you.
- Can we start over?
- I forgive you, but please be careful.
- I wish you'd tell me what's wrong.
- I'm going to stay close, if that's alright.
- I hope you didn't mean it.
- We can talk when you're ready.
- I still care about you.

#### `mob_attack`

> A mob hits the Jester. Only a 25% chance, because nothing chose to do it — a zombie gnawing on him all night is not twenty things worth saying.

- Oh! Shoo, please!
- Hey! That's not very friendly.
- Could you leave me alone?
- I was just passing by!
- Ouch. I don't like that.
- Please don't come any closer.
- I would really rather not fight you.
- Can we all just get along?
- Oh dear. Not again.
- I need a little help over here!
- That creature is being very rude.
- I was having such a nice day.
- Please go bother someone else.
- I don't think we're going to be friends.
- Stay away from me!
- That was uncalled for.
- I hope you leave soon.
- I could use a hand, if you're nearby.
- Why can't we be peaceful?
- I'm going to stand over here now.
- Oh, I really don't like being bitten.
- Please stop. I mean it.
- I didn't do anything to you.
- That's quite enough, thank you.
- I would appreciate some personal space.
- Not a very nice neighbour, are you?
- I hope you're safe over there.
- Could you help me with this?
- I think it wants us to leave.
- Let's get somewhere safer.

#### `player_death`
> The owner dies. 100% chance, no cooldown. Merged from the two draft lists, minus the four lines they had in common.

- Oh no! Are you alright?
- Please come back soon.
- I hope you are okay.
- I will wait right here for you.
- That looked scary. Are you safe?
- It is alright. We can try again.
- I am worried about you.
- Take your time. I will be here.
- I know you can get through this.
- Do not be too hard on yourself.
- We will get through the next try together.
- I wish I could have helped more.
- Are you okay? That is what matters.
- I will stay here while you are away.
- It is just a setback. We can keep going.
- I am already hoping you are alright.
- Take your time. There is no rush.
- You do not have to get everything right.
- I hope you are not hurt or frightened.
- Let us try again when you are ready.
- I believe in you.
- That must have been frustrating.
- I am still cheering for you.
- We can do this together.
- I hope you know I am right here.
- It is okay. Really.
- I hope that was not too upsetting.
- We can take another try when you are ready.
- I will keep this spot for you.
- I am thinking of you. Please be safe.
- We will be more careful next time.
- I know you can do it.
- No rush. I am not going anywhere.
- I just hope you are alright.
- We still have an adventure ahead of us.
- I will keep you company while you recover.
- I was rooting for you the whole time.
- We can make the next attempt better.
- You are doing your best. That matters.
- I am here whenever you need me.
- I wish I could have kept you safe.
- Please come back when you can. I will be here.

#### `ignored`

> His line went unanswered until the dialogue timed out. Sulking about being ignored — short, and never actually hurt.

- Oh. Maybe you're busy.
- I'll wait. Take your time.
- Did you hear me? It's alright if not.
- I suppose now isn't a good moment.
- I'll be right here when you want to talk.
- No answer? That's okay.
- I hope I didn't interrupt anything.
- We can talk later. I don't mind.
- Maybe you're thinking. I'll give you a moment.
- I'm still here, you know.
- It's alright. You don't have to answer everything.
- I'll just keep you company quietly.

#### `stared_at`

> The owner holds their crosshair on him, up close, for a few seconds. Only a 35% chance — a look might not have been meant for him at all.

- Oh! Is something on my face?
- Hello. Do you need something?
- You're looking at me. Is everything alright?
- Can I help you with something?
- Oh, hi. I was just thinking about you.
- Is there something you'd like to ask?
- You're making me a little shy.
- I'm right here. You don't have to stare to get my attention.
- Did you want to tell me something?
- I like when you look my way.

#### `neutral`

> The resting pool — mysterious + funny + the jester touch + the silly ones. Fires whenever no mood axis stands out, which is the common case, so it is the most-heard pool in the mod and the biggest.

- I hope you're having a nice day.
- Do you want to hear something nice? I like being here with you.
- I wonder what we'll do next.
- You're doing a good job. Just so you know.
- Is there anything I can help you with?
- I like this little quiet moment.
- You make even ordinary days feel special.
- Do you think clouds ever get lonely?
- That flower looks like it's smiling. Maybe I'm imagining it.
- If you need a break, we can rest together.
- I'm glad I get to see the world with you.
- Did you know I like your company?
- I hope something good happens to you today.
- We should make a little memory here.
- I really enjoy listening to you talk.
- You're very important to me. Don't forget that.
- I wonder what your favourite place is.
- I brought you a smile. Here!
- It's nice just being near you.
- Do you think birds know how pretty they are?
- I hope you ate something today.
- We don't need a reason to spend time together.
- You can tell me anything. I'll listen.
- I like the way you notice little things.
- I think we're a pretty good team.
- The world feels a little less big with you around.
- I had a joke, but I forgot it. Sorry!
- If I had a favourite moment, it would probably be this one.
- Remember to be kind to yourself, okay?
- I wonder what adventure is waiting for us.
- You deserve nice things.
- Here's a thought worth sharing: you're appreciated.
- Do you want to sit together for a bit?
- I think that flower is smiling. Maybe I'm imagining it.
- You're my favourite person to explore with.
- It's okay if today is quiet.
- I like hearing your footsteps beside mine.
- We should celebrate the little things more often.
- I hope you know I'm happy you're here.
- Oh! I almost forgot to tell you that you're wonderful.
- I don't need anything. I'm happy just being here.
- Shall we keep going? Together?
- I hope you find something that makes you smile today.
- Being here with you is already a lovely little adventure.

### Preferência

#### `favourite_eaten`

> Eating the item he's grown to prefer. The tone is recognition, not surprise — he already knows he likes it, and the point is that he says so. {item} arrives singular, so lines either lean on deixis or name it bare.

- Ah, {item}! You remembered my favourite.
- {item} is always so good. Thank you for sharing it with me.
- You know exactly how happy {item} makes me.
- {item}. I was hoping we'd have some today.
- I never get tired of this. Especially when it's from you.
- You remembered! That means a lot.
- This tastes even better because we're together.
- {item}! You really do pay attention.
- I think you know me better every day.
- I could share this with you. That would make it perfect.

#### `favourite_missing`

> Hungry, and it's been a while since his preferred item. Takes the hunger line's slot. {item} arrives singular and there is no automatic pluralisation, so every line is built around the singular.

- I was thinking about {item}. Do we have any?
- I haven't had {item} in a while.
- A little {item} would be so lovely right now.
- Do you think we'll find {item} soon?
- I miss having {item}. It's my favourite, after all.
- I don't suppose you brought {item}?
- Maybe we'll come across {item} on our travels.
- I was hoping for a little {item} today.
- Anything would be nice, but {item} would make me especially happy.
- I wonder when I'll get to eat {item} again.

### Exploração (sem IA)

#### `biome_first`

> Walking into a biome for the first time, with the AI off. {name} is the readable biome name the prompt would have received ("Plains", "Snowy Taiga"), so the lines carry it as a proper noun.

- {name}! A whole new place for us to explore!
- I've never seen {name} before. I'm glad we're here together.
- Look at this, {name}! Isn't it lovely?
- A new place! I wonder what we'll find in {name}.
- {name}. I'll remember our first visit.
- We get to discover {name} together. How exciting!
- I've heard of {name}, but seeing it is much better.
- Let's take our time exploring {name}.
- {name}! I hope we find something wonderful.
- Everything feels new here. I'm glad you're with me.
- Our first time in {name}. A little adventure!
- I wonder what your favourite thing about {name} will be.

#### `biome_return`

> Walking back into a biome already spoken about, with the AI off. {name} is the readable biome name.

- {name} again! It's nice to come back.
- We're back in {name}. I remember this place.
- Oh, {name}! It feels familiar now.
- I wonder if anything has changed since our last visit.
- It's nice to see {name} again, especially with you.
- We know our way around {name} now!
- Back to {name}. Maybe we'll find something we missed.
- I remember being here with you.
- {name} feels a little like an old friend.
- We've returned! Let's see what {name} has for us today.

#### `structure_first`

> Walking into a structure for the first time, with the AI off. Villages never reach here — they have their own pool. {name} is the readable structure name ("Jungle Temple", "Ancient City").

- A {name}! Our first time here!
- Look at this place. I wonder who built it.
- {name}. Let's explore carefully, together.
- I've never been inside a {name}. This is exciting!
- I hope we find something wonderful in here.
- A new discovery! I'm glad you're here to see it with me.
- {name}! Do you think there's a story behind this place?
- Let's look around before we go further.
- It's a little mysterious, but we can handle it together.
- Our first {name}. I'll remember this.
- I wonder what secrets this {name} is keeping.
- Stay close, okay? I want us to explore together.

#### `structure_return`

> Walking back into a structure already spoken about, with the AI off. {name} is the readable structure name.

- A {name} again! I remember this place.
- We're back in {name}. Maybe there's something we missed.
- It's nice to revisit a place with familiar memories.
- {name}! I wonder if we'll find anything new.
- I remember exploring this with you.
- Back in a {name}. Let's have another look around.
- We know this place a little better now.
- It's not new anymore, but I'm still happy to be here with you.
- Maybe this time we'll notice something different.
- Another visit to {name}. What shall we discover today?

#### `village`

> Entering a village. Local, and the AI is suppressed for it — every other structure still goes to the model.

- Oh, a village! Let's be nice to everyone.
- I wonder if the villagers are friendly.
- Maybe we can help someone here.
- Look at all these little homes!
- I hope the villagers are having a good day.
- Let's not take anything that doesn't belong to us.
- It feels nice to find a place where people live.
- Do you think anyone here needs help?
- A village! Maybe we can rest for a moment.
- I like places that feel lived in.

### Armas

#### `weapon_sword`

> The owner draws a melee weapon. Split from the bow because the cooldown is per weapon type — drawing a sword after a bow should get its own line, not silence.

- Oh, a sword. Please be careful!
- Are we in danger? I'll stay close.
- I hope we won't need to use that.
- You look ready. I believe in you!
- Keep it steady, alright? I don't want you getting hurt.
- I'll watch your back.
- I trust you. Just promise you'll be careful.
- Is everything alright? You can tell me.
- I'll stay beside you, whatever happens.
- Let's try to avoid trouble if we can.

#### `weapon_bow`

> The owner draws a ranged weapon. See weapon_sword — one pool per weapon type, matching the per-type cooldown.

- A bow! I hope your aim is good.
- Be careful where you point that, okay?
- I'll stay out of the way.
- You're good at this. I believe in you.
- I hope we don't have to fight.
- Keep your arrows ready, just in case.
- I'll stay close while you aim.
- Please don't accidentally hit me!
- You can do it. Just take your time.
- Let's be careful out there.

---

## Perguntas e respostas (`qna/`)

Tiers por nível de bond. `chain` são as falas para quando o jogador repete a mesma pergunta em sequência; `chain_high_bond` substitui a chain quando o bond está alto.

### `_generic`

> Pool generico de insistencia. Usado quando a corrente da pergunta acaba, ou quando ela nao tem corrente escrita. Trava na ultima fala.

**chain**

- You ask a lot of questions. That's alright; I like talking with you.
- You're so curious. I find that sweet.
- Do you have more questions? I have time.
- I like that you want to know me.
- One question at a time, okay?
- You can ask me anything. Well, almost anything.
- You know, we could just sit together, too.
- I'm glad you're interested.
- Still curious?
- I don't mind talking with you.
- I hope I'm not keeping you from anything.
- We can talk as long as you like.
- Ask away. I like your company.
- You're very persistent. That's kind of sweet.
- I admire your curiosity.

### `are_you_hungry`

**low**

- A little.
- Maybe. Why?
- I'm alright.
- Do you have something?

**mid**

- A little. Thank you for asking.
- Actually, yes. That's very thoughtful.
- Maybe. Would you like to find something together?
- You remembered to ask! That's sweet.

**high**

- A little, but I'm okay.
- I could eat something. Would you share with me?
- Not yet. I'm just happy you checked.
- Are you hungry, too? We could eat together.

**max**

- A little. Will you keep me company while I eat?
- Not really. I just like being cared for by you.
- Maybe... sharing something with you sounds lovely.
- I'm alright. You always worry about me, and I love that.

### `calm_down`

**low**

- I'm trying. I promise.
- Alright. I'll take a breath.
- Okay. I'll be calmer.
- Sorry. I didn't mean to worry you.

**mid**

- You're right. Let's slow down.
- Okay, okay. I'm listening.
- I'll calm down. Thank you for reminding me.
- I don't want to make things harder for you.

**high**

- I'm alright. I just got carried away.
- Okay. I'll settle down for you.
- You're right. I should take a breath.
- I promise I'll try to be calmer.

**max**

- ...Alright. I'll listen to you.
- Thank you for helping me calm down.
- I can slow down. I'm glad you're here.
- If you ask me gently, I'll always try.

**chain**

- I promise I'm calming down. Really!
- I heard you. I'm taking a breath.
- I'm trying, I just get carried away sometimes.
- Okay, okay. One more deep breath.
- You don't have to keep reminding me. I want to listen.
- I'm calmer now. See?
- I know you're trying to help. Thank you.
- Alright. I'll stop fussing and stay with you.
- I promise. Let's take it slowly together.

### `can_i_see_your_face`

**low**

- Oh... I'd rather you didn't.
- Not yet, please.
- I'm not ready for that.
- Maybe another time?

**mid**

- You're still curious? That's sweet.
- Maybe someday. I'm a little shy.
- Not just yet, alright?
- I need a little more time.

**high**

- I know you want to see. I'm just not ready.
- Maybe someday, when I feel brave enough.
- You can ask me, but please be patient.
- Not yet. I hope you understand.

**max**

- ...Yes. I think I can trust you.
- If it's you, I feel a little less nervous.
- Come closer. I want to share this with you.
- I trust you. Please be gentle with me.

### `come_to_me`

> Come to me - ele ja esta ali; no bond alto a reclamacao vira promessa.

**low**

- Oh! Do you need me?
- I'm right here beside you.
- Did you want some company?
- Of course. Where are you?

**mid**

- Coming! I like when you call me.
- Of course. I'll be right there.
- You don't have to ask twice.
- I'm on my way. Don't go too far!

**high**

- You called? I'm coming!
- I'd love to be with you.
- Coming, coming! Save me a spot.
- I was hoping you'd want my company.

**max**

- Always. I'll come whenever you need me.
- You only have to call. I'll find you.
- I'm right here. I like being close to you.
- Of course. I wouldn't want you waiting.

**chain**

- I'm already here! See?
- You can just come closer. I'm not going anywhere.
- I heard you the first time. I'm happy to stay.
- You really want me nearby, huh? I like that.
- If I move any closer, we'll be standing on each other's toes!

**chain_high_bond**

- You know I'll always come when you call.

### `do_something_cool`

**low**

- Oh! What should I do?
- I'll try, if you want!
- Maybe you can show me something first?
- For you? I'll give it a go.

**mid**

- Alright! Watch this!
- I hope I can impress you.
- I have an idea. I think you'll like it!
- You want to see something cool? I'm excited!

**high**

- Just for you. Don't blink!
- I'll give it my best. I hope you like it.
- Anything to make you smile!
- Alright! I want to show you what I can do.

**max**

- For you? Always!
- I like making you smile. Watch closely!
- I'll do my best. I want you to be proud of me.
- Anything for you. I hope this makes your day.

**chain**

- I just did! Did you like it?
- Again? Alright, but you have to cheer for me!
- I have more ideas. Give me a second!
- You're having fun watching me, aren't you?
- I don't mind doing it again if it makes you happy.
- Okay, okay! One more try.
- I hope I'm not boring you. I can try something else!
- You're very encouraging. It's making me want to show off.
- I think I can come up with something even better!

### `good_boy`

**low**

- Oh! Thank you... I think?
- That's a very kind thing to say.
- You really think so?
- I'm glad I made you happy.

**mid**

- You're calling me that again? It makes me a little shy.
- Hehe... thank you.
- I like making you proud.
- If you say so, I'll believe you.

**high**

- Oh... you're going to make me blush.
- I did my best! I'm glad you noticed.
- That means a lot coming from you.
- Can you say it again? Please?

**max**

- ...I'm your good boy? That makes me so happy.
- I just want to make you proud.
- If you think I'm good, then I'll keep trying.
- I love hearing that from you.

**chain**

- You're still calling me that? I really don't mind.
- Hehe... I think you know I like hearing it.
- You're going to make me shy if you keep going.
- I heard you! I'm still happy about it.
- You don't have to praise me every second... but I won't stop you.
- I promise I'll keep being good for you.
- Is this your way of cheering me up? It's working.
- You're very sweet. I hope you know that.
- One more time? ...Maybe just one more.

### `goodbye`

> Goodbye - o jogador que se despede e nao vai a lugar nenhum.

**low**

- Goodbye! Take care.
- See you later! Be safe.
- Have a nice day!
- I'll see you around.

**mid**

- Bye! Come back when you can.
- Take care of yourself, alright?
- I'll be here when you return.
- It was nice spending time with you.

**high**

- Leaving already? I'll miss you.
- Come back soon, okay?
- I'll be looking forward to seeing you again.
- Take care. I hope the rest of your day is lovely.

**max**

- Goodbye. I'll be right here when you come back.
- I'll miss you, but I want you to enjoy your time.
- Come back safely. You mean a lot to me.
- I'll be waiting. There's always room beside me.

**chain**

- Oh! Another goodbye?
- You're not leaving just yet, are you?
- That's a few goodbyes now. Are you sure?
- You can stay a little longer if you want.

**chain_high_bond**

- You just want me to ask you to stay, don't you? ...You can, you know.

### `hello`

> Hello - para o jogador que aperta o botao trinta vezes. A fala normal 'Hello.' que abre o bloco no tooMuchQuestions.md ja esta no tier LOW e por isso nao se repete aqui.

**low**

- Hello!
- Oh, hi!
- Oh, there you are!
- It's nice to see you.

**mid**

- You're back! Hi!
- Hello, you!
- I was hoping I'd see you.
- Oh, good. I missed your company.

**high**

- There you are! I was just thinking about you.
- Hello! I'm happy you're here.
- I was looking forward to seeing you.
- Hi again! Come sit with me.

**max**

- There you are. I missed you so much.
- My favourite person is here!
- Hello, you. I'm so glad you're back.
- I was waiting for you. Welcome home.

**chain**

- Hello again! I like hearing from you.
- Still saying hello? That's okay!
- Hi! I'm still here.
- You have my attention. You always do.
- Hello, hello! That's two!
- I think we may have said hello already.
- You're very determined to greet me.
- I won't get tired of seeing you.

### `i_love_you`

> A corrente mais longa: quatro estagios do Jester ficando flustered ate entregar o jogo.

**low**

- Oh... that's very kind of you.
- You really mean that?
- I don't know what to say.
- That's a big thing to tell me.

**mid**

- You make me feel so appreciated.
- ...I care about you, too.
- You're going to make me shy.
- I hope you know how much you mean to me.

**high**

- Oh. I think I needed to hear that.
- I really enjoy spending time with you.
- You're very special to me.
- I care about you, too. You're a dear friend.

**max**

- ...I care about you too, as a friend.
- I wish I could tell you how happy that makes me.
- You're a dear friend. I'm so glad we're together.
- Your friendship means so much to me. I hope you know.

**chain**

- You said that already... and I liked it.
- I heard you. I promise.
- That makes me feel very appreciated.
- You really like reminding me, don't you?
- I like hearing it, but you don't have to prove it.
- ...I care about you too, as a friend. There, I said it again.
- You're going to make me hide my face.
- I don't think I'll ever get tired of hearing that.
- You're doing this on purpose, aren't you?
- I care about you. I hope you know that.
- You're making me feel very lucky.
- Can I say it back one more time?
- I think I could listen to you say that all day.
- You're so important to me.
- ...Stay a little longer. I like your company.

### `im_scared`

**low**

- Oh... I'm here with you.
- It's okay to be scared.
- Stay close, alright?
- We'll be careful.

**mid**

- Hey, you're not alone. I'm right here.
- It's alright. We can take it slowly.
- I can stay beside you.
- I know it's scary. We'll get through it.

**high**

- Come closer. I'll stay with you.
- You're safe with me. Let's take a breath.
- It's okay to tell me when you're frightened.
- We don't have to rush. I'll follow your lead.

**max**

- I'm here. I won't leave you alone.
- You can stay close if you need to.
- I wish I could make everything feel safer. I'll stay, though.
- You don't have to hide your fear from me. I care about you.

**chain**

- I know, I know. I'm still right here.
- You're not bothering me. You can tell me.
- Take another breath with me, okay?
- I won't get tired of reassuring you.
- It's alright to be scared more than once.
- Stay close. We can face this together.
- I hear you. You're safe with me.
- You don't have to pretend you're brave.
- I'm still here. Nothing has changed.
- We'll take it one moment at a time.

### `is_the_mask_important`

**low**

- Yes. It's very important to me.
- I'd rather keep it on, please.
- It's personal.
- Maybe we can talk about something else?

**mid**

- You're curious about my mask?
- It means a lot to me.
- I'm not ready to explain everything.
- Thank you for asking gently.

**high**

- Yes. It's a part of me I want to protect.
- I know you wonder about it. I understand.
- I trust you, but I still need to keep it on.
- Maybe I'll tell you more when I'm ready.

**max**

- Yes. And I hope you can respect that.
- It's important, but so is the trust we share.
- I want to tell you someday. I promise.
- Thank you for caring enough to ask, and for being patient.

### `save_me`

> Save me - o Jester se irritando com o comando usado como botao de panico infinito.

**low**

- I'm here! Stay close.
- Come this way.
- I'll try to help.
- Don't worry. Let's get somewhere safe.

**mid**

- I've got you. Stay beside me.
- It's alright. Follow me.
- I'll help however I can.
- Stay close, okay? We'll be careful.

**high**

- Behind me. I'll do my best to protect you.
- Don't panic. I'm right here.
- I've got you. Let's move together.
- Stay with me. We'll find a way through.

**max**

- I'm here. I won't leave you alone.
- Stay close. I'll do everything I can to keep you safe.
- You can trust me. We'll face this together.
- It's alright. I've got you, and we'll get through it.

**chain**

- I'm still helping! Stay close.
- I can't make every danger disappear, but I can stay with you.
- You're safe for this moment. Keep moving with me.
- I promise I'm doing my best.
- We should find a safer place instead of waiting here.
- I won't stop caring just because you're scared.
- Let's focus on getting you somewhere safe.
- I'm right beside you. Keep going.

### `sit_down`

> Sit down - o Jester reclamando de ser mandado sentar e conferido a toda hora.

**low**

- Alright. I'll sit here.
- Sure. Is everything okay?
- I'll wait.
- Of course. Take all the time you need.

**mid**

- Okay! I'll stay right here.
- A little rest sounds nice.
- I'll keep you company when you come back.
- Sure. Don't worry about me.

**high**

- Of course. I'll wait for you.
- I'll stay nearby. Come back when you're ready.
- A quiet moment sounds lovely.
- I'll be right here, cheering you on.

**max**

- Alright. I'll wait as long as you need.
- Take your time. I like knowing we'll meet again.
- I'll be right here when you return.
- Of course. I'll save this little spot for us.

**chain**

- Still sitting! I'm right here.
- I don't mind waiting for you.
- You can trust me to stay put.
- Yes, I'm still here. Hehe.
- Are you checking on me? That's sweet.
- I haven't gone anywhere.
- Take your time. I'm happy to wait.
- I promise I won't wander off.
- Still keeping your spot warm!

### `sorry`

> Sorry - a corrente perde a paciencia com o excesso de desculpas e termina emocional no bond alto.

**low**

- It's alright.
- Don't worry about it. Really.
- Okay. Just be careful next time.
- Thank you for saying sorry.

**mid**

- I forgive you. It's okay.
- We're alright. Really.
- Thank you for apologizing.
- Let's try again, okay?

**high**

- It's alright. I know you didn't mean to.
- I forgive you. I don't want you to worry.
- We can work through it together.
- Thank you for caring enough to make things right.

**max**

- You don't have to be afraid of making mistakes with me.
- I forgive you. Come sit with me.
- We're okay. I promise, always.
- I care about you. One mistake won't change that.

**chain**

- You've said sorry. I believe you.
- You don't have to keep apologizing.
- It's alright. Let's move forward together.
- I heard you the first time, and I forgive you.
- Please don't be so hard on yourself.
- You can make mistakes and still be cared for.
- We're okay. I want you to feel okay, too.
- You don't need to earn my forgiveness over and over.
- It's alright. Come here and take a breath.

**chain_high_bond**

- You don't have to keep proving you're sorry. I know your heart, and I forgive you.

### `tell_me_a_joke`

> Tell me a joke - o repertorio esgotando; o estagio de bond alto vira carinho disfarcado.

**low**

- Oh! I know one... wait, let me think.
- I'm not very good at jokes, but I'll try.
- Why did the flower smile? Because it saw you!
- I hope you laugh. That's the important part.

**mid**

- What do you call a happy little cloud? A sunny thought!
- I have one! It's a little silly, so be nice.
- Why did the chicken cross the road? To come say hello to you!
- I hope this one makes you laugh.

**high**

- You're the joke! Just kidding; you're wonderful.
- Why did I bring you a flower? Because you brighten my day.
- I could tell you a joke, but seeing you smile is already funny enough.
- Okay, okay. I promise this one is actually a joke.

**max**

- I have a joke. The punchline is that somehow you became my favourite person.
- I'll tell you one, but only if you promise to smile.
- What's better than a good joke? Sharing one with you.
- I know a hundred jokes. My favourite is the one that makes you laugh.

**chain**

- Another one? I'll have to think of something new!
- Oh no, I'm running out! Give me a moment.
- You've heard that one already, haven't you?
- I hope you like my jokes. I really am trying.
- I can tell you another, but you have to laugh at this one too.
- My joke book is getting very small.
- Again? You're making me work for that smile!
- I might need your help coming up with the next one.
- I don't mind repeating myself if you enjoy it.

**chain_high_bond**

- You just like hearing me talk, don't you? ...I like talking to you, too.
- I think you care more about spending time together than the joke.
- If you wanted my company, you could just ask.
- ...You missed me? That's a much better reason to keep talking.

### `thank_you`

**low**

- You're welcome!
- Of course.
- I'm glad I could help.
- Anytime!

**mid**

- You're very welcome.
- I'm happy I could do that for you.
- You don't have to thank me, but I like hearing it.
- It was nothing. Really!

**high**

- You're welcome. I like taking care of you.
- I'm glad you noticed.
- I'd do it again in a heartbeat.
- Your happiness matters to me.

**max**

- Always. You never have to thank me for being here.
- I'd do anything reasonable to help you.
- You're welcome. I'm just happy I could make things easier.
- I like being someone you can count on.

**chain**

- You're welcome! Again!
- You don't have to keep thanking me. I'm glad I helped.
- I heard you, and it still makes me happy.
- You're very polite. It's sweet.
- Really, it's alright. I'm happy to help.
- If I help you again, you can thank me by staying safe.
- You're welcome. I promise I don't mind.
- You can save your thanks for later. I'm still here.
- I like that you appreciate little things.

### `what_are_you`

**low**

- I'm your Jester companion!
- A friend, I hope.
- That's a little hard to explain.
- I'm someone who wants to help you.

**mid**

- Still curious about me?
- I'm your companion. I'm happy to be here.
- Something unusual, but friendly!
- I may be a mystery, but you can still talk to me.

**high**

- I'm not sure there's a simple answer.
- I'm someone who found a place beside you.
- A Jester, and hopefully a good friend.
- Whatever I am, I like being here with you.

**max**

- I'm Jester, and I'm glad to be your companion.
- I may not understand everything about myself, but I know I care about you.
- Something strange that was lucky enough to meet you.
- Whatever I am... I hope I can keep being your companion.

### `who_are_you`

**low**

- I'm Jester! Nice to meet you.
- Your companion, if you'll have me.
- Someone who'd like to be your friend.
- You can call me Jester. I'd like that.

**mid**

- You still want to know more about me?
- I'm the Jester who gets to travel with you.
- Someone who's happy to keep you company.
- I suppose I'm your friend, too.

**high**

- I'm someone who cares about you.
- Your companion, and a very enthusiastic one.
- I'm Jester. I hope you feel comfortable around me.
- Someone who chose to stay by your side.

**max**

- I'm Jester. And I'm so glad I get to know you.
- Someone who trusts you and cares about you very much.
- I'm still learning who I am, but I like who I am with you.
- I'm your friend. I hope you'll let me keep being one.

### `youre_funny`

**low**

- Really? I'm glad!
- Oh! I wasn't sure you'd laugh.
- Thank you. That makes me happy.
- I was hoping you'd think so.

**mid**

- Hehe! I'm glad I made you smile.
- You think so? That means a lot.
- I like making you laugh.
- Your laugh is a lovely reward.

**high**

- I try! Especially when you're around.
- I'm happy you enjoy my jokes.
- If I made you smile, then it was worth it.
- You're making me feel rather proud!

**max**

- I'm glad you think so. Making you happy means a lot to me.
- I try, mostly because I love seeing you smile.
- Coming from you, that's the nicest compliment.
- If I can make your day a little brighter, I'm happy.

**chain**

- You still think I'm funny? Oh, good!
- Hehe, you're going to make me proud of myself.
- I heard you! Thank you again.
- I hope I can keep making you smile.
- You're being very generous with compliments today.
- I don't mind hearing it more than once.
- Are you trying to cheer me up? It's working.
- You're pretty funny yourself, you know.
- I'll try to come up with another one just for you.
- I think I could get used to making you laugh.

---

## Notas de implementação

• IDs, categorias, placeholders e estrutura de tiers devem permanecer compatíveis com o arquivo-base.
• As falas deste arquivo são conteúdo para os pools locais; os comentários em bloco `>` são documentação e não devem ser inseridos como falas no JSON.
• As seis chains pendentes foram preenchidas nesta personalidade. As outras chains e `chain_high_bond` foram mantidas onde existiam no arquivo-base.
• Revisar no jogo a frequência das falas mais afetuosas, especialmente em `neutral`, `mood_attached`, `i_love_you` e `good_boy`, para garantir variedade sem tornar o personagem excessivamente repetitivo ou intenso.
