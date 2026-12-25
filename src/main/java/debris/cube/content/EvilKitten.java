package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.ExtraLife;
import debris.cube.ability.Weight;
import debris.cube.ability.Melee;
import debris.cube.ability.Mobile;

import java.util.ArrayList;
import java.util.List;

public class EvilKitten extends Cube {
    public EvilKitten() {
        super("evil_kitten", "℺", 1f, 1f, CubeCategory.FEATURE, (byte)30, 13, 5, 0, 8, 0, 0, new ArrayList<>(List.of(
                new ExtraLife().setLives((short)8),
                new Melee().setTicksUntilDamage((short)(Game.second*4)).setDamage(2),
                new Mobile().setTicksUntilMove((short)(Game.second*3)), new Weight()
        )));
        factions.add(1);
    }
}
