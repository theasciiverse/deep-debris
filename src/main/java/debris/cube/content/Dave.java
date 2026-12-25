package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Dave extends Cube {
    public Dave() {
        super("dave", "ѫ", 8F, 8F, CubeCategory.FEATURE, (byte)5, 13, 6, 0, 4, 0, 0, new ArrayList<>(List.of(
                new Melee().setDamage(-2).setTicksUntilDamage((short)(Game.second*3)),
                new Mobile().setTicksUntilMove((short)(Game.second*5)),
                new BaneGiants().setStrengthPerAbility(2),
                new Weight().setHover((short)2)
        )));
        factions.add(1);
    }
}
