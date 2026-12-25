package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Asphyxiate;
import debris.cube.ability.Dodge;
import debris.cube.ability.Waver;

import java.util.ArrayList;
import java.util.List;

public class Hypercube extends Cube {
    public Hypercube() {
        super("hypercube", "❒", 3F, 3F, CubeCategory.TERRAIN, (byte)13, 12, 6, 0, 5, 0, 0, new ArrayList<>(List.of(
                new Waver(),
                new Dodge().setDodge(90),
                new Asphyxiate().setDamage(5).setTicksUntilDamage((short)(Game.second*10))
        )));
        opaque = false;
    }
}
