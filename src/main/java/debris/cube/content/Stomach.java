package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Digestion;
import debris.cube.ability.Pierce;
import debris.cube.ability.Regen;

import java.util.ArrayList;
import java.util.List;

public class Stomach extends Cube {
    public Stomach() {
        super("stomach", "Ს", 3f, 3f, CubeCategory.TERRAIN, (byte)40, 6, 0, 0, 3, 0, 0, new ArrayList<>(List.of(
                new Digestion(),
                new Regen().setRegen(3),
                new Pierce()
        )));
        factions.add(1);
        factions.add(2);
    }
}
