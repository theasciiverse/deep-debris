package debris.cube.ability;

import debris.cube.LocalEvent;

public class TunnelWestEast extends Ability {
    public TunnelWestEast() {
        super("tunnel_west_east", LocalEvent.BeforeCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int casterPos = world.getCubePos(caster);
                    int passerPos = world.getCubePos(eventCube);
                    if((passerPos == input-1 || passerPos == input+1)) { //Left/right only
                        return casterPos;
                    } else {return passerPos;}
                });
    }
}
