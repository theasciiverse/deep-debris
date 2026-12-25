package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.CubeRegistry;
import debris.cube.LocalEvent;
import debris.world.CreationType;

public class Concoction extends Ability {
    public Concoction() {
        super("concoction", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPos = world.getCubePos(caster);
                    Cube[] applicable =
                            CubeRegistry.getRegistry().getRegistryItems().stream().filter(
                                    c -> (AbilityMethods.isAbilityContainedInCube("liquid", c))).toArray(Cube[]::new);
                    Cube toCreate = null;
                    if(applicable.length>0) {
                        toCreate = applicable[world.rand.nextInt(applicable.length)];
                    }

                    if(toCreate!=null) {
                        Ability[] applicableAbilities =
                                AbilityRegistry.getRegistry().getRegistryItems().stream().filter(c -> !c.special).toArray(Ability[]::new);
                        toCreate.appendPreInitAbility(applicableAbilities[world.rand.nextInt(applicableAbilities.length)]);

                        world.createCube(toCreate, worldPos, false, caster, CreationType.CUBE);
                    }
                    return input;
                });
    }
}
