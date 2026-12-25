package debris.cube;

import debris.cube.ability.DireDepths;
import debris.cube.ability.Styx;
import debris.cube.ability.VoidingAbyss;

import java.util.ArrayList;
import java.util.List;

/**
 * Ethereal. inherent cube which cannot be interacted with directly. It bears no physical position on the map.
 */
public class WorldCube extends Cube {
    public WorldCube() {
        super("world_cube", "ℵ", 0, 0, CubeCategory.TOKEN, (byte)-128, (byte)127, (byte)0, (byte)0, (byte)20,
                (byte)127, (byte)100,
                new ArrayList<>(List.of(new DireDepths(), new VoidingAbyss(), new Styx())));
    }
}
