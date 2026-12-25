package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.DeepShade;
import debris.cube.ability.Weight;
import debris.cube.ability.Melee;
import debris.cube.ability.ShadowTransmission;

import java.util.ArrayList;
import java.util.List;

public class Shadow extends Cube {
    public Shadow() {
        super("shadow", "Թ", 20f, 20f, CubeCategory.FEATURE, (byte)3, 17, 5, 4, 4, 3, 4, new ArrayList<>(List.of(
                new ShadowTransmission(),
                new DeepShade(),
                new Melee().setDamage(2).setTicksUntilDamage(Game.second),
                new Weight().setHover((short)2)
        )));
        factions.add(2);
    }
}
