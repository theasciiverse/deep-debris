package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class WorldCircuitry extends Ability {
    public WorldCircuitry() {
        super("world_circuitry", WorldEvent.CubeCreates, (caster, culprit, eventCube, world, ability, input) -> {
            if((input == 1 || input == 0) && !AbilityMethods.isAbilityContainedInCube("wirable",eventCube)) {
                eventCube.addAbility(new Wire().setCapacityBeforeTransfer(1).setTransferRate((short)(Game.second/2)), caster, false);
                if(world.rand.nextInt(100)<ability.customData[0]) {
                    eventCube.addAbility(new Equilibrium(), caster, false);
                }
            }
            return input;
        });
        customData = new double[]{22};
        special = true;
    }
}
