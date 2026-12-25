package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Yuri extends Cube {
    public Yuri() {
        super("yuri", "⚢", 12F, 12F, CubeCategory.VOLATILE, (byte)0, 10, 0, 8, 0, 0, 1,
                new ArrayList<>(List.of(
                        new Happy(),
                        new Lurking().setTicksUntilMove((short)(Game.second*3)),
                        new LongFall().setFall((short)2),
                        new AlwaysFaction().setFaction(41)
                )));
        factions.add(1);
    }
}
