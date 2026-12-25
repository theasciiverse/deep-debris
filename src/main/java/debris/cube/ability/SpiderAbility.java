package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Cobweb;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

import java.util.List;

public class SpiderAbility extends Ability {
    public SpiderAbility() {
        super("spider", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++; //Increment timer.
            if(ability.customData[0] == ability.customData[1]) {
                int casterPos = world.getCubePos(caster);
                List<Cube> cubesHere = world.cubes.get(casterPos);

                if(cubesHere != null && cubesHere.size() < world.MAXIMUM_4D) {
                    world.createCube(new Cobweb(), casterPos, false, caster, CreationType.CUBE);
                } else {
                    return input;
                }

                //Remove this and Mobile.
                for(Ability cAbility : caster.getAbilities()) {
                    if(cAbility == ability || cAbility instanceof Mobile || cAbility instanceof Climbing) {
                        caster.removeAbility(cAbility, culprit, false);
                    }
                }
            }
            return input;
        });
        customData = new double[]{0, Game.second*30-1}; //This should be a prime number to prevent Mobile from occurring on the same tick.
    }
}
