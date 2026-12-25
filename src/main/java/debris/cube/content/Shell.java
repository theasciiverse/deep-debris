package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Hull;
import debris.cube.ability.Shield;

import java.util.ArrayList;
import java.util.List;

public class Shell extends Cube {
    public Shell() {
        super("shell", "∺", 8F, 8F, CubeCategory.TERRAIN, (byte)5, 8, 0, 0, 4, 0, (byte)0,
                new ArrayList<>(List.of(
                        new Hull(),
                        new Shield().setCap(5).setTimer((short)(Game.second*1.4))
                )));
        factions.add(3);
    }
}
