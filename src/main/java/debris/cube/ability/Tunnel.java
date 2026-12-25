package debris.cube.ability;

import debris.cube.LocalEvent;

/**Unused. DO NOT USE.*/
public class Tunnel extends Ability {
    public Tunnel() {
        super("tunnel", LocalEvent.BeforeCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int casterPos = world.getCubePos(caster);
                    int passerPos = world.getCubePos(eventCube);
                    if(ability.customData[0] == 0 && (passerPos == input-1 || passerPos == input+1)) { //Left/right
                        // only.
                        return casterPos;
                    } else if(ability.customData[0] == 1 && (passerPos == input-world.size
                            || passerPos == input+world.size)) { //Below/Above (horizontal) only.
                        return casterPos;
                    } else if(ability.customData[0] == 2 && (passerPos == input-world.area || passerPos == input+world.area)) { //Top/bottom only.
                        return casterPos;
                    } else {
                        return passerPos;
                    }
                });
        customData = new double[]{0};
        special = true;
    }

    public Tunnel setDirection(double direction) {
        customData[0] = direction;
        return this;
    }
}
