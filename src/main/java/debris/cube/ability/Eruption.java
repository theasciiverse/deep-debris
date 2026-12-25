package debris.cube.ability;

import debris.Game;
import debris.cube.content.Lava;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

public class Eruption extends Ability {
    public Eruption() {
        super("eruption", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                int cPos = world.toMap(caster.x, caster.y, caster.z);
                int above = cPos+world.area;

                if(world.canMoveInto(above) || AbilityMethods.isCubeIdAtPosition("obsidian", above, world)) {
                    world.createCube(new Lava(), above, false, caster, CreationType.CUBE);
                }
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*25};
    }

    public Eruption setTicksUntilCreation(short ticksUntilCreation) {
        customData[1] = ticksUntilCreation;
        return this;
    }
}
