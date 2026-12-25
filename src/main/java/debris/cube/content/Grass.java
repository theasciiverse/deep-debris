package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Grass extends Cube {
    public Grass() {
        super("grass", "ʬ", 7F, 12F, CubeCategory.TERRAIN, (byte)40, 8, 0, 0, 4, 0, 0,
                new ArrayList<>(List.of(
                        new Cuttable().addComplementReturnThis(new GrassAnimation()),
                        new Regen().setRegen(5)
                )));
        factions.add(1);
    }
}
