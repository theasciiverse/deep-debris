package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Beehive extends Cube {
    public Beehive() {
        super("beehive", "ꙮ", 16F, 16F, CubeCategory.VOLATILE, (byte)-4, 22, 4, 8, 4, 4, 2,
                new ArrayList<>(List.of(
                        new Bees(),
                        new Regen().setRegen(3),
                        new AlwaysFaction().setFaction(1)
                )));
        factions.add(1);
    }
}
