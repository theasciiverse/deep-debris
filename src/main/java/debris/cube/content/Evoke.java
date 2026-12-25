package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Shift;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Evoke extends Cube {
    public Evoke() {
        super("evoke", "↪", 0F, 0F, CubeCategory.CRAFTONLY, (byte)25, 7, 3, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Shift(),
                new Spell()
        )));
        this.opaque = false;
    }
}
