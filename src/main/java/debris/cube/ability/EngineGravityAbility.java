package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class EngineGravityAbility extends Ability {
    public EngineGravityAbility() {
        super("engine_gravity", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        String charge = "Charge";
                        double formerData = caster.customData.getDouble(charge);

                        List<List<Cube>> cubeLists = AbilityMethods.getCubeListsAtLayer(world, caster.z);
                        List<Cube> cubeList = AbilityMethods.extractCubesFromCubeLists(cubeLists);
                        short valid = 0;
                        int size = 0;
                        for(Cube cube : cubeList) {
                            if(AbilityMethods.isAbilityContainedInCube(ability.id, cube)) {
                                valid++;
                                if(valid > 1) {break;}
                            }
                            size++;
                        }
                        int result = (int)(size/ability.customData[3]);

                        if(valid == 1 && formerData < ability.customData[2]) {
                            ability.hiddenData[0] = 1; //Enable animation.
                            caster.customData.put(charge, Math.min(ability.customData[2], formerData+result));
                        } else {
                            ability.hiddenData[0] = 0; //Disable animation.
                        }

                        ability.customData[0] = 0;
                    }
                    return input;
                });
        hiddenData = new double[]{1}; //This is used by the animation to determine if it should play.
        customData = new double[]{0, Game.second*15, 35, 32}; //Ticker, tick threshold, capacity, cube threshold to generate 1 power.
        this.special = true;
    }

    public EngineGravityAbility setTicksUntilChargeIteration(short ticksUntilIteration) {
        customData[1] = ticksUntilIteration;
        return this;
    }

    public EngineGravityAbility setCapacity(double capacity) {
        customData[2] = capacity;
        return this;
    }

    public EngineGravityAbility setDivider(short divider) {
        customData[3] = divider;
        return this;
    }
}
