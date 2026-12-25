package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Scrap;

import java.util.ArrayList;
import java.util.List;

public class Salvage extends Cube {
    public Salvage() {
        super("salvage", "%", 4F, 4F, CubeCategory.TERRAIN, (byte)70, 5, 0, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Scrap())));
    }
}
