# ADR 0025: Mobs leave a fight to recover and return

## Context

A vampire mob fought until it won, was downed, or fell back at low health. Falling back (`retreat`) is a flight: the vampire runs for its coffin or away, rests, and comes back only when it is out of danger. That left no middle ground. A vampire facing a raised crucifix stood off at its edge, one freed from a stagger walked straight back into the next one, and one losing a trade kept trading. A skilled vampire player does something else: it steps out of reach, lets its blood mend it, and comes back on its own terms. The fights the balance scenario measured showed it: a vampire mob healed back a small share of the damage it took and rarely left its foe's reach.

## Decision

**Recovering is its own intent.** `recover` sits beside `retreat` in the one brain (ADR 0018). A goal reports it while the vampire is away, so the brain weighs the uses written for it and nothing else: Vanish, Shadow Step and Long Leap toward the spot it is heading for, Mist Form before a raised crucifix, Shadow Veil and Blood Rush. The intent has its own budget in `mob_intent/recover.json`, which keeps nothing back, as falling back does.

**Three moments start it, all read from the fight.** The vampire's target raises a crucifix with the vampire inside its reach. A stagger or pin on the vampire ends. Or the vampire is under its stage's `recover_below` health and was hit in the last second. A fledgling's `recover_below` is 0, so only the first two move it.

**It goes somewhere it can see the fight from.** The vampire picks a spot from the same search falling back uses, scoring each by how far it sits outside 8 to 12 blocks from every foe it can see, and walks there facing the nearest one. It does not run home and does not turn its back.

**It always comes back.** It returns once it has a share of its health back, after a set time, or when no foe is within 16 blocks, then cannot recover again for 4 seconds. A fledgling and an adult return at 15% or after 8 seconds, and an elder and an ancient at 20% or after 10. Every number is in the stage's `combat` block and must be stated there: a block that leaves one out fails to load.

**Falling back still comes first.** A vampire badly hurt enough to retreat stops recovering and retreats. Recovering counts as escaping for the fight owner (`MobFighting`), so the vampire does not leap or dash at its foe on the way out.

## Consequences

- Fights last longer. Same-tier duels in the balance scenario grew from about 50 seconds to about 60.
- The balance report's "leaves and returns" row counts these trips, and "damage healed back" rises as vampires mend while away.
- A data pack can turn recovering off for a stage by setting `recover_seconds` to 0, as the lord and the Eldest do.
- Hunters gained the matching habit of waiting for an opening in the same change, but that is a goal of their own and not a brain intent. Going to stake a downed vampire is the intent `finish`.
