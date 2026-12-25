package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.content.PlagueIcon;
import debris.cube.content.Player;
import debris.cube.content.TetherCore;
import debris.world.CreationType;
import debris.world.event.WorldEvent;
import java.util.ArrayList;
import java.util.List;

public class WorldPlague extends Ability {
    public WorldPlague() {
        super("world_plague", WorldEvent.AfterCubeDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPos = world.getCubePos(eventCube);
                    final List<Cube> adj = AbilityMethods.extractCubesFromListArray(AbilityMethods.getCardinalCubes(worldPos, world));

                    List<Ability> abToCopy = new ArrayList<>();
                    Ability w = AbilityMethods.findAbilityInCube("withering", eventCube);
                    Ability p = AbilityMethods.findAbilityInCube("poison", eventCube);
                    if(w != null) {abToCopy.add(w);}
                    if(p != null) {abToCopy.add(p);}

                    Ability targetAb;
                    Ability copyAb;
                    int resistMaxStacks = 5;
                    for(Cube target : adj) {
                        for(Ability ab : abToCopy) {
                            targetAb = AbilityMethods.findAbilityInCube(ab.id, target);
                            copyAb = ab.copy(target);

                            //Players and Tether Cores are partially defended from the effect (so Cosmic Rays don't immediately end your run, lol).
                            if((target instanceof Player || target instanceof TetherCore) && copyAb.customData[0] > resistMaxStacks) {
                                copyAb.customData[0] = resistMaxStacks;
                            }

                            //Add or replace the effect. Or do nothing if our effect is worse.
                            if(targetAb == null) {
                                target.addAbility(copyAb, caster, false);
                            } else if(targetAb.customData[0] < ab.customData[0]) {
                                target.removeAbility(ab.id, caster, true);
                                target.addAbility(copyAb, caster, true);
                            }
                        }
                    }

                    //Create plague notifier as some sort of indication a plague is active on the layer.
                    if(!abToCopy.isEmpty()) {
                        world.createCube(new PlagueIcon(), worldPos, true, caster, CreationType.WORLD, false);
                    }
                    return input;
                });
        special = true;
    }
}
