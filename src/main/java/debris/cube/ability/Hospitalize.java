package debris.cube.ability;

import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class Hospitalize extends Ability {
    public Hospitalize() {
        super("hospitalize", WorldEvent.CubeDamaging,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(input > 0) {ability.customData[0]++;}
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;

                        List<List<Cube>> vals = world.cubes.values().stream().toList();
                        List<Cube> targetList;
                        Cube target = null;
                        int att = 0;
                        while((target == null || target.getHealth() == target.getMaxHealth()) && att < 100) {
                            att++;

                            targetList = vals.get(world.rand.nextInt(vals.size()-1));
                            if(targetList == null || targetList.isEmpty()) {
                                target = null;
                            } else {
                                target = targetList.get(targetList.size()-1);
                            }
                        }

                        if(target != null) {
                            target.heal(ability.customData[2], caster, false);
                        }
                    }
                    return input;
                });
        customData = new double[]{0, 18, 0.5};
    }

    public Hospitalize setDamageThreshold(short damageThreshold) {
        customData[1] = damageThreshold;
        return this;
    }

    public Hospitalize setHeal(double heal) {
        customData[2] = heal;
        return this;
    }
}
