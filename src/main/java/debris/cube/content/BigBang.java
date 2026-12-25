package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.BigBangAbility;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class BigBang extends Cube {
    public BigBang() {
        super("big_bang", "❢", 0F, 0F, CubeCategory.VOLATILE, (byte)-22, 50, 5, 30, 5, 5, 10,
                new ArrayList<>(List.of(
                        new Spell(),
                        new BigBangAbility()
                )));
        opaque = false;
        factions.add(1);
    }
}
