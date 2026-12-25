package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Spell;
import debris.cube.ability.SummonBees;

import java.util.ArrayList;
import java.util.List;

public class BeeSwarm extends Cube {
    public BeeSwarm() {
        super("bee_swarm", "➺", 0f, 0f, CubeCategory.VOLATILE, (byte)-16, 27, 0, 12, 10, 5, 0,
                new ArrayList<>(List.of(
                        new Spell(),
                        new SummonBees()
                )));
        factions.add(1);
    }
}
