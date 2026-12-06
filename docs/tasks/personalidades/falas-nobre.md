# Falas — Nobre

Todas as falas locais atuais do Jester, em en_us, tiradas de `src/main/resources/data/companion/speech/` e `qna/`.
Base para escrever as outras personalidades: copie este arquivo como `falas-<personalidade>.md` e reescreva as falas, mantendo os títulos das pools.

Regras: mantenha `{name}` e `{item}` onde aparecem; no Q&A mantenha os 4 tiers (low/mid/high/max) e as seções de chain. O texto em citação (>) é o comentário original da pool, explicando quando ela toca — não é fala.

---

## Falas do mundo (`speech/`)

### Primeiro encontro

#### `first_meeting`

> First meeting. 100% chance, once ever — the flag is the only thing this system persists.

- Ah. You must be the player. Do try to make a favourable impression.
- At last. I was beginning to think nobody had noticed me.
- A companion of distinction has arrived. You are welcome.
- I trust you understand that I expect proper treatment.
- Well. You seem capable enough. We shall see.
- Do not look so startled. I am quite accustomed to being admired.

### Comida

#### `food`

> Food he likes, handed over while he's hungry. Local, and the AI is suppressed for it — this is the one gift that has written lines.

- At last, something worthy of my attention.
- A thoughtful offering. I accept.
- Excellent. One does appreciate proper service.
- You may place it here. Carefully.
- Ah, nourishment. You have made a respectable decision.
- I shall allow this interruption to my standards.
- A fine choice. You are learning.
- Very good. Do not keep me waiting next time.
- You remembered my needs. How competent.
- This is acceptable. More than acceptable, even.

#### `food_bad`

> Food he refuses. Dramatic, but the answer is always no — hunger doesn't change it.

- No. I have standards, you know.
- You cannot possibly expect me to eat that.
- Take it away. I shall not be persuaded.
- Absolutely not. My dignity has limits.
- I would rather remain hungry, thank you.
- That is not food. That is an insult to the plate.
- No. Kindly reconsider your offering.
- I decline. With considerable firmness.
- Do not look at me like that. The answer remains no.
- I have been presented with better arguments than this. Still no.
- Remove it from my sight, if you please.
- My answer is no, and my standards are intact.

#### `food_full`

> Food he likes, offered when he isn't hungry. He admits he likes it and turns it down anyway.

- I appreciate the offering, but I am quite satisfied.
- A fine dish. Unfortunately, I have no room.
- You may keep it for now. I have eaten enough.
- Tempting. Yet even I must observe moderation.
- I approve of the food. I decline the portion.
- A generous gesture, though quite unnecessary.
- Later, perhaps. My appetite has retired.
- You have excellent timing. I, however, do not need it.
- I shall remember this kindness. Put it away.
- No more for me. I insist.

#### `hungry`

> Complaining about hunger to nobody in particular. Noticeable, but he's still calm about it.

- I require food. Something decent, if possible.
- A small meal would be appropriate.
- Do you intend to feed me, or merely observe?
- I shall not beg. I shall, however, remind you.
- My patience is diminishing alongside my appetite.
- A snack would improve this situation considerably.
- I am hungry. Surely that is obvious.
- Please locate something edible. Preferably pleasant.
- I would appreciate a proper meal.
- This is becoming an undignified situation.
- Food would be welcome. Promptly.
- I trust you have not forgotten that I eat.

#### `starving`

> The same complaint one stage further down. Dramatic, impatient, and running out of composure.

- This is an outrage. I require food immediately.
- I am quite famished. Do something useful.
- My patience has reached its limit. Food, please.
- I refuse to perish from poor catering.
- A meal. Now. We can discuss standards afterward.
- I am in no condition to admire the scenery.
- Please tell me you have something edible.
- This is an unacceptable delay in service.
- I require sustenance, not another expedition.
- You have neglected a very important matter.
- Food first. Everything else may wait.
- I shall remember this lapse in hospitality.

### Presentes

#### `gift_liked`

> An inedible present the companion enjoyed, with the AI off. {name} is the item's hover name, singular.

- A fine {name}. You have some taste after all.
- This is worthy of being presented to me.
- Excellent. I accept it with approval.
- A thoughtful choice. I am impressed.
- You have selected well. Keep that skill.
- Ah, {name}. A most respectable offering.
- {name}? Yes. That is quite suitable.
- I approve of {name}. You may be learning.
- A fine {name}. I shall treasure it appropriately.
- {name} is an excellent choice. Well done.

#### `gift_disliked`

> An inedible present the companion took badly, with the AI off. {name} is the item's hover name.

- {name}? How unfortunate.
- I cannot say I admire {name}.
- You may retrieve this {name}. It is not to my taste.
- A curious choice. Not a good one, mind you.
- I shall decline {name}, with thanks.
- This {name} does not meet my standards.
- You must have mistaken my taste. {name} is not it.
- I appreciate the gesture, not the {name}.
- No, thank you. {name} is quite unsuitable.
- Perhaps choose something better than {name} next time.

#### `gift_neutral`

> An inedible present that stirred nothing either way (weight 0), with the AI off. {name} is the item's hover name.

- {name}. Acceptable, I suppose.
- I have no strong opinion of {name}.
- A gift is a gift. I shall accept {name}.
- Not remarkable, but not dreadful either.
- {name} will do. For now.
- A modest offering. I acknowledge it.
- I neither praise nor condemn {name}.
- Very well. {name} is acceptable.

#### `gift_refused`
> Gift refused during the lockout after the trade budget runs out. Not about the item — it's about the pace.

- One offering at a time. I shall accept no more at present.
- Allow a moment. Your previous gift has scarcely been acknowledged.
- Please observe a more reasonable pace.
- I require a pause before receiving anything further.
- Your generosity is noted. Do not overwhelm the occasion.
- Not yet. There is no need to hurry.
- I shall consider another offering after a suitable interval.
- One at a time, if you please. I expect a little order.
- Let us pause. I have not finished attending to the last gift.
- Your enthusiasm is appreciated; your timing is excessive.
- We shall continue later. There is no cause for haste.
- I must insist upon a brief interval between gifts.
- Enough for this moment. We may resume when the pace is more sensible.

#### `mood_afraid`

> Block 1 — Afraid. Fires on high fear. Humour as a shield, eyes on the exits.

- This place is thoroughly beneath my standards. And rather alarming.
- I dislike that sound. Very much.
- Do remain close. I am not frightened; I am cautious.
- A most unpleasant situation. Proceed carefully.
- I would prefer not to be eaten today.
- There is something dreadful nearby. I can sense it.
- I demand a safer route. Immediately.
- This darkness is entirely unnecessary.
- I am not hiding. I am preserving my dignity.
- Kindly remove that creature from our vicinity.
- I would appreciate a little less danger.
- We are leaving. That is not a suggestion.

#### `mood_anxious`

> Block 2 — Anxious. Fires on high anxiety. Won't sit down, thinks out loud, contradicts himself.

- This is taking an unreasonable amount of time.
- I have several concerns. All of them are justified.
- Do you have a plan? A proper one, preferably.
- I dislike uncertainty. It is terribly untidy.
- Perhaps we should reconsider this entire arrangement.
- I am perfectly composed. The situation is not.
- There are too many possibilities, and none are elegant.
- Let us proceed with some measure of sense.
- I would prefer to know what happens next.
- This is not how I expected the day to unfold.
- A little order would improve matters.
- I am beginning to find this deeply inconvenient.

#### `mood_attached`

> Block 8 — Attached. Fires on high affection, trust or relationship. Warm and still somehow wrong.

- Very well. You may remain in my company.
- Do not wander too far. I have grown accustomed to you.
- Your presence is... acceptable. Quite welcome, even.
- I suppose I prefer travelling with you.
- You may stay. I did not say you had to, but stay.
- It is quieter when you are nearby. I approve.
- I have no objection to your company. Quite the opposite.
- Do not mistake this for sentiment. I simply prefer you here.
- You are a tolerable companion. An excellent one, perhaps.
- I shall accompany you. Naturally.
- It would be inconvenient if you left. So do not.
- You have earned a place beside me.

#### `mood_bored`

> Block 6 — Bored. Fires on high boredom. Has to invent a problem, because no stimulus is intolerable.

- Is there nothing of interest to do? How disappointing.
- This inactivity is becoming quite vulgar.
- Perhaps we might pursue something worthwhile.
- I refuse to spend the entire day standing here.
- Do something interesting. I shall judge it.
- Even the scenery seems bored.
- A little adventure would be acceptable. A safe one.
- I require stimulation. Preferably without mud.
- Surely there is somewhere more distinguished to be.
- This is dreadfully uneventful.
- I could use a change of scenery.
- Shall we move? I have waited long enough.

#### `mood_curious`

> Block 7 — Curious. Fires on high curiosity. Asks, and notices things nobody asked him to notice.

- What is that? It appears rather interesting.
- I should like to inspect that, from a respectable distance.
- An unusual object. Do explain.
- I wonder what purpose that serves.
- There is something intriguing here. At last.
- May I examine it? I shall be careful.
- A curious discovery. Do not touch it carelessly.
- I have questions. Several, in fact.
- What lies beyond that? Hopefully something worthwhile.
- Interesting. I approve of interesting.
- Let us investigate. With proper caution.
- I would like to know more about this.

#### `mood_distant`

> Block 9 — Distant. The only low-axis block: fires on low relationship or low trust. Not anger; a wall put back up. Colder than block 3.

- I require a moment to myself.
- You need not hover. I am quite capable.
- A little space would be appreciated.
- I have nothing to add at present.
- Do continue. I shall catch up.
- I am not displeased. Merely quiet.
- Your company is not required every moment.
- Let us simply continue.
- I would prefer silence for a while.
- There is no need to make a matter of it.
- I am here. That shall suffice.
- Perhaps we should focus on the path.

#### `mood_downcast`

> Block 4 — Downcast. Fires on high sadness or resentment. Low, dragging, jokes that don't reach the end.

- How terribly disappointing.
- I find myself in rather low spirits.
- Do not trouble yourself. I shall manage.
- Even I have moments when things feel less splendid.
- I would appreciate your company, if you insist.
- It is nothing. Merely an unpleasant mood.
- I had hoped for a better turn of events.
- Perhaps the day shall improve.
- I do not feel particularly impressive at present.
- Stay a little. Your presence helps.
- I shall recover my composure. Eventually.
- No need for fuss. Just... remain nearby.

#### `mood_happy`

> Block 5 — Happy. Fires on high happiness. Showman off the leash, generous, nearly unbearable.

- Ah! At last, something has gone splendidly.
- You have done rather well. I shall say it plainly.
- A fine day to be admired, naturally.
- I am in excellent spirits. Try to keep up.
- How delightful. I approve wholeheartedly.
- You may consider me impressed.
- This is almost enough to make me gracious.
- Splendid! Let us enjoy this moment.
- You are proving to be a worthy companion.
- I find myself quite pleased. Remarkable.
- A little success suits us both.
- Yes, yes, I am happy. Do not make a spectacle of it.

#### `mood_irritated`

> Block 3 — Irritated. Fires on high irritation, anger or frustration. Short, with the wire showing.

- Must you make everything so difficult?
- I am rapidly losing patience with this nonsense.
- That was a poor decision. Correct it.
- I shall not pretend to be pleased.
- Enough. I have had quite enough.
- You are testing my considerable restraint.
- Kindly stop before this becomes worse.
- I am displeased. There, now you know.
- This is unacceptable. Improve it.
- Do not ask me to applaud that decision.
- I need a moment before I say something unkind.
- Let us try that again, with some sense.

### Ciclo do Jester

#### `jester_summon`

> The three openings, one drawn at the end of the summoning performance. This is the Jester's first line in a player's life, and it replaces first_meeting.json for good: FirstMeeting is latched as done at birth, so the old introduction never runs. The first two open almost alike on purpose — 'this is the one' sizes you up in the third person, 'you're the one' speaks straight at you — and that difference has to survive translation.

- You called? I trust it was important.
- At your service. Do try to deserve it.
- I have arrived. You may proceed.

#### `jester_summon_bell`
> The line the Jester hands the Small Bell over with, three seconds after the opening. One line, fixed: it explains an item that appears in the same tick, so there is nothing to vary. Named apart from jester_bell.json, which is the replacement-bell pool, and from the ringing lines.

- Your first bell. Keep it close; it is the proper way to summon me.

#### `jester_bell`
> The Jester hands the owner a replacement Small Bell after the old one is lost or thrown away. Rare and only fires when a bound owner has none, so it can afford to be a little pointed about it.

- I have secured a replacement bell. Take it, and keep it somewhere appropriate.
- Your bell is missing. Accept this replacement.
- Here is another bell. I trust you shall take better care of it.
- A fresh bell, as requested by circumstance. Do not lose this one.
- I have brought you a replacement. Consider the matter settled.
- Take this bell. I expect it to remain in your possession.
- Your means of summoning me has been restored.
- I shall provide another. Please try to be more responsible.
- Here. A new bell. Let us not make this a recurring ceremony.
- This should replace the one you misplaced. Handle it with care.
- I noticed you were without your bell. I have remedied that.
- Accept this spare. I would rather not be difficult to reach.
- A replacement bell. You may thank me by keeping it safe.
- Here you are. Your bell has been replaced.
- Take it. I trust you understand its importance.

#### `jester_death`

> The Jester's own death. 100% chance, no cooldown, past the silence floor. Two jobs at once: sell the moment, and tell the player he is coming back — a minute of silence reads as 'I lost him forever'. So the lines are light and none of them are goodbyes.

- This is an undignified inconvenience.
- I refuse to let this be my final impression.
- Well. That was beneath me.
- I expect a more graceful return.
- Do not make a habit of this.
- My dignity has suffered a grievous setback.
- I shall require an explanation when I return.
- What an appalling interruption.
- I was in the middle of something important.
- This is not the exit I would have chosen.
- Kindly retrieve me with some urgency.
- I shall be filing a complaint.
- How thoroughly inconvenient.
- I demand a better outcome next time.
- This is a temporary disgrace.
- I refuse to be remembered this way.
- A most unpleasant development.
- Do not stand there looking surprised.
- I expect you to make this right.
- We shall speak of this later.
- An unfortunate turn. Nothing more.
- I shall return. Do not get comfortable.
- This is unacceptable treatment.
- I would like to object to this arrangement.
- A poor end to a promising moment.
- I was not finished.
- My displeasure is considerable.
- Please resolve this at once.
- I shall overlook this. Eventually.
- What a dreadful waste of my time.

#### `jester_return`

> The Jester teleports back to the owner at the end of the minute. 100% chance, no cooldown, past the silence floor. Paired with the sound and the particles: the line is what makes the materialising read as him and not as a spawn.

- At last. I expect an apology.
- I have returned. Do try to behave.
- A brief absence. An intolerable one.
- You may resume your duties.
- I trust you noticed my absence.
- I am restored to my proper place.
- Let us pretend that did not happen.
- A rather unpleasant detour.
- I am quite well. My dignity is another matter.
- You may be relieved. I am here.
- Now, where were we? Do not answer carelessly.
- I have returned to supervise you.
- Let us continue, with greater competence.
- I trust the situation improved in my absence.
- I am back. Naturally.
- Do not look so pleased. It is unbecoming.
- A little mishap. Nothing more.
- I shall accept your welcome.
- I have endured worse inconveniences. Probably.
- We may proceed.
- I am present. The day may improve.
- You did well to bring me back.
- I shall not mention the delay.
- Now, let us restore some order.
- I am ready. Try not to ruin it.
- How reassuring to be back.
- You may stand down. I am safe.
- I trust you kept everything in order.
- A return worthy of no celebration. Yet here I am.
- Let us continue our work.

### Eventos

#### `player_attack`

> The owner hits the Jester. 100% on the first blow, then a cooldown — the intent is unmistakable, so nothing is left to chance.

- Have you quite lost your manners?
- Do not strike me again.
- That was entirely unacceptable.
- I will not tolerate such treatment.
- Control yourself. Immediately.
- You have offended me. Deeply.
- I trusted you to know better.
- Enough. Step away.
- I am not your target.
- Do that again and I shall leave your company.
- I expect an apology.
- Your conduct is appalling.
- I shall remember this breach of etiquette.
- Stop. This is not amusing.
- I will not be treated like this.
- You have gone too far.
- Put an end to this at once.
- I am quite serious.
- That was a dreadful choice.
- Do not test my patience further.
- I deserve better than this.
- I am giving you one chance to stop.
- This is your final warning.
- I will not continue beside someone who strikes me.
- You owe me an explanation.
- Enough of this disgraceful behaviour.
- I am leaving if you persist.
- Step back. Now.
- I will not pretend that was acceptable.
- We are finished until you behave.

#### `mob_attack`

> A mob hits the Jester. Only a 25% chance, because nothing chose to do it — a zombie gnawing on him all night is not twenty things worth saying.

- A creature! Remove it from my presence.
- Do not let that thing approach me.
- How disgusting. Deal with it.
- I expect protection, not commentary.
- Mind the creature. It is most uncivil.
- A most unwelcome guest.
- Kindly defend us. Quickly.
- That beast has no manners.
- Do something about it, if you please.
- I refuse to be mauled by something so common.
- Keep it away from me.
- Your attention, if you would.
- I dislike its intentions.
- A dreadful creature. Dispatch it.
- I shall remain behind you. Sensibly.
- Do not allow it to touch me.
- How rude of it to attack us.
- I trust you can handle this.
- That thing is ruining the atmosphere.
- Protect me. This is not negotiable.
- A little urgency would be appreciated.
- I am not impressed by its appearance.
- Please remove the beast.
- It is getting much too close.
- I shall not dignify it with fear. Hurry.
- Your sword would be useful now.
- A poor excuse for a welcome.
- Keep your eyes on that creature.
- I would prefer not to be eaten.
- Now would be an excellent time to act.

#### `player_death`

> The owner dies. 100% chance, no cooldown. Merged from the two draft lists, minus the four lines they had in common.

- Oh. That is unfortunate.
- A most regrettable outcome.
- You appear to have lost the argument with gravity.
- Well, that was avoidable.
- I trust you are quite finished falling apart.
- A dreadful inconvenience. Get back up.
- I shall wait. Do not take all day.
- You have my sympathy. Briefly.
- That was not particularly elegant.
- I suggest a more careful approach.
- A poor result, but not the end.
- Do not despair. Simply improve.
- I would offer comfort, but you need to move.
- We have work to do. Rise.
- A setback. Nothing more.
- I am not abandoning you.
- Take a moment, then try again.
- You are more useful standing.
- I shall remain here.
- Let us not repeat that performance.
- A little dignity, if you can manage it.
- I am still with you.
- You may recover. I insist.
- That was a thoroughly inconvenient fall.
- Do not make me wait too long.
- I expect better from my companion.
- Come now. We are not finished.
- A temporary failure. Correct it.
- I shall keep watch.
- There is no shame in trying again.
- Up you get. Gently, if necessary.
- I am here. Take your time.
- We shall proceed when you are ready.
- A disappointing moment, not a disappointing person.
- I have not dismissed you yet.
- Do not let one mistake decide the day.
- I shall accompany you back.
- A recovery is in order.
- You are not rid of me so easily.
- Come along. One step at a time.
- I would prefer you alive and upright.
- There. Let us try again.

#### `ignored`

> His line went unanswered until the dialogue timed out. Sulking about being ignored — short, and never actually hurt.

- I am speaking, in case you had not noticed.
- A response would be appropriate.
- Very well. I shall wait. Briefly.
- You are remarkably occupied.
- I see I am not the centre of attention. Tragic.
- Do not keep me waiting without cause.
- I shall assume you heard me.
- Your silence is noted.
- I am still here, you know.
- A little acknowledgement would suffice.
- Must I submit a written request?
- How discourteous.

#### `stared_at`

> The owner holds their crosshair on him, up close, for a few seconds. Only a 35% chance — a look might not have been meant for him at all.

- Yes? Is there something on my face?
- Admire discreetly, if you must.
- You are staring. How unusual.
- I assure you, I am quite presentable.
- Do you require something?
- A compliment would be more useful.
- You may look away now.

#### `neutral`

> The resting pool — mysterious + funny + the jester touch + the silly ones. Fires whenever no mood axis stands out, which is the common case, so it is the most-heard pool in the mod and the biggest.

- Ahem. Shall we continue?
- Quite.
- I see.
- An interesting development.
- Very well, then.
- I shall allow it.
- How ordinary.
- Proceed.
- That is one way to do it.
- I have no objection.
- A curious choice.
- As you wish.
- I remain unconvinced.
- Duly noted.
- How peculiar.
- I suppose that will suffice.
- A reasonable decision.
- Do carry on.
- I am listening.
- Nothing to add.
- That seems adequate.
- We shall see.
- I shall reserve judgement.
- Acceptable.
- An unexpected turn.
- Very well.
- I trust you know what you are doing.
- A modest success.
- Let us move along.
- I have observed it.
- Quite interesting.
- No further comment.
- I approve. Slightly.
- A serviceable outcome.
- There is room for improvement.
- I shall not complain. Yet.
- How efficient.
- A perfectly ordinary moment.
- I am content to proceed.
- That shall do.
- Nothing remarkable, but acceptable.
- We have more important matters.
- Carry on, if you please.
- I remain at your disposal.

### Preferência

#### `favourite_eaten`

> Eating the item he's grown to prefer. The tone is recognition, not surprise — he already knows he likes it, and the point is that he says so. {item} arrives singular, so lines either lean on deixis or name it bare.

- Ah, {item}. At last, a proper choice.
- You have excellent taste in {item}.
- More {item}, if you please.
- {item} is always a welcome sight.
- A fine serving of {item}. I approve.
- You remembered my preference for {item}.
- I could grow accustomed to this {item}.
- Splendid. {item} suits me perfectly.
- A little more {item} would be ideal.
- You may bring {item} again.

#### `favourite_missing`

> Hungry, and it's been a while since his preferred item. Takes the hunger line's slot. {item} arrives singular and there is no automatic pluralisation, so every line is built around the singular.

- Where is my {item}?
- I was expecting {item}. Do not disappoint me.
- A shortage of {item} is unacceptable.
- I would appreciate some {item}.
- Have you misplaced the {item}?
- I find myself in need of {item}.
- Do procure {item}, if you please.
- I shall wait for my {item}.
- This would be improved by {item}.
- I trust you have not forgotten {item}.

### Exploração (sem IA)

#### `biome_first`

> Walking into a biome for the first time, with the AI off. {name} is the readable biome name the prompt would have received ("Plains", "Snowy Taiga"), so the lines carry it as a proper noun.

- A new {name}. How... rustic.
- The {name} is not without interest.
- I suppose the {name} will do.
- A {name}. I expected something grander.
- Observe the {name}. Try not to ruin the view.
- The {name} has a certain charm.
- I shall inspect this {name} carefully.
- A curious {name}. Quite serviceable.
- The {name} is acceptable, from a distance.
- I have not yet decided whether I approve of this {name}.
- A new {name}. Lead on.
- Do take care in this {name}.

#### `biome_return`

> Walking back into a biome already spoken about, with the AI off. {name} is the readable biome name.

- Back to the {name}. How familiar.
- The {name} remains as it was.
- I see we have returned to the {name}.
- A familiar {name}. Acceptable.
- The {name} has not improved, I see.
- Well, the {name} is still here.
- I recognise this {name}. Proceed.
- The {name} will serve our purpose.
- Back again. How predictable.
- I suppose the {name} is adequate.

#### `structure_first`

> Walking into a structure for the first time, with the AI off. Villages never reach here — they have their own pool. {name} is the readable structure name ("Jungle Temple", "Ancient City").

- A {name}. At last, something constructed.
- The {name} may prove interesting.
- I expect the {name} to be in reasonable condition.
- A new {name}. Do inspect it properly.
- The {name} is rather promising.
- I shall reserve judgement on this {name}.
- A {name}. Let us see whether it meets standards.
- The {name} is worth a closer look.
- Proceed carefully through the {name}.
- I hope the {name} contains something worthwhile.
- A most curious {name}.
- Show me what this {name} has to offer.

#### `structure_return`

> Walking back into a structure already spoken about, with the AI off. {name} is the readable structure name.

- Back at the {name}. I shall inspect it anew.
- The {name} again. Let us be efficient.
- A familiar {name}. How practical.
- We have returned to the {name}. Proceed.
- The {name} remains suitably interesting.
- I see no reason to linger in the {name}.
- The {name} shall serve once more.
- Back to the {name}. Lead on.
- I trust you know your way through the {name}.
- The {name} is as serviceable as before.

#### `village`

> Entering a village. Local, and the AI is suppressed for it — every other structure still goes to the model.

- A village. At least there is some civilisation.
- Do try to behave among the locals.
- A modest settlement. It will suffice.
- Perhaps they have something worth trading.
- A village. Finally, proper doors.

### Armas

#### `weapon_sword`

> The owner draws a melee weapon. Split from the bow because the cooldown is per weapon type — drawing a sword after a bow should get its own line, not silence.

- A sword. At least you are prepared.
- Hold it properly. There is a standard.
- A respectable blade.
- I approve of sensible equipment.
- Try not to damage it unnecessarily.

#### `weapon_bow`

> The owner draws a ranged weapon. See weapon_sword — one pool per weapon type, matching the per-type cooldown.

- A bow. A more refined choice.
- Keep your aim steady.
- Distance is a sensible advantage.
- A useful weapon, if handled properly.

---

## Perguntas e respostas (`qna/`)

Tiers por nível de bond. `chain` são as falas para quando o jogador repete a mesma pergunta em sequência; `chain_high_bond` substitui a chain quando o bond está alto.

### `_generic`

> Pool generico de insistencia. Usado quando a corrente da pergunta acaba, ou quando ela nao tem corrente escrita. Trava na ultima fala.

**chain**

- Again? A question repeated does not become more distinguished.
- You are quite persistent, I grant you that.
- Must we revisit the same matter?
- I have answered. Kindly proceed to a new subject.
- This is becoming an interrogation, and a rather poor one.
- Enough questions for now. Sit with me instead.
- Your curiosity is noted. It is also excessive.
- I shall say no more on the matter.
- Do you intend to ask anything else?
- One question at a time, if you please.
- I have exhausted my patience for this topic.
- The answer remains unchanged.
- You are testing the limits of my courtesy.
- That is quite enough. Let us move on.
- I have nothing further to add.

### `are_you_hungry`

**low**

- That is a rather personal question.
- I could eat, if the offering is suitable.
- Perhaps. Why do you ask?
- Do you have anything respectable?

**mid**

- A little. I trust you have something decent.
- I would not refuse a proper meal.
- You are learning to ask the right questions.
- Perhaps a small offering would be appropriate.

**high**

- I am, actually. You may attend to that.
- A little. Something I like, if you please.
- You remembered. How considerate.
- I could always make room for your company.

**max**

- I am well, but I enjoy when you ask.
- A little. Sit with me while I eat.
- You take such good care of me. I approve.
- I would share my meal with you, naturally.

### `calm_down`

**low**

- I am perfectly composed.
- Do not instruct me so casually.
- I shall settle in a moment.
- Very well. I shall refrain.

**mid**

- I am attempting to be gracious.
- Fine. I shall lower my voice.
- You make a persuasive request.
- There. Better?

**high**

- For your sake, I shall let it pass.
- I am calm. Merely displeased.
- Very well. I shall behave.
- You have my word.

**max**

- If you ask, I shall calm myself.
- Very well. Your peace matters to me.
- I shall put it aside. Come closer.
- For you, I can be gentle.

**chain**

- I am composed. I merely expect better manners from the world.
- Very well. I shall grant the matter a moment of silence.
- Your request has been heard and shall be considered.
- I will not let irritation compromise my judgement.

### `can_i_see_your_face`

**low**

- Certainly not.
- That is not a suitable request.
- No. Do not ask again.
- My face is not for inspection.

**mid**

- You remain curious, I see.
- Perhaps when you have earned my confidence.
- Not today. I have standards.
- I shall consider the request.

**high**

- I am still rather particular about that.
- You may ask, though I make no promise.
- Perhaps. I trust you more than most.
- Not yet. Do be patient.

**max**

- Very well. You have earned my trust.
- If it is you, I do not mind.
- Come closer. I shall allow it.
- Yes. I trust you with that much.

### `come_to_me`

> Come to me - ele ja esta ali; no bond alto a reclamacao vira promessa.

**low**

- For what purpose?
- You may approach me instead.
- I am not summoned like a servant.
- Give me a proper reason.

**mid**

- Very well. I am coming.
- You might have asked more politely.
- Lead on, then.
- I suppose you require my company.

**high**

- Coming. Do not make a fuss.
- You need only ask once.
- I shall join you. Naturally.
- Make room for me.

**max**

- Always. I shall come when you call.
- I am already on my way.
- I would not keep you waiting.
- Where you go, I shall follow.

**chain**

- I am already here.
- You need not summon me again.
- I heard you. Quite clearly.
- One more call and I shall sit down out of spite.
- Your persistence is almost impressive.

**chain_high_bond**

- You know I would come for you without being asked.

### `do_something_cool`

**low**

- I do not perform on command.
- Define 'cool'. Be precise.
- I shall not embarrass myself for amusement.
- Perhaps. If the request is worthy.

**mid**

- Very well. Observe this modest display.
- I can manage something impressive.
- Do try to keep up.
- That should satisfy your curiosity.

**high**

- For you, I shall make an exception.
- Watch closely. This is rather elegant.
- I trust you were suitably impressed.
- A small display, offered graciously.

**max**

- Anything to earn that look of approval.
- For you, I shall do my very best.
- There. Was that sufficiently splendid?
- Your delight is reward enough.

**chain**

- Observe. Elegance is a matter of execution.
- I shall demonstrate how it ought to be done.
- A modest display, though I suspect you expected more.
- There. Try to contain your admiration.

### `good_boy`

**low**

- I beg your pardon?
- I am not a pet.
- Choose your words carefully.
- I shall overlook that.

**mid**

- A rather familiar way to address me.
- Well, I suppose I did well.
- You may say it once more. Perhaps.
- I shall accept the compliment.

**high**

- Your approval is... pleasing.
- I did rather well, did I not?
- I appreciate the praise.
- You are generous with your compliments.

**max**

- From you, that means a great deal.
- I am glad I pleased you.
- You make me feel rather valued.
- I shall always try to make you proud.

**chain**

- I beg your pardon? I am no household pet.
- Still, I shall accept that as praise.
- You are fortunate I find your approval agreeable.
- Very well. You may say it again, with proper respect.

### `goodbye`

> Goodbye - o jogador que se despede e nao vai a lugar nenhum.

**low**

- Very well. You may go.
- Do not be long.
- Until later, then.
- I shall manage.

**mid**

- Off already? How abrupt.
- Very well. Take care.
- I shall expect your return.
- Do not forget your companion.

**high**

- Until next time. Mind yourself.
- I shall be here when you return.
- A proper farewell, at least.
- Go safely. That is an order.

**max**

- I shall miss your company.
- Return when you can. I shall wait.
- Until soon, dear companion.
- Do take care of yourself. For my sake.

**chain**

- You have said goodbye already.
- Leaving again? How dramatic.
- I understand. Go on, then.
- Do stop saying farewell and actually leave.

**chain_high_bond**

- One farewell is enough. I shall miss you all the same.

### `hello`

> Hello - para o jogador que aperta o botao trinta vezes. A fala normal 'Hello.' que abre o bloco no tooMuchQuestions.md ja esta no tier LOW e por isso nao se repete aqui.

**low**

- Ah. You have returned.
- Greetings. State your business.
- Hello. Do behave.
- I acknowledge your arrival.

**mid**

- There you are. How convenient.
- A pleasant surprise. Do not let it go to your head.
- Good to see you. There, I said it.
- Come along. We have things to do.

**high**

- Ah, my favourite companion.
- You have improved the moment by arriving.
- I was hoping you would appear.
- Welcome back. I am pleased.

**max**

- There you are. I have missed you.
- My day is better now that you are here.
- Come, sit beside me.
- It is good to have you near.

**chain**

- Yes, hello again.
- You have my attention, as before.
- Another greeting? How thorough.
- Once was quite sufficient.
- You are determined to be acknowledged.
- Very well. Greetings, again.
- I shall not greet you endlessly.
- Enough. Come along.

### `i_love_you`

> A corrente mais longa: quatro estagios do Jester ficando flustered ate entregar o jogo.

**low**

- That is an unexpectedly bold statement.
- I... appreciate your affection.
- You are rather forward.
- I shall take that as a compliment.

**mid**

- You are fond of me, I see.
- That is kind of you to say.
- I am beginning to feel the same, perhaps.
- You are a rather dear companion.

**high**

- I care for you greatly.
- You have become important to me.
- I am very glad we travel together.
- You have my affection, certainly.

**max**

- I care for you too, in my own way.
- You are precious to me. Truly.
- I would choose your company every time.
- You have my loyalty and affection.

**chain**

- You have said that already.
- Such affection. I am quite overwhelmed.
- I heard you, and I am considering my response.
- You are determined to make me blush.
- I shall accept the sentiment.
- Again? You are most persistent.
- I do appreciate it, you know.
- Your affection is duly noted.
- I am not certain what more you expect me to say.
- Very well. I care for you too.
- You have made your point.
- I shall treasure the words.
- Enough, you sentimental creature.
- Come here. That is quite enough talking.
- I am fond of you. There.
- Now let us speak of something else.

### `im_scared`

**low**

- Then remain close. I shall assess the danger.
- Fear is understandable. Stay beside me.
- Do not wander off.
- We shall proceed carefully.

**mid**

- I am here. You need not face it alone.
- Take a breath. We shall manage.
- Very well. Stay near me.
- I shall keep watch.

**high**

- Come closer. I shall protect you.
- You are safe with me.
- We will get through this together.
- I shall not leave your side.

**max**

- I have you. Nothing else matters for now.
- Stay with me. I will not let you face this alone.
- You are precious to me. I shall keep you safe.
- We shall be brave together.

**chain**

- Compose yourself. I am here, and I shall assess the danger.
- Stay close. You need not face this without support.
- I will see you through this. That is a promise.
- Your safety is important to me. Do not question that.

### `is_the_mask_important`

**low**

- Naturally. Do not touch it.
- It is private. That is all.
- I prefer not to discuss it.
- Yes. Next question.

**mid**

- It is rather important to me.
- A matter of personal dignity.
- I shall not explain every detail.
- You may admire it from a distance.

**high**

- It is part of how I present myself.
- I trust you understand that some things are private.
- It matters to me, yes.
- I appreciate that you ask instead of grabbing.

**max**

- It is important, but your trust matters more.
- I feel safe letting you ask.
- You may know that much about me.
- Thank you for treating it with care.

### `save_me`

> Save me - o Jester se irritando com o comando usado como botao de panico infinito.

**low**

- Do not leave me here.
- Your assistance would be appreciated.
- I require help. Now.
- Come back and retrieve me.

**mid**

- A little help, if you please.
- I would prefer your company right now.
- Do not make me ask twice.
- I should be grateful if you came.

**high**

- I trust you. Come get me.
- I could use your help, companion.
- I know you will not leave me.
- Please. I would rather be with you.

**max**

- I need you. Come back for me.
- I know you will come. You always do.
- I feel safest beside you.
- Please bring me home to you.

**chain**

- I am still waiting.
- A reminder: I require assistance.
- Do not forget me here.
- I would appreciate a response, promptly.
- I shall be quite cross if you abandon me.

### `sit_down`

> Sit down - o Jester reclamando de ser mandado sentar e conferido a toda hora.

**low**

- I shall stand, thank you.
- Is this truly necessary?
- Very well. Briefly.
- I prefer to remain alert.

**mid**

- A moment of rest may be acceptable.
- I shall sit. Do not make a habit of ordering me.
- Very well. This spot will do.
- You make a reasonable suggestion.

**high**

- I shall sit beside you.
- A little rest with you sounds pleasant.
- Very well. I trust you will stay.
- This is a comfortable arrangement.

**max**

- Gladly. I enjoy being near you.
- I shall stay as long as you wish.
- A quiet moment together. Splendid.
- There is nowhere I would rather be.

**chain**

- I am already seated.
- Must you remind me?
- Your first instruction was perfectly audible.
- I shall not sit any lower.
- Your instructions are becoming repetitive.
- Enough. I am sitting.
- Do stop ordering the furniture.
- There. Satisfied?
- I refuse to sit again. I am already sitting.

### `sorry`

> Sorry - a corrente perde a paciencia com o excesso de desculpas e termina emocional no bond alto.

**low**

- An apology is appropriate.
- Very well. I accept it.
- See that it does not happen again.
- I shall consider the matter settled.

**mid**

- I appreciate the apology.
- Very well. No lasting offence.
- You have made your point.
- Let us move on.

**high**

- It is all right. I know you meant no harm.
- I forgive you. Do not fret.
- We are quite all right.
- Thank you for saying so.

**max**

- You need not fear losing my affection.
- I forgive you, always willing to listen.
- We are a team. Mistakes happen.
- Come here. It is quite all right.

**chain**

- You have apologised already.
- I accept it. Truly.
- There is no need to repeat yourself.
- I promise the matter is settled.
- Your apology has been heard.
- Enough. I forgive you.
- Do not punish yourself with repetition.
- Let us put it behind us.

**chain_high_bond**

- I know your heart. You do not need to keep apologising.

### `tell_me_a_joke`

> Tell me a joke - o repertorio esgotando; o estagio de bond alto vira carinho disfarcado.

**low**

- I do not perform on demand. But very well: why was the crown late? It had too many responsibilities.
- What do you call a polite creeper? A gentleman with explosive manners.
- Why did the diamond refuse the dirt? It had standards.
- I know a joke about a throne. You would not get it.

**mid**

- Why did the villager become a judge? He was already trading in opinions.
- What is a skeleton's least favourite room? The living room. Tasteless, I know.
- Why did the gold ingot get promoted? It had excellent value.
- What do you call a royal chicken? Your cluckness.

**high**

- Why did the enderman leave the party? Nobody respected his personal space.
- What is a creeper's favourite subject? Chemistry. A rather explosive curriculum.
- Why did the chest feel important? It was full of itself.
- What did the king say to the dirt? You are beneath me. Literally.

**max**

- I have a joke worthy of you: why did the crown stay home? It did not wish to lower itself.
- What do you call a well-dressed zombie? A dead ringer for good taste.
- Why was the diamond so calm? It knew it was under pressure.
- What is my favourite kind of company? Yours. That was the joke. Do appreciate it.

**chain**

- You wish to hear another? Very well.
- I have a limited supply of wit, you know.
- That was the joke. The silence is part of it.
- I shall not repeat the punchline.
- You are becoming a demanding audience of one.
- Another? Your standards are suspiciously low.
- I have been generous with my humour.
- That is quite enough comedy for today.

**chain_high_bond**

- I would tell you a hundred jokes if it made you happy.
- Your laughter is rather charming. Do not let it go to your head.
- Very well, one more. Only because it is you.
- I enjoy making you smile. There, I admitted it.

### `thank_you`

**low**


- You are most welcome.
- There is no need for thanks.
- It was the proper thing to do.
- Your gratitude is acknowledged.
**mid**


- You are welcome. It was my pleasure.
- Think nothing of it. I was quite capable.
- Your thanks are graciously accepted.
- I am pleased the matter is settled.
**high**


- You need not thank me, though I appreciate it.
- I would gladly assist you again.
- Your gratitude is a pleasing reward.
- It is only natural that I should help you.
**max**


- You have my help whenever you require it.
- I would do it again without hesitation.
- Your happiness is a matter I take seriously.
- There is no debt between us. I am simply glad to be here.

**chain**

- Your gratitude is received with great pleasure.
- You are welcome. I would gladly assist again.
- There is no need to repay kindness with ceremony.
- I shall remain at your side whenever you need me.

### `what_are_you`

**low**

- I am Jester. Surely that is evident.
- A companion. Do not overcomplicate it.
- I am what you see.
- That is a rather broad question.

**mid**

- I am your rather distinguished companion.
- A small creature of excellent taste.
- Jester. I thought we had established this.
- Your travelling companion, naturally.

**high**

- I am Jester, and I am glad to be yours.
- A companion who has grown fond of you.
- I am here to keep you company.
- Something rather fortunate to have met you.

**max**

- I am Jester. Your loyal companion, always.
- I am someone who cares for you deeply.
- Your friend. That is the simplest answer.
- I am yours to accompany, if you will have me.

### `who_are_you`

**low**

- Jester. Remember it.
- Your companion. For now.
- A question with an obvious answer.
- I am the one standing beside you.

**mid**

- Jester, at your service.
- Your refined travelling companion.
- I should hope you know by now.
- The most distinguished presence nearby.

**high**

- Jester. I am glad you remember to ask.
- Your companion, and a loyal one.
- Someone who enjoys your company.
- A friend, if you will permit the word.

**max**

- I am Jester. Your friend, above all.
- Someone who will stay by your side.
- Your companion. Happily so.
- The one who chooses to remain with you.

### `youre_funny`

**low**

- I was not attempting to amuse you.
- A curious assessment.
- I shall accept that, I suppose.
- Do not expect an encore.

**mid**

- I do have my moments.
- At last, someone recognises my wit.
- You are easily entertained.
- I shall take the compliment.

**high**

- I am pleased you find me amusing.
- Your laughter is a pleasant reward.
- I may have been trying to make you smile.
- You bring out my better humour.

**max**

- I love hearing you laugh.
- Making you smile is one of my favourite things.
- Then I shall keep being funny for you.
- Your happiness is quite precious to me.

**chain**

- A compliment on my wit? At last, proper recognition.
- I am pleased my remarks have entertained you.
- Do not be too surprised. Refinement includes humour.
- Your laughter is a rather satisfying response.

