package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class ToadstoolAbility extends Ability {
    public ToadstoolAbility() {
        super("toadstool", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(ability.customData[0] >= ability.customData[1]) {
                        int casterPos = world.getCubePos(caster);
                        int casterAbove = casterPos+world.area;
                        List<Cube> here = world.cubes.get(casterPos);
                        List<Cube> above = world.cubes.get(casterAbove);
                        if(above != null && !above.isEmpty()) { //Opaque if another cube is above.
                            caster.opaque = true;
                        } else { //Else, move any cubes here to above, and become opaque.
                            if(here != null && here.size() > 1) {
                                for(Cube aCube : here.toArray(Cube[]::new)) { //Elevate all cubes in tile.
                                    if(aCube != caster) {world.setCubePosition(aCube, casterAbove, false, caster);}
                                }
                                caster.opaque = true;
                            } else { //If no cubes moved or above, not opaque.
                                caster.opaque = false;
                            }

                        }
                        ability.customData[0] = 0;
                    }
                    ability.customData[0]++;
                    return input;
                });
        customData = new double[]{0, Game.second/2d};
    }
}
