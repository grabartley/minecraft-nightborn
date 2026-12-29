# ADR 0026: Guns run on the shared guns module

## Context

A wheellock pistol and a musketoon need firing, falloff, spread, step by step reloading, fouling, misfires, cleaning, settings and a display of what is loaded. None of that is about vampires, and other mods need the same for their own guns. A player with two of these mods installed should fire, aim and reload every gun the same way.

## Decision

**The shared library's `guns` module runs both guns.** Each gun is a file in `data/nightborn/guns/`. Priming, seating the ball, ramming and fouling are reload steps and stats in that file, and a full second hand widens the musketoon's cone through the file's `crowded` block.

**Nightborn keeps only what is about vampires and hunters.** The module's events wake a sleeping house, bring a flying vampire down with a musketoon, apply Steady Hand and Clean Bore, play Nightborn's own clips and let a gun load from a worn cartridge box. The stagger, silver, coatings and blood run on the damage hooks every Nightborn weapon uses, which tell a gun's bullet through the module's `GunShooting`. Hunter mobs implement the module's `GunHolder` and give it their belt as a `GunSupply`, so a hunter fires and reloads through the same code as a player.

**A gun's numbers belong to the module.** Operators change them with `/guns settings`. Nightborn's own settings hold only what the module has no idea of: the stagger, how long a vampire is held down, and how far a hunter looks for allies before it fires.

**The key that reloads wins while a gun is held.** Reload and the first power both default to R. The library's `controls` module gives the key to the binding with the narrower condition, so R reloads with a gun in hand and uses the first power without one. Nightborn does not check for it.

## Consequences

- Nightborn's ammunition, cartridge box and cleaning kit carry the shared tags, so the kit and the box work with another mod's guns too.
- With several mods installed, the loader picks one copy of the module, and all their guns share it.
- With a gun in hand, the power in the first slot cannot be used with R. A player who wants a power beside a gun puts it in another slot.
- A change to how every gun behaves is made in the library, not here.
