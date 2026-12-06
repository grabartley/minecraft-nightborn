# Fight Balance

The balance scenario fights vampires against hunters and reports who wins and how. Every balance step reruns the same scenario, so results can be compared. It lives in its own source set, `src/balance`, and is never shipped in the mod jar.

## Running It

```bash
./gradlew runBalance
```

This starts a dedicated server on a fresh flat world in `build/balance`, fights every matchup in sprint mode, writes the results and stops.

No balance run may take longer than 5 minutes. The main server starts more servers, one for each processor by default, each on its own world in `build/balance/shard-N`. Every matchup's rounds are split evenly between them, so each server fights the same mix. Each server splits its share of a matchup into arenas of at most 3 rounds, and fights its night scenes and then its noon scene as before. When every server is done, the main server reads their results and writes one report. A full run of 40 rounds a matchup, 2,280 rounds, takes about 4 minutes on a 10-core machine. Fights grew longer with the hand crossbow, the pistol, the NPC brains, the rare weapons and the elite fights, and 50 rounds a matchup no longer fits in 5 minutes there: it stopped at its limit with 255 of 285 rounds done on the main server. When a full run at 40 rounds stops at its limit, drop to 30 rounds a matchup and change this number.

- `-PbalanceRounds=40` sets the rounds per matchup. The default is 20.
- `-PbalanceMatchups=adult-hunter-3,player-adult-hunter-1` runs only those matchups.
- `-PbalanceSkill=50` sets the player-like fighter's skill, from 0 to 100. The default is 50 (see Played Duels).
- `-PbalanceMinutes=5` sets the most minutes a run may take. The default is 5, the most any run may take.
- `-PbalanceShards=10` sets how many servers share the run. The default is one for each processor.

Every 30 seconds each server prints a progress line to its log: the phase, rounds done out of rounds expected, rounds a second, the number of entities in the world other than players, the most common of them, an estimate of the minutes left, and how many shots outlived their rounds, naming up to five.

When a round ends, every fighter in it and every projectile its fighters fired is removed, wherever they are. A hunter that walks away from the house, or a bolt that flies out of an arena, does not carry on into later rounds.

Each run deletes the last run's report when it starts. The run stops on its own, writes no report and exits with an error when any of these happens:

- it passes its time limit, which is the run's minutes from when the main server started, less 20 seconds to write the report;
- one of the other servers stops with an error or has not finished by that time;
- no round finishes anywhere for twice the round time limit;
- more than 50 projectiles are in the world whose shooter is not fighting in any open round, which means shots are no longer being cleared.

The message names the limit that was hit, the rounds done, the most common entities, and up to five of the shots that outlived their rounds, with who fired each one and where they are.

The time and stall checks run every server tick. Stray shots are counted with each progress line. None of these can catch a tick that never ends. For that, Gradle stops `runBalance` at the time limit. A server that loses its main server stops at once.

It writes two files to `build/balance`:

- `balance-report.md`: the Fight Balance Report, with a section for each scene, how each side fights, the tier grid, results by kit, path and bloodline, powers used, damage by source, the win share of every kit, path, bloodline, temperament and power and of each hunter's main-hand weapon and off-hand tool, shots and interrupts for each ranged weapon, and the pass table.
- `balance-results.jsonl`: one line per round with the winner, the length, the hits on each side, downs and stakes, the winner's health and every measure below, and the tags of everyone who fought.

## Rounds

- Each server gives every share of up to 3 rounds of a matchup its own arena, 64 blocks from the next. Mob spawning, weather, the daylight cycle, random ticks and world saving are off.
- Each team spawns at its end with the entity type, stage or rank and data a natural spawn gives it. Kits, paths, bloodlines, temperaments and powers are rolled as in the world. A vampire team shares a home, as a household does.
- Nothing scripts the NPCs' targeting. Hunters attack on sight, and vampires fight as they would.
- The hunters win when every vampire is dead, or when no vampire has stood for 10 seconds in a row. A downed vampire that rises fights on.
- The vampires win when every hunter is dead.
- After 3 minutes the round is a draw. The arena is cleared and rebuilt and the next round starts.
- Each round records vampires downed, vampires staked, vampires that rose again, and the seconds from the first down to the first stake.
- A hit is melee when it is a direct mob or player attack, or a bite. Everything else, such as powers, holy water and bolts, counts as other.

## Scenes

| Scene | Build | Rule |
|---|---|---|
| Open ground at night | A walled stone arena 21 by 21, roofed at 5 high | Midnight |
| Prepared ground | The same arena, at night | Hunters spawn first and have the ground to themselves for 30 seconds. Vampires then spawn at the far end. The round clock starts when the vampires arrive |
| A vampire's house | A roofed building 21 by 21 with four rooms, doorways two blocks wide, ceiling three blocks high and no light, and a walled yard before its one outside door | Vampires spawn inside with the house as their home. Hunters spawn in the yard and follow a raid's rule for a place (`RaidConduct.pursue`): they make for the house's home, and once one sees a vampire it goes after that vampire wherever it moves. They look for a vampire no further than half the gap between two rounds, 32 blocks where a raid in the game looks 64 (`parties.raidChase`), so none picks a vampire from the round next door; the whole scene is under 40 blocks corner to corner. The yard wall keeps them from walking off to another round's fight. Midnight |
| Sunlight in reach | The open arena with no roof over the third nearest the hunters | Noon, clear weather. Vampires that stand in the open third burn as the game already burns them |

Night scenes run first, then the server turns to noon for the sunlight scene.

## Matchups

| Vampires | Hunters | Team sizes | Scenes |
|---|---|---|---|
| Each stage | The rank of the same tier: fledgling and Initiate, adult and Hunter, elder and Veteran, ancient and Master | 1, 3, 5 | Open ground |
| Each stage | The rank of the same tier | 1, 3 | Prepared ground, a vampire's house, sunlight in reach |
| Fledgling against Hunter and Master, adult against Initiate and Veteran, elder against Hunter and Master, ancient against Veteran and Initiate | | 1 | Open ground |
| A player-like vampire of each stage | The rank of the same tier | 1 | Open ground |
| Each stage | A player-like hunter of the same tier | 1 | Open ground |
| A player-like vampire of each stage | A player-like hunter of the same tier | 1 | Open ground |
| Vampire lord | Guild Master | 1 | Open ground |
| Vampire lord | A raid leader and three Masters | 1 against 4 | Open ground |
| Vampire lord | A player-like hunter of Master rank | 1 | Open ground |
| Ancient | A raid leader | 1 | Open ground |
| Mixed stages | Mixed ranks, in natural spawn proportions | 5 | Open ground |

## How Each Side Fights

Every fighter is sampled every tick.

| Measure | How |
|---|---|
| Health at spawn | `getMaxHealth()` at the fighter's first sample after its own first tick, once its body is built: a hunter mob has its rank and a vampire has its core boost |
| Damage healed back | Health gained while standing, as a share of damage taken, counted from that first sample. A downed vampire's rise is not healing |
| Hunter damage inside a window | Damage a hunter deals with a direct blow while `Holds.still(victim)` is true just before the blow lands, as a share of all hunter damage |
| Time weakened | Ticks a standing vampire has `Weakened.sources(v).level(false)` above 0, and separately with its powers stopped (`WeakenedPowers.stopped`, which follows `weakened.powersStopAt`), as a share of its standing ticks |
| Time in reach | Ticks a standing fighter is within 3 blocks of its target |
| Attackers on one target | Fighters with a target divided by distinct targets, for teams of 3 and 5 |
| Leaves and returns | Times a vampire goes from within 3 blocks of its target to beyond 8 and back within 3 |
| Powers used | Successful casts of each power, a fighter a minute. The mod calls `PowerCastEvents.CAST` from `skill/Powers.cast` and the scenario listens to it |
| Winner's health left | Average health share of the winning side's standing fighters when the round ends |
| Damage by source | Damage each side took, summed by damage type id |
| Hands | Each hunter is tagged `hunter main hand <item>`, `hunter close hand <item>` and `hunter off hand <item>`, from the kit it carries and the rare weapon it rolled: the close hand is what it holds when a foe comes close, and the off hand is the gun it carries, a musketoon or a pistol, else the hand crossbow, else the crucifix it holds up, else the kit's off-hand item, or the rare weapon that stands in for it. The win share table lists each tag as it does a kit |
| Ranged weapons | For each ranged weapon, in the four same-tier duels, the shots fired and the shots that interrupted a wind-up, as a count and a share of the shots. The mod calls `ShotEvents.SHOT` when a hand crossbow or a gun fires and `ShotEvents.INTERRUPTED` when its shot staggers a vampire, and the scenario listens to both |

## The Player-Like Fighter

A player-like fighter is a real player body, so a player's own rules apply to it: attack cooldown, hunger and blood, armour, the skill tree, held items and the power bar.

- It is a Fabric `FakePlayer` that can be hurt and is ticked like a connected player. It joins the server's player list, so every per-player tick in the mod runs for it in the same order as for a real player.
- It is made a vampire of a stage or a sworn hunter of a rank with the operator commands (`/nightborn player @s turn`, `stage`, `swear`, `rank` and `skills ... points`).
- It starts each round at full health once its body is built, as an NPC does.
- A hunter gets the server's `hunterRankPoints`, `veteranRankPoints` or `masterRankPoints` for its rank, and spends them on the core first, then on two paths picked at random, cheapest first.
- A vampire gets the `skills.points` its stage sets in `vampire_stage` data and buys, through the player's own skill shop, the same build a vampire mob of that stage spends them on (HOME-15).
- A hunter holds the melee weapon of a hunter kit, picked by kit weight, and carries the kit's stake. The kits have no weapon per rank, and the script only fights in melee, so ranged kits are left out. A Master that rolls the kit's musketoon, or else its pistol, holds it loaded in the off hand, fires it at a foe winding up in its range and reloads it while the foe is out of reach. It carries 4 spare weapons and draws one when its weapon breaks, and takes up the stake while its foe is downed, as a hunter mob does.
- It draws a spare only of its kit's own weapon, so a vampire, which carries no kit, always fights with an empty hand.
- One script drives both sides: walk at the nearest foe, attack whenever the attack cooldown is full and the foe is in reach, and use each power on the bar when it is ready and its own check allows. A vampire steps back from a raised crucifix by the same rule and distance a vampire mob of its stage uses (WEAK-3), and comes in again when it lowers.
- `skill` is the share of its ready attacks and powers it uses on time. The rest it uses half a second late.
- A game test, `BalancePlayerGameTest`, builds a real server player and the player-like fighter the same way, then checks that their max health, attack damage, attack interval and blow against an NPC of the other side are equal, and that the fighter loses health to a mob blow. It proves the fighter's body follows a player's rules. It does not check the tier points or skill spend, which both share.

## Pass Rule

A row passes inside its band. Every row is reported, pass or fail. "Same-tier duel" means an NPC 1 against 1 of the same tier on open ground.

| Measure | Band |
|---|---|
| Same-tier duel, average seconds | 30 to 60 |
| Lone duel, open ground at night, vampire share | 55% to 65% |
| Same-tier duel share across the four tiers | all within 10 points of each other |
| Three against three, open ground at night | 45% to 55% |
| Five against five, open ground at night | 35% to 45% |
| Prepared ground, duel | 30% to 40% |
| A vampire's house, duel | 60% to 70% |
| Sunlight in reach, duel | 25% to 35% |
| One tier above | wins 70% to 85% |
| Two tiers above | wins 95% or more |
| Winner's health left after a same-tier duel | under 45% |
| Any kit or pair of paths in a same-tier duel | within 10 points of that matchup's overall share |
| Hunter damage inside a window | 40% or more |
| Vampire damage healed back | 20% to 30% |
| Vampire weakened at all, and with its powers stopped | under 45%, and under 25% |
| Powers used in a duel | 3 or more for each side |
| Player-like fighter against an NPC of its tier | 40% to 60%, in 30 to 60 seconds |
| Two player-like fighters of the same tier | 30 to 60 seconds |
| A lord against a raid leader and three Masters | lord wins 45% to 55% |
| A lord against a player-like Master | 60 to 120 seconds |
| Vampire health at spawn against hunter health | 2 to 3 times |
| Vampire leaves and returns in a duel | 2 or more |

A split by kit, path or bloodline with fewer than 30 rounds is shown but marked as too few to judge. Judge a balance step on a full run of 40 rounds a matchup. At that size a split by kit or path has too few rounds, so its row shows "too few" and does not pass until the matchup is rerun on its own with more rounds.

Each win share in the pass table also shows its 95% range, the Wilson score interval for the rounds it was decided over, and whether the verdict is settled. A verdict is settled when the whole range falls on one side of it: all of it inside the band, or all of it outside. At 40 rounds the range of a share near 50% is about 15 points either side, wider than most bands, so a share that lands inside its band is rarely settled by a full run. A share far outside its band is settled. Before a balance step is called done, rerun each row that passes without being settled on its own with `-PbalanceMatchups` and more rounds, still inside 5 minutes. The four same-tier duels at 600 rounds each take about 2 minutes, and 600 rounds narrows a share's range to about 4 points either side.

## Played Duels

The duels were played with two real clients on a local dedicated server, three fights a matchup, to check the simulation against real play. Each client walked at its foe, aimed, attacked on a full cooldown, fired its hand crossbow at a wind-up and pressed each power key when the power was ready. The clients played at skill 70, the value an earlier played pass used, so the two passes compare. A vampire fought bare-handed. A hunter held a hunting knife, a loaded hand crossbow in the off hand, a crucifix and a stake. Each bought the core first, then two bloodlines or paths, cheapest first.

| Matchup | Played, vampire wins | Played seconds | Simulated vampire share | Simulated seconds |
|---|---|---|---|---|
| Vampire player and hunter player, fledgling and Initiate | 1 of 3 | 20.8 | 13% | 22 |
| Vampire player and hunter player, adult and Hunter | 3 of 3 | 16.6 | 49% | 23 |
| Vampire player and hunter player, elder and Veteran | 2 of 3 | 17.1 | 45% | 22 |
| Vampire player and hunter player, ancient and Master | 0 of 3 | 18.6 | 38% | 20 |
| Vampire player and hunter mob, fledgling and Initiate | 1 of 3 | 30.1 | 47% | 31 |
| Vampire player and hunter mob, adult and Hunter | 0 of 3 | 18.6 | 55% | 34 |
| Vampire player and hunter mob, elder and Veteran | 1 of 3 | 30.1 | 58% | 35 |
| Vampire player and hunter mob, ancient and Master | 3 of 3 | 19.0 | 63% | 29 |
| Vampire mob and hunter player, fledgling and Initiate | 3 of 3 | 33.6 | 45% | 32 |
| Vampire mob and hunter player, adult and Hunter | 1 of 3 | 39.4 | 48% | 30 |
| Vampire mob and hunter player, elder and Veteran | 0 of 3 | 33.5 | 41% | 34 |
| Vampire mob and hunter player, ancient and Master | 1 of 3 | 33.8 | 33% | 33 |
| A lord against a raid leader, two Masters and a Master player | 1 of 3 | 46.1 | 49%, raid of four mobs | 46 |
| A lord and an ancient player against a raid leader and three Masters | 1 of 3 | 55.5 | not simulated | not simulated |
| Three against three, adult and Hunter, a player on each side | 2 of 3 | 71.9 | 62%, six mobs | 67 |

These fights were played on the current defaults: vampire health from 52, a feud scale of 38% and 26%, and healing at one health every 0.6 seconds from 9 blood (AGE-4, FACT-8, FEED-2). The simulated shares are from 150 rounds a matchup at skill 50, the simulation's default. The simulated player duels are shorter than the 30 to 60 second band and the three against three is above its 45% to 55% band, as the pass table of a full run reports. No fight crashed or logged an error, and every fighter started at the health its stage or rank gives.

Two players of the same tier end a duel in about 18 seconds, much sooner than two NPCs, because a player attacks every time its cooldown is full while an NPC waits, dodges and backs off. A duel with one player in it took 19 to 39 seconds, about 30 on average. With a player in the fight the lord held a raid for 35 to 69 seconds, and for 46 seconds on average with a Master player among the raiders, the same as the simulated raid.

In a group fight the played client died first every time, because it walks straight at the nearest foe while its allies hold back, and so meets the whole enemy side alone. Mobs do not favour players: a hunter picks the nearest foe it hunts. A player who stays with its side is not singled out.

A fledgling player lost to an Initiate player twice in three, each time by a few blows. A fledgling mob beat the same Initiate player three times in three, because the mob backs off to heal and the played client never does. Raising a fledgling's health was tried for this: base health 56 with 13% a stage lifted the simulated fledgling player duel from 13% to 33%, but it cut a hunter player's share against a fledgling mob from 55% to 38%, so the defaults stayed.

`skill` is 50. Over the four tiers a vampire player beat hunter mobs 5 times in 12 and a hunter player beat vampire mobs 7 times in 12. At skill 50 the simulation gives 56% and 58%.
