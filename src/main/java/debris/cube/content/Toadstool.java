package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Mobile;
import debris.cube.ability.Sinking;
import debris.cube.ability.ToadstoolAbility;

import java.util.ArrayList;
import java.util.List;

public class Toadstool extends Cube {
    public Toadstool() {
        super("toadstool", "⎉", 7F, 7F, CubeCategory.FEATURE, (byte)80, 6, 4, 0, 2, 0, 0,
                new ArrayList<>(List.of(
                    new ToadstoolAbility(),
                    new Sinking().setHover((short)0),
                    new Mobile().setTicksUntilMove((short)(Game.second*40))
        )));
        opaque = false;
        factions.add(1);
    }
}
