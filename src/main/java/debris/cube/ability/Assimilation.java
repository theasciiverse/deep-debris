package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class Assimilation extends Ability {
    public Assimilation() {
        super("assimilation", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++; //Increment timer.
            if(ability.customData[0] == ability.customData[1]) { //Every thirty seconds by default
                for(Ability cAbility : caster.getAbilities()) {
                    //Remove previous abilities, minus the original this, Weight, and move.
                    if(cAbility == ability || cAbility instanceof Mobile || cAbility instanceof Weight) {
                        continue;
                    }
                    caster.removeAbility(cAbility, culprit, false);
                }
                for(List<Cube> cubeList : AbilityMethods.getCardinalCubesUpDown(world.toMap(caster.x, caster.y,
                        caster.z), world)) {
                    if(cubeList != null) {
                        for(Cube cube : cubeList) {
                            if(cube == null || AbilityMethods.isAbilityContainedInCube("assimilation", cube)) {
                                continue;
                            }
                            for(Ability newAbility : cube.getAbilities()) {
                                if(!newAbility.special && !AbilityMethods.isAbilityContainedInCube(newAbility.id, caster)) {
                                    caster.addAbility(newAbility.copy(caster), cube, false);
                                }
                            }
                        }
                    }
                }
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*30};
    }
}
