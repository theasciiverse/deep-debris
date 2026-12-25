package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AbilityRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Water extends Cube {
    public Water() {
        super("water", "≈", 1F, 1F, CubeCategory.TERRAIN, (byte)12, 1, 0, 0, 1, 0, 0, new ArrayList<>(List.of(
                Objects.requireNonNull(AbilityRegistry.getRegistry().fromId("liquid")))));
        opaque = false;
        factions.add(2);
        factions.add(41);
    }
}
