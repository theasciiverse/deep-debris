package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AsteroidBlast;
import debris.cube.ability.AsteroidDeposit;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Asteroid extends Cube {
    public Asteroid() {
        super("asteroid", "☄", 0F, 0F, CubeCategory.FEATURE, (byte)18, 24, 8, 13, 3, 0, 0, new ArrayList<>(List.of(
                new Spell(),
                new AsteroidBlast(),
                new AsteroidDeposit()
        )));
        factions.add(1);
    }
}
