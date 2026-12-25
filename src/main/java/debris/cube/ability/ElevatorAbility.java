package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class ElevatorAbility extends Ability {
    public ElevatorAbility() {
        super("elevator", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[1]++;
                    if(ability.customData[1] >= ability.customData[2]) {
                        ability.customData[1] = 0;

                        int casterPos = world.getCubePos(caster);
                        int casterAbove = casterPos+world.area;
                        int otherAbove = casterAbove+world.area;
                        int casterBelow = casterPos-world.area;
                        List<Cube> above = world.cubes.get(casterAbove);
                        if(above != null && !above.isEmpty() && world.canMoveInto(otherAbove)
                                && AbilityMethods.firstNonemptyPosBelow(casterPos, (int)ability.customData[0], world)
                                != 0) { //If we should elevate other cubes.
                            world.setCubePosition(caster, casterAbove, false, caster); //Elevate this.
                            for(Cube aCube : above.toArray(Cube[]::new)) { //Elevate those cubes.
                                if(aCube != caster) {world.setCubePosition(aCube, otherAbove, false, caster);}
                            }
                        } else if(world.cubes.get(casterBelow) == null || world.cubes.get(casterBelow).isEmpty()) {
                            //Descend if not holding or cannot move upwards.
                            world.setCubePosition(caster, casterBelow, false, caster);
                        }
                    }
                    return input;
                });
        customData = new double[]{2, 0, Game.second};
    }

    public ElevatorAbility setMax(short max) {
        customData[0] = max;
        return this;
    }

    public ElevatorAbility setDelay(short delay) {
        customData[2] = delay;
        return this;
    }
}
