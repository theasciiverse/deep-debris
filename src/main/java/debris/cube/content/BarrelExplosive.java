package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Volatile;

import java.util.ArrayList;
import java.util.List;

public class BarrelExplosive extends Cube {
    public BarrelExplosive() {
        super("explosive_barrel", "⛃", 2F, 2F, CubeCategory.TERRAIN, (byte)32, 3, 2, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Volatile().setDamage(7)
        )));
    }
}
