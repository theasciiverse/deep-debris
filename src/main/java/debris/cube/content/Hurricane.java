package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Hurricane extends Cube {
    public Hurricane() {
        super("hurricane", "⛮", 17f, 17f, CubeCategory.VOLATILE, (byte)-16, 14, 2, 6, 4, 0, 2, new ArrayList<>(List.of(
                new Mount(),
                new Trapping().setStrength(95),
                new WaterTorrent().setTicksUntilCreation((short)(Game.second*6)),
                new Boundless().setTicksUntilMove((short)(Game.second*2)),
                new Underground(),
                new Curse().setCurse(3),
                new AlwaysFaction().setFaction(41)
        )));
        opaque = false;
        factions.add(41);
    }
}
