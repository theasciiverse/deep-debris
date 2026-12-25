package debris.cube.ability;

import debris.cube.Cube;

import java.util.List;

import debris.cube.LocalEvent;

import java.util.ArrayList;

public class Carry extends Ability {
    public Carry() {
        super("carry", LocalEvent.AfterThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    //Prevent infinite teleports in the same tick?
                    if(ability.hiddenData[0] == world.getTicksElapsed()) {return input;}
                    ability.hiddenData[0] = world.getTicksElapsed(); //Method of preventing infinite teleport

                    if(world.rand.nextInt(100) < ability.customData[0]) { //If carry chance succeeds.
                        List<Cube> originalOldCubes = world.cubes.get((int)input-world.area);
                        if(originalOldCubes == null || originalOldCubes.isEmpty()) {return input;}

                        List<Cube> oldCubes = new ArrayList<>(originalOldCubes);
                        Cube toMove = oldCubes.get(0);
                        int newPos = world.toMap(caster.x, caster.y, (short)(caster.z-1));
                        if(world.canMoveInto(newPos)) {
                            world.setCubePosition(toMove, newPos, false, caster);
                        }
                    }

                    return input;
                });
        hiddenData = new double[]{-1};
        customData = new double[]{85};
    }

    public Carry setCarryChance(double carryChance) {
        customData[0] = carryChance;
        return this;
    }
}
