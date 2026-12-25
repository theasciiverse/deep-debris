package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.HealthPickup;

import java.util.ArrayList;
import java.util.List;

public class LifeOrb extends Cube {
    public LifeOrb() {
        super("life_orb", "⊕", 3F, 3F, CubeCategory.FEATURE, (byte)2, 14, 11, 3, 0, 0, 0, new ArrayList<>(List.of(
                new HealthPickup().setHeal(3)
        )));
        this.opaque = false;
        factions.add(3);
    }
}
