package debris.cube.ability;

import debris.world.event.WorldEvent;

public class Combustion extends Ability {
    public Combustion() {
        super("combustion", WorldEvent.CubeHealthChanging,
                (caster, culprit, eventCube, world, ability, input) -> {
                    //Make sure the damaged cube is directly above.
                    int up = world.getCubePos(caster) + world.area;
                    if(world.getCubePos(eventCube) != up) {
                        return input;
                    }

                    String charge = "Charge";
                    double formerData = caster.customData.getDouble(charge);

                    if(input < 0 && formerData < ability.customData[0]) { //If target was damaged >0, and if this hasn't reached capacity.
                        if(++ability.customData[1] >= ability.customData[2]) {
                            caster.customData.put(charge, formerData+1);
                            ability.customData[1] = 0;
                        }
                    }

                    return input;
                });
        customData = new double[]{4, 0, 6};
    }

    public Combustion setCapacity(double capacity) {
        customData[0] = capacity;
        return this;
    }

    public Combustion setThreshold(double threshold) {
        customData[2] = threshold;
        return this;
    }

}
