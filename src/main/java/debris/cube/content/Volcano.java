package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Volcano extends Cube {
    public Volcano() {
        super("volcano", "⛰", 33f, 33f, CubeCategory.VOLATILE, (byte)-6, 35, 4, 25, 5, 0, 6,
                new ArrayList<>(List.of(
                        new Eruption().setTicksUntilCreation((short)(Game.second*20)),
                        new AlwaysFaction().setFaction(16)
                )));
        factions.add(2);
        factions.add(16);
        factions.add(41);
    }
}