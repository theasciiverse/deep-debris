package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class SunLesser extends Cube {
    public SunLesser() {
        super("sun_lesser", "⛯", 16F, 16F, CubeCategory.VOLATILE, (byte)-19, 55, 5, 30, 10, 5, 5,
                new ArrayList<>(List.of(
                        new SolarWind().setTicksUntilSpawn((short)(Game.second/2)).setCapacity((short)50),
                        new AlwaysFaction().setFaction(16),
                        new Floating().setFloat((short)3),
                        new Weight().setHover((short)10)
                )));
        factions.add(3);
        factions.add(16);
        opaque = false;
    }
}
