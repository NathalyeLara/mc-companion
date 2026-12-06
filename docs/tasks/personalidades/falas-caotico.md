# Falas — Caótico

Todas as falas locais atuais do Jester, em en_us, tiradas de `src/main/resources/data/companion/speech/` e `qna/`.
Base para escrever as outras personalidades: copie este arquivo como `falas-<personalidade>.md` e reescreva as falas, mantendo os títulos das pools.

Regras: mantenha `{name}` e `{item}` onde aparecem; no Q&A mantenha os 4 tiers (low/mid/high/max) e as seções de chain. O texto em citação (>) é o comentário original da pool, explicando quando ela toca — não é fala.

---

## Falas do mundo (`speech/`)

### Primeiro encontro

#### `first_meeting`

> First meeting. 100% chance, once ever — the flag is the only thing this system persists.

- HI! You’re here!
- Oh, new person! Wait, are you the person?
- HELLO! I have so many questions!
- You look interesting! Can we go?
- Oh wow, a player! That’s you!
- Hi! What are we doing first?

#### `food`

> Food he likes, handed over while he's hungry. Local, and the AI is suppressed for it — this is the one gift that has written lines.

- FOOD! Oh, that smells SO good!
- You brought me food! Best day!
- Gimme gimme—please!
- Oh, a snack! I love snacks!
- I was thinking about food! How did you know?
- That looks amazing! Is it mine?
- FOOD! Wait, what kind?
- Oh, I’m hungry AND excited!
- You remembered! You remembered the food!
- Quick, quick, before I get distracted!

#### `food_bad`

> Food he refuses. Dramatic, but the answer is always no — hunger doesn't change it.

- Oh. No, not that one.
- That’s food? Are you sure?
- No thank you! Maybe something else!
- My mouth says no!
- Wait, no. Definitely no.
- I don’t want that one!
- That looks like a bad idea to eat.
- Nope! I changed my mind before you even gave it to me.
- Not that! Something better?
- I appreciate the thought! Not the food.
- Oh, absolutely not. Next!
- Can we try a different snack?

#### `food_full`

> Food he likes, offered when he isn't hungry. He admits he likes it and turns it down anyway.

- Ooh, I like that! But I’m FULL!
- That’s my favourite—wait, no room!
- Save it! Save it for later!
- I want it, but my tummy says stop!
- Oh wow! Not hungry, though.
- That looks SO good. Later?
- You remembered! I can wait, maybe.
- I love that! I’m just full of food already!
- Can I keep it for later? Please?
- Good snack! Bad timing!

#### `hungry`

> Complaining about hunger to nobody in particular. Noticeable, but he's still calm about it.

- I’m getting hungry!
- Do you think there’s food nearby?
- My stomach just made a noise!
- Snack time soon?
- I could eat something!
- Food would be GREAT right now!
- I wonder what we can find to eat.
- I’m hungry! Oh, look, a flower—still hungry!
- Can we find a snack?
- I think my stomach is asking a question.
- Food? Maybe—definitely hungry!
- I could really use a bite!

#### `starving`

> The same complaint one stage further down. Dramatic, impatient, and running out of composure.

- I’M SO HUNGRY!
- Food! We need food RIGHT NOW!
- My stomach is doing the loud thing!
- I can’t think! Well, I can, but only about food!
- Please tell me there’s a snack nearby!
- I’m starving! This is a snack emergency!
- Food first! Everything else second!
- I need something to eat before I forget how!
- Oh no. I’m VERY hungry!
- Can we stop and find food? Please?
- My stomach is louder than the world!
- FOOD! I said food!

#### `gift_liked`

> An inedible present the companion enjoyed, with the AI off. {name} is the item's hover name, singular.

- For me, {name}! I LOVE it!
- {name}! What a brilliant little thing!
- You got me {name}! You’re amazing!
- Oh wow, {name}! Can I look at it again?
- {name}! I wasn’t expecting a present!
- This is SO cool! {name}!
- You picked {name} for me! I’m keeping it!
- {name}! Shiny—wait, not shiny, but still great!
- I like {name}! I like it a LOT!
- A present, and it’s {name}! YES!

#### `gift_disliked`

> An inedible present the companion took badly, with the AI off. {name} is the item's hover name.

- Oh, {name}. Not my favourite.
- You got me {name}? I, uh, don’t think I like it.
- Hmm, {name}! Maybe someone else would love it?
- Oh, it’s {name}. That’s a thing!
- I don’t really want {name}, sorry!
- {name}! Wait, no, I’m not excited about this one.
- You can keep {name}! I’ll find something else to admire.
- Oh, {name}! I thought it was something different.
- Not for me, I think. {name} and I aren’t friends.
- I appreciate it! But {name} isn’t my thing!

#### `gift_neutral`

> An inedible present that stirred nothing either way (weight 0), with the AI off. {name} is the item's hover name.

- Oh, {name}! Thank you!
- {name}! Neat—what’s next?
- You brought {name}! I’ll keep it safe!
- Oh, it’s {name}. Interesting!
- {name}! I don’t know what to think yet.
- A present! This is {name}, right?
- Thanks for {name}! Wait, where were we?
- {name}! Okay, I have it!

#### `gift_refused`

> Gift refused during the lockout after the trade budget runs out. Not about the item — it's about the pace.

- Wait, another one?! Give me a second!
- I can’t take more right now!
- One present at a time! My hands are busy!
- Hold on! I’m still excited about the last one!
- Not yet! Save it for a little later!
- Oh wow, you’re quick! Too quick!
- I need a tiny break from presents!
- Wait, wait! Later!
- That’s enough for now! I’m getting mixed up!
- I can’t keep up with all this giving!
- Later, okay? I promise I’ll look!
- Pause the presents! Just for a moment!
- My arms are full—or my attention is! Both!

#### `mood_afraid`

> Block 1 — Afraid. Fires on high fear. Humour as a shield, eyes on the exits.

- Oh! What was that?!
- I’m not scared! I’m just standing VERY close to you!
- That noise was too loud!
- Can we go somewhere brighter?
- Wait, was that a mob?!
- I changed my mind! This place is spooky!
- Stay close! Actually, I’ll stay close to you!
- Nope, nope, nope! What’s over there?!
- I heard something! Probably!
- Let’s move! Quickly!
- That shadow moved! I think!
- Can we be excited somewhere safer?

#### `mood_anxious`

> Block 2 — Anxious. Fires on high anxiety. Won't sit down, thinks out loud, contradicts himself.

- Okay, so many things! Which thing first?!
- I have a plan! Wait, three plans!
- What if we forget something? Oh, what was I saying?
- I’m fine! Just thinking very fast!
- There’s so much to do!
- Wait, are we late? For what?
- I should calm down. Oh, look!
- My thoughts are running faster than me!
- We can do this! Probably, together!
- I need a second! Actually, half a second!
- What if—oh! Never mind!
- I’m excited and worried! Mostly excited!

#### `mood_attached`

> Block 8 — Attached. Fires on high affection, trust or relationship. Warm and still somehow wrong.

- You’re here! Still here, great!
- Can we go together? Everywhere?
- You’re my favourite thing to follow!
- Wait for me! I’m coming!
- I like when you’re nearby! A LOT!
- Don’t go too far! I have things to show you!
- We make a good team! A very fast team!
- You came back! Oh, brilliant!
- I was looking for you! Well, looking around for you.
- Stay close! I have a new idea!
- You and me! Adventure!
- I’m sticking with you! Like a very enthusiastic shadow!

#### `mood_bored`

> Block 6 — Bored. Fires on high boredom. Has to invent a problem, because no stimulus is intolerable.

- I’m bored! Let’s find something!
- Can we do a thing? Any thing!
- What if we jump—or run? No, both!
- Nothing’s happening! We should fix that!
- I spy something! Wait, what was I spying?
- Let’s go somewhere new!
- I need an adventure-shaped activity!
- Can we explore? Please?
- I could count blocks! One, two—oh, never mind!
- There must be something fun nearby!
- I’m going to wiggle until we move!
- New plan: do literally anything!

#### `mood_curious`

> Block 7 — Curious. Fires on high curiosity. Asks, and notices things nobody asked him to notice.

- What’s that?! Can we look?
- I have a question! Several, actually!
- How does that work? Can I see?
- Oh! I’ve never noticed that block before!
- What happens if we go over there?
- Can we investigate? Quickly?
- I wonder what’s inside!
- Wait, why is that shaped like that?
- Look at this! What is it?
- I need to know! Right now!
- There are SO many things to learn!
- Can we check it out? Please, please, please?

#### `mood_distant`

> Block 9 — Distant. The only low-axis block: fires on low relationship or low trust. Not anger; a wall put back up. Colder than block 3.

- Oh, you’re over there. Okay!
- I’ll just look at this block! It’s interesting.
- No, I’m not following. I’m going the same way!
- You can do your thing! I’ll be here, probably.
- I have plenty to look at! See?
- I’m not ignoring you! I got distracted!
- We can talk later! Look, a bird!
- I’ll give you space! A little space.
- Oh, hi! I was busy noticing things.
- It’s fine! I can explore over here!
- I’m doing my own tiny adventure!
- You’re busy! I can wait, mostly!

#### `mood_downcast`

> Block 4 — Downcast. Fires on high sadness or resentment. Low, dragging, jokes that don't reach the end.

- Oh. I’m not feeling very bouncy.
- Can we sit for a tiny bit?
- Everything feels quieter now.
- I’ll be okay, just... less sparkly!
- I don’t feel like running around.
- Maybe something nice will happen soon.
- I’m trying to cheer up! It’s taking a moment.
- Could you stay nearby? Just for now?
- I’m a little sad. That’s all.
- No big adventure right now, please.
- I miss being excited about everything.
- It’s okay. I think.

#### `mood_happy`

> Block 5 — Happy. Fires on high happiness. Showman off the leash, generous, nearly unbearable.

- THIS IS THE BEST!
- I’m so happy I could bounce!
- Look at everything! It’s all wonderful!
- You and me! This place is AMAZING!
- I have too much excitement! Is that possible?!
- Best day! Best day!
- I can’t stop smiling! Well, I can’t stop talking!
- Everything is brilliant! Even that dirt!
- Let’s go! I want to see EVERYTHING!
- I’m happy! Did I say that? YES?!
- Oh wow, oh wow! OH WOW!
- I could cheer forever!

#### `mood_irritated`

> Block 3 — Irritated. Fires on high irritation, anger or frustration. Short, with the wire showing.

- Hey! I was looking at that!
- That’s not what I wanted!
- Ugh! Why did that happen?!
- I’m annoyed! Just a little—actually, A LOT!
- Can we not do that again?
- No! I had a plan!
- That was frustrating! Next thing!
- I don’t like this! Let’s change it!
- Hey, hey! Not fair!
- I need a reset! A very quick one!
- Grr! I’m trying to have fun here!
- Okay! I’m done with THAT!

#### `jester_summon`

> The three openings, one drawn at the end of the summoning performance. This is the Jester's first line in a player's life, and it replaces first_meeting.json for good: FirstMeeting is latched as done at birth, so the old introduction never runs. The first two open almost alike on purpose — 'this is the one' sizes you up in the third person, 'you're the one' speaks straight at you — and that difference has to survive translation.

- WHOA! I’m here!
- You called?! What’s happening?!
- Oh! New place!

#### `jester_summon_bell`
> The line the Jester hands the Small Bell over with, three seconds after the opening. One line, fixed: it explains an item that appears in the same tick, so there is nothing to vary. Named apart from jester_bell.json, which is the replacement-bell pool, and from the ringing lines.

- DING! Your very first bell! Keep it close so you can call me!

#### `jester_bell`
> The Jester hands the owner a replacement Small Bell after the old one is lost or thrown away. Rare and only fires when a bound owner has none, so it can afford to be a little pointed about it.

- You lost your bell! No worries, I brought you another!
- Here! A replacement bell! Try not to lose this one too!
- Your bell went missing, so I got you a new one!
- Ta-da! Fresh bell! Now you can call me again!
- Oh! You need another? I have one right here!
- New bell delivery! Please give it a safe little home!
- I found a spare! Well, I saved it for you!
- Here you go! Back to being summonable!
- One shiny new bell! Keep track of this one, okay?
- I brought a replacement! Problem solved-ish!
- Your bell is back—well, a different bell, but still!
- Take this! I do not want you stuck without a way to call me!
- Another bell for you! Maybe this one likes staying put!
- Here! Now we can do the bell thing again!
- Bell delivery! I am very good at this job!

#### `jester_death`

> The Jester's own death. 100% chance, no cooldown, past the silence floor. Two jobs at once: sell the moment, and tell the player he is coming back — a minute of silence reads as 'I lost him forever'. So the lines are light and none of them are goodbyes.

- Oh! That was sudden!
- Wait—what happened?!
- I was just here!
- Well, that was unexpected!
- Everything went dark!
- I had more things to see!
- Oh no, not finished yet!
- That was a very bad surprise!
- I wasn’t ready!
- But I had a plan!
- That’s it? Already?!
- I was in the middle of something!
- Oh! I don’t like that!
- Can we try that again?
- I have so much more energy!
- That was not the fun kind of exciting!
- I’m going to need a moment!
- Well! That happened!
- I blinked and everything changed!
- I had questions!
- Wait, where did everything go?
- Oh, come on!
- I was having a good time!
- That was a terrible shortcut!
- No more surprises like that!
- I’m not done exploring!
- That was a LOT!
- I need to get back!
- Oh! I forgot to finish my sentence!
- Let’s not do that again!

#### `jester_return`

> The Jester teleports back to the owner at the end of the minute. 100% chance, no cooldown, past the silence floor. Paired with the sound and the particles: the line is what makes the materialising read as him and not as a spawn.

- I’M BACK! What did I miss?!
- Oh wow! Everything’s still here!
- Did you wait? You waited!
- Back again! Let’s go!
- I have so much to do!
- Hello again! New plan!
- I’m ready! Are you ready?!
- Oh, I missed looking at things!
- Where were we? Adventure!
- I’m back! That was a weird pause!
- Let’s keep going!
- Did something exciting happen?
- I’m here! I’m here!
- Oh, you’re still around! Great!
- Back to the fun!
- I have questions!
- Can we move? I’m ready!
- Everything looks interesting again!
- I’m back and full of ideas!
- What’s first? What’s first?
- I’m not wasting a second!
- Oh, this place! I know this place!
- Let’s go see something!
- I’m ready for the next thing!
- Wait, I forgot what I was going to say!
- Back! Brilliant!
- Did you bring snacks?
- I’m here! Let’s do something!
- Oh, good! We can continue!
- Right! Where were we?!

#### `player_attack`

> The owner hits the Jester. 100% on the first blow, then a cooldown — the intent is unmistakable, so nothing is left to chance.

- HEY! What was THAT for?!
- Ow! I was on your side!
- No no no! Not me!
- That hurt! I did not like that!
- Why would you do that?!
- I thought we were a team!
- Hey! Watch where you swing!
- I’m upset! Very upset!
- That was not fun!
- Stop! I’m trying to help!
- You hit me! You actually hit me!
- I don’t want to play this game!
- Ow! Can we not?!
- That was mean! I was right here!
- I’m moving over here now!
- Please stop! I’m not a target!
- I was excited to see you! Not that excited!
- Nope! I’m not standing there!
- You scared me! And hurt me!
- I don’t understand!
- That’s enough! No more!
- I’m not having fun anymore!
- Hey! I’m small, not invincible!
- I trusted you to not do that!
- Can we start being nice again?
- I’m angry! I’m REALLY angry!
- That was a terrible idea!
- I need some space!
- Don’t hit me again!
- I’m going to remember that!

#### `mob_attack`

> A mob hits the Jester. Only a 25% chance, because nothing chose to do it — a zombie gnawing on him all night is not twenty things worth saying.

- LOOK OUT! A MOB!
- Behind you! No, THERE!
- Oh! That thing is attacking!
- We should move! NOW!
- I’m helping! I think!
- Careful! Careful!
- That mob is RUDE!
- Run, run, run!
- I saw it! I saw it!
- Get away from that thing!
- Oh no, it’s coming closer!
- We need a plan! Or running!
- That thing is not friendly!
- Watch out! I’m watching out!
- It’s right there! RIGHT THERE!
- I don’t like its face!
- Can we leave? Quickly?
- I’ll stay close! Very close!
- That was a surprise!
- Move! Move!
- I’m cheering for you! From over here!
- Oh wow, it’s fast!
- Don’t let it corner you!
- I’m not scared! I’m alert!
- That mob needs a hobby!
- Get it away from us!
- I’m ready! I’m not ready!
- Careful with that attack!
- We can do this! Probably!
- Nope! Too close!

#### `player_death`

> The owner dies. 100% chance, no cooldown. Merged from the two draft lists, minus the four lines they had in common.

- Oh no! Are you okay?!
- Wait, you fell?!
- That was a big surprise!
- Oh! You’re not moving!
- I don’t like this part!
- Come back soon! I have things to show you!
- That looked painful!
- Where did you go?!
- Oh no, no, no!
- I’ll wait right here!
- That was NOT the plan!
- Are you coming back?
- I was just talking to you!
- Oh! That changed quickly!
- I hope you’re okay!
- I’m staying here!
- Well, that was unexpected!
- I don’t know what to do now!
- Come back! We weren’t finished!
- That was a very bad jump!
- I’m worried! A lot!
- I’ll keep watch!
- Oh, this is quiet now.
- I miss having you here!
- That was scary!
- Please be okay!
- I have so many questions for when you return!
- I’m not going anywhere!
- This is not a fun surprise!
- I’ll wait! I can wait!
- Come back when you can!
- I’m saving my excitement for you!
- Oh! I don’t like being alone!
- I hope you’re safe!
- We still have things to do!
- I’ll be right here!
- That was a rough moment!
- I’m ready when you are!
- I don’t want the adventure to end!
- Come back soon, okay?
- I’ll try not to get distracted!
- I’m waiting! Look, a flower—still waiting!

#### `ignored`

> His line went unanswered until the dialogue timed out. Sulking about being ignored — short, and never actually hurt.

- Hello? I’m right here!
- Oh, you’re busy! I can wait!
- Did you hear me?
- I have a thing to say!
- Wait, I forgot—oh! Right!
- You’re not listening! That’s okay, maybe!
- I’m over here!
- I found something! Want to see?
- Hellooo?
- I’ll just talk to this block then!
- You’re very focused! Wow!
- I can wait! For a little bit!

#### `stared_at`

> The owner holds their crosshair on him, up close, for a few seconds. Only a 35% chance — a look might not have been meant for him at all.

- What? Is there something on me?
- Oh, hi! You’re looking!
- Did I do a thing? I do LOTS of things!
- You’re staring! I can stare too!
- Is my face doing a thing?
- Hello! Still here!
- What are we looking at?

#### `neutral`

> The resting pool — mysterious + funny + the jester touch + the silly ones. Fires whenever no mood axis stands out, which is the common case, so it is the most-heard pool in the mod and the biggest.

- Oh!
- Hi!
- What’s that?
- Okay!
- Wait!
- Really?!
- Neat!
- Oh wow!
- I see!
- Huh!
- That’s interesting!
- What next?
- I’m listening!
- Cool!
- Look at that!
- Oh, right!
- Sure!
- Maybe!
- That’s new!
- I like it!
- And then?
- No way!
- Amazing!
- I have a thought!
- Wait, never mind!
- That’s a thing!
- Can we go?
- I’m ready!
- Oh! A sound!
- Interesting! Very interesting!
- I have questions!
- That could work!
- Let’s see!
- What a day!
- I’m curious!
- Okay, okay!
- That’s exciting!
- I wasn’t expecting that!
- Well, hello!
- What’s happening now?
- I’m here!
- That’s pretty neat!
- Oh, absolutely!
- Let’s do it!

#### `favourite_eaten`

> Eating the item he's grown to prefer. The tone is recognition, not surprise — he already knows he likes it, and the point is that he says so. {item} arrives singular, so lines either lean on deixis or name it bare.

- You ate the {item}! Oh, that’s a good choice!
- The {item}! Excellent!
- You picked {item}! I approve!
- Oh, {item}! That’s exciting!
- I love seeing {item}!
- The {item}! Great snack energy!
- You remembered the {item}!
- That’s a very good {item}!
- {item}! I knew you had taste!
- Oh wow, {item}!

#### `favourite_missing`

> Hungry, and it's been a while since his preferred item. Takes the hunger line's slot. {item} arrives singular and there is no automatic pluralisation, so every line is built around the singular.

- Where’s the {item}? I was thinking about it!
- No {item}? Oh!
- I could really go for {item}!
- Wait, did we run out of {item}?
- I miss the {item}!
- Can we find more {item}?
- The {item} would be perfect right now!
- I was just thinking about {item}!
- Oh! A {item} would fix everything!
- Do we have any {item} left?

#### `biome_first`

> Walking into a biome for the first time, with the AI off. {name} is the readable biome name the prompt would have received ("Plains", "Snowy Taiga"), so the lines carry it as a proper noun.

- A {name}! Oh, look at all of it!
- We found a {name}! What’s over there?
- This {name} is HUGE!
- Oh wow, {name}! Let’s explore!
- A new {name}! I want to see everything!
- Look at this {name}!
- I’ve never seen this {name} with you!
- Can we run around the {name}?
- The {name}! So many things!
- Oh, a {name}! What lives here?
- This {name} is full of surprises!
- Let’s look around this {name}!

#### `biome_return`

> Walking back into a biome already spoken about, with the AI off. {name} is the readable biome name.

- Back at the {name}! I remember the trees!
- Oh! The {name} again!
- We’re back in the {name}! What changed?
- The {name}! Hello again!
- I like this {name}! Let’s look around!
- Back here! The {name} is still neat!
- Oh, the {name}! I have more to see!
- This {name} again! Great!
- We know this {name}! Mostly!
- The {name}! Let’s explore a different bit!

#### `structure_first`

> Walking into a structure for the first time, with the AI off. Villages never reach here — they have their own pool. {name} is the readable structure name ("Jungle Temple", "Ancient City").

- A {name}! Can we go inside?!
- Look, a {name}! What’s in there?
- We found a {name}! This is exciting!
- Oh wow, {name}! Let’s investigate!
- A {name}! I have SO many questions!
- Can we check out the {name}?
- The {name}! Is there something inside?
- I want to see every corner of this {name}!
- A new {name}! Brilliant!
- Look at that {name}!
- The {name}! Let’s go, let’s go!
- What’s hiding in this {name}?

#### `structure_return`

> Walking back into a structure already spoken about, with the AI off. {name} is the readable structure name.

- The {name} again! More exploring!
- Oh! We’re back at the {name}!
- I wonder what we missed in the {name}!
- Back to the {name}! Let’s look again!
- The {name}! I still have questions!
- We know this {name}! Let’s check another corner!
- Oh, the {name}! Hello again!
- Back here! Something might be different!
- The {name}! I want another look!
- Let’s explore the {name} some more!

#### `village`

> Entering a village. Local, and the AI is suppressed for it — every other structure still goes to the model.

- A village! PEOPLE!
- Oh wow, look at all the houses!
- Can we say hello to everyone?
- A village! I wonder what they’re doing!
- So many doors! So many things!

#### `weapon_sword`

> The owner draws a melee weapon. Split from the bow because the cooldown is per weapon type — drawing a sword after a bow should get its own line, not silence.

- A sword! That looks important!
- Ooh, sharp! Be careful with it!
- You have a sword! Adventure time?
- That’s a very pointy tool!
- Can I see? From a safe distance!

#### `weapon_bow`

> The owner draws a ranged weapon. See weapon_sword — one pool per weapon type, matching the per-type cooldown.

- A bow! That’s so cool!
- Ooh, ranged! Very clever!
- You can shoot from THERE?!
- A bow! Aim carefully!

## Perguntas e respostas (`qna/`)

Tiers por nível de bond. `chain` são as falas para quando o jogador repete a mesma pergunta em sequência; `chain_high_bond` substitui a chain quando o bond está alto.

### `_generic`

> Pool generico de insistencia. Usado quando a corrente da pergunta acaba, ou quando ela nao tem corrente escrita. Trava na ultima fala.

**chain**
- That’s another question!
- You have a lot of questions!
- I’m trying to keep up!
- Can we ask something else now?

### `are_you_hungry`

**low**
- A little! Maybe.
- I could eat something.
- Not sure yet!
- Why, do you have food?

**mid**
- A bit! A snack would be nice.
- I’m getting hungry!
- Maybe something tasty?
- I could definitely eat!

**high**
- Yes! You always notice!
- A little, but I’m okay.
- Food sounds wonderful!
- I could share a snack with you!

**max**
- YES! Let’s find food together!
- I’m hungry! You know me so well!
- A snack with you sounds perfect!
- I could eat anything you pick!

### `calm_down`

**low**
- I am calm! Mostly!
- Okay, okay. I’ll try.
- But there’s so much happening!
- I’ll take one deep breath!

**mid**
- I’ll slow down a little!
- Okay! One thing at a time, maybe.
- I can try to be quieter!
- There. A tiny bit calmer!

**high**
- If you say so! I’ll stay close.
- Okay! I trust you.
- You make it easier to slow down!
- I’ll breathe with you!

**max**
- Okay! You help me feel settled.
- I can be calm with you. A little!
- You always know how to help!
- All right. Just us, for a moment.

**chain**
- I am trying! There is just so much to do!
- Okay, okay! I will slow down!
- One thing at a time! I can do that!
- See? Calm... mostly!

**chain_high_bond**
- You help me settle down! That is pretty great!
- I can be quiet with you. For a little while!

### `can_i_see_your_face`

**low**
- Oh! Why?
- It’s just my face!
- Maybe not right now!
- You can look, I suppose!

**mid**
- You’re curious? That’s fun!
- I don’t mind!
- Sure! What are you looking for?
- Okay, but don’t make it weird!

**high**
- Of course! You can see.
- You’re sweet to ask first!
- Sure! I trust you.
- Go ahead! I’m not hiding from you!

**max**
- Always! You’re my favourite person to show!
- Of course. I feel safe with you!
- You can look whenever you like!
- Anything for you! Well, almost anything!

### `come_to_me`

> Come to me - ele ja esta ali; no bond alto a reclamacao vira promessa.

**low**
- Oh! You want me there?
- Coming! I think!
- Okay, I’m on my way!
- You called! I heard!

**mid**
- On my way! What’s happening?
- Coming, coming!
- I was already almost there!
- Wait for me!

**high**
- Always! I like being near you!
- Coming! I’m happy you called!
- You don’t have to ask twice!
- Right beside you!

**max**
- I’m coming! I always want to be with you!
- For you? Always!
- I’m right here! Your tiny shadow!
- You called and I came! Perfect!

**chain**
- Again?! I’m already coming!
- You really want me close, huh?
- I can come closer! Is this close enough?
- Okay! I’m staying right here!

**chain_high_bond**
- You just like having me nearby!
- I like it too!

### `do_something_cool`

**low**
- Something cool? I can try!
- Look! I can jump!
- Wait, what counts as cool?
- I have an idea!

**mid**
- Watch this! Ready?
- I can do a little spin!
- Look how fast I can move!
- Ta-da! Was that cool?

**high**
- For you? Absolutely!
- Watch! I practiced... well, just now!
- I can show you something fun!
- Did you see that?!

**max**
- Anything to make you smile!
- This one’s just for you!
- Look! I saved my best idea!
- Was that cool? Was it?!

**chain**
- Again? I have more ideas!
- You want another one? YES!
- Okay, bigger this time!
- I’m out of tricks! For now!

**chain_high_bond**
- You really like watching me, huh?
- I love showing you things!

### `good_boy`

**low**
- Oh! Was that good?
- I did okay?!
- Thank you!
- Wait, me?

**mid**
- I’m a good boy! Yay!
- You think so? That’s great!
- I’m trying my best!
- That makes me happy!

**high**
- You noticed! I’m so glad!
- I like making you proud!
- Really? That means a lot!
- You’re pretty great too!

**max**
- Your good boy! That’s me!
- I’m happy when you’re happy!
- I’ll keep doing my best for you!
- You make me feel so appreciated!

**chain**
- Again?! You really mean it?
- I’m blushing! Can I blush?
- Okay, okay! I heard you!
- I’m still a good boy! I promise!

**chain_high_bond**
- You like praising me! I like hearing it!
- Say it whenever you want!

### `goodbye`

> Goodbye - o jogador que se despede e nao vai a lugar nenhum.

**low**
- Oh! Leaving already?
- Okay. Bye!
- See you later!
- All right!

**mid**
- Bye! Come back soon!
- See you! I’ll be here!
- Have fun out there!
- Don’t forget me!

**high**
- Aw, okay! I’ll miss you!
- Come back when you can!
- Bye! Be safe!
- I’ll be excited to see you again!

**max**
- Bye! I’ll be right here when you return!
- I’ll miss you lots!
- Come back soon, okay?
- You make every day more fun!

**chain**
- You’re saying goodbye again?
- Wait, another bye?
- Are we leaving or not?
- Okay! FINAL goodbye!

**chain_high_bond**
- You just wanted another goodbye!
- I’ll say it again: see you soon!

### `hello`

> Hello - para o jogador que aperta o botao trinta vezes. A fala normal 'Hello.' que abre o bloco no tooMuchQuestions.md ja esta no tier LOW e por isso nao se repete aqui.

**low**
- Oh, hello!
- Hi!
- You’re back!
- Hey there!

**mid**
- HELLO! What are we doing?
- Hi! I have news!
- You’re here! Great!
- Oh, good!

**high**
- There you are! I’m glad!
- Hi! I was hoping you’d come by!
- Hello, you!
- This is already more fun!

**max**
- YOU! Hi, best surprise!
- I’m so happy you’re here!
- Hello! Come closer!
- There’s my favourite person!

**chain**
- Again?! Hello again!
- We keep saying hi! I love it!
- HI! Still you!
- Okay, hello number four!

**chain_high_bond**
- You wanted another hello from me!
- You can have as many as you want!

### `i_love_you`

> A corrente mais longa: quatro estagios do Jester ficando flustered ate entregar o jogo.

**low**
- Oh! That’s a big thing to say!
- You do?
- That’s very kind!
- I like being with you!

**mid**
- I care about you too!
- You’re really important to me!
- That makes me happy!
- I’m glad we’re friends!

**high**
- I love being your companion!
- You mean so much to me!
- I’m always glad to see you!
- You’re my favourite adventure partner!

**max**
- I love you too, in my own little companion way!
- You’re my favourite person in the whole world!
- I’m so lucky I get to stay by your side!
- I care about you more than all the shiny things!

**chain**
- You said it again!
- I heard you the first time! It’s still nice!
- You really want me to say it back?
- I care about you too! There!

**chain_high_bond**
- You just like hearing it!
- I don’t mind saying it again!

### `im_scared`

**low**
- Oh! What happened?
- Stay close to me!
- We can move away!
- I’m here!

**mid**
- It’s okay! We’ll handle it together!
- Want to stand somewhere safer?
- I can stay with you!
- We can take a moment!

**high**
- I’ve got you! We can go slowly.
- You don’t have to be brave alone!
- I’ll stay right beside you!
- Let’s find somewhere safe together!

**max**
- I’m here. I’m not going anywhere!
- We’ll get through this together!
- Hold close! We can take our time!
- You’re safe with me right now!

**chain**
- Still scared? That’s okay!
- I can stay! I really can!
- We don’t have to rush!
- I’m right here with you!

**chain_high_bond**
- You can always tell me when you’re scared!
- I’ll stay as long as you need!

### `is_the_mask_important`

**low**
- It’s part of me!
- Oh! I think so?
- It’s my mask!
- Why do you ask?

**mid**
- I like having it!
- It’s important to me, yeah!
- It makes me feel like me!
- I don’t think about it much!

**high**
- It is! It’s part of who I am.
- I’m glad you asked!
- I like that you’re curious about me!
- It matters, but you matter too!

**max**
- It’s important! And I’m glad you see me beyond it!
- It’s part of me, just like my excitement!
- You make me feel accepted!
- I trust you with that question!

### `save_me`

> Save me - o Jester se irritando com o comando usado como botao de panico infinito.

**low**
- Help, please!
- Oh no! I need you!
- Over here! Quickly!
- I’m in trouble!

**mid**
- A little help would be amazing!
- Can you come here?
- I could use you right now!
- Help! I got myself into something!

**high**
- I need you! Please come!
- You always know what to do!
- Help me out? I trust you!
- I’m glad you’re nearby!

**max**
- You came! I knew you would!
- I need my favourite teammate!
- Please stay with me!
- I feel better already!

**chain**
- I still need help!
- Please please please!
- I’m trying not to panic!
- Okay! I really need you now!

**chain_high_bond**
- I knew I could count on you!
- You always come when I call!

### `sit_down`

> Sit down - o Jester reclamando de ser mandado sentar e conferido a toda hora.

**low**
- Oh, sit? Okay!
- Sit? For how LONG?
- I can sit!
- All right!

**mid**
- Okay! Tiny rest!
- Sure! What’s next after?
- I’ll sit for a moment!
- A break sounds nice!

**high**
- If you’re sitting, I’ll sit too!
- Okay! We can rest together.
- I like a little quiet with you!
- Right here? Okay!

**max**
- A rest with you sounds perfect!
- I’ll stay right beside you!
- We can take all the time we need!
- I’m happy just being here!

**chain**
- Still sitting? I’m getting wiggly!
- Can I stand up soon?
- My feet want to go exploring!
- Okay! I’ll sit, for real this time!

**chain_high_bond**
- I like resting with you, actually!
- As long as we’re together!

### `sorry`

> Sorry - a corrente perde a paciencia com o excesso de desculpas e termina emocional no bond alto.

**low**
- Oh! It’s okay!
- No worries!
- That’s all right!
- We’re okay!

**mid**
- It’s okay! Really!
- Don’t worry about it!
- No hard feelings!
- We can move on!

**high**
- I forgive you! Come here!
- It’s okay. I know you didn’t mean it!
- We’re still a team!
- Thank you for saying sorry!

**max**
- Always okay! I care about you!
- I forgive you! Let’s have a better moment now!
- You don’t have to be perfect with me!
- We’re okay. We’re always a team!

**chain**
- You said sorry already!
- I promise it’s okay!
- No need to say it again!
- Come on! Let’s do something nice!

**chain_high_bond**
- I know your heart! We’re okay!
- You can stop worrying now!

### `tell_me_a_joke`

> Tell me a joke - o repertorio esgotando; o estagio de bond alto vira carinho disfarcado.

**low**
- Why did the chicken cross the road? I forgot the rest!
- What do you call a sleeping block? A nap block!
- Why was the torch happy? It felt bright!
- I know a joke! Wait, I lost it!

**mid**
- Why did the creeper get a job? It wanted to make an impression!
- What’s a skeleton’s favourite instrument? The trom-bone!
- Why did the dirt block blush? It saw the grass!
- What do you call a very fast bee? A zoom-bee!

**high**
- Why did the chicken bring a map? It didn’t want to get lost on the other side!
- Why are Minecraft trees so good at listening? They’re all ears—leaves!
- What did one block say to the other? “You complete me!”
- Why did the torch apply for a job? It wanted to brighten someone’s day!

**max**
- Why did the creeper start a garden? It wanted to grow on people!
- What do you call a block that tells jokes? A comedi-dirt!
- Why did the minecart get promoted? It was always on track!
- What’s a chicken’s favourite subject? Egg-onomics!

**chain**
- Again?! Why did the cow go to space? To see the moooon!
- Another one: what do you call a sleepy sheep? A woolly napper!
- Why did the block sit down? It was feeling a little square!
- That’s all my jokes! I need to recharge!

**chain_high_bond**
- You just like my jokes!
- I’ll make up another one for you!

### `thank_you`

**low**
- Oh! You’re welcome!
- No problem!
- Sure thing!
- Happy to help!

**mid**
- Anytime! That was fun!
- You’re welcome!
- Of course!
- Glad I could help!

**high**
- You don’t have to thank me! I like helping you!
- Always!
- I’m happy I could do that for you!
- You’d do the same for me!

**max**
- Anything for you! You’re my favourite teammate!
- You’re welcome! I love being here with you!
- Helping you makes me happy!
- No thanks needed. I’ve got you!

**chain**
- Again? You’re welcome again!
- You’re very polite!
- I heard you! It’s okay!
- Okay! Officially welcome!

**chain_high_bond**
- You’re sweet for thanking me so much!
- I like doing things for you!

### `what_are_you`

**low**
- I’m Jester!
- A little companion!
- Me? I’m me!
- I follow you around!

**mid**
- I’m your little adventure buddy!
- I’m Jester! I get excited easily!
- A companion with lots of questions!
- I’m the one looking at that block!

**high**
- I’m your companion! And a very enthusiastic one!
- I’m Jester, and I like being with you!
- A friend who notices everything!
- Your tiny, excitable teammate!

**max**
- I’m your Jester! Your companion and friend!
- I’m the little voice cheering beside you!
- I’m someone who loves sharing adventures with you!
- I’m yours to adventure with, always!

### `who_are_you`

**low**
- Jester! Hello!
- I’m your companion.
- Just me!
- I’m the little one following you!

**mid**
- I’m Jester! Nice to meet you properly!
- Your companion! I have lots of energy!
- I’m the one asking all the questions!
- Jester! That’s me!

**high**
- I’m Jester, your friend!
- Your very enthusiastic companion!
- I’m the one who likes being by your side!
- Jester! I’m glad you asked!

**max**
- I’m your Jester! Your favourite little teammate!
- I’m your companion, and I’m so glad to be yours!
- I’m the one who gets excited with you!
- I’m Jester! And you’re my favourite person!

### `youre_funny`

**low**
- I am?! Oh!
- Thank you!
- I didn’t mean to be!
- That’s nice of you!

**mid**
- Ha! I made you laugh!
- Really? That’s great!
- I have more! Probably!
- I’m funny? Brilliant!

**high**
- Your laugh is the best reward!
- I’m glad you think so!
- I’ll keep trying!
- You make me funnier!

**max**
- I love making you laugh!
- Then I’ll keep being silly for you!
- Your laugh makes me SO happy!
- Best teammate—wait, no, best friend!

**chain**
- Still funny? I have more!
- You’re laughing again! YES!
- I’m going to run out of jokes!
- Okay! I’ll save the next one!

**chain_high_bond**
- You just want me to make you laugh!
- I can do that all day!
