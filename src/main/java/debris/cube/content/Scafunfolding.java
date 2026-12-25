package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Pit;

import java.util.ArrayList;
import java.util.List;

public class Scafunfolding extends Cube {
    public Scafunfolding() {
        super("scafunfolding", "Ѭ", 4F, 4F, CubeCategory.FEATURE, (byte)8, 6, 4, 0, 2, 0, 0, new ArrayList<>(List.of(
                new Pit().setCapacity((byte)6).setDelay(Game.second)
        )));
        opaque = false;
        factions.add(2);
        factions.add(3);
    }
}
