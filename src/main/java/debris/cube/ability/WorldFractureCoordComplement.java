package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.TetherCore;

public class WorldFractureCoordComplement extends Ability {
    public WorldFractureCoordComplement() {
        super("world_fracture_complement", LocalEvent.BeforeThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    Ability parent = ability.parent;
                    if(parent instanceof WorldFracture) {
                        parent.customData[2] = caster.x;
                        parent.customData[3] = caster.y;

                        //Failsafe to be sure it doesn't appear directly on top of tether core.
                        if(world.isSilentMode()) {
                            //The core hasn't appeared yet while running startTicks. If the ability is added during that, be sure it won't interfere.
                            if(caster.x == world.size/2-1 && caster.y == world.size/2) {
                                parent.customData[3]--;
                            }
                        }
                        TetherCore pT = world.playerTether;
                        if(pT != null && caster.x == pT.x && caster.y == pT.y) {
                            if(caster.x == world.size-1) {
                                parent.customData[2]--;
                            } else {
                                parent.customData[2]++;
                            }
                        }
                    }
                    return input;
                });
        special = true;
    }
}
