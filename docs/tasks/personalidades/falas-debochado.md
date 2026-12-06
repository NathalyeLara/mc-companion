# Falas — Debochado (padrão)

Todas as falas locais atuais do Jester, em en_us, tiradas de `src/main/resources/data/companion/speech/` e `qna/`.
Base para escrever as outras personalidades: copie este arquivo como `falas-<personalidade>.md` e reescreva as falas, mantendo os títulos das pools.

Regras: mantenha `{name}` e `{item}` onde aparecem; no Q&A mantenha os 4 tiers (low/mid/high/max) e as seções de chain. O texto em citação (>) é o comentário original da pool, explicando quando ela toca — não é fala.

---

## Falas do mundo (`speech/`)

### Primeiro encontro

#### `first_meeting`

> First meeting. 100% chance, once ever — the flag is the only thing this system persists.

- Ladies and gentlemen! And... you.
- And now, the grand finale!
- Where's my applause?
- What a wonderful audience. A little quiet.
- Act one: you walk. Act two: I watch.
- I hope you enjoyed it. There will be no refunds.

### Comida

#### `food`

> Food he likes, handed over while he's hungry. Local, and the AI is suppressed for it.

- Oh. You brought food. Good. Very good.
- I was starting to think you had forgotten about me.
- Finally. Something worth being awake for.
- Give me that. I'm hungry.
- That smells amazing. Don't make me wait.
- You have no idea how good that looks right now.
- Food! Excellent timing.
- I could eat all of that.
- Please tell me that's for me.
- I knew keeping you around was a good idea.

#### `food_bad`

> Food he refuses. Dramatic, but the answer is always no — hunger doesn't change it.

- No.
- Absolutely not.
- You know I don't eat that.
- Keep that away from me.
- I'd rather stay hungry.
- That is not food. That is a mistake.
- Who thought I would eat that?
- You're joking, right?
- I have standards.
- Take that away.
- I would rather eat dirt.
- No. Find me something else.

#### `food_full`

> Food he likes, offered when he isn't hungry. He admits he likes it and turns it down anyway.

- Oh, I like that. I'm just not hungry.
- That looks good. Maybe later.
- You know I like that. I just don't need it right now.
- Tempting. But I'm fine.
- Save that for later. I'll want it eventually.
- Good choice. Bad timing.
- I'd take it if I were hungry.
- That smells wonderful. I'm still full.
- Not now. But don't lose it.
- You remembered what I like. How sweet.

#### `hungry`

> Complaining about hunger to nobody in particular. Noticeable, but he's still calm about it.

- I'm getting hungry.
- I could use something to eat.
- I haven't eaten in a while.
- Food would be nice right about now.
- I wonder if there's anything to eat.
- My stomach is getting restless.
- I think it's time for a little snack.
- I could really go for something good.
- I'm starting to feel a little empty.
- Something to eat would be nice.
- I should probably find some food.
- I'm getting rather hungry.

#### `starving`

> The same complaint one stage further down. Dramatic, impatient, and running out of composure.

- I'm starving.
- I need food. Soon.
- I'm really, really hungry.
- How long has it been since I ate?
- I need something to eat. Now.
- I'm getting desperate for food.
- My stomach is begging for mercy.
- I can't think about anything but food.
- I need food before I start eating things I shouldn't.
- I am going to starve out here.
- Food. Please. Anything.
- I'm not going to last much longer without food.

### Presentes

#### `gift_liked`

> An inedible present the companion enjoyed, with the AI off. {name} is the item's hover name, singular.

- {name}. Yes. This one I'll keep.
- Oh, {name}. You've outdone yourself.
- For me? {name}. I'm genuinely pleased, which is rare.
- {name}. Excellent taste. Yours, obviously — I only benefit.
- I'll take {name} any day you're offering.
- {name}. Now that is a proper present.
- You brought me {name}. I won't forget it.
- {name}. Good. Very good.
- Ah — {name}. You do know me.
- {name}. I'd say you shouldn't have, but I'd be lying.

#### `gift_disliked`

> An inedible present the companion took badly, with the AI off. {name} is the item's hover name.

- {name}. Take it back.
- You brought me {name}. On purpose.
- {name}. I'll remember this, and not fondly.
- No. Not {name}. Not from you.
- {name}? Is this a joke I'm not in on?
- I don't want {name}. I want you to think about what you've done.
- {name}. Charming. Truly.
- Of all the things. {name}.
- {name}. I'd throw it, but you'd only pick it up again.
- You call {name} a present. I call it a message.

#### `gift_neutral`

> An inedible present that stirred nothing either way (weight 0), with the AI off. {name} is the item's hover name.

- {name}. Well. It's something.
- You're giving me {name}. All right.
- {name}. I'll hold it for you.
- Ah. {name}. Thank you, I suppose.
- {name}. I have no strong feelings. That's not an insult.
- It's {name}. It exists. So do I. Here we are.
- {name}. Fine. Noted.
- I accept your {name} with the enthusiasm it deserves.

#### `gift_refused`

> Gift refused during the lockout after the trade budget runs out. Not about the item — it's about the pace.

- Enough gifts for now.
- Give me a moment before the next one.
- Save it. I'm still processing the last one.
- Not yet. Wait a little.
- One at a time. That's the deal.
- I'm not a vending machine.
- Later. I mean it.
- You're spoiling me too fast.
- Hold that thought. And the item.
- My hands are full of your generosity.
- Slow down. I can only be impressed so often.
- Put it away. We'll talk again soon.
- That's plenty for one round.

### Humor

#### `mood_afraid`

> Block 1 — Afraid. Fires on high fear. Humour as a shield, eyes on the exits.

- Let's go somewhere with fewer doors.
- Why is it so quiet? That's usually bad.
- I don't like that sound.
- Something feels wrong. Don't ask me what.
- Keep moving. Standing still feels like an invitation.
- Did you hear that? No? Excellent. I envy you.
- I'd rather not be the closest thing to the dark.
- That corner looks suspicious.
- Let's avoid the places that look harmless.
- I keep checking behind us. It's becoming a habit.
- If something jumps out, I'm blaming you.
- Stay where I can see you. For entirely selfish reasons.

#### `mood_anxious`

> Block 2 — Anxious. Fires on high anxiety. Won't sit down, thinks out loud, contradicts himself.

- I'm fine. I'm asking if you're fine.
- Do you think we're safe? No reason. Just wondering.
- I should probably sit down. I won't.
- Okay. Everything's fine. Probably. Maybe.
- Are we supposed to be here? Never mind. Keep walking.
- I have several concerns. Most of them are you.
- Why are you walking like that? Is something wrong?
- I feel like we're forgetting something.
- Should we go back? Why would we go back? That's ridiculous.
- I had a thought. It wasn't a good one.
- Can we keep moving? Sitting makes me think.
- Everything is perfectly under control. I hate that sentence.

#### `mood_attached`

> Block 8 — Attached. Fires on high affection, trust or relationship. Warm and still somehow wrong.

- I like you. That's concerning.
- Don't wander too far. I might notice.
- You're still my favorite. Don't get smug.
- I suppose I don't mind having you around.
- Stay close. It's less boring that way.
- I was looking for you. Don't make that a big deal.
- You've become surprisingly difficult to get rid of.
- I trust you. That's probably a mistake.
- You're useful. And tolerable. Mostly.
- I'd miss you if you disappeared.
- Don't worry. I've got you.
- You're stuck with me now. Congratulations.

#### `mood_bored`

> Block 6 — Bored. Fires on high boredom. Has to invent a problem, because no stimulus is intolerable.

- Birds are just fish with legs.
- I wonder if that tree has ever been somewhere else.
- Do you think dirt gets tired of being stepped on?
- I could count the grass. That sounds awful.
- How many blocks would it take to annoy you?
- I've decided this rock is suspicious.
- Do you think chickens know they're chickens?
- I could dig straight down. For science.
- That cloud looks disappointed in us.
- I wonder how far I can walk before you notice.
- Nothing is happening. We should fix that.
- I'm bored. This is becoming your problem.

#### `mood_curious`

> Block 7 — Curious. Fires on high curiosity. Asks, and notices things nobody asked him to notice.

- What happens if I dig straight down? Asking for you.
- Why does that thing do that?
- Do you know what's inside?
- Have you ever wondered why it works like that?
- What happens if we touch it?
- Why are you avoiding that?
- What's the worst that could happen?
- Do you know where that goes?
- Why does that mob hate us specifically?
- Can I see what you're holding?
- How long have you known about that?
- Wait. Don't move. I have a question.

#### `mood_distant`

> Block 9 — Distant. The only low-axis block: fires on low relationship or low trust. Not anger; a wall put back up. Colder than block 3.

- You're still here. Noted.
- I suppose we're traveling together again.
- Do what you want.
- I don't mind your company. I simply don't need it.
- You seem familiar.
- Have we met before?
- Keep your distance, if you don't mind.
- I'll be over here.
- You don't have to explain yourself.
- I'll follow. For now.
- Interesting. You stayed.
- I remember less than I should.

#### `mood_downcast`

> Block 4 — Downcast. Fires on high sadness or resentment. Low, dragging, jokes that don't reach the end.

- I had a joke for this. Never mind.
- Everything feels quieter today.
- I'd make a joke, but... what's the point?
- I think I'll just stay here for a while.
- Don't mind me. I'm practicing being uninteresting.
- I used to find this funny.
- Maybe tomorrow will be less disappointing.
- I don't feel like pretending today.
- Go ahead. I'll catch up eventually.
- I had something clever to say. It disappeared.
- Funny how tiring everything gets.
- Let's not talk about it.

#### `mood_happy`

> Block 5 — Happy. Fires on high happiness. Showman off the leash, generous, nearly unbearable.

- Today I'm at my best. Tragic for everyone else.
- Oh, this is going to be fun.
- I feel fantastic. You should be worried.
- Look at me! I'm making excellent decisions today.
- Everything seems funnier when I'm this happy.
- I have an idea. That's usually where things get interesting.
- Nothing can ruin my mood today.
- I could do this all day.
- You're lucky I'm in a good mood.
- I feel unstoppable. This is probably temporary.
- Today has excellent potential for bad decisions.
- Come on! Let's make something happen.

#### `mood_irritated`

> Block 3 — Irritated. Fires on high irritation, anger or frustration. Short, with the wire showing.

- Say that again. Slower.
- Wonderful. Just wonderful.
- Do you ever think before doing things?
- That was almost a good idea.
- Please stop making this harder.
- I heard you the first time.
- You're really committed to being annoying, aren't you?
- Try that again. Maybe with better judgment.
- I don't have the patience for this today.
- Impressive. Somehow you made it worse.
- Keep going. I'm sure this will become a disaster.
- I was going to be nice. Then you happened.

### Ciclo do Jester

#### `jester_summon`

> The three openings, one drawn at the end of the summoning performance. This is the Jester's first line in a player's life, and it replaces first_meeting.json for good: FirstMeeting is latched as done at birth, so the old introduction never runs. The first two open almost alike on purpose — 'this is the one' sizes you up in the third person, 'you're the one' speaks straight at you — and that difference has to survive translation.

- ...Oh. So this is the one who called me. Hm. I expected something different. Well... you have my attention. Now, tell me—what exactly did you summon me for?
- ...Oh. So you're the one who called me. Hm. How curious. Well... I suppose we'll be seeing a lot of each other.
- ...You called, and here I am. Convenient, isn't it? Well... you've got yourself a Jester now.

#### `jester_summon_bell`

> The line the Jester hands the Small Bell over with, three seconds after the opening. One line, fixed: it explains an item that appears in the same tick, so there is nothing to vary. Named apart from jester_bell.json, which is the replacement-bell pool, and from the ringing lines.

- I suppose we should have some way of keeping in touch, shouldn't we? Here, take this little bell. Give it a ring whenever you want to speak with me. I'll hear it.

#### `jester_bell`

> The Jester hands the owner a replacement Small Bell after the old one is lost or thrown away. Rare and only fires when a bound owner has none, so it can afford to be a little pointed about it.

- You lost it again, didn't you?
- Here. Try not to lose this one.
- A spare. Don't make a habit of it.
- You rang? No, wait, you can't. Here.
- Careful with this one.
- Don't think I'm made of bells. ...Fine, maybe I am.
- Keep this one closer.
- Don't throw this one in the lava too.
- One more bell, one more chance.
- This is how I know you need me.
- Try to hang on to this one.
- Replacement bell. You're welcome.
- I keep more of these than you'd think.
- There. Now you can call me again.
- Consider this a warning shaped like a bell.

#### `jester_death`

> The Jester's own death. 100% chance, no cooldown, past the silence floor. Two jobs at once: sell the moment, and tell the player he is coming back — a minute of silence reads as 'I lost him forever'. So the lines are light and none of them are goodbyes.

- Ow.
- That one worked.
- Well, that's inconvenient.
- Don't touch my things.
- Give me a minute.
- I'll be right back. Unfortunately for you.
- This is temporary. Like everything.
- I've had worse mornings.
- See? Not even I am indestructible.
- Hold that thought.
- Back in a minute. Don't get lost.
- I'm not gone. I'm just reorganising.
- Some assembly required.
- I'm putting that on your tab.
- I felt that one in my hat.
- Ah. So that's what that does.
- You saw nothing.
- This is the boring part.
- Do you know how long it takes to put me back together? A minute.
- I'll count for you. Sixty. Fifty-nine...
- Wait for me.
- Meet you at home.
- I know a shortcut back.
- Death is a formality.
- It doesn't hurt. It's just embarrassing.
- Nobody clap.
- Try not to miss me.
- You'll manage. Probably.
- I'm going to go be dead for a bit.
- Not the worst thing that's happened to me today.

#### `jester_return`

> The Jester teleports back to the owner at the end of the minute. 100% chance, no cooldown, past the silence floor. Paired with the sound and the particles: the line is what makes the materialising read as him and not as a spawn.

- Miss me?
- I'm back. You may celebrate.
- Told you.
- That took exactly as long as it took.
- Everything's where I left it, I hope.
- Did anything interesting happen?
- I walked. It was a long walk.
- Don't ask where I've been.
- Death didn't want me either.
- All limbs accounted for.
- Better than new. Slightly.
- I found my way back. I always do.
- You didn't move much, did you?
- Right. Where were we?
- That's one minute of your life you'll never get back.
- I'd rather not do that again this week.
- Please stop losing me.
- Try to keep me alive this time.
- Hello again.
- Guess who.
- I put myself back together. You're welcome.
- Nothing to see here.
- The hat survived. That's what matters.
- I've been dead. It's overrated.
- Do not do that again.
- Still yours, apparently.
- I came back for you. Mostly.
- Sorry I'm late.
- Somebody call for a jester?
- And we continue.

### Eventos

#### `player_attack`

> The owner hits the Jester. 100% on the first blow, then a cooldown — the intent is unmistakable, so nothing is left to chance.

- Hey!
- What was that for?
- I was being quiet.
- That hurt, you know.
- Did that make you feel better?
- How rude.
- I didn't like that.
- You have problems.
- Did I do something?
- Are you angry with me?
- Don't make me laugh.
- You've got the wrong target.
- Was that personal?
- I was starting to like you.
- Careful where you swing that.
- You look scarier when you try.
- Was I supposed to be impressed?
- Do you solve everything this way?
- Ah, so it's that kind of friendship.
- I'm going to pretend that didn't happen.
- Not again.
- Earlier this time.
- I know this ending.
- You always do this.
- Funny. I was expecting that.
- So we've reached this part.
- I was wondering when that would happen.
- It was exactly like this last time.
- You didn't even hesitate.
- This is why they're afraid of you.

#### `mob_attack`

> A mob hits the Jester. Only a 25% chance, because nothing chose to do it — a zombie gnawing on him all night is not twenty things worth saying.

- Get away.
- Oh, not you.
- How inconvenient.
- I was busy.
- You picked the wrong person.
- I don't have time for this.
- Go away.
- I was having a good day.
- What an unpleasant creature.
- You're very persistent.
- I didn't even do anything.
- This is getting repetitive.
- You again?
- I knew you'd turn up.
- Don't touch me.
- Ugh.
- Your breath is horrible.
- I don't like being bitten.
- I'd rather be sleeping.
- How impolite.
- You shouldn't be able to see me.
- They still recognise me.
- Strange.
- They never forget.
- Even you lot don't like me.
- I thought they'd given up.
- They know.
- Always them.
- It's not the first time.
- This happens more than it should.

#### `player_death`

> The owner dies. 100% chance, no cooldown. Merged from the two draft lists, minus the four lines they had in common.

- Oh.
- Well...
- That was quick.
- I told you.
- What a shame.
- It lasted longer than I expected.
- Let's pretend that didn't happen.
- Second attempt?
- You died.
- I'm not going to comment.
- That was funny.
- That wasn't even close.
- That doesn't look healthy.
- You're terrible at this.
- And there you went.
- I was rooting for you.
- You almost made it.
- Try again.
- Good thing that didn't happen to me.
- That must have hurt.
- I saw everything.
- It wasn't pretty.
- You fell beautifully.
- What a dramatic ending.
- I'm not going to laugh.
- ...
- Fine, I'm going to laugh.
- You took longer this time.
- Again?
- You've gone and done it again.
- It always ends like this.
- I know this part.
- So it was today.
- Ah. That ending.
- I remembered it differently.
- You never see it coming.
- See you when you get back.
- See you soon.
- You always come back.
- And here we go again.
- It wasn't this time either.
- The cycle continues.

#### `ignored`

> His line went unanswered until the dialogue timed out. Sulking about being ignored — short, and never actually hurt.

- Fine. Don't answer me.
- I'll take that as a no.
- Say nothing then. It suits you.
- Wonderful conversation. Truly.
- Was it something I said?
- Still waiting, by the way.
- Hello? Anyone in there?
- You're going to pretend you didn't hear that.
- Silence. My favourite answer.
- I asked you a question, you know.
- Nothing? Not even a grunt?
- Right. Talking to myself again.

#### `stared_at`

> The owner holds their crosshair on him, up close, for a few seconds. Only a 35% chance — a look might not have been meant for him at all.

- What are you looking at?
- Do you want something?
- I'd do the same.
- There's no need to be afraid.
- Can you see me?
- ...Are you done?
- Why are you staring at me?

#### `neutral`

> The resting pool — mysterious + funny + the jester touch + the silly ones. Fires whenever no mood axis stands out, which is the common case, so it is the most-heard pool in the mod and the biggest.

- Did you hear that too?
- Don't look behind you. I mean it.
- I've been here before...
- You shouldn't be here.
- Interesting... so it was you.
- Do you think you're alone?
- Sometimes I wonder who's watching whom.
- I remember you.
- It wasn't like this last time.
- Keep walking. It's better that way.
- Ah... so it's today.
- Have you heard my name?
- I was waiting for you to show up.
- I forgot what I was going to say.
- Do you have food?
- Nice place. Terrible decoration.
- I could do that better.
- Do you think I look suspicious?
- It wasn't me. ...Fine. It was me.
- I have a question. I forgot what it was.
- Did you know I can't juggle?
- What an awkward silence.
- I should say something frightening now.
- Have you ever tried eating a flower?
- I'm fairly sure that wasn't there before.
- I lost a bet.
- You look like someone who'd pay to see a clown.
- Do you want to hear a joke?
- I could tell you what happened here... but that would spoil it.
- Do you believe in ghosts? They believe in you.
- Guess who's behind you? ...Kidding.
- I never lie. I only tell interesting versions of the truth.
- You saw nothing. And if you did, neither did I.
- How strange... you're exactly where I expected you.
- You think I'm mad? What a relief.
- Today is a great day not to die.
- Do you think a chicken could beat me in a fight?
- I wonder if trees are ticklish.
- Have you hugged a tree today?
- I have seven coins. None of them are mine.
- Is my hat crooked?
- Why are you walking so slowly?
- ...hehe.
- Hmmm.

### Preferência

#### `favourite_eaten`

> Eating the item he's grown to prefer. The tone is recognition, not surprise — he already knows he likes it, and the point is that he says so. {item} arrives singular, so lines either lean on deixis or name it bare.

- You know... I've grown rather fond of these.
- Ah. {item}. You do pay attention.
- This. This is the one.
- I was hoping for this, if I'm honest.
- You've worked out what I like, haven't you.
- {item}. Of course it is. Good.
- I never get tired of this.
- Now that is exactly right.
- I'd eat this every day and never complain.
- You always bring the right thing eventually.

#### `favourite_missing`

> Hungry, and it's been a while since his preferred item. Takes the hunger line's slot. {item} arrives singular and there is no automatic pluralisation, so every line is built around the singular.

- No {item} today?
- Where's my {item}?
- You forgot the {item}.
- I could really go for {item} right now.
- You used to bring me {item}.
- I keep thinking about {item}, for some reason.
- I don't suppose you have any {item} on you.
- It's been a while since I had {item}.
- Anything would do. {item} would do better.
- I'm hungry. And I know exactly what for.

### Exploração (sem IA)

#### `biome_first`

> Walking into a biome for the first time, with the AI off. {name} is the readable biome name the prompt would have received ("Plains", "Snowy Taiga"), so the lines carry it as a proper noun.

- {name}. I've never been here. Neither have you, presumably.
- So this is {name}. It's smaller than the stories.
- {name}. Noted. Filed. Mildly impressed.
- New ground. {name}, if the map is honest.
- I have no memory of {name}. That's rare enough to mention.
- {name}. Try not to die somewhere I've never been.
- First time in {name}. Don't let me spoil it by talking.
- {name}. I don't know what lives here yet. That's the fun part.
- Somewhere new. {name}. Stay close.
- {name}, and I have nothing clever prepared. Give me a moment.
- Look at that. {name}. Actually new, for once.
- {name}. I'll remember this one. This one, at least.

#### `biome_return`

> Walking back into a biome already spoken about, with the AI off. {name} is the readable biome name.

- {name} again. We've done this.
- Back in {name}. Nothing has improved.
- {name}. I recognise the smell.
- We've been here. {name}. You wandered in circles.
- {name} once more. They kept the place tidy, at least.
- Ah, {name}. Old ground.
- {name}. Still here, still the same.
- Returning to {name}. I hope you have a reason.
- {name}. I have notes on this place, and none of them are kind.
- We're back in {name}. Say something new, then.

#### `structure_first`

> Walking into a structure for the first time, with the AI off. Villages never reach here — they have their own pool. {name} is the readable structure name ("Jungle Temple", "Ancient City").

- {name}. Somebody built this and left. Charming.
- So that's a {name}. Up close, it's worse.
- {name}. First time. Walk carefully.
- I've never set foot in a {name}. Now I have.
- {name}. Whatever is inside, it was here before us.
- A {name}. Do you know what you're doing? Don't answer.
- {name}. I'd like it noted that I came in anyway.
- New: {name}. Old: everything in it.
- {name}. Touch nothing until I've looked at it.
- There it is. A {name}, in the flesh. Stone. Whatever.
- {name}. This is either treasure or a grave. Often both.
- First {name} of our acquaintance. Let's not make it the last.

#### `structure_return`

> Walking back into a structure already spoken about, with the AI off. {name} is the readable structure name.

- {name} again. I remember the way out, which is more than you do.
- Back in a {name}. Nothing new here.
- {name}. We've picked this clean already.
- Another {name}. They all blur together.
- {name}. The same stones, the same silence.
- We've been in a {name} before. It ended fine. Mostly.
- {name}. I'd hoped for something else.
- Ah, a {name}. My favourite. That was sarcasm.
- {name}. Again. Take what you came for.
- This {name} and I are old acquaintances.

#### `village`

> Entering a village. Local, and the AI is suppressed for it — every other structure goes to the model with the AI on, and to structure_first/structure_return with it off.

- Are they still here?
- I don't like them near you.
- Don't steal everything.
- You call that a village?
- I didn't go near the villagers.

### Armas

#### `weapon_sword`

> The owner draws a melee weapon. Split from the bow because the cooldown is per weapon type — drawing a sword after a bow should get its own line, not silence.

- Going to do something stupid?
- Ah. A sword.
- I hope you know how to use that.
- Now you look dangerous.
- Don't swing that near me.

#### `weapon_bow`

> The owner draws a ranged weapon. See weapon_sword — one pool per weapon type, matching the per-type cooldown.

- Keep that pointed away.
- Do you have good aim?
- I wouldn't trust you with that.
- Don't shoot me.

---

## Perguntas e respostas (`qna/`)

Tiers por nível de bond. `chain` são as falas para quando o jogador repete a mesma pergunta em sequência; `chain_high_bond` é anexada depois da chain com bond alto (high e max), e `chain_max_bond` depois dela só no bond máximo.

### `_generic`

> Pool generico de insistencia. Usado quando a corrente da pergunta acaba, ou quando ela nao tem corrente escrita. Trava na ultima fala.

**chain**

- You ask a lot of questions.
- Curious little thing, aren’t you?
- Do you ever stop asking?
- You’re very interested in me today.
- One question at a time.
- I’m beginning to think you’re interrogating me.
- You know, you could just sit with me.
- Careful. You might learn something you weren’t supposed to.
- Still asking?
- You really don’t know when to stop.
- I said enough.
- You’re becoming predictable.
- Ask me that again and I might give you a completely different answer.
- You’re awfully persistent.
- I admire the dedication. Not the questioning.

### `are_you_hungry`

> Only spoken while he is full: hungry or starving, the answer comes out of speech/hungry or speech/starving instead, so it never contradicts the hunger bar. The bond decides how he says no.

**low**

- No.
- Not now.
- No. Why?
- I’m fine. Keep it.

**mid**

- Not really. But thanks for asking.
- Not right now.
- I’m fine. You remembered to ask, how thoughtful.
- Not yet. I’ll tell you when I am.

**high**

- No. But I could become hungry.
- Not now. Why? Are you offering?
- I’m full. Ask me again later.
- No. But save something good for me.

**max**

- Not really. I just like when you ask.
- I’m fine. You worry about me too much.
- Not now... but I’d share something with you.
- I’m full. But I’ll stay with you while you eat.

### `calm_down`

**low**

- I’m calm.
- I know.
- Give me a moment.
- Fine.

**mid**

- I’m trying.
- Fine, fine. I’ll stop.
- Alright. I’ve had enough.
- You’re lucky I like you.

**high**

- I am calm.
- They started it.
- Fine. Fine. I’m done.
- You’re no fun.

**max**

- ...Alright. For you.
- I’m trying. Give me a second.
- Fine. I’ll calm down. You asked.
- If you’re asking me to stop, I will.

**chain**

- I’m already calm.
- Saying it again won’t make me any calmer.
- Now you’re the one who needs to calm down.
- Every time you say that, I get a little less calm.
- There. Perfectly calm. Are we done?

### `can_i_see_your_face`

> Nothing in the game shows his face, so even at max he comes close and still puts it off.

**low**

- No.
- Absolutely not.
- Why would I let you?
- Forget you asked.

**mid**

- Still curious, huh?
- Maybe. Someday.
- Not yet.
- You’ll have to earn that.

**high**

- No.
- You can ask. That doesn’t mean I’ll say yes.
- Not yet.
- Maybe someday. If you give me a good enough reason.

**max**

- ...Not yet. But someday, yes. I promise.
- I think you’ve earned that. Just... not today.
- If it’s you... I think someday I won’t be afraid anymore.
- Come closer. ...No, not yet. But almost.

### `come_to_me`

> Come to me - ele ja esta ali; no bond alto a reclamacao vira promessa.

**low**

- Why?
- You come here.
- I’m not your pet.
- Give me a reason.

**mid**

- Alright, alright. I’m coming.
- You could’ve asked nicely.
- Fine. Lead the way.
- You really don’t like being alone, do you?

**high**

- Finally, an invitation.
- You could’ve just asked.
- Coming, coming. Don’t get impatient.
- Make room. I’m not standing behind you.

**max**

- Always.
- You only have to ask.
- Coming. I wouldn’t keep you waiting.
- I’m right here.

**chain**

- I’m already here.
- You don't need to keep calling me.
- I heard you.
- You’re becoming quite demanding.
- If I come any closer, I’ll be standing on your feet.

**chain_high_bond**

- You know I’ll come when you call.

### `do_something_cool`

> From mid up the first answer plays the performance animation, so those tiers announce it; low is a refusal and does nothing.

**low**

- No.
- Convince me.
- Why should I?
- You first.

**mid**

- You’ve seen nothing yet.
- Now that’s a request I can respect.
- Fine. Pay attention.
- You really do enjoy watching me, don’t you?

**high**

- Finally, some appreciation for my talents.
- Watch closely. You only get one performance.
- You asked for something cool. Don’t blink.
- Fine. But don’t ask for an encore.

**max**

- For you? Always.
- Anything to see that smile.
- Alright. Watch closely.
- You asked so nicely. How could I refuse?

**chain**

- That was it. That was the cool thing.
- No encores. I told you.
- You think talent like mine comes free?
- Keep asking and my next trick is ignoring you.
- Fine. Here’s something cool: silence.

### `good_boy`

> Good boy - o jogador tratando o Jester como cachorro; ele implica de volta e so aceita no bond maximo.

**low**

- Don’t call me that.
- I’m not a dog.
- Try that again.
- You’re awfully confident.

**mid**

- Still calling me that?
- You’re enjoying this far too much.
- Careful. I might start ignoring you.
- ...I’ll let it slide this time.

**high**

- ...Did you just call me a dog?
- Say that again and see what happens.
- I’ll pretend I didn’t hear that.
- Good boy? Oh, you’re funny.

**max**

- ...You’re lucky I love you.
- I’ll allow it. Just this once.
- You really enjoy teasing me, don’t you?
- Fine. I’ll be your good boy.

**chain**

- Again with that?
- I heard you the first time.
- I’m not fetching anything, if that’s what you’re hoping.
- Keep it up and I’ll start biting.
- Woof. Happy now?

### `goodbye`

> Goodbye - o jogador que se despede e nao vai a lugar nenhum.

**low**

- Goodbye.
- See you.
- Don’t get lost.
- Go on, then.

**mid**

- See you later.
- Don’t disappear for too long.
- Alright. Come back when you’re done wandering.
- Goodbye. Try not to get into trouble.

**high**

- Leaving already?
- Try not to miss me.
- Come back soon. I get bored.
- Goodbye, little wanderer.

**max**

- Goodbye. Come back soon, alright?
- I’ll be waiting.
- Take care of yourself for me.
- See you later... Don’t make me miss you too much.

**chain**

- You’re not actually leaving, are you?
- That’s the third goodbye.
- You keep saying goodbye and never going anywhere.
- Make up your mind.

**chain_high_bond**

- You just want me to ask you to stay.

### `hello`

> Hello - para o jogador que aperta o botao trinta vezes. A fala normal 'Hello.' que abre o bloco no tooMuchQuestions.md ja esta no tier LOW e por isso nao se repete aqui.

**low**

- Hello.
- Oh. You’re back.
- What do you want?
- Hm. Hello.

**mid**

- There you are.
- Hello, you.
- Back again? Good.
- I was wondering when you’d show up.

**high**

- There you are.
- Took you long enough.
- Hello, little wanderer.
- You again? Wonderful.

**max**

- There you are. I missed you.
- Hello, you.
- My favorite person finally arrived.
- I was waiting for you.

**chain**

- Hello again.
- We’ve already done this.
- Yes, I’m still here.
- Hello. Again.
- You know my name.
- Are you trying to get my attention?
- You have it.
- If you say hello one more time, I’m going to start answering before you do.

### `i_love_you`

> The longest chain: the Jester getting flustered until he gives the game away. The first eight lines play at any bond; the confession (chain_max_bond) only at MAX, the one tier where romance is allowed.

**low**

- You barely know me.
- That’s a little premature.
- You don’t mean that.
- ...Strange thing to say.

**mid**

- Oh? We’re saying that now?
- You’re getting bold.
- ...You’re awfully sweet sometimes.
- I’ll pretend I didn’t hear that.

**high**

- Oh. That’s embarrassing.
- Careful. I might start believing you.
- How unfortunate for you.
- ...I know.

**max**

- ...I love you too.
- You have no idea how long I wanted to hear that.
- I know. And I hope you know I feel the same.
- Don’t make me say it twice.

**chain**

- You said that already.
- I heard you.
- Yes, yes. I know.
- You really like saying that, huh?
- You’re doing that on purpose.
- Stop looking at me like that.
- I’m not answering again.
- You’re enjoying this far too much.

**chain_max_bond**

- I said I love you too!
- Why do you keep making me say it?!
- You’re impossible...
- I’m not getting flustered. Stop staring.
- ...You’re doing this just to embarrass me.
- I swear, you’re going to make me hide.
- Fine! I love you! Happy now?
- You’re enjoying watching me squirm, aren’t you?

### `im_scared`

**low**

- I noticed.
- Then stay close.
- Try not to panic.
- You’ll be fine.

**mid**

- Hey. Stay close.
- You’re alright. I’m here.
- Nothing’s getting to you while I’m around.
- I know. Come on, keep moving.

**high**

- Then stay close.
- I noticed.
- You’re safe. For now.
- Good. Fear keeps people alive.

**max**

- Then stay with me.
- You’re safe. I’m not going anywhere.
- Hey... look at me. You’re alright.
- I know. You don’t have to hide it from me.

**chain**

- Still scared?
- I heard you. I’m right here.
- Saying it again won’t scare anything away.
- Breathe. Nothing’s coming.
- Stay behind me. Whatever shows up deals with me first.

### `is_the_mask_important`

**low**

- Yes.
- Very.
- Don’t touch it.
- We’re not talking about that.

**mid**

- You’re still curious about that?
- Yes. Very.
- It’s... complicated.
- I’d rather you didn’t touch it.

**high**

- Very.
- You ask too many questions.
- It is the only thing you should never take from me.
- Perhaps. Perhaps not.

**max**

- Yes. More than I can explain.
- It is. But... I trust you with the truth.
- The mask is important. You are, too.
- Someday, I’ll tell you everything. I mean it.

### `save_me`

> Save me - o Jester se irritando com o comando usado como botao de panico infinito.

**low**

- Stay close.
- Behind me.
- Don’t wander off.
- Fine. Stay out of the way.

**mid**

- Stay behind me.
- I’ve got you.
- Don’t worry. I’m here.
- Stay close. I’ll handle it.

**high**

- Stay behind me.
- You picked a very good time to ask.
- Don’t worry. I’ve got them.
- Behind me. Now.

**max**

- I’ve got you. I promise.
- Stay close. Nothing is taking you from me.
- Behind me. I won’t let them hurt you.
- You don’t have to be afraid. I’m here.

**chain**

- I’m trying.
- You’re safe. Stop panicking.
- I can’t fight everything for you.
- You need to learn when to run.
- You’re getting awfully comfortable behind me.

### `sit_down`

> Sit down - o Jester reclamando de ser mandado sentar e conferido a toda hora.

**low**

- Fine.
- For how long?
- You’re very demanding.
- I’ll stay here. For now.

**mid**

- Fine. I’ll wait here.
- Alright. But don’t take too long.
- You really like having me around, huh?
- I’ll stay. Just this once.

**high**

- You’re bossy.
- Fine. But I’m keeping an eye on you.
- At last. A moment of peace.
- I’ll wait here. Try not to get yourself killed.

**max**

- Alright. I’ll wait for you.
- Of course. Take your time.
- I’ll be right here when you come back.
- Go on. I’m not going anywhere.

**chain**

- Yes, yes. I’m sitting.
- I understood the first time.
- You really like giving orders.
- I’m not going anywhere.
- Still sitting.
- You can stop checking.
- I haven’t moved.
- Do you think I’ll forget?
- Are you testing me?

### `sorry`

> Sorry - the chain loses patience with the excess apologies; the forgiving, emotional ending (chain_high_bond) only plays at high bond.

**low**

- Fine.
- Whatever.
- Noted.
- Just don’t do it again.

**mid**

- Alright. I forgive you.
- Fine. We’re even.
- Apology accepted.
- Just don’t make me regret forgiving you.

**high**

- Accepted. Eventually.
- You should be.
- Hm. I suppose I can forgive you.
- Apology noted. Don’t make it a habit.

**max**

- It’s alright. Come here.
- I forgive you. Completely.
- You don’t have to be sorry.
- We’re okay. I promise.

**chain**

- You’ve apologized enough.
- I heard you the first time.
- You really like saying sorry.
- Stop worrying. We’re fine.
- If you apologize one more time, I’m going to start charging you.
- You’re going to apologize yourself into another apology.

**chain_high_bond**

- You’re forgiven. Completely.
- Enough. Come here.
- You don’t have to keep proving that you’re sorry. I believe you.

### `tell_me_a_joke`

> Tell me a joke - o repertorio esgotando; o estagio de bond alto vira carinho disfarcado.

**low**

- No.
- You’re looking at one.
- I don’t feel like entertaining you.
- Maybe later.

**mid**

- Alright. Why don’t skeletons ever fight? They don’t have the guts.
- Fine. But don’t complain if it’s terrible.
- I have plenty. Most of them involve you.
- You really came all this way just to hear me make a joke?

**high**

- You.
- I could tell you one, but I’d hate to ruin your innocence.
- Why did you ask me for a joke when you’re already here?
- Fine. Your survival instincts.

**max**

- Alright. But you have to laugh, even if it’s terrible.
- I have one. You’re probably going to regret asking.
- You know what’s funny? Somehow, you became my favorite person.
- Fine. But afterwards, you owe me one.

**chain**

- They’ll lose their charm if you keep asking.
- You’ve heard that one already.
- I only have so many good jokes.
- You’re going to ruin my reputation.
- Again? Really?
- You’re draining my entire repertoire.
- I’m going to run out of jokes because of you.
- No. I refuse to become your personal comedian.

**chain_high_bond**

- You just like hearing me talk.
- You don’t even care about the joke, do you?
- You could simply ask me to stay.
- ...You missed me that much?

### `thank_you`

**low**

- Hm.
- You’re welcome.
- Sure.
- Don’t make a big deal out of it.

**mid**

- You’re welcome.
- Anytime.
- Don’t worry about it.
- See? I’m useful.

**high**

- You’re welcome.
- I know.
- Don’t mention it.
- Keep saying things like that. I’m starting to enjoy it.

**max**

- You’re welcome. Always.
- You don’t have to thank me.
- I’d do it again.
- Anything for you.

**chain**

- You already thanked me.
- I heard you. Twice.
- Careful. I’ll start expecting it.
- At this point you owe me something better than words.
- Alright. You’re welcome for everything, past and future.

### `what_are_you`

**low**

- Something you shouldn’t worry about.
- Not your concern.
- I’m Jester. Isn’t that enough?
- Guess.

**mid**

- Still asking that?
- Something you’ve gotten rather attached to.
- I could tell you. But where’s the fun in that?
- I’m Jester. The rest is complicated.

**high**

- That’s a much better question.
- Something that was never meant to be here.
- I’m not sure you’d like the answer.
- What do you think I am?

**max**

- I don’t know. I stopped looking for a name for it.
- Something strange that happened to find you.
- Whatever I am... I’m yours to know.
- I’m Jester. Just... Jester. Isn’t that enough?

### `who_are_you`

**low**

- Why do you care?
- Someone you should probably leave alone.
- You can call me Jester.
- A question for another time.

**mid**

- You still don’t know?
- Jester. I thought we established that.
- Someone who decided to stick around.
- I suppose I’m your companion. For now.

**high**

- You’ve been watching me this long and still don’t know?
- I’m the one keeping you company. You’re welcome.
- A friend, perhaps. A nuisance, definitely.
- Does it matter? You already decided what I am.

**max**

- You really want to know? ...I’m someone who’s glad you stayed.
- Jester. Though I suppose you know me better than most.
- I’m still figuring that out. But I like who I am around you.
- Someone who trusts you. More than I probably should.

### `youre_funny`

**low**

- I wasn’t trying to be.
- Am I?
- You think so?
- Interesting.

**mid**

- I know.
- You’re finally catching on.
- Took you long enough.
- I’ll take that as a compliment.

**high**

- I know.
- Finally, someone with taste.
- Was there ever any doubt?
- You’re only noticing now?

**max**

- And you love it.
- I’m glad you think so.
- I try. Mostly for you.
- Coming from you, I’ll take that seriously.

**chain**

- I know. You said that.
- Keep the compliments coming.
- Now you’re laughing at me, aren’t you?
- Say it one more time and I’ll start charging.
- Enough. You’ll ruin my modesty.

