package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Lily;
import debris.world.CreationType;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.List;

public class Field extends Ability {
    public Field() {
        super("field", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                int worldPos = world.toMap(caster.x, caster.y, caster.z);
                IntList adj = AbilityMethods.getCardinalPositions(worldPos, world);
                boolean nearby = false;
                for(int tile : adj) {
                    List<Cube> tileCubes = world.cubes.get(tile);
                    if(tileCubes != null) {
                        for(Cube cube : tileCubes) {
                            if(cube != null && cube.id.equals(caster.id)) {
                                nearby = true;
                                break;
                            }
                        }
                    }
                }
                if(!nearby) {
                    for(int tile : adj) {
                        if(world.canMoveInto(tile)) {
                            Lily rhymesWithIly = new Lily();
                            rhymesWithIly.setMaxHealth((float)caster.getMaxHealth());
                            rhymesWithIly.setHealth((float)caster.getHealth());
                            world.createCube(rhymesWithIly, tile, false, caster, CreationType.CUBE);
                        }
                    }
                }

                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*120, 1};
        special = true;
    }

    public Field setTicksUntilFielding(short ticks) {
        customData[1] = ticks;
        return this;
    }
}
