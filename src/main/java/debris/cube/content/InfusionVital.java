package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.InfuseExtraHp;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class InfusionVital extends Cube {
    public InfusionVital() {
        super("infusion_vital", "+", 0F, 0F, CubeCategory.FEATURE, (byte)3, 25, 15, 9, 1, 0, 0, new ArrayList<>(List.of(
                new InfuseExtraHp().setRate(Game.second*18).setTotalHealing(10),
                new Spell()
        )));
        this.opaque = false;
        factions.add(3);
    }
}
