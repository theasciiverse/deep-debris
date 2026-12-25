# Content Contribution Guidelines and Conventions

Whether modding or contributing content such as cubes and abilities, there are certain standards and perhaps not immediately-intuitive requirements. This document is intended to outline such items in an organized manner. This is not a style guideline, but steps that should be taken for improving game balance, reducing errors, raising player control, and retaining consistency. 

**Keep in mind, these are not strict rules, but recommendations to increase the odds of acceptance and serve as a reference for good design.**

## General

Before implementing content, please observe similar content and follow any patterns. This will help maintain consistency in the event any standard is not listed here.

Sometimes, however, patterns may not be consistent across existing content, or a cube will occasionally violate an existing guideline. Under those circumstances, the guidelines here take precedent, and if they don't exist, pick one which would seem to be more ideal or common in the code.

- ***All*** cubes and abilities should be registered in their respective registries, the only exception being those which *only* occur in custom world types that do not serialize (like the tutorial).

## Cubes (General)

#### Balance

- A cube's Resource cost should *generally* be equal to or higher than its health, unless its health is its primary merit.
- The sum of non-Resource fragments should be less than or approximately the Resource cost.
- CRAFTONLY cubes should still set a weight as this determines their wisdom cost for replication.
- Low base-weights does not always mean low spawn-rate. Cube weights revolve over time, meaning eventually at some points 'rare' cubes may become extremely common while commons become obsolete. Negative rarities do receive a delay before entering the pool, however, and base-weights do apply as expected during the early game.

## Abilities (General)

#### Control

- Abilities should not normally affect cubes below them unless they have ample auxiliary means to indicate their presence (such as triggering immediately after skyfall).

#### Error Reduction

- All abilities should return input if they did not modify it.
- When checking for tile movability using canMoveInto(), only using the variant with all XYZ coordinates as parameters will check if X or Y are out of bounds.
- If referencing Game.getInstance(), always check if it is null. (It will be null in tests.)

#### Consistency

- If an action under the AbilityMethods class does exactly what is needed, use it instead of rewriting the wheel.

## World Events

### EveryTick

#### Control

- The current and required quantity of ticks to meet a threshold should be displayed in the translation file.

#### Consistency

- Ticking should begin at zero, and reset to 0 the same tick it meets a threshold.

## Uniques/Ordeals

Uniques are cubes that will only ever appear once in the world, and only a certain amount of separate Uniques will enter the skycube pool. There are a few problems with them, which we must take care to acknowledge.

### How Uniques Should Not Be Used

- Uniques that produce overpowered nigh-uncounterable effects simply for they're rare.
  - For example, a cube that removes all abilities from the World Cube, or shuffles all cubes in the world.
  - Balance still exists even if a cube only spawns once. A cube should not completely invalidate everything a player knows or built up to, without reasonable counter, no matter how rare it is.
- Uniques should not heavily favour either killing or preserving the player.
  - For example, a cube that has a chance of removing crafted cubes on place, or a cube that grants the player resistance to damage.
  - Favouring one side or the other invalidates the experience of trying to bypass or exploit a cube's effects.
- Reward for exploiting a Unique should not vastly overpower the sacrifice.
  - For example, a cube that does not die, and has no other effects that inflict an active detriment. (Throw that into a Phylactery and win.)
  - Even if the player manages to overcome a challenge or use it for their own gain, it should never benefit them far much more than the effort they needed to do so.

## Charge

Charge is a system effectively implemented as an extra resource. However, there are circumstances where it would not make sense, or are counterintuitive to its design intention.

### How Charge Should Not Be Used

- Implementations outside CRAFTONLY or rare (negative weight) cubes where it is a standalone intake effect that has no built-in means of acquiring or accepting Charge.
  - For example, a cube that has a single ability which accepts Charge to perform an action, and no additional abilities either to generate Charge or abilities that produce alternative effects without it.
  - This prevents a high amount of mundane cubes from skyfalling that do absolutely nothing outside niche conditions. This is acceptable for CRAFTONLY and rare cubes only for it offers the player to take reasonable advantage of them (either for only they can place them, or that the player could make use of a few strays in the world without replicating them).
- Excessive implementations of CRAFTONLY that do not necessarily need to be CRAFTONLY. 
  - For example, a set of three CRAFTONLY Charge generators that do not have strict limitations on their utility.
  - Excess CRAFTONLY generators and special Charge cubes grant the player a powerful amount of consistent access to Charge-based strategies that defies the purpose of the skycube pool being limited.
- Additions that treat Charge as a justification for overpowered cubes.
  - For example, a cube that removes abilities from the world cube using an absurd amount of Charge.
  - Things that are too powerful remain too powerful, sometimes no matter how much Charge they cost. Charge requirements represent an extra resource, but not a special one.
- Massive increase in cube fragment cost based on Charge-related abilities.
  - For example, a cube that heals the cube above it, but does so faster using charge, receiving a massive uptick in cost.
  - Charge is intended as a resource in itself. While minor adjustments to price can be reasonable to compensate for having more potential in general, Charge in systems of average efficiency can take care of itself.
- Heavy Charge efficiency modifications in exchange for low/high fragment cost.
  - For example, a cube which requires an absurd amount of fragments to give itself relatively high armour for a low amount of Charge.
  - Following the last guideline, Charge should be able to represent itself. This helps maintain a consistency among Charge power levels, which in turn both reduces tedious rebuilding for better efficiency, and allows Charge to be slightly more intuitive a system.