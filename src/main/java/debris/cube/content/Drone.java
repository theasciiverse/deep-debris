package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Drone extends Cube {
    public Drone() {
        super("drone", "♅", 7F, 7F, CubeCategory.FEATURE, (byte)9, 9, 3, 0, 4, 0, 1,
                new ArrayList<>(List.of(
                        new Carry(),
                        new Dodge().setDodge(40),
                        new Weight().setHover((short)6),
                        new Mobile().setTicksUntilMove((short)(Game.second*1.5))
        )));
        factions.add(2);
        factions.add(3);
    }
}
