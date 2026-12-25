package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class Disrupt extends Ability {
    public Disrupt() {
        super("disrupt", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            int worldPos = world.toMap(caster.x, caster.y, caster.z);
            List<Cube>[] adj = AbilityMethods.getAllAdjacentCubes(worldPos, world);
            double charge;
            for(Cube target : AbilityMethods.extractCubesFromListArray(adj)) {
                if(target != null && !AbilityMethods.isAlly(caster, target)) {
                    charge = target.customData.getDouble("Charge");
                    if(charge > 0) {
                        target.addAbility(new Poison().setPoison(charge*2), caster, false);
                        target.customData.put("Charge", 0);
                    }
                }
            }

            return input;
        });
        customData = new double[]{5};
    }
}
