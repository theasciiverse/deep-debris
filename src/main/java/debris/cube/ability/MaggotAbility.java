package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

public class MaggotAbility extends Ability {
    public MaggotAbility() {
        super("maggot", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++; //Increment timer.
            if(ability.customData[0] >= ability.customData[1]) { //After ten seconds, default
                int casterPos = world.getCubePos(caster);
                int belowCasterPos = casterPos-world.area;
                int aboveCasterPos = casterPos+world.area;

                Cube target = null;
                if(!world.isPositionEmpty(aboveCasterPos)) {
                    target = world.cubes.get(aboveCasterPos).get(0);
                } else if(!world.isPositionEmpty(belowCasterPos)) {
                    target = world.cubes.get(belowCasterPos).get(0);
                }

                if(target != null) {
                    if(!(AbilityMethods.isAbilityContainedInCube("maggot", target))) {
                        target.addAbility(new Writhing(), caster, false);
                        world.killCube(caster, caster, true);
                    }
                }
            }
            return input;
        });
        customData = new double[]{0, Game.second*10};
    }
}
