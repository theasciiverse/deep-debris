package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Spider extends Cube {
    public Spider() {
        super("spider", "⯵", 4F, 4F, CubeCategory.VOLATILE, (byte)-14, 10, 1, 4, 2, 0, 3,
                new ArrayList<>(List.of(
                        new Asphyxiate().setDamage(3),
                        new SpiderAbility(),
                        new Eggs(),
                        new Mobile().setTicksUntilMove(Game.second),
                        new Climbing(),
                        new Mortality().setLifespan((short)(Game.second*300)),
                        new AlwaysFaction().setFaction(1)
            )));
        opaque = false;
        factions.add(1);
    }
}
