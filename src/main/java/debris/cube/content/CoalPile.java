package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Bursting;

import java.util.ArrayList;
import java.util.List;

public class CoalPile extends Cube {
    public CoalPile() {
        super("coal_pile", "߷", 99f, 99f, CubeCategory.FEATURE, (byte)20, 9, 3, 0, 2, 0, 0,
                new ArrayList<>(List.of(
                    new Bursting().setWither(100).setMeleeDamage(2).setMeleeRate(Game.second)
        )));
        factions.add(2);
    }
}
