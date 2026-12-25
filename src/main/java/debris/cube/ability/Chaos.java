package debris.cube.ability;

import debris.cube.LocalEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.util.Set;

public class Chaos extends Ability {
    public Chaos() {
        super("chaos", LocalEvent.BeforeThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster == culprit) {return input;}
                    RestorableUniformRandomProvider rand = world.rand;
                    Set<Ability> all = AbilityRegistry.getRegistry().getRegistryItems();
                    Ability toAdd;

                    byte att = 0;
                    for(int i = 0; i < ability.customData[0]; i++) {
                        toAdd = AbilityRegistry.getRegistry().getRegistryItems()
                                .toArray(Ability[]::new)[rand.nextInt(all.size())];

                        while(toAdd.special && att < 100) {
                            toAdd = AbilityRegistry.getRegistry().getRegistryItems()
                                    .toArray(Ability[]::new)[rand.nextInt(all.size())];
                            att++;
                        }
                        att = 0;
                        caster.addAbility(toAdd, caster, false);
                    }


                    return input;
                });
        customData = new double[]{3};
    }

    public Chaos setAbilities(double abilities) {
        customData[0] = abilities;
        return this;
    }
}
