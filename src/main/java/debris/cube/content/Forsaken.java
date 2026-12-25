package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Forsaken extends Cube {
    public Forsaken() {
        super("forsaken", "☸", 6F, 6F, CubeCategory.UNIQUE, (byte)1, 135, 5, 35, 15, 45, 25,
                new ArrayList<>(List.of(
                        new Vengeance(),
                        new SolarWind().setTicksUntilSpawn((short)(Game.second/5)).setCapacity((short)100),
                        new AlwaysFaction().setFaction(16),
                        new Descension().setHover((short)1).setDelay((short)(Game.second*9)),
                        new LongFall().setFall((short)60),
                        new Lurking().setTicksUntilMove((short)(Game.second*50))
                )));
        factions.add(16);
    }
}
