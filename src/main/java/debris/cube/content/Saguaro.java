package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Regen;
import debris.cube.ability.Splintering;
import debris.cube.ability.Thorns;

import java.util.ArrayList;
import java.util.List;

public class Saguaro extends Cube {
    public Saguaro() {
        super("saguaro", "Ⴕ", 15F, 15F, CubeCategory.TERRAIN, (byte)-12, 13, 5, 0, 5, 0, 0, new ArrayList<>(List.of(
                new Thorns().setThorns(5),
                new Splintering().setSplinters(2),
                new Regen().setRegen(10)
        )));
        factions.add(1);
    }
}
