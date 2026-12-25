package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Dispense;
import debris.cube.ability.HealthPickup;

import java.util.ArrayList;
import java.util.List;

public class Dispensary extends Cube {
    public Dispensary() {
        super("dispensary", "ⵞ", 3F, 3F, CubeCategory.CRAFTONLY, (byte)35, 15, 0, 10, 0, 0, 0, new ArrayList<>(List.of(
                new Dispense()
        )));
        this.opaque = true;
        factions.add(0);
    }
}
