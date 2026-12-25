package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class Volatile extends Ability {
    public Volatile() {
        super("volatile", LocalEvent.AfterThisDies, (caster, culprit, eventCube, world, ability, input) -> {
            int worldPos = world.toMap(caster.x, caster.y, caster.z);
            List<Cube>[] adj = AbilityMethods.getAllHorizontalAdjacentCubesAndAbove(worldPos, world);
            for(Cube cube : AbilityMethods.extractCubesFromListArray(adj)) {
                if(cube != null && !AbilityMethods.isAlly(caster, cube)) {
                    cube.damage(ability.customData[0], caster, false);
                }
            }

            return input;
        });
        customData = new double[]{6};
    }

    public Volatile setDamage(double damage) {
        customData[0] = damage;
        return this;
    }
}
