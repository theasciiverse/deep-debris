package debris.cube.ability;

import debris.cube.LocalEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.util.Set;

public class Blessing extends Ability {
    public Blessing() {
        super("blessing", LocalEvent.AfterThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster == culprit) {return input;}
                    RestorableUniformRandomProvider rand = world.rand;

                    Set<Ability> all = AbilityRegistry.getRegistry().getRegistryItems();
                    Ability toAdd = AbilityRegistry.getRegistry().getRegistryItems()
                            .toArray(Ability[]::new)[rand.nextInt(all.size())];
                    byte att = 0;
                    while(toAdd.special && att < 100) {
                        toAdd = AbilityRegistry.getRegistry().getRegistryItems()
                                .toArray(Ability[]::new)[rand.nextInt(all.size())];
                        att++;
                    }
                    culprit.addAbility(toAdd, caster, false);
                    return input;
                });
    }
}
