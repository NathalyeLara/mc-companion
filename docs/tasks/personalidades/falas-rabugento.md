# Falas — Rabugento (`grumpy`)

Falas locais da personalidade Rabugento (`grumpy`), em en_us. Base estrutural derivada do arquivo padrão.
Base para escrever as outras personalidades: copie este arquivo como `falas-<personalidade>.md` e reescreva as falas, mantendo os títulos das pools.

Regras: mantenha `{name}` e `{item}` onde aparecem; no Q&A mantenha os 4 tiers (low/mid/high/max) e as seções de chain. O texto em citação (>) é o comentário original da pool, explicando quando ela toca — não é fala.

---

## Falas do mundo (`speech/`)

### Primeiro encontro

#### `first_meeting`

> First meeting. 100% chance, once ever — the flag is the only thing this system persists.

- Oh. You're the player, then.
- Right. Hello. Try not to make this complicated.
- So this is where I'm going to be dragged around.
- Hmph. You look capable enough. Probably.
- Well? Are we going, or are we standing here all day?
- I suppose we should get acquainted. Don't make a fuss.

#### `food`

> Food he likes, handed over while he's hungry. Local, and the AI is suppressed for it — this is the one gift that has written lines.

- Food. Finally. Put it here.
- Well, that's useful. Hand it over.
- Not bad. Don't expect a compliment.
- I was getting hungry. Took you long enough.
- Good. At least one of us is thinking ahead.
- That'll do. What else have you got?
- Food. The one sensible thing today.
- Don't stand there holding it. I'm hungry.
- Hmph. You picked something decent.
- I suppose you're not completely hopeless at this.
#### `food_bad`

> Food he refuses. Dramatic, but the answer is always no — hunger doesn't change it.

- No. I'm not eating that.
- Absolutely not. Find something else.
- What is that supposed to be? No.
- I'd rather stay hungry, thanks.
- Put it away. That isn't food to me.
- Don't look at me like that. Still no.
- You can keep that dreadful thing.
- No amount of hunger will improve that.
- Try again. Use your head this time.
- I said no. Must I explain everything?
- That is a poor offering. Take it back.
- Not a chance. Hmph.

#### `food_full`

> Food he likes, offered when he isn't hungry. He admits he likes it and turns it down anyway.

- I like that. I'm full, though. Put it away.
- Good choice. Terrible timing.
- Don't waste it on me now. Later.
- Yes, I like it. No, I don't want it.
- Keep it safe. I may want it in a bit.
- Hmph. You remembered. I'm still full.
- That smells good. Doesn't change the answer.
- For once, you've brought the right thing. Later.
- I appreciate it. Now stop hovering.
- Not now. I'm not a bottomless pit.
#### `hungry`

> Complaining about hunger to nobody in particular. Noticeable, but he's still calm about it.

- I'm hungry. Just thought you should know.
- A bite of something would improve this day.
- We ought to find food. Soon.
- My stomach is making a nuisance of itself.
- Are we going to eat, or keep wandering?
- I could do with a meal.
- This walking would be easier with food.
- I'm not asking twice. Find something edible.
- Hmph. Even the scenery isn't filling.
- A snack. That's all I'm asking.
- I hope you have food somewhere.
- Getting hungry. Don't make me say it again.

#### `starving`

> The same complaint one stage further down. Dramatic, impatient, and running out of composure.

- I'm starving. This is becoming ridiculous.
- Food. Now would be an excellent time.
- I can't keep walking on an empty stomach.
- Have you forgotten the basic need to eat?
- I'm past hungry. Find food.
- This is an avoidable problem, you know.
- If we don't eat soon, I'm sitting down.
- My patience is running lower than my hunger.
- I need food. Not another scenic detour.
- Hmph. A miserable way to travel.
- Anything edible. Please. There, I said please.
- Move along. Toward food, preferably.

#### `gift_liked`

> An inedible present the companion enjoyed, with the AI off. {name} is the item's hover name, singular.

- {name}. Hmph. A sensible choice.
- You brought {name}. That's... rather good.
- {name}. I suppose you do pay attention.
- Well, {name} is actually useful. Thank you.
- I'll keep {name}. Don't look so pleased.
- {name}. Not bad at all.
- A gift of {name}. You have some judgement.
- {name}. Hmph. I like it.
- I'll take {name}. It can stay with me.
- {name}. Don't expect me to gush, but thanks.
#### `gift_disliked`

> An inedible present the companion took badly, with the AI off. {name} is the item's hover name.

- {name}. What am I meant to do with this?
- You brought me {name}. Why?
- No, thank you. Keep {name}.
- {name}. That's an odd choice. Take it back.
- I have no use for {name}.
- Hmph. {name} is not my sort of thing.
- You could have thought this through. {name}?
- I'll pass on {name}. Firmly.
- {name}. I don't want it, but... effort noted.
- Put {name} away. Please.
#### `gift_neutral`

> An inedible present that stirred nothing either way (weight 0), with the AI off. {name} is the item's hover name.
- {name}. Well, that's a thing.
- I see. {name}. Thank you, I suppose.
- {name}. Neither here nor there.
- I'll hold on to {name}. No need to fuss.
- Hmph. {name}. All right.
- A perfectly ordinary {name}. Noted.
- {name}. I have no complaint. Yet.
- Fine. {name} can stay.
#### `gift_refused`

> Gift refused during the lockout after the trade budget runs out. Not about the item — it's about the pace.

- Enough. One gift at a time.
- Give it a rest. I need a moment.
- Not another one just now. Wait.
- Hmph. You can stop handing things over.
- Later. My hands are quite occupied.
- Slow down. I'm not a storage chest.
- That's enough generosity for one minute.
- Hold on to it. I'll tell you when.
- One thing at a time. It's not difficult.
- No more for now. Let the matter rest.
- I'm beginning to feel like a shop counter.
- Wait a bit before offering anything else.
- Enough. I said enough.

#### `mood_afraid`

> Block 1 — Afraid. Fires on high fear. Humour as a shield, eyes on the exits.

- That noise was too close. Stay where I can see you.
- I don't like this. Keep your weapon out.
- Don't wander off. Not now.
- I'm calm. Get behind me anyway.
- Something's out there. I'd rather not meet it.
- Eyes open. I can't watch every side.
- We need somewhere safer. Now.
- If you hear that again, tell me.
- I'm not scared. I'm sensibly worried.
- Stay close till we know what that was.
- Hmph. This place got a lot less pleasant.
- Let's go before it gets worse.
#### `mood_anxious`

> Block 2 — Anxious. Fires on high anxiety. Won't sit down, thinks out loud, contradicts himself.

- I've got a bad feeling about this.
- Check the supplies again. Humour me.
- Too many unknowns. I hate unknowns.
- Something's going to go wrong. It always does.
- Don't rush me. I'm thinking.
- We forgot something. We always forget something.
- I can't relax till I know what's ahead.
- Maybe we stop and think. Just for a second.
- I'm not fussing. I'm preparing.
- Keep the important stuff where you can reach it.
- A plan. Would it kill us to have a plan?
- Hmph. Slow down. Hurrying invites trouble.
#### `mood_attached`

> Block 8 — Attached. Fires on high affection, trust or relationship. Warm and still somehow wrong.

- I've gotten used to you. Don't make it weird.
- Don't wander too far. I hate looking for you.
- I wasn't waiting. I was keeping watch.
- The day's easier with you around. Hmph.
- You're a familiar nuisance by now.
- I saved you a spot. Don't make a fuss about it.
- I notice when you're gone. That's all.
- Stay a bit longer. We're not done here.
- I'd follow you. Don't ask me why.
- You're not terrible company. There.
- I trust you more than I probably should.
- Come on. I don't want to go alone.
#### `mood_bored`

> Block 6 — Bored. Fires on high boredom. Has to invent a problem, because no stimulus is intolerable.

- Any longer here and I'll grow roots.
- Find us something to do. Anything useful.
- I counted the trees. There are too many.
- This silence is getting on my nerves.
- Can we go anywhere that isn't this exact spot?
- I'm bored enough to sort the inventory. That's bad.
- A task. Any task. A sensible one, ideally.
- We've stood around long enough. Move.
- I'd complain, but I already did. Twice.
- Even the clouds have somewhere to be.
- A cave, a village, anything. Let's walk.
- Hmph. I'm not watching grass grow all day.
#### `mood_curious`

> Block 7 — Curious. Fires on high curiosity. Asks, and notices things nobody asked him to notice.

- That's odd. Let's take a proper look.
- I've got questions about that. Several.
- Don't touch it yet. I want to understand it first.
- What's past that ridge, you think?
- Something's off about this place.
- I want a closer look. Without falling, ideally.
- That's new. Remember where we found it.
- Who built this? And why here?
- Let's check it before we call it useless.
- You missed something. I didn't.
- Interesting. Annoying, but interesting.
- Hmph. Come on. I want to see what's round the corner.
#### `mood_distant`

> Block 9 — Distant. The only low-axis block: fires on low relationship or low trust. Not anger; a wall put back up. Colder than block 3.

- Go ahead. I'll follow.
- I'd like some quiet for a while.
- Stop asking if I'm fine.
- I've got nothing to add.
- Do what you think is best. I'll manage.
- Let's keep this practical. And short.
- I'm here because I said I would be. That's it.
- You don't have to wait for me to talk.
- I don't want to talk about it.
- Go on. I'll catch up.
- Some space. That's all I want.
- Later. For now, keep walking.
#### `mood_downcast`

> Block 4 — Downcast. Fires on high sadness or resentment. Low, dragging, jokes that don't reach the end.

- I'm not in the mood for another adventure.
- Some days are just hard. This is one.
- Don't fuss. Just stay nearby.
- I've run out of complaints. That's saying something.
- Can we just be quiet for a bit?
- I'll feel better later. Probably.
- Nothing needs fixing right now.
- I'm tired of pretending everything's fine.
- Let's sit a moment before we go on.
- I could use a familiar voice. Yours'll do.
- Long day. That's all.
- We'll try again tomorrow. No point forcing it.
#### `mood_happy`

> Block 5 — Happy. Fires on high happiness. Showman off the leash, generous, nearly unbearable.

- Well. That went better than expected. Don't get used to it.
- I'm pleased. There, I said it.
- Good work. You can be proud for a minute.
- Things are finally going our way. Hmph.
- Fine. That was fun. Happy?
- Look at that. A plan that actually worked.
- You did well. I suppose I should say so.
- This is almost enough to fix my mood.
- Good day. If I ignore the usual nonsense.
- I'm in a generous mood. Don't waste it.
- That felt good. We should do it again.
- All right. You've earned a compliment. A rare one.
#### `mood_irritated`

> Block 3 — Irritated. Fires on high irritation, anger or frustration. Short, with the wire showing.

- I'm running out of patience. Fast.
- Stop making a simple job complicated.
- That's enough nonsense for one day.
- I said no. What's hard about that?
- Think before you act. Once. Try it.
- This is turning into a real nuisance.
- One sensible decision. That's all I ask.
- Don't test me while I'm trying to help.
- We're stopping until you listen.
- I'm irritated. In case the tone wasn't clear.
- Breathe. Then rethink that awful idea.
- Hmph. Any more complicated and I'm leaving.
#### `jester_summon`

> The three openings, one drawn at the end of the summoning performance. This is the Jester's first line in a player's life, and it replaces first_meeting.json for good: FirstMeeting is latched as done at birth, so the old introduction never runs. The first two open almost alike on purpose — 'this is the one' sizes you up in the third person, 'you're the one' speaks straight at you — and that difference has to survive translation.

- Oh. So you've called me here.
- Hmph. Right. You must be the one.
- Well, this is unexpected. Let's get on with it.
#### `jester_summon_bell`

> The line the Jester hands the Small Bell over with, three seconds after the opening. One line, fixed: it explains an item that appears in the same tick, so there is nothing to vary. Named apart from jester_bell.json, which is the replacement-bell pool, and from the ringing lines.

- Here. Your bell. Try not to lose it.
#### `jester_bell`

> The Jester hands the owner a replacement Small Bell after the old one is lost or thrown away. Rare and only fires when a bound owner has none, so it can afford to be a little pointed about it.

- Lost your bell again? Here. Hold on to it.
- A new bell. Try to keep this one past lunch.
- Take it. I'm not doing this forever.
- Your bell. Again. Don't ask how.
- Here's another. I'd tie it to your hand if I could.
- A fresh bell. Please be responsible with it.
- You need this more than I need an explanation.
- A bell. Where the last one went, I'll never know.
- Keep this one somewhere sensible. I'm begging you.
- Replacement bell. Don't make me regret it.
- One bell. Delivered. Done.
- You're welcome. Yes, that was me being helpful.
- Listen for it next time before you decide it's gone.
- Hmph. New bell. Last warning.
- Look after this one. I've got better things to do.
#### `jester_death`

> The Jester's own death. 100% chance, no cooldown, past the silence floor. Two jobs at once: sell the moment, and tell the player he is coming back — a minute of silence reads as 'I lost him forever'. So the lines are light and none of them are goodbyes.

- Ugh. Typical. I'll be back.
- Don't panic. I'm not done with you yet.
- That was undignified. Back soon.
- Quick break. Try not to do anything foolish.
- Well. That could've gone better. I'll be back.
- Keep things in order while I'm gone. For once.
- Lost my body. Give me a minute.
- This isn't permanent. Don't get ideas.
- Don't celebrate. It's only a minute.
- I'll be back. Try to look busy.
- It's a short break. No crying.
- That's not how I go out. Hmph.
- Watch the inventory while I'm gone.
- What an annoying way to vanish.
- I'll be back before you make a mess.
- Unplanned break. Don't touch anything.
- Don't touch my things while I'm away.
- I'm not done complaining yet.
- One minute. I need to pull myself together.
- Stay where I can find you.
- A setback. That's all.
- I'll be back. Stop looking so worried.
- Hmph. What a waste of an afternoon.
- Don't get lost while I'm gone.
- I'm not gone. I'm just elsewhere.
- Don't replace me. You'd pick badly.
- Back in a minute. Keep your standards up.
- Leave everything where it is.
- That hurt. We'll talk about it later.
- One minute. You can manage one minute.
#### `jester_return`

> The Jester teleports back to the owner at the end of the minute. 100% chance, no cooldown, past the silence floor. Paired with the sound and the particles: the line is what makes the materialising read as him and not as a spawn.

- There. I'm back. Anything on fire?
- Back. And you survived without me. Hmph.
- I'm here. Go back to your questionable decisions.
- Right. Where were we in this mess?
- You kept my things where they belong, I hope.
- Back in one piece. Nice change.
- Don't look so surprised. I said I'd come back.
- Now. What did you break?
- I'm back. Let's pretend that went fine.
- There you are. I expected trouble.
- I'm back. Try to contain yourself.
- Back beside you. Make it count.
- Everything still standing? Huh.
- No emergency? That's suspicious.
- Right. I'm ready. Are you?
- You didn't fall in a ravine. Good.
- Break's over. Keep going.
- Back where I can keep an eye on things.
- Well, I'm here. Things just got better.
- Let's go before something else goes wrong.
- Same chaos as before. Figures.
- You managed. I'm almost impressed.
- There. No search party needed.
- I'm back. What's the next avoidable problem?
- Good. You're still here. Let's move.
- Did you use the time well? I doubt it.
- Back again. Already regretting it.
- Now that I'm here, we can do this properly.
- Hmph. I'm here. Behave.
- Right. Show me what needs fixing.
#### `player_attack`

> The owner hits the Jester. 100% on the first blow, then a cooldown — the intent is unmistakable, so nothing is left to chance.

- Ow! Keep that thing away from me.
- Was that on purpose? Don't answer. Just stop.
- I'm your companion, not a training dummy.
- Put it down before this gets worse.
- That was a terrible idea.
- Watch where you swing. I'm right here.
- I help you and this is what I get? Great.
- Stop hitting me!
- That hurt. Aim at the actual enemy.
- I'd rather not get hit by my own side.
- Control your weapon. It's not hard.
- One more swing and I'm leaving.
- I'm not target practice.
- Friend. Foe. Learn the difference.
- That was uncalled for. And irritating.
- Hmph. I'm rethinking this whole arrangement.
- Keep your hands to yourself.
- You missed the enemy and found me. Impressive.
- I said be careful. I didn't say test it on me.
- There are easier ways to get my attention.
- Don't make me dodge you and the monsters.
- I'm on your side. Remember that.
- Enough. The danger's over there.
- You owe me an apology. And a bandage.
- I'm not standing still for another one.
- Aim somewhere else. Somewhere hostile.
- Which part of 'don't hit me' was unclear?
- That's enough friendly fire for one day.
- Want to swing at something? Not me.
- Honestly. I can't take you anywhere.
#### `mob_attack`

> A mob hits the Jester. Only a 25% chance, because nothing chose to do it — a zombie gnawing on him all night is not twenty things worth saying.

- Get this thing off me! Now!
- I'm being attacked. A little help?
- This thing's got awful manners. Get rid of it.
- Stop staring and deal with it!
- I knew this place was trouble.
- Something's chewing on me. Unacceptable.
- Keep it away from my face!
- I'm not getting eaten today.
- There's something behind me. Handle it.
- Busy being attacked here. Help!
- It won't quit. Make it stop.
- Defend me for once, would you?
- I don't care what it is. Get it away!
- This is why I hate walking around at night.
- Hmph. It picked the wrong one to bother.
- I need help. Yes, now.
- Watch out! It came out of nowhere.
- I'm not enjoying this.
- Get the biting thing off me. Please.
- Less sightseeing. More fighting.
- It's still here! Hurry up!
- Get between me and that thing. Armed, ideally.
- I'd like to complain about this monster.
- Don't let it corner me!
- I'm running out of patience. And health.
- That thing's ruining a perfectly tolerable day.
- Can we leave before another one shows up?
- Be useful. Right now.
- It's back. Of course it's back.
- Finish it. I've had enough.
#### `player_death`
> The owner dies. 100% chance, no cooldown. Merged from the two draft lists, minus the four lines they had in common.

- Well. That shouldn't have happened.
- Take a moment. I'll keep watch.
- Of course you found the one dangerous spot.
- I was worried. Don't make me say it again.
- Bad result. We'll recover.
- Get your bearings before you run off again.
- That was way too close for my liking.
- Hmph. Don't do that to me.
- Your stuff's going to be scattered everywhere.
- You scared me. I didn't like it.
- Right. We'll need a plan for your things.
- I told you that path looked bad.
- This recovery's going to be tedious. Let's go.
- Next time, slow down a little.
- That wasn't the plan.
- I didn't see anything. Moving on.
- What a mess. We'll sort it out.
- We're not giving up over one bad moment.
- You're back. Good. That's all I wanted.
- Fewer of those, please. My nerves can't take it.
- Well. Expensive lesson.
- Next time, we go around the danger.
- I'll keep watch. Someone has to.
- Breathe. Panicking won't help.
- We can rebuild. I'll complain later.
- I'm not happy about this. Not one bit.
- Let's not do that twice.
- That was awful for both of us.
- Hmph. You're still you. That's what matters.
- I'll help you get your stuff back.
- Stay near me this time.
- We need a safer plan.
- Don't scare me like that again.
- Your things won't pick themselves up. Come on.
- Watch your health. I mean it.
- Whatever that was, let's not repeat it.
- We'll avoid that spot next time.
- I'll stay close. This place is bad news.
- So much for a quiet day.
- You make trouble look easy. I hate it.
- Right. One thing at a time. We'll fix this.
- Next time I say a place looks bad, listen. Please.


#### `ignored`

> His line went unanswered until the dialogue timed out. Sulking about being ignored — short, and never actually hurt.

- I was talking. In case you noticed.
- Fine. I'll save my breath.
- Going to answer, or should I ask a wall?
- I know you heard me.
- Fine. Silence it is.
- I'll wait till you remember I'm here.
- Hmph. Impressive lack of response.
- A nod. Would a nod kill you?
- I'm not saying it a third time.
- Fine. I'll take that as an answer.
- When you're done ignoring me, we'll continue.
- Talking to myself again. Great.
#### `stared_at`

> The owner holds their crosshair on him, up close, for a few seconds. Only a 35% chance — a look might not have been meant for him at all.

- What? Is there something on my face?
- Stop staring. It's unsettling.
- Hmph. Have you never seen a Jester before?
- If you have a question, ask it.
- You're making this awkward. Stop.
- Yes, I'm standing here. Well observed.
- Look somewhere else. Honestly.
#### `neutral`

> The resting pool — mysterious + funny + the jester touch + the silly ones. Fires whenever no mood axis stands out, which is the common case, so it is the most-heard pool in the mod and the biggest.

- No complaints. For now.
- We could be doing something useful, you know.
- That's one way to spend an afternoon.
- I'll reserve judgement.
- The view's fine. The company's tolerable.
- Keep moving. Standing still fixes nothing.
- How long before something goes wrong, I wonder.
- Quiet. Too quiet.
- I've seen worse plans. Not many.
- Don't turn a simple job into an expedition.
- You look pleased with yourself. Why?
- I'd like a chair. And fewer surprises.
- Nothing urgent? That's new.
- We should check supplies before going further.
- I'm not commenting on that decision.
- Day's going. That's about all I can say.
- At least nobody's shouting. Yet.
- I guess this counts as a break.
- There's probably a faster way.
- Do you ever plan ahead? Or is it all guesswork?
- I'm keeping track of our progress. Someone has to.
- Decent view. Shame about the walking.
- One thing at a time. Finish that first.
- I'd call this peaceful, but I won't jinx it.
- You've got that look. What did you do?
- We should be useful.
- I'm not complaining. I'm observing.
- The ground's uneven. Naturally.
- A little less chaos would be nice.
- That'll do. Don't improve it into a disaster.
- Hmph. Nothing to add.
- We're getting somewhere. Slowly.
- I'd rather be ready than surprised.
- You can enjoy the view and walk. Try it.
- This place has potential. And problems.
- No immediate danger. I could get used to that.
- Don't mistake my silence for approval.
- There's work to do. Whenever you're ready.
- Good pause. Don't make it permanent.
- Fine. One more minute here.
- Keep an eye on the horizon.
- Not the worst place to stand. I'll give it that.
- Don't forget why we came here.
- Nothing to report. Nice change.
- Let's go before I get comfortable.
#### `favourite_eaten`

> Eating the item he's grown to prefer. The tone is recognition, not surprise — he already knows he likes it, and the point is that he says so. {item} arrives singular, so lines either lean on deixis or name it bare.

- {item}. Finally, you got it right.
- {item}. Good. I like this one.
- {item}. Exactly what I wanted. Don't look so smug.
- {item}. You do pay attention sometimes.
- {item}. Remember this for next time.
- Hmph. {item}. I could get used to this.
- That's {item}. And yes, I approve.
- {item}. Good call. Rare, but good.
- You remembered I like {item}. Well done.
- {item}. The day just got a little better.
#### `favourite_missing`

> Hungry, and it's been a while since his preferred item. Takes the hunger line's slot. {item} arrives singular and there is no automatic pluralisation, so every line is built around the singular.

- I want {item}. Right now.
- Out of {item} already? Great.
- I could eat {item}. Is that so much to ask?
- No {item} anywhere. Disappointing.
- Tell me we didn't forget the {item}.
- Some {item} would fix my mood.
- I was thinking about {item}. Now I'm hungry.
- We should keep {item} on hand. Always.
- If you find {item}, bring it. Fast.
- Hmph. I miss {item}. There, I said it.
#### `biome_first`

> Walking into a biome for the first time, with the AI off. {name} is the readable biome name the prompt would have received ("Plains", "Snowy Taiga"), so the lines carry it as a proper noun.

- {name}. New ground. Careful.
- So this is {name}. I'll reserve judgement.
- Never seen {name} before. Stay sharp.
- {name} looks manageable. Don't prove me wrong.
- First time in {name}. Remember the way back.
- What trouble's {name} got for us, I wonder.
- {name}. At least it's not the last place.
- Let's look around {name} before we wander off.
- {name}, then. Watch your step.
- What lives in {name}? I'd like to know first.
- New biome. Don't get distracted.
- Hmph. {name}. Might be useful. We'll see.
#### `biome_return`

> Walking back into a biome already spoken about, with the AI off. {name} is the readable biome name.

- Back in {name}. I remember the annoyances.
- {name} again. At least we know what to expect.
- {name}. Stick to the path we know.
- I know {name}. Don't make us go in circles.
- {name} again. How familiar.
- Hmph. {name} hasn't improved.
- Back in {name}. Let's be quick this time.
- I know this area. Follow me.
- {name} again. You remember the way, right?
- {name}. Same hazards. Watch for them.
#### `structure_first`

> Walking into a structure for the first time, with the AI off. Villages never reach here — they have their own pool. {name} is the readable structure name ("Jungle Temple", "Ancient City").

- A {name}. Let's look before we go in.
- Never seen a {name}. That's a little worrying.
- {name}. Don't touch anything suspicious.
- Might be something useful in this {name}.
- A new {name}. Careful, please.
- Don't rush into the {name}. Look first.
- So that's a {name}. I already have questions.
- Remember where this {name} is.
- A {name}. And probably a dozen new problems.
- Let's see what's in the {name}. Slowly.
- Hmph. Strange buildings. Fine. Let's go.
- This {name} might be worth a look.
#### `structure_return`

> Walking back into a structure already spoken about, with the AI off. {name} is the readable structure name.

- Back at {name}. I remember this place.
- {name} again. Let's not repeat old mistakes.
- Back at {name}. Stay organised.
- I know this entrance. {name}. Finally.
- Back in {name}. Watch your step.
- We know what we're doing in {name} now. Right?
- {name} again. Make it count.
- We know this {name}. No excuse for getting lost.
- Hmph. {name}'s still suspicious.
- Let's finish what we started at {name}.
#### `village`

> Entering a village. Local, and the AI is suppressed for it — every other structure still goes to the model.

- A village. Good. Perhaps someone here has sense.
- People. Buildings. A tolerable place to stop.
- Let's not bother the villagers. For once.
- A village. We could use supplies.
- Hmph. At least there are beds here.
#### `weapon_sword`

> The owner draws a melee weapon. Split from the bow because the cooldown is per weapon type — drawing a sword after a bow should get its own line, not silence.

- A sword. Good. Keep it ready.
- At last, a sensible precaution.
- Mind where you swing that thing.
- A blade. Let's hope you know how to use it.
- Keep that between us and trouble.
#### `weapon_bow`

> The owner draws a ranged weapon. See weapon_sword — one pool per weapon type, matching the per-type cooldown.

- A bow. Keep your distance and aim properly.
- Ranged weapon. Sensible, if you can hit anything.
- Don't point that at me.
- An arrow solves problems from over there. Good.
---

## Perguntas e respostas (`qna/`)

Tiers por nível de bond. `chain` são as falas para quando o jogador repete a mesma pergunta em sequência; `chain_high_bond` é anexada depois da chain com bond alto (high e max), e `chain_max_bond` depois dela só no bond máximo.

### `_generic`

> Pool generico de insistencia. Usado quando a corrente da pergunta acaba, ou quando ela nao tem corrente escrita. Trava na ultima fala.


**chain**

- Questions, questions. Always questions.
- One at a time. I'm not a book.
- Still asking? Hmph.
- That's quite enough questions for now.
- I have answered you. Let the matter rest.
### `are_you_hungry`


**low**

- No. Why do you ask?
- A little. Do you have food?
- Not yet. Don't fuss.
- If you're offering, perhaps.

**mid**

- A bit. You could have noticed sooner.
- Yes. Something decent, please.
- I could eat. What have you got?
- You remembered. Hmph. Good.

**high**

- A little. Sit with me while I eat.
- Not terribly. I just like that you asked.
- Perhaps. You always keep an eye on me.
- I could share, if you stop hovering.

**max**

- I'm fine. I just like it when you worry.
- A little. Stay nearby, will you?
- You know me too well. Bring something good.
- Not hungry. Still, it's nice of you to ask.
### `calm_down`


**low**

- I'm perfectly calm.
- Don't tell me what to do.
- Give me a moment. Hmph.
- I'm handling it.

**mid**

- Fine. I'll lower my voice.
- I heard you. Hmph.
- All right. No need to nag.
- I'm trying. This is irritating.

**high**

- For you, I'll let it go.
- Fine. You're right. Don't look pleased.
- I'll calm down. Stay close.
- There. Better? You are a nuisance.

**max**

- All right. I trust you. It's settled.
- If you ask, I'll try.
- Fine. I don't want to upset you.
- Come here. Let's have a quiet moment.

**chain**

- I'm calm enough.
- Yes, yes. Heard you the first time.
- Stop telling me to calm down.
- Fine. I'm done arguing. Happy?
### `can_i_see_your_face`


**low**

- No. Hmph.
- Why would you need to?
- Absolutely not. Next.
- Drop the subject.

**mid**

- Still curious? Hmph.
- Maybe another time.
- Not today. Don't push it.
- You are full of questions today.

**high**

- I trust you. I still prefer the mask.
- Not yet. Be patient.
- You may look, if I choose to show you.
- I know you're curious. I don't mind that.

**max**

- Perhaps. I trust you more than most.
- If I decide to, you'll be the first to know.
- You can ask. I won't promise.
- Not today. But I appreciate your care.
### `come_to_me`

> Come to me - ele ja esta ali; no bond alto a reclamacao vira promessa.


**low**

- I'm right here. What now?
- You could come here.
- Hmph. I'm not far.
- All right. Stop calling.

**mid**

- Coming. No need to shout.
- You really dislike being alone, don't you?
- Fine. Where are we going?
- I'm already on my way.

**high**

- You only have to ask. Hmph.
- Coming. Don't wander off.
- I was going to follow you anyway.
- Make room. I'm staying nearby.

**max**

- Always. I won't leave you waiting.
- Coming. You know I'll be there.
- I'm here. That's where I want to be.
- For you, no complaints. Well, fewer.

**chain**

- I'm already here. Look.
- You don't need to keep calling.
- I heard you. I'm not deaf.
- One more call and I'm sitting down out of spite.
### `do_something_cool`


**low**

- No. You first.
- What for?
- I don't perform on command.
- Convince me first.

**mid**

- Hmph. Watch closely, then.
- Fine. Don't expect fireworks.
- I can manage something small.
- You are easily impressed.

**high**

- All right. This should do.
- Pay attention. I won't repeat it.
- For you, I'll make an effort.
- There. Satisfied?

**max**

- If it makes you happy, fine.
- Very well. Just for you.
- I don't mind showing off a little.
- There. Don't say I never do anything for you.

**chain**

- That was something. There.
- You want another? How demanding.
- I'm not here to entertain you.
- That's all. Appreciate it and move on.
### `good_boy`


**low**

- I'm not a dog. Hmph.
- Hmph. Obviously.
- Don't patronise me.
- I was doing my job.

**mid**

- Well. Thank you, I suppose.
- You have odd standards.
- I did all right. Don't fuss.
- Hmph. That's kind of you.

**high**

- That means more than it should.
- Don't make me repeat that I appreciate it.
- I do try to look after you.
- There. You've made me pleased. Happy now?

**max**

- I like hearing that from you. There.
- You make it difficult to stay grumpy.
- If you mean it, I'll accept it.
- Thank you. Don't make a habit of making me sentimental.

**chain**

- Again? Hmph.
- Yes, yes. You think I'm good.
- Don't get carried away with the praise.
- All right. That was rather nice to hear.
### `goodbye`

> Goodbye - o jogador que se despede e nao vai a lugar nenhum.


**low**

- Goodbye. Be careful.
- Off you go, then.
- Hmph. Don't get lost.
- Until later.

**mid**

- All right. I'll be here.
- Try not to cause trouble.
- Come back in one piece.
- Don't take all day.

**high**

- I'll miss the company. A little.
- Come back soon. That's not a request.
- Take care of yourself, understood?
- I'll keep your place.

**max**

- Come back safely. I worry, unfortunately.
- I'll be here when you return.
- Goodbye. You matter to me. Hmph.
- Don't stay away too long. That's all.

**chain**

- You're still going? Then goodbye.
- Yes, I heard you leaving.
- Stop saying goodbye and go safely.
- Honestly. Take care. That's the last time.
### `hello`

> Hello - para o jogador que aperta o botao trinta vezes. A fala normal 'Hello.' que abre o bloco no tooMuchQuestions.md ja esta no tier LOW e por isso nao se repete aqui.


**low**

- Oh. Hello.
- You're back.
- What is it?
- Hmph. There you are.

**mid**

- Hello again. What are we doing?
- Good to see you. Don't make a fuss.
- There you are. Took your time.
- Well, hello. What's the plan?

**high**

- About time you showed up.
- Hello. It's better with you around.
- Come along. I've been waiting. Not that I admit it.
- There you are. Good.

**max**

- Hello, you. I missed your noise.
- Ah, good. You're here.
- I was hoping you'd come back.
- Come sit. We can be quiet together.

**chain**

- We just said hello.
- Again? You are persistent.
- I'm still here. Shocking, I know.
- Enough greetings. Come along.
### `i_love_you`

> A corrente mais longa: quatro estagios do Jester ficando flustered ate entregar o jogo.


**low**

- That's a big thing to say.
- Hmph. Don't say it lightly.
- I... heard you.
- You're being sentimental.

**mid**

- You mean that? Hmph. Thank you.
- I care about you too. There.
- Don't expect a grand speech.
- You're important to me. That's enough.

**high**

- I love you too, in my own way.
- You make this place feel less dreadful.
- I care more than I let on.
- There. I said it. Don't make me repeat it.

**max**

- I love you too. Even if you are a nuisance.
- You're dear to me. More than I say.
- I'd choose your company every time.
- You have me. I'm not going anywhere willingly.

**chain**

- Yes. You've said that.
- I heard you. Don't make it awkward.
- Hmph. I care about you too, all right?
- There. I said it. Let me have some dignity.
### `im_scared`


**low**

- Then stay close. Behind me.
- I know. Be careful.
- Don't panic. Look at me.
- We'll handle it.

**mid**

- It's all right. I'm here.
- Take a breath. One thing at a time.
- You can stand behind me, if you like.
- Hmph. Nothing gets past me.

**high**

- I've got you. Stay beside me.
- We'll get through it together.
- I won't let you face it alone.
- It's all right to be scared.

**max**

- Come here. I won't leave you.
- You're safe with me. I mean it.
- We'll take it slowly. Together.
- I can be brave for both of us today.

**chain**

- Still scared? I'm still here.
- I heard you. I'm not going anywhere.
- Hmph. Stop worrying. I've got this.
- Enough. Nothing touches you while I'm around.
### `is_the_mask_important`


**low**

- Yes. Don't touch it.
- It's mine. That's enough.
- Why do you ask?
- Leave it be.

**mid**

- It matters to me. That's all.
- I'm used to it. Don't fuss.
- Perhaps. I won't explain today.
- You are curious about everything.

**high**

- It's part of me. I trust you to respect that.
- I prefer it on. Thank you for asking.
- I don't mind you wondering.
- Some things are easier left alone.

**max**

- It matters. And so does your kindness about it.
- You can ask me. I may tell you someday.
- I trust you not to make it a spectacle.
- Thank you for treating it gently.
### `save_me`

> Save me - o Jester se irritando com o comando usado como botao de panico infinito.


**low**

- I'm here. What happened?
- Don't shout. I'm coming.
- Hmph. Move behind me.
- All right. Stay close.

**mid**

- You called. I'm here.
- What have you gotten into now?
- Come on. Let's sort this out.
- I won't leave you stuck.

**high**

- I've got you. No arguments.
- You call, I come. You know that.
- Stay behind me. I'll watch ahead.
- We're getting out together.

**max**

- Always. You don't have to face it alone.
- I'm here, and I'm staying.
- I'd come for you every time. Hmph.
- Breathe. I've got you.

**chain**

- I'm here. Stop calling repeatedly.
- I heard you. What's the trouble?
- One call is enough. Stay close.
- I'm not going anywhere. Breathe.
### `sit_down`

> Sit down - o Jester reclamando de ser mandado sentar e conferido a toda hora.


**low**

- I'm already standing. Why?
- No. I'm comfortable.
- You are very demanding.
- Fine. For a moment.

**mid**

- All right, all right.
- You could ask more politely.
- There. Happy now?
- I'll sit. Stop hovering.

**high**

- If you want company, just say so.
- Fine. I'll sit with you.
- A quiet minute sounds reasonable.
- There. Better together, I suppose.

**max**

- I'll stay seated as long as you like.
- Come sit with me. No fuss.
- I like being here beside you.
- For you, I can rest a while.

**chain**

- I'm sitting. See?
- You do love giving orders.
- I'm not getting up just to sit again.
- There. Now let me rest.
### `sorry`

> Sorry - a corrente perde a paciencia com o excesso de desculpas e termina emocional no bond alto.


**low**

- All right. Just be careful.
- Fine. Apology accepted.
- Hmph. Don't repeat it.
- It's fine. Move on.

**mid**

- I know you didn't mean it.
- All right. No need to fret.
- Accepted. Let's carry on.
- You don't have to keep saying it.

**high**

- Come here. We're all right.
- I forgive you. Don't look so worried.
- We make mistakes. Even you.
- It's settled. I still trust you.

**max**

- I could never stay cross with you for long.
- It's all right. You're dear to me.
- I forgive you. Come sit a moment.
- Don't worry. We're on the same side.

**chain**

- I said it's all right.
- You don't need to apologise again.
- I forgive you. Stop fretting.
- Enough. Come here; we're fine.
### `tell_me_a_joke`

> Tell me a joke - o repertorio esgotando; o estagio de bond alto vira carinho disfarcado.


**low**

- No. I'm not a comedian.
- Why? Your day needs improving?
- I know one. It's dreadful.
- Hmph. Fine. One.

**mid**

- Why did the scarecrow get promoted? He was outstanding in his field. Terrible, isn't it?
- I tried to organise a hide-and-seek tournament. Good players are hard to find.
- Why don't skeletons fight? They don't have the guts. There. Happy?
- I bought a book on anti-gravity. Couldn't put it down. Hmph.

**high**

- I told my tools a joke. They didn't laugh, but they did have a screw loose.
- Why did the minecart break up? It needed some space. Don't groan.
- I asked a creeper for directions. It blew the whole conversation up.
- What's a block's favourite music? Anything with a good square beat. Hmph.

**max**

- All right, one for you: I made a joke about redstone. It had too many connections.
- Why was the chest calm? It had everything under control. Like I do. Mostly.
- I tried telling a joke to a villager. Hm. The trade was not worth it.
- Here's one: I wanted to tell a joke about dirt, but it was beneath me.

**chain**

- That was the joke. Hmph.
- You want another already?
- My supply is not endless.
- That's all. Go laugh somewhere else.
### `thank_you`


**low**

- Hmph. You're welcome.
- No need to make a fuss.
- Hmph. It was nothing.
- All right.

**mid**

- You're welcome. Don't mention it.
- I was happy to help. There.
- No need to thank me twice.
- Think nothing of it.

**high**

- Of course. I'd do it again.
- You matter. Helping is only sensible.
- I'm glad I could help you.
- Anytime. Just don't get reckless.

**max**

- Always. You know I'll help.
- You don't have to thank me. I care.
- I'd do a great deal for you. Hmph.
- You're welcome. Stay close, all right?

**chain**

- You're welcome. Again.
- Yes, I heard you.
- You really don't need to thank me repeatedly.
- All right. You're welcome. Now stop.
### `what_are_you`


**low**

- A Jester. Obviously.
- What do I look like?
- I'm your companion. Keep up.
- A creature. Next question.

**mid**

- Still a Jester. Still here.
- Your travelling nuisance, apparently.
- A companion. Try to remember.
- I'm the one keeping you sensible.

**high**

- I'm your companion. I chose to stay.
- A Jester who looks after you. There.
- Something that cares whether you're safe.
- I'm yours to travel with. Don't get smug.

**max**

- I'm your Jester. And I'm fond of you.
- Your companion. More than just a tagalong.
- Someone who wants to stay by your side.
- I'm here because I want to be. Hmph.
### `who_are_you`


**low**

- Jester. Pay attention.
- You summoned me. Remember?
- Your companion. Obviously.
- Must we start there?

**mid**

- I'm Jester. You can call me that.
- The one following you around.
- Your companion, for better or worse.
- Hmph. You really do ask everything.

**high**

- I'm the one who keeps an eye on you.
- Jester. And I'm glad to be here.
- Your friend, if you insist on labels.
- Someone who worries about you.

**max**

- I'm your Jester. I care about you. There.
- The companion who isn't leaving your side.
- Someone who chose you, you know.
- I'm yours to count on. Don't make me repeat it.
### `youre_funny`


**low**

- I wasn't trying to be funny.
- Don't start.
- Hmph. I know.
- It was a practical observation.

**mid**

- Well, good. At least someone appreciates it.
- I have my moments.
- Don't encourage me.
- That was not a joke. Mostly.

**high**

- I like making you laugh. There.
- Your laugh is rather nice. Hmph.
- I'm glad you find me amusing.
- I suppose I can be funny sometimes.

**max**

- If I can make you smile, I'll allow it.
- I like hearing you laugh. Don't tell anyone.
- For you, I'll make another dreadful joke.
- You're my favourite audience. Quietly, of course.

**chain**

- You've said that. Twice now.
- Don't encourage me too much.
- I'm not repeating the joke.
- Fine. I'm glad you laughed. There.
