package debris.cube.ability;

import debris.Game;
import debris.cube.content.CosmicRay;
import debris.world.CreationType;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntList;

public class Radioactive extends Ability {
    public Radioactive() {
        super("radioactive", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;
                        double currentHealth = caster.getHealth();
                        caster.damage(ability.customData[2], caster, false);
                        double damageTaken = currentHealth-caster.getHealth();

                        int casterPos = world.getCubePos(caster);
                        IntList positions = AbilityMethods.getHorizontallyAdjacentPositions(casterPos, world);
                        positions.addAll(AbilityMethods.getCardinalPositionsAtDistance(casterPos, world, 2));
                        positions.add(casterPos);
                        for(int i = 0; i < damageTaken; i++) {
                            world.createCube(new CosmicRay(), positions.getInt(world.rand.nextInt(positions.size())), false, caster, CreationType.CUBE);
                        }
                    }
                    return input;
                });
        customData = new double[]{0, Game.second, 2};
    }

    public Radioactive setDamage(double damage) {
        customData[2] = damage;
        return this;
    }

    public Radioactive setTicksUntilDamage(short ticks) {
        customData[1] = ticks;
        return this;
    }
}
