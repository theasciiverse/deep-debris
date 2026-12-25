package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Reinforced;

import java.util.ArrayList;
import java.util.List;

public class Bricks extends Cube {
    public Bricks() {
        super("bricks", "⊞", 15F, 15F, CubeCategory.TERRAIN, (byte)65, (byte)20, (byte)0, (byte)0, (byte)0, (byte)0,
                (byte)0, new ArrayList<>(List.of(
                        new Reinforced()
                )));
        factions.add(3);
    }
}
