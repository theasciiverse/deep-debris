package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Twig;
import debris.world.CreationType;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.List;

public class Branching extends Ability {
    public Branching() {
        super("branching", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                int worldPos = world.toMap(caster.x, caster.y, caster.z);
                IntList adj = AbilityMethods.getHorizontallyAdjacentPositions(worldPos, world);
                int twigCounter;
                for(int tile : adj) {
                    twigCounter = 0;
                    if(world.canMoveInto(tile)) {
                        List<Cube> tileCubes = world.cubes.get(tile);
                        if(tileCubes != null) {
                            for(Cube cube : tileCubes) {
                                if(cube != null && cube.id.equals("twig")) {
                                    twigCounter++;
                                }
                            }
                        }

                        if(twigCounter < ability.customData[2]) {
                            world.createCube(new Twig(), tile, false, caster, CreationType.CUBE);
                        }
                    } else { //No twig if you can't even move there.
                        continue;
                    }
                }

                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*20, 1};
    }

    public Branching setTicksUntilBranching(short ticks) {
        customData[1] = ticks;
        return this;
    }

    public Branching setMaxTwigs(byte maxTwigs) {
        customData[2] = maxTwigs;
        return this;
    }
}
