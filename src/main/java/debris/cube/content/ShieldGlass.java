package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Armour;
import debris.cube.ability.Vitrine;

import java.util.ArrayList;
import java.util.List;

public class ShieldGlass extends Cube {
    public ShieldGlass() {
        super("shield_glass", "⎚", 1F, 1F, CubeCategory.TERRAIN, (byte)65, 6, 0, 0, 5, 0, 0, new ArrayList<>(List.of(
                new Vitrine(), new Armour()
        )));
        factions.add(3);
    }
}
