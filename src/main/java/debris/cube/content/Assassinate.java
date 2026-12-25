package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AssassinateAbility;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Assassinate extends Cube {
    public Assassinate() {
        super("assassinate", "†", 0F, 0F, CubeCategory.CRAFTONLY, (byte)-10, 45, 40, 0, 0, 0, 5, new ArrayList<>(List.of(
                new Spell(),
                new AssassinateAbility()
        )));
    }
}
