package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Ordeal;
import debris.cube.ability.WorldRain;

import java.util.ArrayList;
import java.util.List;

public class OrdealRain extends Cube {
    public OrdealRain() {
        super("ordeal_rain", "⛆", 0F, 0F, CubeCategory.UNIQUE, (byte)1, 250, 0, 100, 50, 0, 100,
                new ArrayList<>(List.of(
                        new Ordeal(), new WorldRain()
                )));
    }
}
