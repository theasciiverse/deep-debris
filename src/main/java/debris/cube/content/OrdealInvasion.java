package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Ordeal;
import debris.cube.ability.WorldInvasion;

import java.util.ArrayList;
import java.util.List;

public class OrdealInvasion extends Cube {
    public OrdealInvasion() {
        super("ordeal_invasion", "Â", 0F, 0F, CubeCategory.UNIQUE, (byte)1, 250, 0, 100, 50, 0, 50,
                new ArrayList<>(List.of(
                        new Ordeal(), new WorldInvasion()
                )));
    }
}
