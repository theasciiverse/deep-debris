package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Armour;
import debris.cube.ability.Eye;
import debris.cube.ability.Regen;

import java.util.ArrayList;
import java.util.List;

public class EvilEyeArmour extends Cube {
    public EvilEyeArmour() {
        super("evil_eye_armour", "◉", 5f, 5f, CubeCategory.FEATURE, (byte)-2, 10, 0, 0, 3, 2, 3, new ArrayList<>(List.of(
                new Eye().setDamage(1).setTicksUntilDamage((short)(Game.second*8)),
                new Armour()
        )));
        factions.add(1);
    }
}
