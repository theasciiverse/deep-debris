package debris.cube.ability;

import debris.cube.LocalEvent;

public class TunnelUpDown extends Ability {
    public TunnelUpDown() {
        super("tunnel_up_down", LocalEvent.BeforeCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int casterPos = world.getCubePos(caster);
                    int passerPos = world.getCubePos(eventCube);
                    if(passerPos == input-world.area || passerPos == input+world.area) { //Top/bottom only.
                        return casterPos;
                    } else {return passerPos;}
                });
    }
}
