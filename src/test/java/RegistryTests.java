import debris.cube.Cube;
import debris.cube.CubeRegistry;
import debris.cube.ability.Ability;
import debris.cube.ability.AbilityRegistry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class RegistryTests extends GameTester {
    @Test
    public void allUsedAbilitiesRegistered() {
        Set<Cube> allCubes = CubeRegistry.getRegistry().getRegistryItems();
        Set<Ability> allAbilities = AbilityRegistry.getRegistry().getRegistryItems();

        List<Ability> cubeAbilities;
        Set<Ability> temp;
        for(Cube c : allCubes) {
            cubeAbilities = c.getOriginalAbilities();
            for(Ability ab : cubeAbilities) {
                Assertions.assertTrue(allAbilities.stream().anyMatch(a -> Objects.equals(a.id, ab.id)));
                if(ab.getComplements().isEmpty()) {
                    continue;
                } else {
                    temp = abilityLoop(ab.getComplements());
                    for(Ability tempAb : temp) {
                        Assertions.assertTrue(allAbilities.stream().anyMatch(a -> Objects.equals(a.id, tempAb.id)));
                    }
                }
            }
        }
    }

    private Set<Ability> abilityLoop(List<Ability> abilities) {
        Set<Ability> toReturn = new HashSet<>();
        for(Ability ab : abilities) {
            toReturn.add(ab);
            if(ab.getComplements().isEmpty()) {
                continue;
            } else {
                toReturn.addAll(abilityLoop(ab.getComplements()));
            }
        }
        return toReturn;
    }
}
