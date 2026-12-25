package debris.cube.ability;

import debris.cube.LocalEvent;

public class TunnelNorthSouth extends Ability {
    public TunnelNorthSouth() {
        super("tunnel_north_south", LocalEvent.BeforeCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int casterPos = world.getCubePos(caster);
                    int passerPos = world.getCubePos(eventCube);
                    if(passerPos == input-world.size || passerPos == input+world.size) {
                        return casterPos;
                    } else {
                        return passerPos;
                    }
                });
        customData = new double[]{0};
    }

    public TunnelNorthSouth setDirection(double direction) {
        customData[0] = direction;
        return this;
    }
}
