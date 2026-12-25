package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Pierce;
import debris.cube.ability.Singe;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Storm extends Cube {
    public Storm() {
        super("storm", "♮", 0F, 0F, CubeCategory.VOLATILE, (byte)-33, 40, 20, 10, 5, 0, 15,
                new ArrayList<>(List.of(
                        new Singe().setDamage(5),
                        new Pierce(),
                        new Pierce(),
                        new Spell()
                )));
        factions.add(2);
        opaque = false;
    }
}
